package logicole.servers.spacemanagement.dao;

import logicole.common.datamodels.space.FloorPlanDiscrepancy;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class FloorPlanDiscrepancyDao extends BaseSpaceDao<FloorPlanDiscrepancy> {

    private static final String COLLECTION_NAME = "FloorPlanDiscrepancy";
    private static final boolean ALLOW_DELETE = true;

    public FloorPlanDiscrepancyDao() {
        super(FloorPlanDiscrepancy.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public FloorPlanDiscrepancy findFloorPlanDiscrepancyByFloorId(String floorId) {
        Query<FloorPlanDiscrepancy> query = getQuery();
        query.field("floorId").equal(floorId);
        return query.get();
    }
}
