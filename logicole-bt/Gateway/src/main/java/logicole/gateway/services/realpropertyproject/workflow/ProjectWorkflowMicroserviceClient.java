package logicole.gateway.services.realpropertyproject.workflow;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

import logicole.apis.realpropertyproject.IProjectWorkflowMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

@ApplicationScoped
public class ProjectWorkflowMicroserviceClient extends MicroserviceClient<IProjectWorkflowMicroserviceApi> {
    public ProjectWorkflowMicroserviceClient() {
        super(IProjectWorkflowMicroserviceApi.class, "logicole-realproperty-project");
    }

    @Produces
    public IProjectWorkflowMicroserviceApi getIProjectMicroserviceApi() {
        return createClient();
    }

}
