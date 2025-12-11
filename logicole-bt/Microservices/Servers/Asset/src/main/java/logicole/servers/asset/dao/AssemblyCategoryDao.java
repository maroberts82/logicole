package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.AssemblyCategory;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AssemblyCategoryDao extends BaseAssetDao<AssemblyCategory> {

    private static final String COLLECTION_NAME = "AssemblyCategory";
    private static final boolean ALLOW_DELETE = false;
    
    private static final String DESCRIPTION = "description";
    private static final String CODE = "code";
    private static final String ORGANIZATION = "managedByNodeRef";
    private static final String ORGANIZATION_ID = ORGANIZATION + ".id";
    

    public AssemblyCategoryDao() {  super(AssemblyCategory.class, COLLECTION_NAME, AssemblyCategoryRef.class, ALLOW_DELETE); }
    
    public AssemblyCategory getByCode(String name) {
        Query<AssemblyCategory> query = getQuery();
        query.field("code").equal(name);
        return query.get();
    }
    
    public List<AssemblyCategory> getAssemblyCategoriesForFacilitySubsystem(String facilitySubsystemCode) {
        Query<AssemblyCategory> query = getQuery();
        query.field(CODE).startsWithIgnoreCase(facilitySubsystemCode);
        return query.asList();
    }

    @Override
    public List<AssemblyCategory> findAll() {
        Query<AssemblyCategory> query = getQuery();
        return query.asList();
    }

    public AssemblyCategory findByCodeAndDescriptionIgnoreCase(String code, String description) {
        Query<AssemblyCategory> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        query.field("description").equalIgnoreCase(description);
        return query.get();
    }
    
    public List<AssemblyCategory> getAssemblyCategoryRecsByOrganization(String organizationId) {
        Query<AssemblyCategory> query = getQuery();
        query.field(ORGANIZATION_ID).equal(organizationId);
        return query.asList();
    }
    
    public AssemblyCategory updateManagedBySiteRef(String id, OrganizationRef managedByNodeRef) {
        Query<AssemblyCategory> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        
        UpdateOperations<AssemblyCategory> op = getDatabaseOperation();
        op.set(ORGANIZATION, managedByNodeRef);
        
        this.update(query, op);
        return this.findById(id);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(ORGANIZATION, organizationRef);
    }
    
}
