package logicole.servers.communications;

import logicole.apis.communications.IEhrEndpointMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.CommunicationsDmlssHostManager;
import logicole.servers.communications.business.electronichealthrecords.EhrEndpointManager;

import java.util.List;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EhrEndpointMicroservice extends Microservice implements IEhrEndpointMicroserviceApi {

    @Inject
    private EhrEndpointManager ehrEndpointManager;
    @Inject
    private CommunicationsDmlssHostManager communicationsDmlssHostManager;

    public EhrEndpointMicroservice() {
        super("Communications EHR Endpoint");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = ehrEndpointManager;
    }

    @Override
    public EhrRequestResponse checkDmlssConnectivity(List<String> dodaacs) {
        return ehrEndpointManager.checkDmlssConnectivity(dodaacs);
    }

    @Override
    public List<CommunicationsDmlssHost> getCommunicationsDmlssHostList() {
        return communicationsDmlssHostManager.findActiveHosts();
    }

    @Override
    public EhrEndpoint getEhrEndpoint() {
        return ehrEndpointManager.getEhrEndpoint();
    }

    @Override
    public EhrEndpoint saveEhrEndpoint(EhrEndpoint ehrEndpoint) {
        return ehrEndpointManager.saveEhrEndpoint(ehrEndpoint);
    }
}
