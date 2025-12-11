package logicole.servers.order;

import logicole.apis.order.IWishlistMicroserviceApi;
import logicole.common.datamodels.order.order.Wishlist;
import logicole.common.datamodels.order.order.WishlistItem;
import logicole.common.servers.servers.Microservice;
import logicole.servers.order.business.WishlistManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class WishlistMicroservice extends Microservice implements IWishlistMicroserviceApi {

    public WishlistMicroservice() {
        super("Order Wishlist");
    }

    @Inject
    private WishlistManager wishlistManager;

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = wishlistManager;
    }

    @Override
    public void addWishlist(Wishlist newWishlist) {
        wishlistManager.addWishlist(newWishlist);
    }

    @Override
    public Wishlist addItemToWishlist(@QueryParam("listId") String listId,
                                      WishlistItem wishlistItem) {
        return wishlistManager.addItemToWishlist(listId, wishlistItem);
    }

    @Override
    public Wishlist getWishlistByName(@QueryParam("name") String name,
                                      @QueryParam("buyerIdentifier") String buyerIdentifier,
                                      @QueryParam("userIdentifier") String userIdentifier) {
        return wishlistManager.getWishlistByName(name, buyerIdentifier, userIdentifier);
    }

    @Override
    public List<Wishlist> getWishlistByBuyer(@QueryParam("buyerIdentifier") String buyerIdentifier) {
        return wishlistManager.getWishlistByBuyer(buyerIdentifier);
    }

    @Override
    public List<Wishlist> getWishLists(@QueryParam("userIdentifier") String userIdentifier, @QueryParam("buyerIdentifier") String buyerIdentifier) {
        return wishlistManager.getWishLists(userIdentifier, buyerIdentifier);
    }

    @Override
    public Wishlist moveItemToWishlist(@QueryParam("listId") String listId,
                                       @QueryParam("newListId") String newListId,
                                       @QueryParam("customerItemSourcingId") String customerItemSourcingId) {
        return wishlistManager.moveItemToWishlist(listId, newListId, customerItemSourcingId);
    }

    @Override
    public Wishlist removeItemFromWishlist(@QueryParam("listId") String listId,
                                           @QueryParam("customerItemSourcingId") String customerItemSourcingId) {
        return wishlistManager.removeItemFromWishlist(listId, customerItemSourcingId);
    }

    @Override
    public Wishlist saveWishlist(Wishlist wishlist) {
        return wishlistManager.saveWishlist(wishlist);
    }

}
