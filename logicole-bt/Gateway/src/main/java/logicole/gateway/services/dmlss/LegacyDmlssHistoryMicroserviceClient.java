package logicole.gateway.services.dmlss;

import logicole.apis.dmlss.ILegacyDmlssHistoryMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class LegacyDmlssHistoryMicroserviceClient extends MicroserviceClient<ILegacyDmlssHistoryMicroserviceApi> {
    public LegacyDmlssHistoryMicroserviceClient() {
        super(ILegacyDmlssHistoryMicroserviceApi.class, "logicole-dmlss");
    }

    @Produces
    public ILegacyDmlssHistoryMicroserviceApi getMicroserviceClient() {
        return createClient();
    }
}
