package logicole.gateway.services.communications;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

import logicole.apis.communications.ICommunicationsTranslationMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

@ApplicationScoped
public class CommunicationsTranslationMicroserviceClient extends MicroserviceClient<ICommunicationsTranslationMicroserviceApi> {
    public CommunicationsTranslationMicroserviceClient() {
        super(ICommunicationsTranslationMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public ICommunicationsTranslationMicroserviceApi getCommunicationsTranslationMicroserviceApi() {
        return createClient();
    }
}
