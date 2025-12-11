package logicole.gateway.services.realpropertyproject.workflow;

import logicole.apis.realpropertyproject.IRealPropertyWorkflowMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class RequirementWorkflowMicroserviceClient extends MicroserviceClient<IRealPropertyWorkflowMicroserviceApi> {
    public RequirementWorkflowMicroserviceClient() {
        super(IRealPropertyWorkflowMicroserviceApi.class, "logicole-realproperty-project");
    }

    @Produces
    public IRealPropertyWorkflowMicroserviceApi getIRequirementMicroserviceApi() {
        return createClient();
    }
}
