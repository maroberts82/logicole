package logicole.gateway.services.communications;

import logicole.apis.communications.IEntityGlobalLocationNumberMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class EntityGlobalLocatorNumberMicroserviceClient extends MicroserviceClient<IEntityGlobalLocationNumberMicroserviceApi> {
    public EntityGlobalLocatorNumberMicroserviceClient() {
        super(IEntityGlobalLocationNumberMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IEntityGlobalLocationNumberMicroserviceApi getEntityGlobalLocatorNumberApi() {
        return createClient();
    }
}
