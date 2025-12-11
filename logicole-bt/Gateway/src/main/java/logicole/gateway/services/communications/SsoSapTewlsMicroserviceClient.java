package logicole.gateway.services.communications;

import logicole.apis.communications.ISsoSapTewlsMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class SsoSapTewlsMicroserviceClient extends MicroserviceClient<ISsoSapTewlsMicroserviceApi> {
    public SsoSapTewlsMicroserviceClient() {
        super(ISsoSapTewlsMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public ISsoSapTewlsMicroserviceApi getISsoSapTewlsMicroserviceApi() {
        return createClient();
    }
}
