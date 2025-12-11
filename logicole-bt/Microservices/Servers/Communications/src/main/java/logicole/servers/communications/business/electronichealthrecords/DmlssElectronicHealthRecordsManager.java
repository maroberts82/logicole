package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatus;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.EhrPurchaseOrderStatusHistoryDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class DmlssElectronicHealthRecordsManager extends BaseManager {
    @Inject
    private EhrRequestQueueManager ehrRequestQueueManager;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EhrPurchaseOrderStatusHistoryDao ehrPurchaseOrderStatusHistoryDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  ehrPurchaseOrderStatusHistoryDao;
    }

    public EhrRequestResponse processPurchaseOrderAcknowledgement(DmlssEhrPurchaseOrderStatus status) {
        return processPurchaseOrderStatus(status);
    }

    public EhrRequestResponse processPurchaseOrderChange(DmlssEhrPurchaseOrderStatus status) {
        return processPurchaseOrderStatus(status);
    }

    public EhrRequestResponse processShippingNotice(DmlssEhrPurchaseOrderStatus status) {
        return processPurchaseOrderStatus(status);
    }

    protected EhrRequestResponse processPurchaseOrderStatus(DmlssEhrPurchaseOrderStatus status) {
        EhrPurchaseOrderStatusHistory statRec = new EhrPurchaseOrderStatusHistory();
        statRec.actionDate = new Date();
        statRec.siteOrgId = status.Dodaac;
        statRec.customerOrgId = status.CustomerAccountId;
        statRec.dmlssOrderStatus = status;
        statRec.receivedFromDmlssDate = new Date();

        EhrRequestResponse requestInfo = createBackgroundRequest(status);

        statRec.requestInfo = requestInfo;
        statRec = ehrPurchaseOrderStatusHistoryDao.insert(statRec);

        return requestInfo;
    }

    protected EhrRequestResponse createBackgroundRequest(DmlssEhrPurchaseOrderStatus status) {
        EhrRequestResponse response = new EhrRequestResponse();
        try {
            response.stagingRequestId = UUID.randomUUID().toString();
            List<String> argumentList = new ArrayList<>();
            argumentList.add(jsonUtil.serialize(status));
            EhrRequest request = new EhrRequest();
            request.requestId = response.stagingRequestId;
            request.requestType = EEhrRequestType.CONVERT_PO_STATUS_AND_SEND_TO_GENESIS;
            request.argumentList = argumentList;

            ehrRequestQueueManager.sendRequest(request);

            response.notes = "PO Status queued for conversion and sending to Genesis.";
        } catch (IOException e) {
            String msg = "An error occurred while queuing Status for conversion and sending to Genesis.\r\n" +
                StringUtil.getExceptionText(e, true);
            response.notes = msg;
            logger.error(msg);
        }

        return response;
    }
}
