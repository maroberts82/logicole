package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrTaskHistoryMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class EhrTaskHistoryMicroserviceClient extends MicroserviceClient<IEhrTaskHistoryMicroserviceApi> {
    public EhrTaskHistoryMicroserviceClient() {
        super(IEhrTaskHistoryMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IEhrTaskHistoryMicroserviceApi getEhrTaskHistoryMicroserviceApi() {
        return createClient();
    }
}
