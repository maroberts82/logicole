package logicole.gateway.services.maintenance;

import logicole.apis.maintenance.ITechnicianMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class TechnicianMicroserviceClient extends MicroserviceClient<ITechnicianMicroserviceApi> {

    public TechnicianMicroserviceClient() {
        super(ITechnicianMicroserviceApi.class, "logicole-maintenance");
    }

    @Produces
    public ITechnicianMicroserviceApi getITechnicianMicroserviceApi() {
        return createClient();
    }

}
