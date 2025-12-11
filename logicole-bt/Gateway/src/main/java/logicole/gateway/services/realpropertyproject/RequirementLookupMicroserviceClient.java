package logicole.gateway.services.realpropertyproject;

import logicole.apis.realpropertyproject.IRequirementLookupMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class RequirementLookupMicroserviceClient extends MicroserviceClient<IRequirementLookupMicroserviceApi> {
    public RequirementLookupMicroserviceClient(){
        super(IRequirementLookupMicroserviceApi.class, "logicole-realproperty-project");
    }

    @Produces
    public IRequirementLookupMicroserviceApi getMicroserviceApi() {
        return createClient();
    }

}
