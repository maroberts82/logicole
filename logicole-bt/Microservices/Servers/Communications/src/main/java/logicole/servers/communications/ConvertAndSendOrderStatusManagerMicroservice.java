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
import java.io.IOException;
import java.util.Date;
import java.util.List;

import static logicole.common.datamodels.communications.ehr.EEhrRequestStatusType.ERROR;

@ApplicationScoped
public class ConvertAndSendOrderStatusManagerMicroservice extends BaseEhrBackgroundTaskManagerMicroservice{

    @Inject
    private EhrRequestTypeManager ehrRequestTypeManager;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EhrPurchaseOrderStatusHistoryDao ehrPurchaseOrderStatusHistoryDao;
    @Inject
    private EhrEndpointManager ehrEndpointManager;
    @Inject
    private OutgoingStatusManager outgoingStatusManager;
    @Inject
    private ConvertOrderManager convertOrderManager;
    @Inject
    private EhrRequestQueueDao ehrRequestQueueDao;
    @Inject
    private EhrTaskHistoryMicroservice ehrTaskHistoryMicroservice;

    public ConvertAndSendOrderStatusManagerMicroservice() {
        super("Communications Convert And Send Order Status Manager");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = convertOrderManager;
    }

    public void run(EhrRequestWrapper wrapper) throws IOException {
        EEhrRequestType requestType = Enum.valueOf(EEhrRequestType.class, wrapper.requestRecord.requestType);
        String requestId = wrapper.requestRecord.requestId;
        String category = ehrRequestTypeManager.getCategoryForRequestType(requestType);
        wrapper.requestRecord.status = EEhrRequestStatusType.PROCESSING.toString();
        wrapper.requestRecord.notes = "Converting Purchase Order Status and Sending to Genesis.";
        ehrTaskHistoryMicroservice.logInfoMessage(
            category,
            requestId,
            "Converting Order Status.",
            wrapper.request.currentUserBtRef.pkiDn);
        List<String> argumentList = wrapper.requestRecord.argumentList;
        String poJson = argumentList.get(0);

        try {
            DmlssEhrPurchaseOrderStatus dmlssPoStatus = jsonUtil.deserialize(poJson, DmlssEhrPurchaseOrderStatus.class);
            PurchaseOrderStatus ehrOrderStatus = convertOrderManager.convertPurchaseOrderStatus(
                dmlssPoStatus,
                wrapper.itemIds);
            EhrPurchaseOrderStatusHistory poStatRec = ehrPurchaseOrderStatusHistoryDao.findByRequestId(requestId);
            poStatRec.dmlssOrderStatus = dmlssPoStatus;
            poStatRec.ehrOrderStatus = ehrOrderStatus;

            EhrEndpoint ep = ehrEndpointManager.getEhrEndpoint();

            if (ep == null) {
                ehrTaskHistoryMicroservice.logExceptionMessage(
                    category,
                    requestId,
                    "ERROR: No Endpoint Client found.",
                    wrapper.request.currentUserBtRef.pkiDn);
                wrapper.requestRecord.status = ERROR.toString();
                String message = "ERROR Converting Purchase Order Status and Sending to Genesis.";
                ehrTaskHistoryMicroservice.logInfoMessage(
                    category,
                    requestId,
                    message,
                    wrapper.request.currentUserBtRef.pkiDn);
                wrapper.requestRecord.notes = message;
            } else {
                String url = outgoingStatusManager.getPurchaseOrderStatusUrl(
                        StringUtil.safeToUppercase(dmlssPoStatus.PurchaseOrderStatusType), ep);
                poStatRec.recipientPkiDn = wrapper.request.currentUserBtRef.pkiDn;

                ehrTaskHistoryMicroservice.logInfoMessage(category, requestId, "Sending Order Status to Genesis.\r\n" +
                    "   URL: " + url + "\r\n" +
                    "   PO Status Type: " + ehrOrderStatus.purchaseOrderStatusType + "\r\n" +
                    "   PO Number: " + ehrOrderStatus.purchaseOrderNumber + "\r\n" +
                    "   DODAAC: " + ehrOrderStatus.dodaac + "\r\n" +
                    "   Customer ID:" + ehrOrderStatus.customerAccountId + "\r\n" +
                    "   Message Identifier: " + ehrOrderStatus.messageIdentifier,
                    wrapper.request.currentUserBtRef.pkiDn
                );

                poStatRec.lastSendAttemptDate = new Date();
                poStatRec = ehrPurchaseOrderStatusHistoryDao.update(poStatRec);
                WebRequestResponse genesisResponse = outgoingStatusManager.sendStatusToGenesis(category,
                    requestId, url, ehrOrderStatus, wrapper.request.currentUserBtRef);
                poStatRec.lastResponseCode = genesisResponse.responseCode;
                poStatRec.lastResponsePhrase = genesisResponse.responsePhrase;
                poStatRec.genesisResponse = genesisResponse.responseBuffer;
                poStatRec.sentToGenesisDate = new Date();
                poStatRec = ehrPurchaseOrderStatusHistoryDao.update(poStatRec);

                wrapper.requestRecord.status = EEhrRequestStatusType.COMPLETE.toString();
                String message = "Converting Purchase Order Status and Sending to Genesis is complete.";
                ehrTaskHistoryMicroservice.logInfoMessage(
                    category,
                    requestId,
                    message,
                    wrapper.request.currentUserBtRef.pkiDn);
                wrapper.requestRecord.notes = message;
            }
        } catch (Exception e) {
            ehrTaskHistoryMicroservice.logExceptionMessage(
                category,
                requestId,
                "An error occurred while processing the order status.",
                e,
                wrapper.request.currentUserBtRef.pkiDn);
            wrapper.requestRecord.status = EEhrRequestStatusType.ERROR.toString();
            wrapper.requestRecord.notes = "Error Processing Order Status.";
        } finally {
            wrapper.requestRecord = ehrRequestQueueDao.update(wrapper.requestRecord);
        }
    }
}
