package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrIncomingTrafficMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class EhrIncomingTrafficMicroserviceClient extends MicroserviceClient<IEhrIncomingTrafficMicroserviceApi> {
    public EhrIncomingTrafficMicroserviceClient() {
        super(IEhrIncomingTrafficMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IEhrIncomingTrafficMicroserviceApi getEhrIncomingTrafficMicroserviceApi() {
        return createClient();
    }
}