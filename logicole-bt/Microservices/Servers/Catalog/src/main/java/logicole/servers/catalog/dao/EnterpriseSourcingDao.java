package logicole.servers.catalog.dao;


import logicole.common.datamodels.catalog.EnterpriseSourcing;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;


@Dependent
public class EnterpriseSourcingDao extends BaseCatalogDao<EnterpriseSourcing> {
    private static final String COLLECTION_NAME = "EnterpriseSourcing";

    public EnterpriseSourcingDao() {
        super(EnterpriseSourcing.class, COLLECTION_NAME);
    }

    public EnterpriseSourcing getEnterpriseSourcing(String sellerId, String enterpriseProductId, String packageUnit, Integer packageQuantity ){
        Query<EnterpriseSourcing> query = getQuery();
        query.criteria("enterpriseProductIdentifier").equal(enterpriseProductId);
        query.criteria("sellerRef.id").equal(sellerId);
        query.criteria("packageUnit").equal(packageUnit);
        query.criteria("packageQuantity").equal(packageQuantity);
       return query.get();
    }

    public List<EnterpriseSourcing> getEnterpriseSourcingByItemId(String itemId) {
        Query<EnterpriseSourcing> query = this.getQuery();
        query.field("itemRef.id").equal(itemId);
        return query.asList();
    }

}