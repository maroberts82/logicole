package logicole.gateway.services.system.businessevent;

import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class BusinessEventMicroserviceClient extends MicroserviceClient<IBusinessEventMicroserviceApi> {
    public BusinessEventMicroserviceClient(){
        super(IBusinessEventMicroserviceApi.class, "logicole-system");
    }

    @Produces
    public IBusinessEventMicroserviceApi getMicroserviceApi() {
        return createClient();
    }

}
