package logicole.servers.maintenance.dao;

import logicole.common.datamodels.maintenance.activity.MaintenanceActivity;
import logicole.common.datamodels.maintenance.activity.MaintenanceActivityRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MaintenanceActivityDao extends BaseMaintenanceDao<MaintenanceActivity> {

    private static final String COLLECTION_NAME = "MaintenanceActivity";
    private static final boolean ALLOW_DELETE = false;
    private static final String METADATA_IS_DELETED = "_metadata.isDeleted";
    private static final String MANAGED_BY_NODE_REF_ID = "managedByNodeRef.id";
    private static final String ACTIVITY_NAME = "serviceName";
    private static final String DEFAULT = "isDefault";


    public MaintenanceActivityDao() {
        super(MaintenanceActivity.class, COLLECTION_NAME, MaintenanceActivityRef.class, ALLOW_DELETE);
    }

    public List<MaintenanceActivity> getMaintenanceActivities(String currentNodeId) {
        Query<MaintenanceActivity> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(MANAGED_BY_NODE_REF_ID).equal(currentNodeId);
        return query.asList();
    }

    public boolean isMaintenanceActivityDefined(MaintenanceActivity maintenanceActivity) {
        String currentNodeId = maintenanceActivity.managedByNodeRef.id;
        String serviceName = maintenanceActivity.serviceName;

        Query<MaintenanceActivity> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(MANAGED_BY_NODE_REF_ID).contains(currentNodeId);
        query.field(ACTIVITY_NAME).equalIgnoreCase(serviceName);

        return query.count() > 0;
    }

    public boolean isOnlyOneDefaultMaintenanceActivityDefined(MaintenanceActivity maintenanceActivity) {
        String currentNodeId = maintenanceActivity.managedByNodeRef.id;

        Query<MaintenanceActivity> query = getQuery();
        query.field(METADATA_IS_DELETED).equal(false);
        query.field(MANAGED_BY_NODE_REF_ID).contains(currentNodeId);
        query.field(DEFAULT).equal(true);

        return query.count() > 0;
    }

    public int updateOrganizationRef(OrganizationRef organizationRef) {
        Query<MaintenanceActivity> query = getQuery();
        query.field(MANAGED_BY_NODE_REF_ID).equal(organizationRef.getId());
        UpdateOperations<MaintenanceActivity> op = getDatabaseOperation();
        op.set("managedByNodeRef", organizationRef);
        return update(query, op);
    }
}
