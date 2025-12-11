package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IDataloadMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class DataloadMicroserviceClient extends MicroserviceClient<IDataloadMicroserviceApi> {
    public DataloadMicroserviceClient() {
        super(IDataloadMicroserviceApi.class, "logicole-realproperty");
    }

    @Produces
    public IDataloadMicroserviceApi getIRealPropertyMicroserviceApi() {
        return createClient();
    }
}
