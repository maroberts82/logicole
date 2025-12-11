package logicole.apis.workorder;

import logicole.common.crossservice.workflow.IWorkFlowMicroserviceApi;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/workFlow")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IWorkOrderWorkflowMicroserviceApi extends IWorkFlowMicroserviceApi<WorkOrder> {
	@POST
    @Path("/updateWorkflowState")
    WorkOrder updateWorkflowState(@QueryParam("id") String id, @QueryParam("modified") Long modifiedDate, WorkflowState workflowState);
}
