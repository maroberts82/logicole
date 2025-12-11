package logicole.servers.spacemanagement.dao;

import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FloorDao extends BaseSpaceDao<Floor> {

    private static final String COLLECTION_NAME = "Floor";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ANCESTRY = MANAGED_BY_NODE_REF + ".ancestry";
    private static final String DRAWING = "drawing";
    private static final String SITE_REF = "siteRef";
    private static final String SITE_REF_ID = SITE_REF + ".id";
    private static final String FACILITY_REF = "facilityRef";
    private static final String FACILITY_REF_ID = FACILITY_REF + ".id";

    public FloorDao() {
        super(Floor.class, COLLECTION_NAME, FloorRef.class);
    }

    public List<Floor> findFloorsByFacilityId(String facilityId) {
        Query<Floor> query = getQuery();
        query.field("facilityRef.id").equal(facilityId);
        return query.asList();
    }

    public Floor findByFacilityAndFloorNum(String facilityId, String floorNumber) {
        Query<Floor> query = getQuery();
        query.field("facilityRef.id").equalIgnoreCase(facilityId);
        query.field("identifier").equalIgnoreCase(floorNumber);
        return query.get();
    }

    public List<Floor> findByManagedByNode(String managedByNodeId) {
        Query<Floor> query = getQuery();
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(managedByNodeId);
        }
        return query.asList();
    }

    public List<Floor> findFloorsWithDrawingsByManagedByNode(String managedByNodeId) {
        Query<Floor> query = getQuery();
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(managedByNodeId);
        }
        query.field(DRAWING).exists();
        return query.asList();
    }

    public List<Floor> findFloorsWithoutDrawingsByManagedByNode(String managedByNodeId) {
        Query<Floor> query = getQuery();
        if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
            query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(managedByNodeId);
        }
        query.field(DRAWING).doesNotExist();
        return query.asList();
    }

    public int updateFacilityRefs(FacilityRef facilityRef) {
        return updateRefs(FACILITY_REF, facilityRef);
    }

    public int updateSiteRefs(SiteRef siteRef) {
        return updateRefs(SITE_REF, siteRef);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public Floor getFloorByFloorNumber(String facilityId, String floorNumber) {
        Query<Floor> query = getQuery();
        query.field(FACILITY_REF_ID).equal(facilityId);
        query.field("identifier").equal(floorNumber);
        return query.get();
    }
}
