package logicole.gateway.services.assemblage;

import logicole.apis.assemblage.IAllowanceMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class AllowanceMicroserviceClient extends MicroserviceClient<IAllowanceMicroserviceApi> {

    public AllowanceMicroserviceClient(){
        super(IAllowanceMicroserviceApi.class, "logicole-assemblage");
    }

    @Produces
    public IAllowanceMicroserviceApi getIAllowanceMicroserviceApi() {
        return createClient();
    }
}
