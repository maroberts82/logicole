package logicole.servers.user.dao;

import logicole.common.datamodels.user.Element;
import logicole.common.datamodels.user.ElementRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ElementDao extends BaseUserDao<Element> {

    private static final String COLLECTION_NAME = "Element";

    public ElementDao() {
        super(Element.class, COLLECTION_NAME, ElementRef.class, true);
    }

    public List<Element> findByName(String name) {
        Query<Element> query = getQuery();
        query.field("name").equal(name);
        return query.asList();
    }

 /*   public List<Element> getFeatureFlaggedElements(String featureFlagId) {
        Query<Element> query = getQuery();
        query.field("featureFlagRef.id").equal(featureFlagId);
        return query.asList();
    }

    public void removeElementFeatureFlags(String id) {
        Query<Element> query = getQuery();
        query.field("featureFlagRef.id").equal(id);

        UpdateOperations<Element> op = getDatabaseOperation();
        op.unset("featureFlagRef");
        this.update(query, op);
    }

    public void removeElementFeatureFlag(String id) {
        beginUpdate(id)
                .unset("featureFlagRef")
                .commit();
    }

    public void updateElementFeatureFlag(FeatureFlagRef featureFlagRef) {
        Query<Element> query = getQuery();
        query.field("featureFlagRef.id").equal(featureFlagRef.id);

        UpdateOperations<Element> op = getDatabaseOperation();
        op.set("featureFlagRef", featureFlagRef);
        this.update(query, op);
    }
*/
}
