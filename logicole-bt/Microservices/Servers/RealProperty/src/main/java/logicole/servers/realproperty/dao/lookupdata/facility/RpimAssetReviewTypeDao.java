package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.rpim.RpimAssetReviewType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class RpimAssetReviewTypeDao extends BaseLookUpDataDao<RpimAssetReviewType> {

    private static final String COLLECTION_NAME = "RpimAssetReviewType";
    private static final boolean ALLOW_DELETE = true;

    public RpimAssetReviewTypeDao() {
        super(RpimAssetReviewType.class, COLLECTION_NAME, ALLOW_DELETE);
    }
    
    public RpimAssetReviewType findByCode(String code) {
        
        Query<RpimAssetReviewType> query = getQuery();
        query.field("code").equal(code);
        RpimAssetReviewType rpimAssetReviewType = query.get();
        
        return rpimAssetReviewType;
    }

}
