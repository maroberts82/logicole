package logicole.servers.maintenance.dao;

import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialTool;
import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialToolRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class TestEquipmentSpecialToolDao extends BaseMaintenanceDao<TestEquipmentSpecialTool> {

    private static final String COLLECTION_NAME = "TestEquipmentSpecialTool";
    private static final boolean ALLOW_DELETE = false;
    private static final String METADATA_IS_DELETED = "_metadata.isDeleted";
    private static final String MANAGED_BY_NODE_REF_ID = "managedByNodeRef.id";
    private static final String DESCRIPTION = "description";
    private static final String ID = "_id";

    public TestEquipmentSpecialToolDao() {
        super(TestEquipmentSpecialTool.class, COLLECTION_NAME, TestEquipmentSpecialToolRef.class, ALLOW_DELETE);
    }

    public List<TestEquipmentSpecialTool> getTestEquipmentSpecialTools(String managedByNodeId) {
        Query<TestEquipmentSpecialTool> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).equal(managedByNodeId);
        return query.asList();
    }

    public boolean isDuplicate(TestEquipmentSpecialTool testEquipmentSpecialTool) {
        Query<TestEquipmentSpecialTool> query = getQuery();
        query.or(query.criteria(METADATA_IS_DELETED).equal(false),
                query.criteria(METADATA_IS_DELETED).doesNotExist());
        query.field(MANAGED_BY_NODE_REF_ID).contains(testEquipmentSpecialTool.managedByNodeRef.id);
        query.field(DESCRIPTION).equal(testEquipmentSpecialTool.description);

        if (testEquipmentSpecialTool.getId() != null) {
            query.field(ID).notEqual(new ObjectId(testEquipmentSpecialTool.getId()));
        }
        return query.count() > 0;
    }

    public int updateOrganizationRef(OrganizationRef organizationRef) {
        Query<TestEquipmentSpecialTool> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).equal(organizationRef.getId());
        UpdateOperations<TestEquipmentSpecialTool> op = getDatabaseOperation();
        op.set("managedByNodeRef", organizationRef);
        return update(query, op);
    }
}
