package logicole.servers.communications;

import logicole.apis.communications.IEhrTestMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.ehr.EhrTestStatusRecord;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.electronichealthrecords.ElectronicHealthRecordsTestManager;

import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class EhrTestMicroservice extends Microservice implements IEhrTestMicroserviceApi {
    @Inject
    private ElectronicHealthRecordsTestManager electronicHealthRecordsTestManager;

    public EhrTestMicroservice() {
        super("Communications EHR Test");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = electronicHealthRecordsTestManager;
    }

    public List<EhrTestStatusRecord> getTestStatusRecordsByDateRange(Date startDate, Date endDate) {
        return electronicHealthRecordsTestManager.getTestStatusRecordsByDateRange(startDate, endDate);
    }

    public List<EhrTestStatusRecord> getTestStatusRecordsByCustomer(Date startDate,
                                                                    Date endDate,
                                                                    String dodaac,
                                                                    String customerId) {
        return electronicHealthRecordsTestManager.getTestStatusRecordsByCustomer(startDate,
            endDate,
            dodaac,
            customerId);
    }

    public List<EhrTestStatusRecord> getTestStatusRecordsByDodaac(Date startDate, Date endDate, String dodaac) {
        return electronicHealthRecordsTestManager.getTestStatusRecordsByDodaac(startDate, endDate, dodaac);
    }

    public EhrRequestResponse processPurchaseOrderAcknowledgementTest(PurchaseOrderStatus status) {
        return electronicHealthRecordsTestManager.processPurchaseOrderAcknowledgementTest(status);
    }

    public EhrRequestResponse processPurchaseOrderChangeTest(PurchaseOrderStatus status) {
        return electronicHealthRecordsTestManager.processPurchaseOrderChangeTest(status);
    }

    public EhrRequestResponse processShippingNoticeTest(PurchaseOrderStatus status) {
        return electronicHealthRecordsTestManager.processShippingNoticeTest(status);
    }
}
