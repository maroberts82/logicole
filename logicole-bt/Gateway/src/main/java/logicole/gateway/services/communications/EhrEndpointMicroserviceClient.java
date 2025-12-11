package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrEndpointMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class EhrEndpointMicroserviceClient extends MicroserviceClient<IEhrEndpointMicroserviceApi> {
    public EhrEndpointMicroserviceClient() {
        super(IEhrEndpointMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IEhrEndpointMicroserviceApi getIEhrEndpointMicroserviceApi() {
        return createClient();
    }
}