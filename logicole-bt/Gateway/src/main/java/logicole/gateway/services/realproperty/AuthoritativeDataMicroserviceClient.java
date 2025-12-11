package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IAuthoritativeDataMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class AuthoritativeDataMicroserviceClient extends MicroserviceClient<IAuthoritativeDataMicroserviceApi> {
    public AuthoritativeDataMicroserviceClient() {
        super(IAuthoritativeDataMicroserviceApi.class, "logicole-realproperty");
    }

    @Produces
    public IAuthoritativeDataMicroserviceApi getIRealPropertyMicroserviceApi() {
        return createClient();
    }
}
