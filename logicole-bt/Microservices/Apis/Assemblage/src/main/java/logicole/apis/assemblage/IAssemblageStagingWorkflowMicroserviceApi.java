package logicole.apis.assemblage;

import logicole.common.crossservice.workflow.IWorkFlowMicroserviceApi;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.workflow.WorkflowState;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;

import static javax.ws.rs.core.MediaType.APPLICATION_JSON;


@Path("/workFlow")
@Produces(APPLICATION_JSON)
@Consumes(APPLICATION_JSON)
public interface IAssemblageStagingWorkflowMicroserviceApi extends IWorkFlowMicroserviceApi<AuthoritativeAssemblage> {

    @POST
    @Path("/updateWorkflowState")
    AuthoritativeAssemblage updateWorkflowState(@QueryParam("id") String id, @QueryParam("modified") Long modifiedDate, WorkflowState workflowState);

}
