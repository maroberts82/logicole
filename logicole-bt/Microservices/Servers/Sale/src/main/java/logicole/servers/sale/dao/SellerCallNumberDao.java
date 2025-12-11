package logicole.servers.sale.dao;

import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.SellerCallNumber;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class SellerCallNumberDao extends BaseSaleDao<SellerCallNumber> {
    private static final String COLLECTION_NAME = "SellerCallNumber";
    private static final String CURRENT_NODE_REF = "buyerRef.currentNodeRef";
    private static final String MANAGED_BY_NODE_REF = "buyerRef.managedByNodeRef";
    private static final String BUYER_REF = "buyerRef";
    private static final String SELLER_REF = "sellerRef";

    public SellerCallNumberDao() {
        super(SellerCallNumber.class, COLLECTION_NAME);
    }

    public SellerCallNumber getCallNumber(String managedByOrgNodeId, String sellerId){
        Query<SellerCallNumber> query = getQuery();
        query.field("buyerRef.managedByNodeRef.id").equal(managedByOrgNodeId);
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
