package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.asset.schedule.BusinessContactBulkUpdateWrapper;
import logicole.common.datamodels.asset.schedule.FundingSourceBulkUpdateWrapper;
import logicole.common.datamodels.asset.schedule.QualityBulkUpdateWrapper;
import logicole.common.datamodels.asset.schedule.Review;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.asset.schedule.ScheduleSummary;
import logicole.common.datamodels.asset.schedule.bulk.BulkResponse;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.ref.DataReferenceUpdate;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;

@Path("/schedule")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssetScheduleMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/findSchedules")
    SearchResult<ScheduleSummary> findSchedules(SearchInput searchInput);

    @GET
    @Path("/getScheduleSearchEngine")
    ESearchEngine getScheduleSearchEngine();

    @GET
    @Path("/findScheduleById")
    Schedule findScheduleById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/findScheduleRefById")
    ScheduleRef findScheduleRefById(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/findSchedulesByIds")
    List<Schedule> findSchedulesByIds(List<String> ids);

    @GET
    @Path("/findBySiteDodaacAndDmlssScheduleSerial")
    List<Schedule> findBySiteDodaacAndDmlssScheduleSerial(
            @NotNull @QueryParam("siteDodaac") String siteDoddac,
            @NotNull @QueryParam("dmlssScheduleSerial") Integer dmlssScheduleSerial);

    @POST
    @Path("/saveNewSchedule")
    Schedule saveNewSchedule(Schedule schedule);

    @POST
    @Path("/getSchedulesByBusinessContact")
    List<Schedule> getSchedulesByBusinessContact(BusinessContact businessContact);

    @POST
    @Path("/updateScheduleDetail")
    Schedule updateScheduleDetail(Schedule s);

    @POST
    @Path("/updateScheduleAssetRefs")
    Schedule updateScheduleAssetRefs(Schedule s);

    @GET
    @Path("/deleteSchedule")
    void deleteSchedule(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getSchedulesByAssetId")
    List<Schedule> getSchedulesByAssetId(@NotNull @QueryParam("assetId") String assetId);

    @GET
    @Path("/getSchedulesByAssetGroupId")
    List<Schedule> getSchedulesByAssetGroupId(@NotNull @QueryParam("assetGroupId") String assetGroupId);

    @POST
    @Path("/getSchedulesByAssetIds")
    List<Schedule> getSchedulesByAssetIds(List<String> assetIds);

    @GET
    @Path("/schedulesExistForMaintenanceProcedure")
    boolean schedulesExistForMaintenanceProcedure(@NotNull @QueryParam("maintenanceProcedureId") String maintenanceProcedureId);

    @POST
    @Path("/addNote")
    Schedule addNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/saveNote")
    Schedule saveNote(@NotNull @QueryParam("id") String id, Note note);

    @POST
    @Path("/removeNote")
    Schedule removeNote(@NotNull @QueryParam("id") String id, Note note);

    @GET
    @Path("/getScheduleIdsByMaintenanceProcedureId")
    List<String> getScheduleIdsByMaintenanceProcedureId(@NotNull @QueryParam("maintenanceProcedureId") String maintenanceProcedureId);

    @POST
    @Path("/updateMaintenanceProcedureRef")
    Schedule updateMaintenanceProcedureRef(@NotNull @QueryParam("scheduleId") String scheduleId, MaintenanceProcedureRef newMaintProcRef);

    @POST
    @Path("/shouldWorkOrdersBeReplaced")
    boolean shouldWorkOrdersBeReplaced(Schedule schedule);

    @GET
    @Path("/getYearlyAndMonthlySchedulesByAssetAndSkill")
    List<Schedule> getYearlyAndMonthlySchedulesByAssetAndSkill(@NotNull @QueryParam("assetId") String assetId,
                                                               @NotNull @QueryParam("skillId") String skillId,
                                                               @QueryParam("scheduleIdToExclude") String scheduleIdToExclude);

    @GET
    @Path("/getOpenWorkOrderFutureDaysThresholdConfig")
    Integer getOpenWorkOrderFutureDaysThresholdConfig();

    @POST
    @Path("/bulkUpdateBusinessContact")
    BulkResponse bulkUpdateBusinessContact(BusinessContactBulkUpdateWrapper wrapper);

    @POST
    @Path("/bulkUpdateQualityAssurance")
    Integer bulkUpdateQualityAssurance(QualityBulkUpdateWrapper wrapper);

    @POST
    @Path("/bulkUpdateQualityControl")
    Integer bulkUpdateQualityControl(QualityBulkUpdateWrapper wrapper);

    @POST
    @Path("/bulkUpdateFundingSource")
    BulkUpdateResult bulkUpdateFundingSource(FundingSourceBulkUpdateWrapper wrapper);

    @POST
    @Path("/bulkDeleteMaterialFundingSource")
    BulkUpdateResult bulkDeleteMaterialFundingSource(FundingSourceBulkUpdateWrapper wrapper);

    @POST
    @Path("/saveReview")
    Schedule saveReview(@NotNull @QueryParam("id") String id, Review review);

    @POST
    @Path("/processAssetRefUpdate")
    void processAssetRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/processFacilityRefUpdate")
    void processFacilityRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/processSpaceRefUpdate")
    void processSpaceRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/processAssetGroupRefUpdate")
    void processAssetGroupRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @GET
    @Path("/findIdsByScheduleIdentifier")
    List<String> findIdsByScheduleIdentifier(@NotNull @QueryParam("scheduleIdentifier") String scheduleIdentifier);

    @GET
    @Path("getActiveScheduleCountByAssetId")
    long getActiveScheduleCountByAssetId(@NotNull @QueryParam("assetId") String assetId);

    @GET
    @Path("/getBulkUpdateRecordLimit")
    int getBulkUpdateRecordLimit();

}
