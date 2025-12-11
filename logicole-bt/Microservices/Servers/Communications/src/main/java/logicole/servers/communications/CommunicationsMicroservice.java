package logicole.servers.communications;

import logicole.apis.communications.ICommunicationsMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;


@ApplicationScoped
public class CommunicationsMicroservice extends Microservice implements ICommunicationsMicroserviceApi {
    @Inject
    private CommunicationsManager communicationsManager;

    public CommunicationsMicroservice() {
        super("Communications");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = communicationsManager;
    }
}
