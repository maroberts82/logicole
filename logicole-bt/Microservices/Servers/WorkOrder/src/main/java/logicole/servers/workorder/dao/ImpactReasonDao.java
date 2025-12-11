package logicole.servers.workorder.dao;

import logicole.common.datamodels.workorder.ImpactReason;
import logicole.common.datamodels.workorder.ImpactReasonRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;

@Dependent
public class ImpactReasonDao extends BaseWorkOrderDao<ImpactReason> {

    private static final String COLLECTION_NAME = "ImpactReason";
    private static final boolean ALLOW_DELETE = true;

    public ImpactReasonDao() {
        super(ImpactReason.class, COLLECTION_NAME, ImpactReasonRef.class, ALLOW_DELETE);
    }

    public ImpactReason updateName(String id, String name) {
        Query<ImpactReason> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<ImpactReason> updateOperations = getDatabaseOperation();
        updateOperations.set("name", name);

        return this.findOneAndUpdate(query, updateOperations);
    }
}
