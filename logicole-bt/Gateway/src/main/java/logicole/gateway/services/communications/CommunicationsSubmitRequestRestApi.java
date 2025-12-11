package logicole.gateway.services.communications;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import logicole.common.datamodels.communications.response.CommunicationResponse;
import logicole.common.datamodels.communications.response.InitialCommunicationsResponse;
import logicole.common.datamodels.communications.response.LogicoleQuickResponse;
import logicole.common.datamodels.finance.output.Expense;
import logicole.common.datamodels.finance.output.Obligation;
import logicole.common.datamodels.finance.output.Obligations;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.order.order.OrderInformation;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Api(tags = {"CommunicationsSubmitRequest"})
@ApplicationScoped
@Path("/communicationsSubmitRequest")
public class CommunicationsSubmitRequestRestApi extends ExternalRestApi<CommunicationsSubmitRequestService> {

    @POST
    @Path("/submitMaximoWorkRequestRequest")
    @ApiOperation(value="Submit a LogiCole Work Order to be translated and sent to MAXIMO. This process will translate the work order data and transmit the data to MAXIMO.")
    public InitialCommunicationsResponse submitMaximoWorkRequestRequest(WorkOrder workOrder) {
        return service.submitMaximoWorkRequestRequest(workOrder);
    }

    @POST
    @Path("/submitPurchaseOrderRequest")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public CommunicationResponse submitPurchaseOrderRequest(OrderDTO orderData) {
        return service.submitPurchaseOrderRequest(orderData);
    }

    @GET
    @Path("/processOrderResubmit")
    public CommunicationResponse processOrderResubmit(@QueryParam("orderId") String orderId) {
        return service.processOrderResubmit(orderId);
    }

    @GET
    @Path("/getDlaGsaOrderList")
    public List<OrderInformation> getDlaGsaOrderList() {
        return service.getDlaGsaOrderList();
    }

    @POST
    @Path("/translateObligation821")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public CommunicationResponse translateObligation821(Obligations obligations) {
        return service.submitFinancialRequest(obligations);
    }

    @POST
    @Path("/translateExpense812")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public LogicoleQuickResponse translateExpense812(Expense expense) {
        return service.submitFinancialRequest(expense);
    }
}
