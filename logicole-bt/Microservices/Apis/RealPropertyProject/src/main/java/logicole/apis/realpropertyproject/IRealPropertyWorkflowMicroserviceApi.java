package logicole.apis.realpropertyproject;

import logicole.common.crossservice.workflow.IWorkFlowMicroserviceApi;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.workflow.WorkflowState;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/realPropertyWorkFlow")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IRealPropertyWorkflowMicroserviceApi extends IWorkFlowMicroserviceApi<Requirement> {
	
	@POST
    @Path("/updateWorkflowState")
    Requirement updateWorkflowState(@QueryParam("id") String id, @QueryParam("modified") Long modifiedDate, WorkflowState workflowState);

}
