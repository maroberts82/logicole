package logicole.gateway.services.communications;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

import logicole.apis.communications.ICommunicationsXmlValidationMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

@ApplicationScoped
public class CommunicationsXmlValidationMicroserviceClient extends MicroserviceClient<ICommunicationsXmlValidationMicroserviceApi> {
    public CommunicationsXmlValidationMicroserviceClient() {
        super(ICommunicationsXmlValidationMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public ICommunicationsXmlValidationMicroserviceApi getCommunicationsXmlValidationMicroserviceApi() {
        return createClient();
    }
}
