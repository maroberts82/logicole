package logicole.apis.finance;

import logicole.common.crossservice.workflow.IWorkFlowMicroserviceApi;
import logicole.common.datamodels.finance.purchasecard.PurchaseCard;
import logicole.common.datamodels.workflow.WorkflowState;

import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;

@Path("/workFlow")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IPurchaseCardAcceptanceWorkflowMicroserviceApi extends IWorkFlowMicroserviceApi<PurchaseCard> {
	@POST
    @Path("/updateWorkflowState")
    PurchaseCard updateWorkflowState(@QueryParam("id") String id, @QueryParam("modified") Long modifiedDate, WorkflowState workflowState);
}
