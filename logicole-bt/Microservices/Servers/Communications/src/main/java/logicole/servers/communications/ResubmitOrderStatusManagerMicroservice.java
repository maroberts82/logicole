package logicole.servers.communications;

import logicole.apis.communications.IEhrBackgroundTaskManagerMicroserviceApi;
import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatus;
import logicole.common.datamodels.communications.ehr.EEhrRequestStatusType;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.communications.ehr.WebRequestResponse;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.electronichealthrecords.ConvertOrderManager;
import logicole.servers.communications.business.electronichealthrecords.EhrEndpointManager;
import logicole.servers.communications.business.electronichealthrecords.EhrRequestTypeManager;
import logicole.servers.communications.business.electronichealthrecords.OutgoingStatusManager;
import logicole.servers.communications.dao.EhrPurchaseOrderStatusHistoryDao;
import logicole.servers.communications.dao.EhrRequestQueueDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ResubmitOrderStatusManagerMicroservice extends BaseEhrBackgroundTaskManagerMicroservice implements IEhrBackgroundTaskManagerMicroserviceApi {
    @Inject
    private EhrRequestTypeManager ehrRequestTypeManager;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EhrPurchaseOrderStatusHistoryDao ehrPurchaseOrderStatusHistoryDao;
    @Inject
    private OutgoingStatusManager outgoingStatusManager;
    @Inject
    private EhrEndpointManager ehrEndpointManager;
    @Inject
    private ConvertOrderManager convertOrderManager;
    @Inject
    private EhrRequestQueueDao ehrRequestQueueDao;
    @Inject
    private EhrTaskHistoryMicroservice ehrTaskHistoryMicroservice;

    public ResubmitOrderStatusManagerMicroservice() {
        super("Communications Resubmit Order Status Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = outgoingStatusManager;
    }

    public void run(EhrRequestWrapper wrapper) {
        EEhrRequestType requestType = Enum.valueOf(EEhrRequestType.class, wrapper.requestRecord.requestType);
        String requestId = wrapper.requestRecord.requestId;
        String category = ehrRequestTypeManager.getCategoryForRequestType(requestType);
        wrapper.requestRecord.status = EEhrRequestStatusType.PROCESSING.toString();
        wrapper.requestRecord.notes = "Resending Order Status to Genesis.";
        ehrTaskHistoryMicroservice.logInfoMessage(
            category,
            requestId,
            "Converting Order Status.",
            wrapper.request.currentUserBtRef.pkiDn);
        List<String> argumentList = wrapper.requestRecord.argumentList;
        String poJson = argumentList.get(0);

        try {
            boolean continueProcessing = true;
            EhrPurchaseOrderStatusHistory poStatusHistory = jsonUtil.deserialize(poJson, EhrPurchaseOrderStatusHistory.class);

            EhrEndpoint ep = null;
            PurchaseOrderStatus ehrOrderStatus = getEhrOrderStatus(poStatusHistory, wrapper.itemIds);

            if (ehrOrderStatus == null) {
                wrapper.requestRecord.status = EEhrRequestStatusType.ERROR.toString();
                String message = "ERROR: Could not convert purchase order to LogiCole EHR Format.\r\n";
                ehrTaskHistoryMicroservice.logInfoMessage(
                    category,
                    requestId,
                    message,
                    wrapper.request.currentUserBtRef.pkiDn);
                wrapper.requestRecord.notes = "Error resending Purchase Order Status.";
                continueProcessing = false;
            }

            if (continueProcessing) {
                ep = ehrEndpointManager.getEhrEndpoint();

                if (ep == null) {
                    wrapper.requestRecord.status = EEhrRequestStatusType.ERROR.toString();
                    String message = "ERROR: Could not locate an EHR endpoint client record.";
                    ehrTaskHistoryMicroservice.logInfoMessage(
                        category,
                        requestId,
                        message,
                        wrapper.request.currentUserBtRef.pkiDn);
                    wrapper.requestRecord.notes = "Error resending Purchase Order Status.";
                    continueProcessing = false;
                }
            }

            if (continueProcessing) {
                String url = outgoingStatusManager.getPurchaseOrderStatusUrl(
                        StringUtil.safeToUppercase(ehrOrderStatus.purchaseOrderStatusType), ep);

                ehrTaskHistoryMicroservice.logInfoMessage(category, requestId,
                    "Resending Order Status to Genesis.\r\n" +
                    "   URL: " + url + "\r\n" +
                    "   PO Status Type: " + ehrOrderStatus.purchaseOrderStatusType + "\r\n" +
                    "   PO Number: " + ehrOrderStatus.purchaseOrderNumber + "\r\n" +
                    "   DODAAC: " + ehrOrderStatus.dodaac + "\r\n" +
                    "   Customer ID:" + ehrOrderStatus.customerAccountId + "\r\n" +
                    "   Message Identifier: " + ehrOrderStatus.messageIdentifier,
                    wrapper.request.currentUserBtRef.pkiDn
                );
                poStatusHistory.lastSendAttemptDate = new Date();
                poStatusHistory = ehrPurchaseOrderStatusHistoryDao.update(poStatusHistory);
                WebRequestResponse genesisResponse = outgoingStatusManager.sendStatusToGenesis(category,
                    requestId, url, ehrOrderStatus, wrapper.request.currentUserBtRef);
                poStatusHistory.lastResponseCode = genesisResponse.responseCode;
                poStatusHistory.lastResponsePhrase = genesisResponse.responsePhrase;
                poStatusHistory.genesisResponse = genesisResponse.responseBuffer;
                poStatusHistory.sentToGenesisDate = (new Date());
                poStatusHistory = ehrPurchaseOrderStatusHistoryDao.update(poStatusHistory);

                wrapper.requestRecord.status = EEhrRequestStatusType.COMPLETE.toString();
                String message = "Resending Purchase Order Status to Genesis is complete.";
                ehrTaskHistoryMicroservice.logInfoMessage(
                    category,
                    requestId,
                    message,
                    wrapper.request.currentUserBtRef.pkiDn);
                wrapper.requestRecord.notes = message;
            }
        } catch (Exception e) {
            ehrTaskHistoryMicroservice.logExceptionMessage(category, requestId,
                "An error occurred while resending the order status.", e, wrapper.request.currentUserBtRef.pkiDn);
            wrapper.requestRecord.status = EEhrRequestStatusType.ERROR.toString();
            wrapper.requestRecord.notes = "Error resending Purchase Order Status.";
        } finally {
            wrapper.requestRecord = ehrRequestQueueDao.update(wrapper.requestRecord);
        }
    }

    protected PurchaseOrderStatus getEhrOrderStatus(EhrPurchaseOrderStatusHistory poStatusHistory,
                                                    Map<Integer, String> itemIds) {
        PurchaseOrderStatus ehrOrderStatus = poStatusHistory.ehrOrderStatus;

        if (ehrOrderStatus == null) {
            DmlssEhrPurchaseOrderStatus dmlssPoStatus = poStatusHistory.dmlssOrderStatus;
            ehrOrderStatus = convertOrderManager.convertPurchaseOrderStatus(dmlssPoStatus, itemIds);
        }

        return ehrOrderStatus;
    }
}
