package logicole.servers.realproperty.dao.staging;

import logicole.common.datamodels.realproperty.staging.StagingReviewMapping;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;

import javax.enterprise.context.Dependent;

@Dependent
public class StagingReviewMappingDao extends BaseRealPropertyDao<StagingReviewMapping> {

    private static final String COLLECTION_NAME = "StagingReviewMapping";

    public StagingReviewMappingDao() {
        super(StagingReviewMapping.class, COLLECTION_NAME);
    }


    public StagingReviewMapping findByDescription(String description) {
        Query<StagingReviewMapping> query = getQuery();
        query.field("assetReviewDescription").equalIgnoreCase(description);
        return query.get();
    }
}
