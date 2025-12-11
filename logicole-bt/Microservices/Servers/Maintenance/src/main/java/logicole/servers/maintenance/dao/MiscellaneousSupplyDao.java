package logicole.servers.maintenance.dao;

import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupplyRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MiscellaneousSupplyDao extends BaseMaintenanceDao<MiscellaneousSupply> {
    private static final String COLLECTION_NAME = "MiscellaneousSupply";
    private static final boolean ALLOW_DELETE = true;
    private static final String MANAGED_BY_NODE_REF_ID = "managedByNodeRef.id";
    private static final String METADATA_IS_DELETED = "_metadata.isDeleted";
    private static final String DESCRIPTION = "description";
    private static final String ID = "_id";

    public MiscellaneousSupplyDao() {
        super(MiscellaneousSupply.class, COLLECTION_NAME, MiscellaneousSupplyRef.class, ALLOW_DELETE);
    }

    public List<MiscellaneousSupply> getMiscellaneousSuppliesByNode(String nodeId) {
        Query<MiscellaneousSupply> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).contains(nodeId);
        return query.asList();
    }

    public boolean isDuplicate(MiscellaneousSupply miscellaneousSupply) {
        Query<MiscellaneousSupply> query = getQuery();
        query.or(query.criteria(METADATA_IS_DELETED).equal(false),
                query.criteria(METADATA_IS_DELETED).doesNotExist());
        query.field(MANAGED_BY_NODE_REF_ID).contains(miscellaneousSupply.managedByNodeRef.id);
        query.field(DESCRIPTION).equal(miscellaneousSupply.description);

        if (miscellaneousSupply.getId() != null) {
            query.field(ID).notEqual(new ObjectId(miscellaneousSupply.getId()));
        }

        return query.count() > 0;
    }

    public int updateOrganizationRef(OrganizationRef organizationRef) {
        Query<MiscellaneousSupply> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).equal(organizationRef.getId());
        UpdateOperations<MiscellaneousSupply> op = getDatabaseOperation();
        op.set("managedByNodeRef", organizationRef);
        return update(query, op);
    }
}
