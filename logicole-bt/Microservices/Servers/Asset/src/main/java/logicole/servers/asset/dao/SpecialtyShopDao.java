package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.SpecialtyShop;
import logicole.common.datamodels.asset.classification.SpecialtyShopRef;
import logicole.common.servers.persistence.query.Query;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class SpecialtyShopDao extends BaseAssetDao<SpecialtyShop> {

    private static final String COLLECTION_NAME = "SpecialtyShop";
    private static final boolean ALLOW_DELETE = false;

    public SpecialtyShopDao() {  super(SpecialtyShop.class, COLLECTION_NAME, SpecialtyShopRef.class, ALLOW_DELETE); }
    
    public List<SpecialtyShop> getAllSpecialtyRecords() {
        Query<SpecialtyShop> query = getQuery();
        return query.asList();
    }
}
