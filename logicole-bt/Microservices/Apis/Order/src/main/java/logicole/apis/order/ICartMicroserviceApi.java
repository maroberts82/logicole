package logicole.apis.order;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.delivery.DueOut;
import logicole.common.datamodels.inventory.ReplenishmentRecord;
import logicole.common.datamodels.order.cart.*;
import logicole.common.datamodels.user.CurrentUserBtRef;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/cart")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ICartMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/addCartItemToCart")
    CartDTO addCartItemToCart(@QueryParam("buyerId") String buyerId, CartItem cartItem);

    @GET
    @Path("/removeItemFromCart")
    CartDTO removeItemFromCart(@QueryParam("buyerId") String buyerId, @QueryParam("cartItemId") String cartItemId, @QueryParam("application") String application);

    @POST
    @Path("/removeItemsInCart")
    void removeItemsInCart(List<String> cartItemIds);

    @GET
    @Path("/getCartByBuyerId")
    CartDTO getCartByBuyerId(@QueryParam("buyerId") String buyerId, @QueryParam("application") String application);

    @GET
    @Path("/getCartItemsByBuyerId")
    List<CartItem> getCartItemsByBuyerId(@QueryParam("buyerId") String buyerId, @QueryParam("application") String application);

    @GET
    @Path("/getCartItemByBuyerIdAndCatalogId")
    CartItem getCartItemByBuyerIdAndCatalogId(@QueryParam("buyerId") String buyerId, @QueryParam("catalogId") String catalogId);

    @GET
    @Path("/updateCartItemFund")
    CartItem updateCartItemFund(@QueryParam("cartItemId") String cartItemId, @QueryParam("fundNodeId") String fundNodeId );

    @GET
    @Path("/updateCartItemIsNonSubmitOrder")
    CartItem updateCartItemIsNonSubmitOrder(@QueryParam("cartItemId") String cartItemId, @QueryParam("isNonSubmitOrder") boolean isNonSubmitOrder);

    @GET
    @Path("/updateCartItemQuantity")
    CartItem updateCartItemQuantity(@QueryParam("cartItemId") String cartItemId, @QueryParam("quantity") Integer quantity );

    @POST
    @Path("/updateCartItemPrice")
    CartItem updateCartItemPrice(@QueryParam("cartItemId") String cartItemId, MonetaryValue price );

    @POST
    @Path("/updateCartItem")
    CartItem updateCartItem(CartItem cartItem);

    @POST
    @Path("/getUserFromReplenishmentItemInCart")
    CurrentUserBtRef getUserFromReplenishmentItemInCart(ReplenishmentRecord replenishmentRecord);

    @POST
    @Path("/getCartByPassthroughItemInCart")
    CurrentUserBtRef getCartByPassthroughItemInCart(DueOut dueOut);

    @GET
    @Path("/getAdviceCodes")
    List<AdviceCode> getAdviceCodes();

    @GET
    @Path("/getDemandCodes")
    List<DemandCode> getDemandCodes();

    @GET
    @Path("/getSignalCodes")
    List<SignalCode> getSignalCodes();

    @GET
    @Path("/getMediaStatusCodes")
    List<MediaStatusCode> getMediaStatusCodes();

    @GET
    @Path("/getPriorityCodesByDesignator")
    List<PriorityCode> getPriorityCodesByDesignator(@QueryParam("designator") String designator);

    @GET
    @Path("/getDistributionCodes")
    List<DistributionCode> getDistributionCodes();

    @POST
    @Path("/saveAssignedUserToCart")
    CartDTO saveAssignedUserToCart(@QueryParam("sellerId") String sellerId, @QueryParam("buyerId") String buyerId, CurrentUserBtRef assignedUserRef, @QueryParam("application") String application);

    @GET
    @Path("/isReplenishmentRecordInCart")
    boolean isReplenishmentRecordInCart(@QueryParam("itemLocationId") String itemLocationId);

    @POST
    @Path("/deleteCartItemsForAssemblages")
    Integer deleteCartItemsForAssemblages(@QueryParam("assemblageIds") List<String> assemblageIds);

}
