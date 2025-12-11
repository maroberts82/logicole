package logicole.common.crossservice.workflow;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.workflow.WorkflowDefinition;
import logicole.common.datamodels.workflow.WorkflowState;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/workFlow")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IWorkFlowMicroserviceApi<T extends PersistedEntity> extends IMicroserviceApi {

    @GET
    @Path("/getWorkflowDefinitionById")
    WorkflowDefinition getWorkflowDefinitionById(@QueryParam("workflowDefinitionId") String workflowDefinitionId);

    @POST
    @Path("buildWorkflowDefinition")
    WorkflowDefinition buildWorkflowDefinition(WorkflowDefinition workflowDefinition);

    @GET
    @Path("/findWorkflowById")
    WorkflowDefinition findWorkflowById(@QueryParam("id") String id);

    @GET
    @Path("/findCurrentWorkflowByName")
    WorkflowDefinition findCurrentWorkflowByName(@QueryParam("name") String name);

    @POST
    @Path("/updateWorkflowState")
    T updateWorkflowState(@QueryParam("id") String id, @QueryParam("modified") Long modifiedDate, WorkflowState workflowState);
}
