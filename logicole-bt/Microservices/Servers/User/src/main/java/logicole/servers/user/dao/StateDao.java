package logicole.servers.user.dao;

import logicole.common.datamodels.user.State;
import logicole.common.datamodels.user.StateRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class StateDao extends BaseUserDao<State> {

    private static final String COLLECTION_NAME = "State";

    public StateDao() {
        super(State.class, COLLECTION_NAME, StateRef.class, true);
    }

    public List<State> findByName(String name) {

        Query<State> query = getQuery();
        query.field("name").equal(name);

        return query.asList();
    }

 /*   public List<State> getFeatureFlaggedStates(String featureFlagId) {
        Query<State> query = getQuery();
        query.field("featureFlagRef.id").equal(featureFlagId);
        return query.asList();
    }


    public void removeStateFeatureFlags(String id) {
        Query<State> query = getQuery();
        query.field("featureFlagRef.id").equal(id);

        UpdateOperations<State> op = getDatabaseOperation();
        op.unset("featureFlagRef");
        this.update(query, op);
    }

    public void updateStateFeatureFlag(FeatureFlagRef featureFlagRef) {
        Query<State> query = getQuery();
        query.field("featureFlagRef.id").equal(featureFlagRef.id);

        UpdateOperations<State> op = getDatabaseOperation();
        op.set("featureFlagRef", featureFlagRef);
        this.update(query, op);
    }

    public void removeStateFeatureFlag(String id) {
        Query<State> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<State> op = getDatabaseOperation();
        op.unset("featureFlagRef");
        this.update(query, op);
    }*/
}
