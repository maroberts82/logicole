package logicole.gateway.services.dmlss;

import logicole.apis.dmlss.IDmlssMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class DmlssMicroserviceClient extends MicroserviceClient<IDmlssMicroserviceApi> {
    public DmlssMicroserviceClient(){
        super(IDmlssMicroserviceApi.class, "logicole-dmlss");
    }

    @Produces
    public IDmlssMicroserviceApi getMicroserviceClient() {
        return createClient();
    }

}
