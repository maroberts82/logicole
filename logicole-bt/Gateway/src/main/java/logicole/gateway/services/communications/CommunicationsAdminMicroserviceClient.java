package logicole.gateway.services.communications;

import logicole.gateway.rest.MicroserviceClient;
import logicole.apis.communications.ICommunicationsAdminMicroserviceApi;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class CommunicationsAdminMicroserviceClient extends MicroserviceClient<ICommunicationsAdminMicroserviceApi> {
    public CommunicationsAdminMicroserviceClient() {
        super(ICommunicationsAdminMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public ICommunicationsAdminMicroserviceApi getCommunicationsAdminMicroserviceApi() {
        return createClient();
    }
}
