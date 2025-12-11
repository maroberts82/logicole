package logicole.gateway.services.communications;

import logicole.apis.communications.IIncomingTrafficMicroserviceApi;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class IncomingTrafficService extends BaseGatewayService<IIncomingTrafficMicroserviceApi> {

    public IncomingTrafficService() {super("IncomingTraffic");}

    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange, Integer responseCode, String externalSystem) {
        return microservice.getIncomingTrafficRecords(dateRange, responseCode, externalSystem);
    }

    public HttpEndpointLogRecord insertIncomingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return microservice.insertIncomingTrafficRecord(logRecord);
    }
}
