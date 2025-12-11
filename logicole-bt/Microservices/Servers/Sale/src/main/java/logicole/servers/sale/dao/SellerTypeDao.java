package logicole.servers.sale.dao;

import logicole.common.datamodels.sale.seller.SellerType;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class SellerTypeDao extends BaseSaleDao<SellerType> {

    private static final String COLLECTION_NAME = "SellerType";

    public SellerTypeDao() {
        super(SellerType.class, COLLECTION_NAME);
    }

    public List<SellerType> getSellerTypeList(){
        Query<SellerType> query = getQuery();
        return query.asList();
    }

    public SellerType getSellerTypeByType(String type) {
        Query<SellerType> query = getQuery();
        query.criteria("sellerType").equal(type);
        return query.get();
    }
}
