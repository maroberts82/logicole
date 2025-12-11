package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrMessagesMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class EhrMessagesMicroserviceClient extends MicroserviceClient<IEhrMessagesMicroserviceApi> {
    public EhrMessagesMicroserviceClient() {
        super(IEhrMessagesMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IEhrMessagesMicroserviceApi getEhrMessagesMicroserviceApi() {
        return createClient();
    }
}
