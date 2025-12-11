package logicole.gateway.services.communications;

import logicole.apis.communications.ICommunicationsTransmitMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class CommunicationsTransmitMicroserviceClient extends MicroserviceClient<ICommunicationsTransmitMicroserviceApi> {
    public CommunicationsTransmitMicroserviceClient() {
        super(ICommunicationsTransmitMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public ICommunicationsTransmitMicroserviceApi getCommunicationsTransmitMicroserviceApi() {
        return createClient();
    }
}