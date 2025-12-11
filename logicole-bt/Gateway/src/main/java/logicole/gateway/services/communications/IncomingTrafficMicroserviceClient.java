package logicole.gateway.services.communications;

import logicole.apis.communications.IIncomingTrafficMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class IncomingTrafficMicroserviceClient extends MicroserviceClient<IIncomingTrafficMicroserviceApi> {
    public IncomingTrafficMicroserviceClient() {
        super(IIncomingTrafficMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IIncomingTrafficMicroserviceApi getIncomingTrafficMicroserviceApi() {
        return createClient();
    }
}