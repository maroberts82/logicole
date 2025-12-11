package logicole.servers.spacemanagement;

import logicole.apis.space.IDrawingLookupMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.space.lookupdata.FloorPlanLayer;
import logicole.common.servers.servers.Microservice;
import logicole.servers.spacemanagement.business.DrawingLookupManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class DrawingLookupMicroservice extends Microservice implements IDrawingLookupMicroserviceApi {

    public DrawingLookupMicroservice() {
        super("Space Management Drawing Lookup");
    }

    @Inject
    private DrawingLookupManager drawingLookupManager;

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = drawingLookupManager;
    }

    @Override
    public List<FloorPlanLayer> getFloorPlanLayers() {
        return drawingLookupManager.getFloorPlanLayers();
    }

    @Override
    public FloorPlanLayer getFloorPlanLayerById(String floorPlanLayerId) {
        return drawingLookupManager.getFloorPlanLayerById(floorPlanLayerId);
    }

    @Override
    public FloorPlanLayer getFloorPlanLayerByName(String name) {
        return drawingLookupManager.getFloorPlanLayerByName(name);
    }

    @Override
    public FloorPlanLayer createFloorPlanLayer(FloorPlanLayer capitalImprovementReason) {
        return drawingLookupManager.createFloorPlanLayer(capitalImprovementReason);
    }

    @Override
    public FloorPlanLayer updateFloorPlanLayer(FloorPlanLayer floorPlanLayer) {
        return drawingLookupManager.updateFloorPlanLayer(floorPlanLayer);
    }

    @Override
    public boolean deleteFloorPlanLayer(String floorPlanLayerId) {
        return drawingLookupManager.deleteFloorPlanLayer(floorPlanLayerId);
    }
}
