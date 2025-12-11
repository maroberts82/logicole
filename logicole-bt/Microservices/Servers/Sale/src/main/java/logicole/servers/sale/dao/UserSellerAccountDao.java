package logicole.servers.sale.dao;

import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.datamodels.sale.seller.UserSellerAccount;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class UserSellerAccountDao extends BaseSaleDao<UserSellerAccount> {
    private static final String MANAGED_BY_NODE_REF = "buyerRef.managedByNodeRef";
    private static final String CURRENT_NODE_REF = "buyerRef.currentNodeRef";
    private static final String BUYER_REF = "buyerRef";
    private static final String SELLER_REF = "sellerRef";

    @Dependent
    private static final String COLLECTION_NAME = "UserSellerAccount";
    public UserSellerAccountDao() { super(UserSellerAccount.class, COLLECTION_NAME);}

    public UserSellerAccount getUserSellerAccountNumber(String pkiDn, String buyerId, String sellerId) {
        Query<UserSellerAccount> query = getQuery();
        query.field("userRef.pkiDn").equal(pkiDn);
        query.field("buyerRef.id").equal(buyerId);
        query.field("sellerRef.id").equal(sellerId);
        return query.get();
    }

    public void updateBuyerOrganizationRef(OrganizationRef buyerOrganizationRef) {
        updateRefs(CURRENT_NODE_REF, buyerOrganizationRef);
        updateRefs(MANAGED_BY_NODE_REF, buyerOrganizationRef);
    }

    public void updateBuyerRef(BuyerRef buyerRef) {
        updateRefs(BUYER_REF, buyerRef);
    }

    public void updateSellerRef(SellerRef sellerRef) {
        updateRefs(SELLER_REF, sellerRef);
    }
}
