package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrOutgoingTrafficMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class EhrOutgoingTrafficMicroserviceClient extends MicroserviceClient<IEhrOutgoingTrafficMicroserviceApi> {
    public EhrOutgoingTrafficMicroserviceClient() {
        super(IEhrOutgoingTrafficMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IEhrOutgoingTrafficMicroserviceApi getEhrOutgoingTrafficMicroserviceApi() {
        return createClient();
    }
}
