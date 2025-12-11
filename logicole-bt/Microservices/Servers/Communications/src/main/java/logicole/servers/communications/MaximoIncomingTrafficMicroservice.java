package logicole.servers.communications;

import logicole.apis.communications.IMaximoIncomingTrafficMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.maximo.MaximoIncomingTrafficManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class MaximoIncomingTrafficMicroservice extends Microservice implements IMaximoIncomingTrafficMicroserviceApi {
    @Inject
    private MaximoIncomingTrafficManager maximoIncomingTrafficManager;

    public MaximoIncomingTrafficMicroservice() {
        super("Communications Maximo Incoming Traffic");
    }


    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = maximoIncomingTrafficManager;
    }

    @Override
    public List<HttpEndpointLogRecord> getIncomingTrafficRecords(DateRange dateRange, Integer responseCode) {
        return maximoIncomingTrafficManager.getIncomingTrafficRecords(dateRange, responseCode);
    }

    @Override
    public HttpEndpointLogRecord insertIncomingTrafficRecord(HttpEndpointLogRecord logRecord) {
        return maximoIncomingTrafficManager.insertIncomingTrafficRecord(logRecord);
    }
}
