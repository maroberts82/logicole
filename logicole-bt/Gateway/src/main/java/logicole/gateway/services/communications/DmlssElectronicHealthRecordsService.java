package logicole.gateway.services.communications;

import logicole.apis.communications.IDmlssEhrMicroserviceApi;
import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatus;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DmlssElectronicHealthRecordsService extends BaseGatewayService<IDmlssEhrMicroserviceApi> {

    public DmlssElectronicHealthRecordsService() {
        super("DmlssEhr");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public EhrRequestResponse processPurchaseOrderAcknowledgement(DmlssEhrPurchaseOrderStatus status) {
        return microservice.processPurchaseOrderAcknowledgement(status);
    }

    public EhrRequestResponse processPurchaseOrderChange(DmlssEhrPurchaseOrderStatus status) {
        return microservice.processPurchaseOrderChange(status);
    }

    public EhrRequestResponse processShippingNotice(DmlssEhrPurchaseOrderStatus status) {
        return microservice.processShippingNotice(status);
    }
}
