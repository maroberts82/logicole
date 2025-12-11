package logicole.gateway.services.communications;

import logicole.apis.communications.IMaximoIncomingTrafficMicroserviceApi;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class MaximoIncomingTrafficService extends BaseGatewayService<IMaximoIncomingTrafficMicroserviceApi> {

    public MaximoIncomingTrafficService() {super("MaximoIncomingTraffic");}

    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange, Integer responseCode) {
        return microservice.getIncomingTrafficRecords(dateRange, responseCode);
    }

    public HttpEndpointLogRecord insertIncomingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return microservice.insertIncomingTrafficRecord(logRecord);
    }
}
