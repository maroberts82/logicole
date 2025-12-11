package logicole.servers.maintenance.dao;

import logicole.common.datamodels.maintenance.procedure.GenericPart;
import logicole.common.datamodels.maintenance.procedure.GenericPartRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class GenericPartDao extends BaseMaintenanceDao<GenericPart> {
    private static final String COLLECTION_NAME = "GenericPart";
    private static final boolean ALLOW_DELETE = true;
    private static final String MANAGED_BY_NODE_REF_ID = "managedByNodeRef.id";
    private static final String PART_NUMBER = "number";
    private static final String PART_DESCRIPTION = "description";
    private static final String PART_MANUFACTURER = "manufacturer";
    private static final String METADATA_IS_DELETED = "_metadata.isDeleted";
    private static final String ID = "_id";

    public GenericPartDao() {
        super(GenericPart.class, COLLECTION_NAME, GenericPartRef.class, ALLOW_DELETE);
    }

    public List<GenericPart> getGenericPartsByNode(String nodeId) {
        Query<GenericPart> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).contains(nodeId);
        return query.asList();
    }

    public boolean isDuplicate(GenericPart genericPart) {
        Query<GenericPart> query = getQuery();
        query.or(query.criteria(METADATA_IS_DELETED).equal(false),
                query.criteria(METADATA_IS_DELETED).doesNotExist());
        query.field(MANAGED_BY_NODE_REF_ID).contains(genericPart.managedByNodeRef.id);
        query.field(PART_NUMBER).equal(genericPart.number);
        query.field(PART_DESCRIPTION).equal(genericPart.description);
        query.field(PART_MANUFACTURER).equal(genericPart.manufacturer);

        if (genericPart.getId() != null) {
            query.field(ID).notEqual(new ObjectId(genericPart.getId()));
        }

        return query.count() > 0;
    }

    public int updateOrganizationRef(OrganizationRef organizationRef) {
        Query<GenericPart> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).equal(organizationRef.getId());
        UpdateOperations<GenericPart> op = getDatabaseOperation();
        op.set("managedByNodeRef", organizationRef);
        return update(query, op);
    }
}
