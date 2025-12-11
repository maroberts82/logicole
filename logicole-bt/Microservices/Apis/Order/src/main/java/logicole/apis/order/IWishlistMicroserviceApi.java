package logicole.apis.order;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.order.order.Wishlist;
import logicole.common.datamodels.order.order.WishlistItem;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/wishlist")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IWishlistMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/addWishlist")
    void addWishlist (Wishlist wishlist);

    @POST
    @Path("/addItemToWishlist")
    Wishlist addItemToWishlist(@QueryParam("listId") String listId,
                               WishlistItem wishlistItem);

    @GET
    @Path("/getWishlistByName")
    Wishlist getWishlistByName(@QueryParam("name") String name,
                               @QueryParam("buyerIdentifier") String buyerIdentifier,
                               @QueryParam("userIdentifier") String userIdentifier);

    @GET
    @Path("/getWishlistByBuyer")
    List<Wishlist> getWishlistByBuyer(@QueryParam("buyerIdentifier") String buyerIdentifier);

    @GET
    @Path("/getWishLists")
    List<Wishlist> getWishLists(@QueryParam("userIdentifier") String userIdentifier, @QueryParam("buyerIdentifier") String buyerIdentifier);

    @PUT
    @Path("/moveItemToWishlist")
    Wishlist moveItemToWishlist(@QueryParam("listId") String listId,
                                @QueryParam("newListId") String newListId,
                                @QueryParam("customerItemSourcingId") String customerItemSourcingId);

    @POST
    @Path("/removeItemFromWishlist")
    Wishlist removeItemFromWishlist(@QueryParam("listId") String listId,
                                    @QueryParam("customerItemSourcingId") String customerItemSourcingId);

    @POST
    @Path("/saveWishlist")
    Wishlist saveWishlist (Wishlist wishlist);

}
