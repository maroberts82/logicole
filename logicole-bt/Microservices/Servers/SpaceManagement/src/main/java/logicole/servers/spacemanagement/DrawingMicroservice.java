package logicole.servers.spacemanagement;

import logicole.apis.space.IDrawingMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.space.DrawingDashboardInfo;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorPlanDiscrepancy;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.staging.StagingFloorPlan;
import logicole.common.servers.servers.Microservice;
import logicole.servers.spacemanagement.business.DrawingManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.File;
import java.util.List;

@ApplicationScoped
public class DrawingMicroservice extends Microservice implements IDrawingMicroserviceApi {

    @Inject
    private DrawingManager drawingManager;

    public DrawingMicroservice() {
        super("Space Management Drawing");
    }

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = drawingManager;
    }

    @Override
    public String getUserName() {
        return drawingManager.getUserName();
    }

    @Override
    public Floor updateDrawingActive(String floorId, Boolean isActive) {
        return drawingManager.updateDrawingActive(floorId, isActive);
    }

    @Override
    public Floor addDrawing(String floorId, Attachment drawingRecord) {
        return drawingManager.addDrawing(floorId, drawingRecord);
    }

    public Floor removeDrawingFromFloor(String floorId) {
        return drawingManager.removeDrawingFromFloor(floorId);
    }

    @Override
    public Floor updateDrawingForFloor(String floorId, Attachment drawingRecord) {
        return drawingManager.updateDrawingForFloor(floorId, drawingRecord);
    }

    @Override
    public Integer getMaxDrawingAttachmentSize() {
        return drawingManager.getMaxDrawingAttachmentSize();
    }

    @Override
    public Floor updateDrawingName(String floorId, String drawingName) {
        return drawingManager.updateDrawingName(floorId, drawingName);
    }

    @Override
    public StagingFloorPlan appendStagingFloorPlanLogMessage(String stagingFloorPlanId, String logMessage) {
        return drawingManager.addProcessingInformation(stagingFloorPlanId, logMessage);
    }

    @Override
    public DrawingDashboardInfo getDrawingDashboardCounts() {
        return drawingManager.getDrawingDashboardCounts();
    }

    @Override
    public FloorPlanDiscrepancy getDiscrepanciesForFloor(String floorId, String discrepancyType) {
        return drawingManager.getDiscrepanciesForFloor(floorId, discrepancyType);
    }

    @Override
    public FloorPlanDiscrepancy findDiscrepanciesForFloor(String floorId, File svgFile, String discrepancyUser) {
        return drawingManager.findDiscrepanciesForFloor(floorId, svgFile, discrepancyUser);
    }

    @Override
    public FloorPlanDiscrepancy acceptSizeDiscrepancies(FloorPlanDiscrepancy floorPlanDiscrepancy, File svgFile) {
        return drawingManager.acceptSizeDiscrepancies(floorPlanDiscrepancy, svgFile);
    }

    @Override
    public Integer deleteStagingFloorPlan(String stagingFloorPlanId) {
        return drawingManager.deleteStagingFloorPlan(stagingFloorPlanId);
    }

    @Override
    public StagingFloorPlan addFloorPlanForConversion(String floorId, StagingFloorPlan stagingFloorPlan) {
        return drawingManager.addFloorPlanForConversion(floorId, stagingFloorPlan);
    }

    @Override
    public StagingFloorPlan getStagingFloorPlanById(String stagingFloorPlanId) {
        return drawingManager.getStagingFloorPlanById(stagingFloorPlanId);
    }

    @Override
    public List<Floor> getFloorsWithFloorPlans() {
        return drawingManager.getFloorsWithFloorPlans();
    }

    @Override
    public List<Floor> getFloorsWithoutFloorPlans() {
        return drawingManager.getFloorsWithoutFloorPlans();
    }

    @Override
    public List<Floor> getFloorsWithOutdatedDiscrepancies() {
        return drawingManager.getFloorsWithOutdatedDiscrepancies();
    }

    @Override
    public List<Floor> getFloorsWithDiscrepancyTypes(List<String> discrepancyTypes) {
        return drawingManager.getFloorsWithDiscrepancyTypes(discrepancyTypes);
    }

    @Override
    public List<Space> getRoomsFromDrawing(File svgFile) {
        return drawingManager.getRoomsFromDrawing(svgFile);
    }
}
