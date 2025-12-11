package logicole.apis.delivery;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.delivery.DeliveryList;
import logicole.common.datamodels.inventory.PickList;
import logicole.common.datamodels.sale.fulfillment.AutomaticFulfillmentDTO;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/delivery")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IDeliveryMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/generateDeliveryList")
    boolean generateDeliveryList(PickList pickList);

    @POST
    @Path("/generateBackOrderDeliveryList")
    List<DeliveryList> generateBackOrderDeliveryList(AutomaticFulfillmentDTO automaticFulfillmentDTO);

    @GET
    @Path("/getGeneratedDeliveryListsByInventorySystemId")
    List<DeliveryList> getGeneratedDeliveryListsByInventorySystemId(@QueryParam("inventorySystemId") String inventorySystemId);

    @GET
    @Path("/getDeliveryListById")
    DeliveryList getDeliveryListById(@QueryParam("deliveryListId") String deliveryListId);

    @GET
    @Path("/getProcessedDeliveryListByInventorySystemId")
    List<DeliveryList> getProcessedDeliveryListsByInventorySystemId(@QueryParam("inventorySystemId") String inventorySystemId);

    @POST
    @Path("/processDeliveryList")
    DeliveryList processDeliveryList(DeliveryList deliveryList);

    @POST
    @Path("/updateDeliveryListItem")
    DeliveryList updateDeliveryListItem(@QueryParam("deliveryListId") String deliveryListId, @QueryParam("deliveryListItemIdentifier") String deliveryListItemIdentifier, @QueryParam("status") String status);

    @POST
    @Path("/setDeliveryListToProcessStatus")
    void setDeliveryListToProcessStatus(DeliveryList deliveryList);
}
