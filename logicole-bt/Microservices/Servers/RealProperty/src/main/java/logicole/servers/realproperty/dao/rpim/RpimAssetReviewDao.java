package logicole.servers.realproperty.dao.rpim;

import logicole.common.datamodels.realproperty.rpim.RpimAssetReview;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class RpimAssetReviewDao extends BaseLookUpDataDao<RpimAssetReview> {

    private static final String COLLECTION_NAME = "RpimAssetReview";
    private static final boolean ALLOW_DELETE = true;

    public RpimAssetReviewDao() {
        super(RpimAssetReview.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public List<RpimAssetReview> findByRpuId(String rpuId) {
        Query<RpimAssetReview> query = this.getQuery();
        query.field("realPropertyUniqueIdentifier").equal(rpuId);
        return query.asList();
    }
}
