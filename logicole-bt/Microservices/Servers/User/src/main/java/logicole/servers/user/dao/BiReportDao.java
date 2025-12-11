package logicole.servers.user.dao;

import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.user.BiReport;
import logicole.common.datamodels.user.BiReportRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class BiReportDao extends BaseUserDao<BiReport> {

    private static final String COLLECTION_NAME = "BiReport";

    public BiReportDao() {
        super(BiReport.class, COLLECTION_NAME, BiReportRef.class, true);
    }

    public List<BiReport> findByName(String name) {
        Query<BiReport> query = getQuery();
        query.field("name").equal(name);
        return query.asList();
    }

    public List<BiReport> getFeatureFlaggedReports(String featureFlagId) {
        Query<BiReport> query = getQuery();
        query.field("featureFlagRef.id").equal(featureFlagId);
        return query.asList();
    }

    public void removeReportFeatureFlags(String id) {
        Query<BiReport> query = getQuery();
        query.field("featureFlagRef.id").equal(id);

        UpdateOperations<BiReport> op = getDatabaseOperation();
        op.unset("featureFlagRef");
        this.update(query, op);
    }

    public void removeReportFeatureFlag(String id) {
        Query<BiReport> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<BiReport> op = getDatabaseOperation();
        op.unset("featureFlagRef");
        this.update(query, op);
    }

    public void updateReportFeatureFlag(FeatureFlagRef featureFlagRef) {
        Query<BiReport> query = getQuery();
        query.field("featureFlagRef.id").equal(featureFlagRef.id);

        UpdateOperations<BiReport> op = getDatabaseOperation();
        op.set("featureFlagRef", featureFlagRef);
        this.update(query, op);
    }

    public List<BiReport> getReportsByReportId(String reportId) {
        Query<BiReport> query = getQuery();
        query.field("_id").equal(reportId);
        return query.asList();
    }

}
