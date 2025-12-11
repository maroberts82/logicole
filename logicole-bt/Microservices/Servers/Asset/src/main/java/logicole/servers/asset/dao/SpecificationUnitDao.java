package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.SpecificationUnit;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class SpecificationUnitDao extends BaseAssetDao<SpecificationUnit> {
    private static final String COLLECTION_NAME = "SpecificationUnit";
    private static final boolean ALLOW_DELETE = false;
    
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_ID = MANAGED_BY_NODE_REF + ".id";
    
    public SpecificationUnitDao() {  super(SpecificationUnit.class, COLLECTION_NAME, ALLOW_DELETE); }
    
    public List<SpecificationUnit> getAllSpecificationUnitRecords(List<String> nodeIds) {
        Query<SpecificationUnit> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).hasAnyOf(nodeIds);
        return query.asList();
    }
    
    public List<SpecificationUnit> getSpecificationUnitRecsForOrganization(String organizationId) {
        Query<SpecificationUnit> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).equal(organizationId);
        return  query.asList();
    }
    
    public Integer updateManagedByNodeRefInSpecificationUnit(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
    
}
