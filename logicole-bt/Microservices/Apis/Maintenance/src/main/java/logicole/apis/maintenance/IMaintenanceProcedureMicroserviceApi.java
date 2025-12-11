package logicole.apis.maintenance;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.plan.MaintenancePlanRef;
import logicole.common.datamodels.maintenance.procedure.CalibrationTask;
import logicole.common.datamodels.maintenance.procedure.CloneMaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.GenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureCatalogedPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureGenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureMiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureTestEquipmentSpecialTool;
import logicole.common.datamodels.maintenance.procedure.MedicalEquipmentMaintenanceProcedureSummary;
import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.SpecialCharacter;
import logicole.common.datamodels.maintenance.procedure.Task;
import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialTool;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/maintenanceProcedure")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IMaintenanceProcedureMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/createMaintenanceProcedureDraft")
    MaintenanceProcedure createMaintenanceProcedureDraft(@NotNull MaintenanceProcedure maintenanceProcedure);

    @POST
    @Path("/clone")
    MaintenanceProcedure clone(CloneMaintenanceProcedure maintenanceProcedure);

    @GET
    @Path("finalizeMaintenanceProcedureDraft")
    MaintenanceProcedure finalizeMaintenanceProcedureDraft(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/createDraftFromId")
    MaintenanceProcedure createDraftFromId(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/inactivateMaintenanceProcedure")
    MaintenanceProcedure inactivateMaintenanceProcedure(@NotNull @QueryParam("id") String id,
                                                        @NotNull @QueryParam("userOrgNodeId") String userOrgNodeId);

    @GET
    @Path("/findById")
    MaintenanceProcedure findById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getMedicalEquipmentMaintenanceProcedureSummaries")
    List<MedicalEquipmentMaintenanceProcedureSummary> getMedicalEquipmentMaintenanceProcedureSummaries(@NotNull @QueryParam("nodeId") String nodeId);

    @GET
    @Path("/getAgencyMedicalEquipmentMaintenanceProcedureSummaries")
    List<MedicalEquipmentMaintenanceProcedureSummary> getAgencyMedicalEquipmentMaintenanceProcedureSummaries(@NotNull @QueryParam("nodeId") String nodeId);

    @POST
    @Path("/associateMaintenancePlan")
    MaintenanceProcedure associateMaintenancePlan(@NotNull @QueryParam("id") String id, MaintenancePlanRef maintenancePlanRef);

    @POST
    @Path("/unassociateMaintenancePlan")
    MaintenanceProcedure unassociateMaintenancePlan(@NotNull @QueryParam("id") String id, MaintenancePlanRef maintenancePlanRef);

    @POST
    @Path("/saveMaintenanceProcedureHeaderInformation")
    MaintenanceProcedure saveMaintenanceProcedureHeaderInformation(@NotNull MaintenanceProcedure maintenanceProcedure);

    @POST
    @Path("/getMaintenanceProcedureSearchResults")
    SearchResult<MaintenanceProcedure> getMaintenanceProcedureSearchResults(SearchInput searchInput, @NotNull @QueryParam("ancestry") String ancestry, @NotNull @QueryParam("level") Integer level);

    @POST
    @Path("/updateGeneralInformation")
    MaintenanceProcedure updateGeneralInformation(MaintenanceProcedure maintenanceProcedure);

    @GET
    @Path("/deleteById")
    MaintenanceProcedure deleteById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getGenericParts")
    List<GenericPart> getGenericParts();

    @POST
    @Path("addGenericPart")
    GenericPart addGenericPart(GenericPart genericPart);

    @POST
    @Path("updateGenericPart")
    GenericPart updateGenericPart(GenericPart genericPart);

    @GET
    @Path("deleteGenericPart")
    boolean deleteGenericPart(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/addMaintenanceProcedureGenericPart")
    MaintenanceProcedure addMaintenanceProcedureGenericPart(@NotNull @QueryParam("id") String id, MaintenanceProcedureGenericPart genericPart);

    @POST
    @Path("/updateMaintenanceProcedureGenericPart")
    MaintenanceProcedure updateMaintenanceProcedureGenericPart(@NotNull @QueryParam("id") String id, MaintenanceProcedureGenericPart genericPart);

    @POST
    @Path("/deleteMaintenanceProcedureGenericPart")
    MaintenanceProcedure deleteMaintenanceProcedureGenericPart(@NotNull @QueryParam("id") String id, MaintenanceProcedureGenericPart genericPart);

    @GET
    @Path("/getTestEquipmentSpecialTools")
    List<TestEquipmentSpecialTool> getTestEquipmentSpecialTools();

    @POST
    @Path("/createTestEquipmentSpecialTool")
    TestEquipmentSpecialTool createTestEquipmentSpecialTool(TestEquipmentSpecialTool testEquipmentSpecialTool);

    @POST
    @Path("/addMaintenanceProcedureCatalogPart")
    MaintenanceProcedure addMaintenanceProcedureCatalogPart(@NotNull @QueryParam("id") String id,
                                                            MaintenanceProcedureCatalogedPart mpCatalogPart);

    @POST
    @Path("/updateMaintenanceProcedureCatalogPart")
    MaintenanceProcedure updateMaintenanceProcedureCatalogPart(@NotNull @QueryParam("id") String id,
                                                               MaintenanceProcedureCatalogedPart mpCatalogPart);

    @POST
    @Path("/deleteMaintenanceProcedureCatalogPart")
    MaintenanceProcedure deleteMaintenanceProcedureCatalogPart(@NotNull @QueryParam("id") String id,
                                                               MaintenanceProcedureCatalogedPart mpCatalogPart);

    @POST
    @Path("/updateTestEquipmentSpecialTool")
    TestEquipmentSpecialTool updateTestEquipmentSpecialTool(TestEquipmentSpecialTool testEquipmentSpecialTool);

    @POST
    @Path("/deleteTestEquipmentSpecialToolById")
    void deleteTestEquipmentSpecialToolById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getMiscellaneousSupplies")
    List<MiscellaneousSupply> getMiscellaneousSupplies();

    @POST
    @Path("addMiscellaneousSupply")
    MiscellaneousSupply addMiscellaneousSupply(MiscellaneousSupply miscellaneousSupply);

    @POST
    @Path("updateMiscellaneousSupply")
    MiscellaneousSupply updateMiscellaneousSupply(MiscellaneousSupply miscellaneousSupply);

    @GET
    @Path("deleteMiscellaneousSupply")
    boolean deleteMiscellaneousSupply(@NotNull @QueryParam("id") String id);

    @GET
    @Path("getSpecialCharacters")
    List<SpecialCharacter> getSpecialCharacters();

    @POST
    @Path("/copyTasks")
    MaintenanceProcedure copyTasks(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("type") String type, @NotNull List<Task> tasks);

    @POST
    @Path("/copyCalibrationTasks")
    MaintenanceProcedure copyCalibrationTasks(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("type") String type, @NotNull List<CalibrationTask> calibrationTasks);

    @POST
    @Path("/addPreventiveMaintenanceTask")
    MaintenanceProcedure addPreventiveMaintenanceTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/updatePreventiveMaintenanceTask")
    MaintenanceProcedure updatePreventiveMaintenanceTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/deletePreventiveMaintenanceTask")
    MaintenanceProcedure deletePreventiveMaintenanceTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/addMaintenanceProcedureTestEquipmentSpecialTool")
    MaintenanceProcedure addMaintenanceProcedureTestEquipmentSpecialTool(@NotNull @QueryParam("id") String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool);

    @POST
    @Path("/updateMaintenanceProcedureTestEquipmentSpecialTool")
    MaintenanceProcedure updateMaintenanceProcedureTestEquipmentSpecialTool(@NotNull @QueryParam("id") String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool);

    @POST
    @Path("/deleteMaintenanceProcedureTestEquipmentSpecialTool")
    MaintenanceProcedure deleteMaintenanceProcedureTestEquipmentSpecialTool(@NotNull @QueryParam("id") String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool);

    @POST
    @Path("/createMaintenanceProcedureTestEquipmentSpecialTool")
    MaintenanceProcedure createMaintenanceProcedureTestEquipmentSpecialTool(@NotNull @QueryParam("id") String id, MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool);

    @POST
    @Path("/addMaintenanceProcedureMiscellaneousSupply")
    MaintenanceProcedure addMaintenanceProcedureMiscellaneousSupply(@NotNull @QueryParam("id") String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply);

    @POST
    @Path("/updateMaintenanceProcedureMiscellaneousSupply")
    MaintenanceProcedure updateMaintenanceProcedureMiscellaneousSupply(@NotNull @QueryParam("id") String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply);

    @POST
    @Path("/deleteMaintenanceProcedureMiscellaneousSupply")
    MaintenanceProcedure deleteMaintenanceProcedureMiscellaneousSupply(@NotNull @QueryParam("id") String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply);

    @POST
    @Path("/createMaintenanceProcedureMiscellaneousSupply")
    MaintenanceProcedure createMaintenanceProcedureMiscellaneousSupply(@NotNull @QueryParam("id") String id, MaintenanceProcedureMiscellaneousSupply miscellaneousSupply);

    @POST
    @Path("/addCalibrationTask")
    MaintenanceProcedure addCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask);

    @POST
    @Path("/updateCalibrationTask")
    MaintenanceProcedure updateCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask);

    @POST
    @Path("/deleteCalibrationTask")
    MaintenanceProcedure deleteCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask);

    @POST
    @Path("/addInspectionTask")
    MaintenanceProcedure addInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/updateInspectionTask")
    MaintenanceProcedure updateInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/deleteInspectionTask")
    MaintenanceProcedure deleteInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/addScheduledPartsReplacementTask")
    MaintenanceProcedure addScheduledPartsReplacementTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/updateScheduledPartsReplacementTask")
    MaintenanceProcedure updateScheduledPartsReplacementTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/deleteScheduledPartsReplacementTask")
    MaintenanceProcedure deleteScheduledPartsReplacementTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/addAcceptanceInspectionTask")
    MaintenanceProcedure addAcceptanceInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/updateAcceptanceInspectionTask")
    MaintenanceProcedure updateAcceptanceInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/deleteAcceptanceInspectionTask")
    MaintenanceProcedure deleteAcceptanceInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task);

    @POST
    @Path("/addAcceptanceCalibrationTask")
    MaintenanceProcedure addAcceptanceCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask);

    @POST
    @Path("/updateAcceptanceCalibrationTask")
    MaintenanceProcedure updateAcceptanceCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask);

    @POST
    @Path("/deleteAcceptanceCalibrationTask")
    MaintenanceProcedure deleteAcceptanceCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask);

    @POST
    @Path("/getSiteMaintenanceProcedures")
    SearchResult<MaintenanceProcedure> getSiteMaintenanceProcedures(SearchInput searchInput, @NotNull @QueryParam("currentNodeAncestry") String currentNodeAncestry, @NotNull @QueryParam("level") Integer level);

    @GET
    @Path("/getMaxUploadSize")
    Integer getMaxUploadSize();

    @POST
    @Path("/addAttachment")
    List<Attachment> addAttachment(@QueryParam("id") String id, Attachment attachment);

    @POST
    @Path("/saveAttachment")
    List<Attachment> saveAttachment(@QueryParam("id") String id, Attachment attachment);

    @GET
    @Path("/removeAttachment")
    List<Attachment> removeAttachment(@QueryParam("id") String id, @QueryParam("fileId") String fileId);
}