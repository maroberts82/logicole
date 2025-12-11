package logicole.servers.order.business;

import logicole.common.datamodels.order.order.Wishlist;
import logicole.common.datamodels.order.order.WishlistItem;
import logicole.common.servers.business.BaseManager;
import logicole.servers.order.dao.WishlistDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.*;

@ApplicationScoped
public class WishlistManager extends BaseManager {

    @Inject
    private WishlistDao wishlistDao;

    public void addWishlist(@NotNull Wishlist newWishlist) {
        wishlistDao.save(newWishlist);
    }

    public Wishlist getWishlistByName(@NotNull String name, String buyerIdentifier, String userIdentifier) {
        return wishlistDao.getWishlistByName(name, buyerIdentifier, userIdentifier);
    }

    public List<Wishlist> getWishlistByBuyer(@NotNull String buyerIdentifier) {
        return wishlistDao.getWishlistsByBuyer(buyerIdentifier);
    }

    public List<Wishlist> getWishLists(@NotNull String userIdentifier, @NotNull String buyerIdentifier) {
        return wishlistDao.getWishLists(userIdentifier, buyerIdentifier);
    }

    public Wishlist addItemToWishlist(@NotNull String listId, WishlistItem wishlistItem) {
        Wishlist wishlist = wishlistDao.findById(listId);
        Boolean itemExist = false;
        // Check if item is already in list
        for (WishlistItem item : wishlist.customerItemSourcings) {
            if (item.customerItemSourcingId != null && item.customerItemSourcingId.equals(wishlistItem.customerItemSourcingId)) {
                itemExist = true;
                break;
            }
        }

        if (!itemExist) {
            WishlistItem itemToAdd = new WishlistItem();
            itemToAdd.addedDate = wishlistItem.addedDate;
            itemToAdd.customerItemSourcingId = wishlistItem.customerItemSourcingId;
            itemToAdd.enterpriseProductIdentifier = wishlistItem.enterpriseProductIdentifier;
            itemToAdd.price = wishlistItem.price;
            itemToAdd.packageUnitDescription = wishlistItem.packageUnitDescription;
            itemToAdd.productDescription = wishlistItem.productDescription;
            itemToAdd.quantity = wishlistItem.quantity;
            itemToAdd.sellerName = wishlistItem.sellerName;

            wishlist.customerItemSourcings.add(itemToAdd);
            wishlist = wishlistDao.save(wishlist);
        }

        return wishlist;
    }

    public Wishlist moveItemToWishlist(@NotNull String listId, @NotNull String newListId, String customerItemSourcingId) {
        Wishlist wishlist = wishlistDao.findById(listId);
        Wishlist newWishlist = wishlistDao.findById(newListId);

        for (WishlistItem wishlistItem : wishlist.customerItemSourcings) {
            if (wishlistItem.customerItemSourcingId.equals(customerItemSourcingId)) {
                newWishlist.customerItemSourcings.add(wishlistItem);
                wishlist.customerItemSourcings.remove(wishlistItem);
                break;
            }
        }

        wishlistDao.save(newWishlist);

        return wishlistDao.save(wishlist);
    }

    public Wishlist removeItemFromWishlist(@NotNull String listId, String customerItemSourcingId) {
        Wishlist wishlist = wishlistDao.findById(listId);

        for (WishlistItem item : wishlist.customerItemSourcings) {
            if (item.customerItemSourcingId.equals(customerItemSourcingId)) {
                wishlist.customerItemSourcings.remove(item);
                break;
            }
        }

        return wishlistDao.save(wishlist);
    }

    public Wishlist saveWishlist(@NotNull Wishlist wishlist) {
        return wishlistDao.save(wishlist);
    }
}
