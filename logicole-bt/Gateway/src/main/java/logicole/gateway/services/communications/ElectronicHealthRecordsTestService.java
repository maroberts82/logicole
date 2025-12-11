package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrTestMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.ehr.EhrTestStatusRecord;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
import logicole.gateway.common.BaseGatewayService;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ElectronicHealthRecordsTestService extends BaseGatewayService<IEhrTestMicroserviceApi> {

    public ElectronicHealthRecordsTestService() {
        super("EhrStatusTest");
    }

    public List<EhrTestStatusRecord> getTestStatusRecordsByDateRange(Date startDate, Date endDate) {
        return microservice.getTestStatusRecordsByDateRange(startDate, endDate);
    }

    public List<EhrTestStatusRecord> getTestStatusRecordsByCustomer(Date startDate,
                                                                    Date endDate,
                                                                    String dodaac,
                                                                    String customerId) {
        return microservice.getTestStatusRecordsByCustomer(startDate,
            endDate,
            dodaac,
            customerId);
    }

    public List<EhrTestStatusRecord> getTestStatusRecordsByDodaac(Date startDate, Date endDate, String dodaac) {
        return microservice.getTestStatusRecordsByDodaac(startDate, endDate, dodaac);
    }

    public EhrRequestResponse processPurchaseOrderAcknowledgementTest(PurchaseOrderStatus status) {
        return microservice.processPurchaseOrderAcknowledgementTest(status);
    }

    public EhrRequestResponse processPurchaseOrderChangeTest(PurchaseOrderStatus status) {
        return microservice.processPurchaseOrderChangeTest(status);
    }

    public EhrRequestResponse processShippingNoticeTest(PurchaseOrderStatus status) {
        return microservice.processShippingNoticeTest(status);
    }
}
