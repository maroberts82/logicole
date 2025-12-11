package logicole.servers.workorder.dao;

import logicole.common.datamodels.workorder.ImpactType;
import logicole.common.datamodels.workorder.ImpactTypeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;

@Dependent
public class ImpactTypeDao extends BaseWorkOrderDao<ImpactType> {

    private static final String COLLECTION_NAME = "ImpactType";
    private static final boolean ALLOW_DELETE = true;

    public ImpactTypeDao() {
        super(ImpactType.class, COLLECTION_NAME, ImpactTypeRef.class, ALLOW_DELETE);
    }

    public ImpactType updateName(String id, String name) {
        Query<ImpactType> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        UpdateOperations<ImpactType> updateOperations = getDatabaseOperation();
        updateOperations.set("name", name);

        return this.findOneAndUpdate(query, updateOperations);
    }
}
