package logicole.servers.order.dao;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.order.cart.CartItem;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CartDao extends BaseOrderDao<CartItem> {

    private static final String COLLECTION_NAME = "CartItem";
    private static final String ASSEMBLAGE_REF_ID = "catalogPurchase.assemblageRef.id";

   private static final String BUYER_REF = "buyerRef";
    private static final String CURRENT_NODE_REF = "buyerRef.currentNodeRef";
    private static final String MANAGED_BY_NODE_REF = "buyerRef.managedByNodeRef";
    private static final String CATALOG_PURCHASE_ASSEMBLAGE_REF_CURRENT_NODE_REF = "catalogPurchase.assemblageRef.customerNodeRef";
    private static final String CATALOG_PURCHASE_ASSEMBLAGE_REF_MANAGED_BY_NODE_REF = "catalogPurchase.assemblageRef.managedByNodeRef";

    public CartDao() {
        super(CartItem.class, COLLECTION_NAME);
    }

    public List<CartItem> getCartItems(String buyerId, String application) {
        Query<CartItem> query = getQuery();
        query.filter("buyerRef.id", buyerId);
        if (application.equals("AM")) {
            query.field(ASSEMBLAGE_REF_ID).exists();
        } else {
            query.field(ASSEMBLAGE_REF_ID).doesNotExist();
        }
        return query.asList();
    }

    public CartItem getCartItemByBuyerIdAndCatalogId(String buyerId, String catalogId) {
        Query<CartItem> query = getQuery();
        query.filter("buyerRef.id", buyerId);
        query.filter("catalogPurchase.catalog._id", new ObjectId(catalogId));
        return query.get();
    }

    public List<CartItem> getCartByPassthroughItem(String dueOutId){
        Query<CartItem> query = getQuery();
        query.filter("dueOut.id",dueOutId);
        return query.asList();
    }

    public List<CartItem> getCartByReplenishmentItem(String inventoryRecordId){
        Query<CartItem> query = getQuery();
        query.filter("replenishmentRecord.inventoryRecordId",inventoryRecordId);
        return query.asList();
    }

    public List<CartItem> getCartItemsByBuyerAndSellerId(String buyerId, String sellerId, String application){
        Query<CartItem> query = getQuery();
        query.filter("buyerRef.id", buyerId);
        query.filter("catalogPurchase.catalog.sellerRef.id", sellerId);
        if (application.equals("AM")) {
            query.field(ASSEMBLAGE_REF_ID).exists();
        } else {
            query.field(ASSEMBLAGE_REF_ID).doesNotExist();
        }
        return query.asList();
    }

    public boolean isReplenishmentRecordInCart(String itemLocationId) {
        boolean isInCart = false;
        Query<CartItem> query = getQuery();
        query.filter("replenishmentRecords.replenishmentLocation.itemLocationIdentifier", itemLocationId);
        if (query.count() > 0) {
            isInCart = true;
        }
        return isInCart;
    }


    public void updateBuyerRef(BuyerRef buyerRef) {
       updateRefs(BUYER_REF, buyerRef);
    }

    public void updateOrganizationRef(OrganizationRef organizationRef) {
        updateRefs(CURRENT_NODE_REF, organizationRef);
        updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public void updateAssemblageRefOrganizationRef(OrganizationRef organizationRef) {
        updateRefs(CATALOG_PURCHASE_ASSEMBLAGE_REF_CURRENT_NODE_REF, organizationRef);
        updateRefs(CATALOG_PURCHASE_ASSEMBLAGE_REF_MANAGED_BY_NODE_REF, organizationRef);
    }

    public int deleteCartItemsForAssemblages(List<String> assemblageIds) {
        int docsDeleted = 0;
        DeleteResult deleteResult = null;
        Query<CartItem> query = this.getQuery();
        for (String assemblageId: assemblageIds) {
            query.criteria(ASSEMBLAGE_REF_ID).equal(assemblageId);
            deleteResult = deleteMany(query.getFilter());
            docsDeleted += deleteResult.getDeletedCount();
        }
        return docsDeleted;
    }
}
