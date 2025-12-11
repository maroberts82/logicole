package logicole.gateway.services.communications;

import logicole.apis.communications.IMaximoIncomingTrafficMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class MaximoIncomingTrafficMicroserviceClient extends MicroserviceClient<IMaximoIncomingTrafficMicroserviceApi> {
    public MaximoIncomingTrafficMicroserviceClient() {
        super(IMaximoIncomingTrafficMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IMaximoIncomingTrafficMicroserviceApi getMaximoIncomingTrafficMicroserviceApi() {
        return createClient();
    }
}
