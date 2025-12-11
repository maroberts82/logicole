package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrEndpointMicroserviceApi;
import logicole.common.datamodels.communications.ehr.EhrEndpoint;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.communications.transmitproperty.CommunicationsDmlssHost;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class EhrEndpointService extends BaseGatewayService<IEhrEndpointMicroserviceApi> {

    public EhrEndpointService() {
        super("EhrEndpoint");
    }

    public EhrRequestResponse checkAllDmlssConnectivity() {
        return microservice.checkDmlssConnectivity(new ArrayList<>());
    }

    public EhrRequestResponse checkDmlssConnectivity(List<String> dodaacs) {
        return microservice.checkDmlssConnectivity(dodaacs);
    }

    public List<CommunicationsDmlssHost> getCommunicationsDmlssHostList() {
        return microservice.getCommunicationsDmlssHostList();
    }

    public EhrEndpoint getEhrEndpoint() {
        return microservice.getEhrEndpoint();
    }

    public EhrEndpoint saveEhrEndpoint(EhrEndpoint ehrEndpoint) {
        return microservice.saveEhrEndpoint(ehrEndpoint);
    }
}