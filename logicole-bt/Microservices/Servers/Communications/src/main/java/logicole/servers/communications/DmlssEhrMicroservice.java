package logicole.servers.communications;

import logicole.apis.communications.IDmlssEhrMicroserviceApi;
import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatus;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.electronichealthrecords.DmlssElectronicHealthRecordsManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class DmlssEhrMicroservice extends Microservice implements IDmlssEhrMicroserviceApi {
    @Inject
    private DmlssElectronicHealthRecordsManager dmlssElectronicHealthRecordsManager;

    public DmlssEhrMicroservice() {
        super("Communications Dmlss EHR Records");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = dmlssElectronicHealthRecordsManager;
    }

    public EhrRequestResponse processPurchaseOrderAcknowledgement(DmlssEhrPurchaseOrderStatus status) {
        return dmlssElectronicHealthRecordsManager.processPurchaseOrderAcknowledgement(status);
    }

    public EhrRequestResponse processPurchaseOrderChange(DmlssEhrPurchaseOrderStatus status) {
        return dmlssElectronicHealthRecordsManager.processPurchaseOrderChange(status);
    }

    public EhrRequestResponse processShippingNotice(DmlssEhrPurchaseOrderStatus status) {
        return dmlssElectronicHealthRecordsManager.processShippingNotice(status);
    }
}
