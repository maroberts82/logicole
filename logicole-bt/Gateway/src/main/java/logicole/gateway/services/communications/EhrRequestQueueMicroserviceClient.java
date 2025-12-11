package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrRequestQueueMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class EhrRequestQueueMicroserviceClient extends MicroserviceClient<IEhrRequestQueueMicroserviceApi> {
    public EhrRequestQueueMicroserviceClient() {
        super(IEhrRequestQueueMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IEhrRequestQueueMicroserviceApi getEhrTaskHistoryMicroserviceApi() {
        return createClient();
    }
}
