package logicole.apis.sale;


import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.order.order.OrderDTO;
import logicole.common.datamodels.sale.fulfillment.Fulfillment;
import logicole.common.datamodels.sale.fulfillment.FulfillmentHistory;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/fulfillment")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IFulfillmentMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/acceptOrder")
    List<Fulfillment> acceptOrder(@QueryParam("inventoryOwnerId") String inventoryOwnerId, OrderDTO order);

    @POST
    @Path("/addFulfillmentHistory")
    Fulfillment addFulfillmentHistory(@QueryParam("Id") String id, FulfillmentHistory history);


    @GET
    @Path("/getFulfillmentActivity")
    List<Fulfillment> getFulfillmentActivity(@QueryParam("inventoryOwnerId") String inventoryOwnerId);


}
