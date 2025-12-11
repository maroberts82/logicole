package logicole.servers.realpropertysection.dao.sectionlookup;

import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeHierarchy;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realpropertysection.dao.BaseSectionDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent

public class ComponentSubtypeHierarchyDao extends BaseSectionDao<ComponentSubtypeHierarchy> {

    private static final String COLLECTION_NAME = "ComponentSubtypeHierarchy";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public ComponentSubtypeHierarchyDao() {
        super(ComponentSubtypeHierarchy.class, COLLECTION_NAME, false);
    }

    public List<ComponentSubtypeHierarchy> getComponentSubtypeHierarchyByFacilitySystemId(
            String facilitySystemId) {
        Query<ComponentSubtypeHierarchy> query = getQuery();
        query.criteria("systemRef.id").equal(facilitySystemId);
        return query.asList();
    }

    public List<ComponentSubtypeHierarchy> getComponentSubtypeHierarchyByFacilitySystemIdAndFacilitySubsystemId(
            String facilitySystemId,
            String facilitySubsystemId) {
        Query<ComponentSubtypeHierarchy> query = getQuery();
        query.criteria("systemRef.id").equal(facilitySystemId);
        query.criteria("subsystemRef.id").equal(facilitySubsystemId);
        return query.asList();
    }

    public List<ComponentSubtypeHierarchy> getComponentSubtypeHierarchyBySystemHierarchyIds(
            String facilitySystemId,
            String facilitySubsystemId,
            String assemblyCategoryId) {
        Query<ComponentSubtypeHierarchy> query = getQuery();
        query.criteria("systemRef.id").equal(facilitySystemId);
        query.criteria("subsystemRef.id").equal(facilitySubsystemId);
        query.criteria("assemblyCategoryRef.id").equal(assemblyCategoryId);
        return query.asList();
    }

    public List<ComponentSubtypeHierarchy> getComponentSubtypeHierarchyByFacility(FacilitySystemRef facilitySystemRef, FacilitySubsystemRef facilitySubsystemRef) {
        Query<ComponentSubtypeHierarchy> query = getQuery();
        query.criteria("systemRef.id").equal(facilitySystemRef.getId());
        query.criteria("subsystemRef.id").equal(facilitySubsystemRef.getId());
        return query.asList();
    }

    public List<ComponentSubtypeHierarchy> getComponentSubtypesForSectionAssemblyCategory(FacilitySystemRef facilitySystemRef, FacilitySubsystemRef facilitySubsystemRef, AssemblyCategoryRef assemblyCategoryRef) {
        Query<ComponentSubtypeHierarchy> query = getQuery();
        query.criteria("systemRef.id").equal(facilitySystemRef.getId());
        query.criteria("subsystemRef.id").equal(facilitySubsystemRef.getId());
        query.criteria("assemblyCategoryRef.id").equal(assemblyCategoryRef.getId());
        return query.asList();
    }

    public ComponentSubtypeHierarchy getComponentSubtypeHierarchyByComponentSubtypeId(String componentSubtypeId) {
        Query<ComponentSubtypeHierarchy> query = getQuery();
        query.criteria("componentSubtypeRef.id").equal(componentSubtypeId);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
