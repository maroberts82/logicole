package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.CapacityUnit;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CapacityUnitDao extends BaseAssetDao<CapacityUnit> {
    private static final String COLLECTION_NAME = "CapacityUnit";
    private static final boolean ALLOW_DELETE = false;
    
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String SITE  = MANAGED_BY_NODE_REF + ".nodeIdentifier";
    private static final String MANAGED_BY_NODE_ID = MANAGED_BY_NODE_REF + ".id";
    
    public CapacityUnitDao() {  super(CapacityUnit.class, COLLECTION_NAME, ALLOW_DELETE); }

    public List<CapacityUnit> getAllCapacityUnitRecords(List<String> nodeIds) {
        Query<CapacityUnit> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        return query.asList();
    }
    
    public List<CapacityUnit> getCapacityUnitRecsForOrganization(String organizationId) {
        Query<CapacityUnit> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).equal(organizationId);
        return  query.asList();
    }
    
    public Integer updateManagedByNodeRefInCapacityUnit(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
    
}
