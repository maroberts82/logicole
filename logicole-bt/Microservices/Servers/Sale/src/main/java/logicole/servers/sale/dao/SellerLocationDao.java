package logicole.servers.sale.dao;

import logicole.common.datamodels.sale.seller.Seller;
import logicole.common.datamodels.sale.seller.SellerLocation;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class SellerLocationDao extends BaseSaleDao<SellerLocation>  {
    private static final String COLLECTION_NAME = "sellerLocation";
    private static final String SELLER_REF = "sellerRef";

    public SellerLocationDao() {
        super(SellerLocation.class, COLLECTION_NAME);
    }

    public List<SellerLocation> getSellerLocationsBySellerId(String sellerId) {
        Query<SellerLocation> query = getQuery();
        query.field("sellerRef.id").equal(sellerId);
        return query.asList();
    }

    public void updateSellerRefs(SellerRef sellerRef) {
        updateRefs(SELLER_REF, sellerRef);
    }
}
