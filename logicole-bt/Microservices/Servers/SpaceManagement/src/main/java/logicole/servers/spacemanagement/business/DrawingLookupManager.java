package logicole.servers.spacemanagement.business;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.space.lookupdata.FloorPlanLayer;
import logicole.common.servers.business.BaseManager;
import logicole.servers.spacemanagement.dao.FloorPlanLayerDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class DrawingLookupManager extends BaseManager {

    @Inject
    private FloorPlanLayerDao floorPlanLayerDao;

    public List<FloorPlanLayer> getFloorPlanLayers() {
        return floorPlanLayerDao.getFloorPlanLayers();
    }

    public FloorPlanLayer getFloorPlanLayerById(String floorPlanLayerId) {
        return floorPlanLayerDao.findById(floorPlanLayerId);
    }

    public FloorPlanLayer getFloorPlanLayerByName(String name) {
        return floorPlanLayerDao.findByNameIgnoreCase(name);
    }

    public FloorPlanLayer createFloorPlanLayer(FloorPlanLayer floorPlanLayer) {
        return floorPlanLayerDao.insert(floorPlanLayer);
    }

    public FloorPlanLayer updateFloorPlanLayer(FloorPlanLayer floorPlanLayer) {
        return floorPlanLayerDao.update(floorPlanLayer);
    }

    public boolean deleteFloorPlanLayer(String floorPlanLayerId) {
        floorPlanLayerDao.deleteById(floorPlanLayerId);
        return true;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        String refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = floorPlanLayerDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} FloorPlanLayer(s)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update SpaceManager data references", refObjectName);
                break;
        }
    }
}
