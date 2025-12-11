package logicole.apis.inventory;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.inventory.InventoryDemand;
import logicole.common.datamodels.inventory.InventoryPipeline;
import logicole.common.datamodels.inventory.InventoryPlanning;
import logicole.common.datamodels.inventory.InventoryRecord;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;

@Path("/planning")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IPlanningMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getRecommendedLevelChanges")
    List<InventoryPlanning> getRecommendedLevelChanges(@QueryParam("inventorySystemRefId") String inventorySystemRefId);

    @POST
    @Path("/acceptLevelChange")
    InventoryPlanning acceptLevelChange(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                        @QueryParam("locationId") String locationId);

    @POST
    @Path("/rejectLevelChange")
    InventoryPlanning rejectLevelChange(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                        @QueryParam("locationId") String locationId);

    @POST
    @Path("/updateDemand")
    InventoryPlanning updateDemand(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                 @QueryParam("itemLocationIdentifier") String itemLocationIdentifier,
                                 @QueryParam("demandDate") Date demandDate,
                                 @QueryParam("demandQuantity") Integer demandQuantity);

    @POST
    @Path("/updateLeadTime")
    InventoryPlanning updateLeadTime(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                   @QueryParam("itemLocationId") String itemLocationId,
                                   @QueryParam("dueinDate") Date dueinDate);


    @GET
    @Path("/computeAverageLeadTime")
    double computeAverageLeadTime(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                  @QueryParam("locationId") String locationId);

    @POST
    @Path("/computeDailyDemandRate")
    double computeDailyDemandRate(InventoryPlanning planning);

    @GET
    @Path("/calculateLevelQuantity")
    long calculateLevelQuantity(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                @QueryParam("locationId") String locationId,
                                @QueryParam("calculateForLog") boolean calculateForLog);

    @GET
    @Path("/calculateReorderQuantity")
    long calculateReorderQuantity(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                  @QueryParam("locationId") String locationId,
                                  @QueryParam("calculateForLog") boolean calculateForLog);

    @POST
    @Path("/updateRecommendedLevel")
    InventoryPlanning updateRecommendedLevel(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                             @QueryParam("locationId") String locationId);

    @POST
    @Path("/createInventoryPlanning")
    InventoryPlanning createInventoryPlanning(InventoryPlanning inventoryPlanning);

    @GET
    @Path("/getInventoryPlanningByRecordId")
    List<InventoryPlanning> getInventoryPlanningByRecordId(@QueryParam("inventoryRecordId") String inventoryRecordId);

    @GET
    @Path("/getInventoryPlanningByRecordIdAndItemLocId")
    InventoryPlanning getInventoryPlanningByRecordIdAndItemLocId(@QueryParam("inventoryRecordId") String inventoryRecordId,
                                                                 @QueryParam("itemLocationIdentifier") String itemLocationIdentifier);

    @GET
    @Path("/getInventoryPlanningByInventorySystemRefId")
    List<InventoryPlanning> getInventoryPlanningByInventorySystemRefId(@QueryParam("inventorySystemId") String inventorySystemId);

    @POST
    @Path("/updatePlanningRecord")
    InventoryPlanning updatePlanningRecord(InventoryPlanning planningRecordToUpdate);

    @POST
    @Path("/deletePlanningRecord")
    boolean deletePlanningRecord(@QueryParam("inventoryPlanningId") String id);

    @GET
    @Path("/getInventoryPlanningById")
    InventoryPlanning getInventoryPlanningById(@QueryParam("inventoryPlanningId") String inventoryPlanningId);

    @POST
    @Path("/saveDemandPlanningInfo")
    InventoryPlanning saveDemandPlanningInfo(@QueryParam("planningId") String planningId, InventoryDemand updatedDemand);

    @POST
    @Path("/savePipelineInfo")
    InventoryPlanning savePipelineInfo(InventoryPlanning planningRecordToUpdate);

    @POST
    @Path("/addPipelineInfo")
    InventoryPlanning addPipelineInfo(@QueryParam("inventoryPlanningId") String planningId,
                                      InventoryPipeline pipelineInfo);



}
