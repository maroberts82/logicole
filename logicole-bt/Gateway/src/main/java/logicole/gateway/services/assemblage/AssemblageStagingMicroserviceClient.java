package logicole.gateway.services.assemblage;

import logicole.apis.assemblage.IAssemblageStagingMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class AssemblageStagingMicroserviceClient  extends MicroserviceClient<IAssemblageStagingMicroserviceApi> {

    public AssemblageStagingMicroserviceClient(){
        super(IAssemblageStagingMicroserviceApi.class, "logicole-assemblage");
    }

    @Produces
    public IAssemblageStagingMicroserviceApi getIAssemblageStagingMicroserviceApi() {
        return createClient();
    }
}
