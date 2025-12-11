package logicole.servers.communications;

import logicole.apis.communications.IIncomingTrafficMicroserviceApi;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.IncomingTrafficManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class IncomingTrafficMicroservice extends Microservice implements IIncomingTrafficMicroserviceApi {
    @Inject
    private IncomingTrafficManager incomingTrafficManager;

    public IncomingTrafficMicroservice() {
        super("Communications");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = incomingTrafficManager;
    }

    @Override
    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange,
                                                                 Integer responseCode,
                                                                 String externalSystem) {
        return incomingTrafficManager.getIncomingTrafficRecords(dateRange, responseCode, externalSystem);
    }

    @Override
    public HttpEndpointLogRecord insertIncomingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return incomingTrafficManager.insertIncomingTrafficRecord(logRecord);
    }
}
