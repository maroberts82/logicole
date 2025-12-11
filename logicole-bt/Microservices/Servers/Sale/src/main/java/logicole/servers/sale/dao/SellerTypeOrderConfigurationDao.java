package logicole.servers.sale.dao;

import logicole.common.datamodels.sale.seller.Seller;
import logicole.common.datamodels.sale.seller.SellerTypeOrderConfiguration;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class SellerTypeOrderConfigurationDao extends BaseSaleDao<SellerTypeOrderConfiguration> {

    private static final String COLLECTION_NAME = "sellerTypeOrderConfiguration";

    public SellerTypeOrderConfigurationDao() {
        super(SellerTypeOrderConfiguration.class, COLLECTION_NAME);
    }

    public SellerTypeOrderConfiguration getSellerTypeOrderConfiguration(String type) {
        Query<SellerTypeOrderConfiguration> query = getQuery();
        query.field("sellerTypeRef.sellerType").equal(type);
        return query.get();
    }
}
