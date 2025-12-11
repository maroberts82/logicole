package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IRealPropertyLookupMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class RealPropertyLookupMicroserviceClient extends MicroserviceClient<IRealPropertyLookupMicroserviceApi> {
    public RealPropertyLookupMicroserviceClient() {
        super(IRealPropertyLookupMicroserviceApi.class, "logicole-realproperty");
    }

    @Produces
    public IRealPropertyLookupMicroserviceApi getIRealPropertyMicroserviceApi() {
        return createClient();
    }
}
