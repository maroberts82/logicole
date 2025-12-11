package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.FacilitySystem;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FacilitySystemDao extends BaseAssetDao<FacilitySystem> {
    
    private static final String COLLECTION_NAME = "FacilitySystem";
    private static final boolean ALLOW_DELETE = false;
    
    private static final String ACTIVE = "isActive";
    private static final String CODE = "code";
    private static final String DESCRIPTION = "description";
    private static final String ORGANIZATION = "managedByNodeRef";
    private static final String ORGANIZATION_ID = ORGANIZATION + ".id";

    public FacilitySystemDao() {
        super(FacilitySystem.class, COLLECTION_NAME, FacilitySystemRef.class, ALLOW_DELETE);
    }
    
    public List<FacilitySystem> getAllActiveFacilitySystems() {
        Query query = getQuery();
        query.field(ACTIVE).equal(true);
        return query.asList();
    }

    @Override
    public List<FacilitySystem> findAll() {
        Query<FacilitySystem> query = getQuery();
        return query.asList();
    }

    public List<FacilitySystem> findAllActive() {
        Query<FacilitySystem> query = getQuery();
        query.field(ACTIVE).equal(true);
        return query.asList();
    }

    public FacilitySystem findByCode(String code) {
        Query<FacilitySystem> query = getQuery();
        query.field(CODE).equal(code);
        return query.get();
    }

    public FacilitySystem findByCodeAndDescriptionIgnoreCase(String code, String description) {
        Query<FacilitySystem> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        query.field("description").equalIgnoreCase(description);
        return query.get();
    }
    
    public List<FacilitySystem> getFacilitySystemsByOrganization(String organizationId) {
        Query<FacilitySystem> query = getQuery();
        query.field(ORGANIZATION_ID).equal(organizationId);
        return query.asList();
    }
    
    public FacilitySystem updateManagedByNodeRef(String id, OrganizationRef managedByNodeRef) {
        Query<FacilitySystem> query = getQuery();
        query.field("_id").equal(new ObjectId(id));
        
        UpdateOperations<FacilitySystem> op = getDatabaseOperation();
        op.set(ORGANIZATION, managedByNodeRef);
        
        this.update(query, op);
        return this.findById(id);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(ORGANIZATION, organizationRef);
    }
}
