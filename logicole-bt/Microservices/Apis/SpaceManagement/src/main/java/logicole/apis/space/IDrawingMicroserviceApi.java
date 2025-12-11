package logicole.apis.space;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.space.DrawingDashboardInfo;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorPlanDiscrepancy;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.staging.StagingFloorPlan;
import logicole.common.general.exception.ApplicationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.File;
import java.util.List;

@Path("/drawing")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IDrawingMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getUserName")
//    @Produces(MediaType.TEXT_PLAIN)
    String getUserName();

    @GET
    @Path("/updateDrawingActive")
    Floor updateDrawingActive(@QueryParam("floorId") String floorId, @QueryParam("isActive") Boolean isActive) throws ApplicationException;

    @POST
    @Path("/addDrawing")
    Floor addDrawing(@QueryParam("floorId") String floorId, Attachment drawingRecord);

    @GET
    @Path("/removeDrawingFromFloor")
    Floor removeDrawingFromFloor(@QueryParam("floorId") String floorId);

    @POST
    @Path("/updateDrawingForFloor")
    Floor updateDrawingForFloor(@QueryParam("floorId") String floorId, Attachment drawingRecord);

    @GET
    @Path("/getMaxDrawingAttachmentSize")
    Integer getMaxDrawingAttachmentSize();

    @POST
    @Path("/updateDrawingName")
    Floor updateDrawingName(@QueryParam("floorId") String floorId, String drawingName);

    @POST
    @Path("/addFloorPlanForConversion")
    StagingFloorPlan addFloorPlanForConversion(@QueryParam("floorId") String floorId, StagingFloorPlan stagingFloorPlan);

    @GET
    @Path("/getStagingFloorPlanById")
    StagingFloorPlan getStagingFloorPlanById(@QueryParam("stagingFloorPlanId") String stagingFloorPlanId);

    @POST
    @Path("/appendStagingFloorPlanLogMessage")
    StagingFloorPlan appendStagingFloorPlanLogMessage(@QueryParam("stagingFloorPlanId") String stagingFloorPlanId, String logMessage);

    @GET
    @Path("/getDrawingDashboardCounts")
    DrawingDashboardInfo getDrawingDashboardCounts();

    @GET
    @Path("/getDiscrepanciesForFloor")
    FloorPlanDiscrepancy getDiscrepanciesForFloor(@QueryParam("floorId") String floorId, @QueryParam("discrepancyType") String discrepancyType);

    @GET
    @Path("/findDiscrepanciesForFloor")
    FloorPlanDiscrepancy findDiscrepanciesForFloor(@QueryParam("floorId") String floorId,
                                                   @QueryParam("svgFile") File svgFile,
                                                   @QueryParam("discrepancyUser") String discrepancyUser);

    @POST
    @Path("/acceptSizeDiscrepancies")
    FloorPlanDiscrepancy acceptSizeDiscrepancies(FloorPlanDiscrepancy floorPlanDiscrepancy, @QueryParam("svgFile") File svgFile);

    @GET
    @Path("/deleteStagingFloorPlan")
    Integer deleteStagingFloorPlan(@QueryParam("stagingFloorPlanId") String stagingFloorPlanId);

    @GET
    @Path("/getFloorsWithFloorPlans")
    List<Floor> getFloorsWithFloorPlans();

    @GET
    @Path("/getFloorsWithoutFloorPlans")
    List<Floor> getFloorsWithoutFloorPlans();

    @GET
    @Path("/getFloorsWithOutdatedDiscrepancies")
    List<Floor> getFloorsWithOutdatedDiscrepancies();

    @POST
    @Path("/getFloorsWithDiscrepancyTypes")
    List<Floor> getFloorsWithDiscrepancyTypes(List<String> discrepancyTypes);

    @GET
    @Path("/getRoomsFromDrawing")
    List<Space> getRoomsFromDrawing(@QueryParam("svgFile") File svgFile);
}
