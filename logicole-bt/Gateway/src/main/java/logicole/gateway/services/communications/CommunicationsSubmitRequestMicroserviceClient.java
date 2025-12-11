package logicole.gateway.services.communications;

import logicole.apis.communications.ICommunicationsSubmitRequestMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class CommunicationsSubmitRequestMicroserviceClient extends MicroserviceClient<ICommunicationsSubmitRequestMicroserviceApi> {
    public CommunicationsSubmitRequestMicroserviceClient(){
        super(ICommunicationsSubmitRequestMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public ICommunicationsSubmitRequestMicroserviceApi getMicroserviceApi() {
        return createClient();
    }

}
