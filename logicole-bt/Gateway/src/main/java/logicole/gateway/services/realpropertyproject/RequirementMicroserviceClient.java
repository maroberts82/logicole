package logicole.gateway.services.realpropertyproject;

import logicole.apis.realpropertyproject.IRequirementMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class RequirementMicroserviceClient extends MicroserviceClient<IRequirementMicroserviceApi> {
    public RequirementMicroserviceClient(){
        super(IRequirementMicroserviceApi.class, "logicole-realproperty-project");
    }

    @Produces
    public IRequirementMicroserviceApi getMicroserviceApi() {
        return createClient();
    }

}
