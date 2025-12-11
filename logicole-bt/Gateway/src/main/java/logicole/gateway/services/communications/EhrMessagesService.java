package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrMessagesMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderHistory;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.general.DateRange;
import logicole.gateway.common.BaseGatewayService;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EhrMessagesService extends BaseGatewayService<IEhrMessagesMicroserviceApi> {

    public EhrMessagesService() {
        super("EhrMessages");
    }

    public List<EhrPurchaseOrderStatusHistory> getPurchaseOrderStatusMessages(DateRange dateRange,
                                                                              String siteOrgId,
                                                                              String customerOrgId,
                                                                              Integer responseCode){
        return  microservice.getPurchaseOrderStatusMessages(dateRange, siteOrgId, customerOrgId, responseCode);
    }

    public List<EhrPurchaseOrderHistory> getPurchaseOrderMessages(DateRange dateRange,
                                                                  String siteOrgId,
                                                                  String customerOrgId) {
        return microservice.getPurchaseOrderMessages(dateRange, siteOrgId, customerOrgId);
    }

    public EhrPurchaseOrderHistory createEhrPurchaseOrderHistory(EhrPurchaseOrderHistory history) {
        return microservice.createEhrPurchaseOrderHistory(history);
    }

    public EhrRequestResponse resendOrderStatus(String poStatusHistoryId) {
        return microservice.resendOrderStatus(poStatusHistoryId);
    }

    public Boolean isPONumberUnique (String purchaseOrderNumber, String dodaac, String customerAccountId) {
        return microservice.isPONumberUnique(purchaseOrderNumber, dodaac, customerAccountId);
    }
}
