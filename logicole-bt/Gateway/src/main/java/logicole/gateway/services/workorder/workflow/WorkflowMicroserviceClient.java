package logicole.gateway.services.workorder.workflow;

import logicole.apis.workorder.IWorkOrderWorkflowMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class WorkflowMicroserviceClient extends MicroserviceClient<IWorkOrderWorkflowMicroserviceApi> {
    public WorkflowMicroserviceClient() {
        super(IWorkOrderWorkflowMicroserviceApi.class, "logicole-workorder");
    }

    @Produces
    public IWorkOrderWorkflowMicroserviceApi getIWorkOrderMicroserviceApi() {
        return createClient();
    }
}
