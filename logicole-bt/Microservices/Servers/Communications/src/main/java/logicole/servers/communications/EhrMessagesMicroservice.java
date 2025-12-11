package logicole.servers.communications;

import logicole.apis.communications.IEhrMessagesMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderHistory;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.electronichealthrecords.EhrMessagesManager;

import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EhrMessagesMicroservice extends Microservice implements IEhrMessagesMicroserviceApi {

    @Inject
    private EhrMessagesManager ehrMessagesManager;

    public EhrMessagesMicroservice() {
        super("Communications EHR Messages");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = ehrMessagesManager;
    }

    public List<EhrPurchaseOrderStatusHistory> getPurchaseOrderStatusMessages(DateRange dateRange,
                                                                              String siteOrgId,
                                                                              String customerOrgId,
                                                                              Integer responseCode){
        return  ehrMessagesManager.getPurchaseOrderStatusMessages(dateRange, siteOrgId, customerOrgId, responseCode);
    }

    public List<EhrPurchaseOrderHistory> getPurchaseOrderMessages(DateRange dateRange,
                                                                  String siteOrgId,
                                                                  String customerOrgId) {
        return ehrMessagesManager.getPurchaseOrderMessages(dateRange, siteOrgId, customerOrgId);
    }

    public EhrRequestResponse resendOrderStatus(String poStatusHistoryId) {
        return ehrMessagesManager.resendOrderStatus(poStatusHistoryId);
    }

    @Override
    public EhrPurchaseOrderHistory createEhrPurchaseOrderHistory(EhrPurchaseOrderHistory history) {
        return ehrMessagesManager.createEhrPurchaseOrderHistory(history);
    }

    @Override
    public Boolean isPONumberUnique (String purchaseOrderNumber, String dodaac, String customerAccountId) {
        return ehrMessagesManager.isPONumberUnique(purchaseOrderNumber, dodaac, customerAccountId);
    }
}
