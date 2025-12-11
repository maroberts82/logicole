package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.AssemblyCategory;
import logicole.common.datamodels.asset.classification.FacilitySubsystem;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystem;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FacilitySubsystemDao extends BaseAssetDao<FacilitySubsystem> {
    private static final String COLLECTION_NAME = "FacilitySubsystem";
    private static final boolean ALLOW_DELETE = false;
    
    private static final String IS_ACTIVE = "isActive";
    private static final String CODE = "code";
    private static final String DESCRIPTION = "description";
    private static final String FACILITY_SUBSYSTEM_ID = "_id";
    private static final String ORGANIZATION = "managedByNodeRef";
    private static final String ORGANIZATION_ID = ORGANIZATION + ".id";
    
    public FacilitySubsystemDao() {
        super(FacilitySubsystem.class, COLLECTION_NAME, FacilitySubsystemRef.class, ALLOW_DELETE);
    }

    public List<FacilitySubsystem> getFacilitySubsystemForFacilitySystem(String facilitySystemCode) {
        Query<FacilitySubsystem> query = getQuery();
        query.field(CODE).startsWithIgnoreCase(facilitySystemCode);
        return query.asList();
    }

    @Override
    public List<FacilitySubsystem> findAll() {
        Query<FacilitySubsystem> query = getQuery();
        return query.asList();
    }

    public List<FacilitySubsystem> findAllActive() {
        Query<FacilitySubsystem> query = getQuery();
        query.field(IS_ACTIVE).equal(true);
        return query.asList();
    }

    public FacilitySubsystem findByCode(String code) {
        Query<FacilitySubsystem> query = getQuery();
        query.field(CODE).equal(code);
        return query.get();
    }

    public FacilitySubsystem findByCodeAndDescriptionIgnoreCase(String code, String description) {
        Query<FacilitySubsystem> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        query.field("description").equalIgnoreCase(description);
        return query.get();
    }
    
    public List<FacilitySubsystem> getFacilitySubsystemsByOrganization(String organizationId) {
        Query<FacilitySubsystem> query = getQuery();
        query.field(ORGANIZATION_ID).equal(organizationId);
        return query.asList();
    }
    
    public FacilitySubsystem updateManagedByNodeRef(String facilitySubsystemId, OrganizationRef managedByNodeRef) {
        Query<FacilitySubsystem> query = getQuery();
        query.field(FACILITY_SUBSYSTEM_ID).equal(new ObjectId(facilitySubsystemId));
    
        UpdateOperations<FacilitySubsystem> op = getDatabaseOperation();
        op.set(ORGANIZATION, managedByNodeRef);
    
        this.update(query, op);
        return this.findById(facilitySubsystemId);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(ORGANIZATION, organizationRef);
    }
}
