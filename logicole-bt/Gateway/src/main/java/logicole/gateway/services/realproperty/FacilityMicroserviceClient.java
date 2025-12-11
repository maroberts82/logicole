package logicole.gateway.services.realproperty;

import logicole.apis.realproperty.IFacilityMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class FacilityMicroserviceClient extends MicroserviceClient<IFacilityMicroserviceApi> {
    public FacilityMicroserviceClient() {
        super(IFacilityMicroserviceApi.class, "logicole-realproperty");
    }

    @Produces
    public IFacilityMicroserviceApi getIRealPropertyMicroserviceApi() {
        return createClient();
    }
}
