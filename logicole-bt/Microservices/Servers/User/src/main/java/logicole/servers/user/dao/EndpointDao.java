package logicole.servers.user.dao;

import logicole.common.datamodels.user.Endpoint;
import logicole.common.datamodels.user.EndpointRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class EndpointDao extends BaseUserDao<Endpoint>  {

    private static final String COLLECTION_NAME = "Endpoint";

    public EndpointDao() {
        super(Endpoint.class, COLLECTION_NAME, EndpointRef.class, true);
    }

    public List<Endpoint> findByName(String name) {
        Query<Endpoint> query = getQuery();
        query.field("businessMethod").equal(name);

        return query.asList();
    }

 /*   public List<Endpoint> getFeatureFlaggedEndpoints(String featureFlagId) {
        Query<Endpoint> query = getQuery();
        query.field("featureFlagRef.id").equal(featureFlagId);
        return query.asList();
    }

    public void removeEndpointFeatureFlags(String id) {
        Query<Endpoint> query = getQuery();
        query.field("featureFlagRef.id").equal(id);

        UpdateOperations<Endpoint> op = getDatabaseOperation();
        op.unset("featureFlagRef");
        this.update(query, op);
    }

    public void removeEndpointFeatureFlag(String id) {
        Query<Endpoint> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<Endpoint> op = getDatabaseOperation();
        op.unset("featureFlagRef");
        this.update(query, op);
    }

    public void updateEndpointFeatureFlags(FeatureFlagRef featureFlagRef) {
        Query<Endpoint> query = getQuery();
        query.field("featureFlagRef.id").equal(featureFlagRef.id);

        UpdateOperations<Endpoint> op = getDatabaseOperation();
        op.set("featureFlagRef", featureFlagRef);
        this.update(query, op);
    }*/
}
