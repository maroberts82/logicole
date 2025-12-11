package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrOutgoingTrafficMicroserviceApi;
import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.gateway.common.BaseGatewayService;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EhrOutgoingTrafficService extends BaseGatewayService<IEhrOutgoingTrafficMicroserviceApi> {

    public EhrOutgoingTrafficService() {
        super("EhrOutgoingTraffic");
    }

    public List<Integer> getResponseCodeList() {
        return microservice.getResponseCodeList();
    }

    public List<WebServiceClientLogRecord> getOutgoingTrafficRecords(DateRange dateRange,
                                                                     Integer responseCode) {
        return microservice.getOutgoingTrafficRecords(dateRange, responseCode);
    }
}
