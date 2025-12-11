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
import logicole.servers.communications.business.electronichealthrecords.ConvertOrderManager;
import logicole.servers.communications.business.electronichealthrecords.EhrEndpointManager;
import logicole.servers.communications.business.electronichealthrecords.EhrRequestTypeManager;
import logicole.servers.communications.business.electronichealthrecords.OutgoingStatusManager;
import logicole.servers.communications.dao.EhrPurchaseOrderStatusHistoryDao;
import logicole.servers.communications.dao.EhrRequestQueueDao;

import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class OrderCancellationManagerMicroservice extends BaseEhrBackgroundTaskManagerMicroservice implements IEhrBackgroundTaskManagerMicroserviceApi {
    @Inject
    private EhrRequestTypeManager ehrRequestTypeManager;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EhrPurchaseOrderStatusHistoryDao ehrPurchaseOrderStatusHistoryDao;
    @Inject
    private OutgoingStatusManager outgoingStatusManager;
    @Inject
    private EhrRequestQueueDao ehrRequestQueueDao;
    @Inject
    private ConvertOrderManager convertOrderManager;
    @Inject
    private EhrEndpointManager ehrEndpointManager;
    @Inject
    private EhrTaskHistoryMicroservice ehrTaskHistoryMicroservice;

    public OrderCancellationManagerMicroservice() {
        super("Communications Order Cancellation Manager");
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
        wrapper.requestRecord.notes = "Sending Cancellation to Genesis.";
        wrapper.requestRecord = ehrRequestQueueDao.update(wrapper.requestRecord);
        List<String> argumentList = wrapper.requestRecord.argumentList;
        String poJson = argumentList.get(0);

        try {
            DmlssEhrPurchaseOrderStatus cancellation = jsonUtil.deserialize(poJson, DmlssEhrPurchaseOrderStatus.class);
            PurchaseOrderStatus outgoingCancellation = convertOrderManager.convertPurchaseOrderStatus(cancellation, wrapper.itemIds);

            EhrPurchaseOrderStatusHistory poStatRec = new EhrPurchaseOrderStatusHistory();
            poStatRec.actionDate = new Date();
            poStatRec.siteOrgId = cancellation.Dodaac;
            poStatRec.customerOrgId = cancellation.CustomerAccountId;
            poStatRec.dmlssOrderStatus = cancellation;
            poStatRec.ehrOrderStatus = outgoingCancellation;
            poStatRec = ehrPurchaseOrderStatusHistoryDao.insert(poStatRec);

            EhrEndpoint ep = ehrEndpointManager.getEhrEndpoint();

            String url = ep.poAckWebServiceClient.webServiceHostUrl;

            String infoMessage = "Sending Order Status to Genesis.\r\n" +
                "   URL: " + url + "\r\n" +
                "   PO Status Type: " + outgoingCancellation.purchaseOrderStatusType + "\r\n" +
                "   PO Number: " + outgoingCancellation.purchaseOrderNumber + "\r\n" +
                "   DODAAC: " + outgoingCancellation.dodaac + "\r\n" +
                "   Customer ID:" + outgoingCancellation.customerAccountId + "\r\n" +
                "   Message Identifier: " + outgoingCancellation.messageIdentifier;
            ehrTaskHistoryMicroservice.logInfoMessage(
                category,
                requestId,
                infoMessage,
                wrapper.request.currentUserBtRef.pkiDn);
            logger.info(infoMessage);

            WebRequestResponse genesisResponse = outgoingStatusManager.sendStatusToGenesis(category, requestId, url,
                outgoingCancellation, wrapper.request.currentUserBtRef);
            poStatRec.genesisResponse = genesisResponse.responseBuffer;
            poStatRec = ehrPurchaseOrderStatusHistoryDao.update(poStatRec);

            wrapper.requestRecord.status = EEhrRequestStatusType.COMPLETE.toString();
            String message = "Sending Cancellation to Genesis is complete.";
            ehrTaskHistoryMicroservice.logInfoMessage(
                category,
                requestId,
                message,
                wrapper.request.currentUserBtRef.pkiDn);
            wrapper.requestRecord.notes = message;
        } catch (Exception e) {
            ehrTaskHistoryMicroservice.logExceptionMessage(
                category,
                requestId,

                "An error occurred while processing the order status.",
                e,
                wrapper.request.currentUserBtRef.pkiDn);
            wrapper.requestRecord.status = EEhrRequestStatusType.ERROR.toString();
            wrapper.requestRecord.notes = "Error Processing Order Status.";
        }
        finally {
            wrapper.requestRecord = ehrRequestQueueDao.update(wrapper.requestRecord);
        }
    }
}
