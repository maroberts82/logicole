package logicole.gateway.services.communications;

import logicole.apis.communications.ICommunicationsResponseMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class CommunicationsResponseMicroserviceClient extends MicroserviceClient<ICommunicationsResponseMicroserviceApi> {
    public CommunicationsResponseMicroserviceClient() {
        super(ICommunicationsResponseMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public ICommunicationsResponseMicroserviceApi getCommunicationsResponseMicroserviceApi() {
        return createClient();
    }
}
