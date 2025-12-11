package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrIncomingTrafficMicroserviceApi;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.gateway.common.BaseGatewayService;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EhrIncomingTrafficService extends BaseGatewayService<IEhrIncomingTrafficMicroserviceApi> {

    public EhrIncomingTrafficService() {
        super("EhrIncomingTraffic");
    }

    public List<Integer> getResponseCodeList() {
        return microservice.getResponseCodeList();
    }

    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange, Integer responseCode) {
        return microservice.getIncomingTrafficRecords(dateRange, responseCode);
    }

    public HttpEndpointLogRecord insertIncommingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return microservice.insertIncommingTrafficRecord(logRecord);
    }
}
