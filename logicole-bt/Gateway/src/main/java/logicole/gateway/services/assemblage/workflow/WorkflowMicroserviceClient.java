package logicole.gateway.services.assemblage.workflow;

import logicole.apis.assemblage.IAssemblageStagingWorkflowMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class WorkflowMicroserviceClient  extends MicroserviceClient<IAssemblageStagingWorkflowMicroserviceApi> {
    public WorkflowMicroserviceClient() {
        super(IAssemblageStagingWorkflowMicroserviceApi.class, "logicole-assemblage");
    }

    @Produces
    public IAssemblageStagingWorkflowMicroserviceApi getIAssemblageStagingMicroserviceApi() {
        return createClient();
    }
}
