package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderHistory;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.communications.ehr.EhrRequest;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.EhrPurchaseOrderHistoryDao;
import logicole.servers.communications.dao.EhrPurchaseOrderStatusHistoryDao;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrMessagesManager extends BaseManager {
    @Inject
    private EhrPurchaseOrderStatusHistoryDao ehrPurchaseOrderStatusHistoryDao;
    @Inject
    private EhrPurchaseOrderHistoryDao ehrPurchaseOrderHistoryDao;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private EhrRequestQueueManager ehrRequestQueueManager;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  ehrPurchaseOrderHistoryDao;
    }

    public List<EhrPurchaseOrderStatusHistory> getPurchaseOrderStatusMessages(DateRange dateRange,
                                                                              String siteOrgId,
                                                                              String customerOrgId,
                                                                              Integer responseCode){
        return  ehrPurchaseOrderStatusHistoryDao.getStatusMessages(dateRange, siteOrgId, customerOrgId, responseCode);
    }

    public List<EhrPurchaseOrderHistory> getPurchaseOrderMessages(DateRange dateRange,
                                                                  String siteOrgId,
                                                                  String customerOrgId) {
        return ehrPurchaseOrderHistoryDao.getMessages(dateRange, siteOrgId, customerOrgId);
    }

    public EhrRequestResponse resendOrderStatus(String poStatusHistoryId) {
        EhrRequestResponse response = new EhrRequestResponse();
        EhrPurchaseOrderStatusHistory record = ehrPurchaseOrderStatusHistoryDao.findById(poStatusHistoryId);

        if (record != null) {
            response = createBackgroundRequest(record);
        } else {
            response.stagingRequestId = UUID.randomUUID().toString();
            response.notes = String.format(
                "Unable to resend order status because the EHR purchase order status history record was not found for id = %s",
                poStatusHistoryId);
        }

        return response;
    }

    protected EhrRequestResponse createBackgroundRequest(EhrPurchaseOrderStatusHistory record) {
        EhrRequestResponse response = new EhrRequestResponse();
        try {
            response.stagingRequestId = UUID.randomUUID().toString();
            List<String> argumentList = new ArrayList<>();

            argumentList.add(jsonUtil.serialize(record));
            EhrRequest request = new EhrRequest();
            request.requestId = response.stagingRequestId;
            request.requestType = EEhrRequestType.RESUBMIT_PO_STATUS;
            request.argumentList = argumentList;

            ehrRequestQueueManager.sendRequest(request);

            response.notes = String.format("PO Status for org, %s, and customer, %s, queued for resending to Genesis.", record.siteOrgId, record.customerOrgId);
        } catch (IOException e) {
            String msg = "An error occurred while queuing Status for resending to Genesis.\r\n" +
                StringUtil.getExceptionText(e, true);
            response.notes = msg;
            this.logger.error(msg);
        }

        return response;
    }

    public EhrPurchaseOrderHistory createEhrPurchaseOrderHistory(EhrPurchaseOrderHistory history) {
        return ehrPurchaseOrderHistoryDao.insert(history);
    }

    public Boolean isPONumberUnique(String purchaseOrderNumber, String dodaac, String customerAccountId) {
        return ehrPurchaseOrderHistoryDao.isPONumberUnique(purchaseOrderNumber, dodaac, customerAccountId);
    }
}
