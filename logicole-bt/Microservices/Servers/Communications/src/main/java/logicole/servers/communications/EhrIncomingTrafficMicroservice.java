package logicole.servers.communications;

import logicole.apis.communications.IEhrIncomingTrafficMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.electronichealthrecords.EhrIncomingTrafficManager;

import java.util.Date;
import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EhrIncomingTrafficMicroservice extends Microservice implements IEhrIncomingTrafficMicroserviceApi {
    @Inject
    private EhrIncomingTrafficManager ehrIncomingTrafficManager;

    public EhrIncomingTrafficMicroservice() {
        super("Communications EHR Incoming Traffic");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = ehrIncomingTrafficManager;
    }

    @Override
    public List<Integer> getResponseCodeList() {
        return ehrIncomingTrafficManager.getResponseCodeList();
    }

    @Override
    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                                 Integer responseCode) {
        return ehrIncomingTrafficManager.getIncomingTrafficRecords(
            dateRange,
            responseCode);
    }

    @Override
    public HttpEndpointLogRecord insertIncommingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return ehrIncomingTrafficManager.insertIncommingTrafficRecord(logRecord);
    }
}
