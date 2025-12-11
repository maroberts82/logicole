package logicole.servers.spacemanagement.dao;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.space.lookupdata.FloorPlanLayer;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FloorPlanLayerDao extends BaseSpaceDao<FloorPlanLayer> {

    private static final String COLLECTION_NAME = "FloorPlanLayer";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public FloorPlanLayerDao() {
        super(FloorPlanLayer.class, COLLECTION_NAME, false);
    }

    public List<FloorPlanLayer> getFloorPlanLayers() {
        Query<FloorPlanLayer> query = getQuery();
        return query.asList();
    }

    public FloorPlanLayer findByNameIgnoreCase(String name) {
        Query<FloorPlanLayer> query = getQuery();
        query.field("name").equalIgnoreCase(name);
        return query.get();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
