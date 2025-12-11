package logicole.gateway.services.maintenance;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.maintenance.plan.EMaintenanceIntervalType;
import logicole.common.datamodels.maintenance.plan.MaintenancePlan;
import logicole.common.datamodels.maintenance.procedure.CalibrationTask;
import logicole.common.datamodels.maintenance.procedure.CatalogedPart;
import logicole.common.datamodels.maintenance.procedure.GenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureCatalogedPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureGenericPart;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureMiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.MaintenanceProcedureTestEquipmentSpecialTool;
import logicole.common.datamodels.maintenance.procedure.MiscellaneousSupply;
import logicole.common.datamodels.maintenance.procedure.SpecialCharacter;
import logicole.common.datamodels.maintenance.procedure.Task;
import logicole.common.datamodels.maintenance.procedure.TestEquipmentSpecialTool;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.MultiPartFormUtil;
import logicole.gateway.rest.ExternalRestApi;
import org.apache.commons.io.IOUtils;
import org.jboss.resteasy.annotations.providers.multipart.PartType;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Api(tags = {"MaintenanceProcedure"})
@ApplicationScoped
@Path("/maintenanceProcedure")
public class MaintenanceProcedureRestApi extends ExternalRestApi<MaintenanceProcedureService> {
    @Inject
    private MultiPartFormUtil uploadUtil;

    @POST
    @Path("/createMaintenanceProcedureDraft")
    public MaintenanceProcedure createMaintenanceProcedureDraft(@NotNull MaintenanceProcedure maintenanceProcedure) {
        return service.createMaintenanceProcedureDraft(maintenanceProcedure);
    }

    @GET
    @Path("finalizeMaintenanceProcedureDraft")
    public MaintenanceProcedure finalizeMaintenanceProcedureDraft(@NotNull @QueryParam("id") String id) {
        return service.finalizeMaintenanceProcedureDraft(id);
    }

    @GET
    @Path("/cloneById")
    public MaintenanceProcedure cloneById(@NotNull @QueryParam("id") String id) {
        return service.cloneById(id);
    }

    @GET
    @Path("inactivateMaintenanceProcedure")
    public MaintenanceProcedure inactivateMaintenanceProcedure(@NotNull @QueryParam("id") String id) {
        return service.inactivateMaintenanceProcedure(id);
    }

    @GET
    @Path("/createDraftFromId")
    public MaintenanceProcedure createDraftFromId(@NotNull @QueryParam("id") String id) {
        return service.createDraftFromId(id);
    }

    @GET
    @Path("/findById")
    public MaintenanceProcedure findById(@NotNull @QueryParam("id") String id) {
        return service.findById(id);
    }

    @POST
    @Path("/saveMaintenanceProcedureHeaderInformation")
    public MaintenanceProcedure saveMaintenanceProcedureHeaderInformation(@NotNull MaintenanceProcedure maintenanceProcedure) {
        return service.saveMaintenanceProcedureHeaderInformation(maintenanceProcedure);
    }

    @GET
    @Path("/deleteById")
    public MaintenanceProcedure deleteById(@NotNull @QueryParam("id") String id) {
        return service.deleteById(id);
    }

    @POST
    @Path("/getMaintenanceProcedureSearchResults")
    public SearchResult<MaintenanceProcedure> getMaintenanceProcedureSearchResults(@NotNull SearchInput searchInput) {
        return service.getMaintenanceProcedureSearchResults(searchInput);
    }

    @POST
    @Path("/updateGeneralInformation")
    public MaintenanceProcedure updateGeneralInformation(@NotNull MaintenanceProcedure maintenanceProcedure) {
        return service.updateGeneralInformation(maintenanceProcedure);
    }

    @GET
    @Path("/getMaintenancePlansForMaintenanceProcedure")
    public List<MaintenancePlan> getMaintenancePlansForMaintenanceProcedure(@NotNull @QueryParam("id") String id) {
        return service.getMaintenancePlansForMaintenanceProcedure(id);
    }

    @POST
    @Path("/addMaintenanceProcedureGenericPart")
    public MaintenanceProcedure addMaintenanceProcedureGenericPart(@NotNull @QueryParam("id") String id, MaintenanceProcedureGenericPart genericPart) {
        return service.addMaintenanceProcedureGenericPart(id, genericPart);
    }

    @POST
    @Path("/updateMaintenanceProcedureGenericPart")
    public MaintenanceProcedure updateMaintenanceProcedureGenericPart(@NotNull @QueryParam("id") String id, MaintenanceProcedureGenericPart genericPart) {
        return service.updateMaintenanceProcedureGenericPart(id, genericPart);
    }

    @POST
    @Path("/deleteMaintenanceProcedureGenericPart")
    public MaintenanceProcedure deleteMaintenanceProcedureGenericPart(@NotNull @QueryParam("id") String id, MaintenanceProcedureGenericPart genericPart) {
        return service.deleteMaintenanceProcedureGenericPart(id, genericPart);
    }

    @POST
    @Path("/newMaintenanceProcedureGenericPart")
    public MaintenanceProcedure newMaintenanceProcedureGenericPart(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("quantity") int quantity, @NotNull @QueryParam("maintenanceIntervalType") String maintenanceIntervalType, GenericPart genericPart) {
        return service.newMaintenanceProcedureGenericPart(id, quantity, maintenanceIntervalType, genericPart);
    }

    @GET
    @Path("/getGenericParts")
    public List<GenericPart> getGenericParts() {
        return service.getGenericParts();
    }

    @GET
    @Path("/getCatalogParts")
    public List<CatalogedPart> getCatalogParts() {
        return service.getCatalogParts();
    }

    @POST
    @Path("/addMaintenanceProcedureCatalogPart")
    public MaintenanceProcedure addMaintenanceProcedureCatalogPart(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureCatalogedPart mpCatalogPart) {
        return service.addMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    @POST
    @Path("/updateMaintenanceProcedureCatalogPart")
    public MaintenanceProcedure updateMaintenanceProcedureCatalogPart(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureCatalogedPart mpCatalogPart) {
        return service.updateMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    @POST
    @Path("/deleteMaintenanceProcedureCatalogPart")
    public MaintenanceProcedure deleteMaintenanceProcedureCatalogPart(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureCatalogedPart mpCatalogPart) {
        return service.deleteMaintenanceProcedureCatalogPart(id, mpCatalogPart);
    }

    @POST
    @Path("/addGenericPart")
    public GenericPart addGenericPart(@NotNull GenericPart genericPart) {
        return service.addGenericPart(genericPart);
    }

    @POST
    @Path("/updateGenericPart")
    public GenericPart updateGenericPart(@NotNull GenericPart genericPart) {
        return service.updateGenericPart(genericPart);
    }

    @GET
    @Path("/deleteGenericPart")
    public boolean deleteGenericPart(@NotNull @QueryParam("id") String id) {
        return service.deleteGenericPart(id);
    }

    @GET
    @Path("/getTestEquipmentSpecialTools")
    public List<TestEquipmentSpecialTool> getTestEquipmentSpecialTools() {
        return service.getTestEquipmentSpecialTools();
    }

    @POST
    @Path("/createTestEquipmentSpecialTool")
    public TestEquipmentSpecialTool createTestEquipmentSpecialTool(@NotNull TestEquipmentSpecialTool testEquipmentSpecialTool) {
        return service.createTestEquipmentSpecialTool(testEquipmentSpecialTool);
    }

    @POST
    @Path("/updateTestEquipmentSpecialTool")
    public TestEquipmentSpecialTool updateTestEquipmentSpecialTool(@NotNull TestEquipmentSpecialTool testEquipmentSpecialTool) {
        return service.updateTestEquipmentSpecialTool(testEquipmentSpecialTool);
    }

    @POST
    @Path("/deleteTestEquipmentSpecialToolById")
    public void deleteTestEquipmentSpecialToolById(@NotNull @QueryParam("id") String id) {
        service.deleteTestEquipmentSpecialToolById(id);
    }

    @GET
    @Path("/getMaintenanceIntervalTypes")
    public List<EMaintenanceIntervalType> getMaintenanceIntervalTypes() {
        return service.getMaintenanceIntervalTypes();
    }

    @POST
    @Path("/copyTasks")
    public MaintenanceProcedure copyTasks(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("type") String type, @NotNull List<Task> tasks) {
        return service.copyTasks(id, type, tasks);
    }

    @POST
    @Path("/copyCalibrationTasks")
    public MaintenanceProcedure copyCalibrationTasks(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("type") String type, @NotNull List<CalibrationTask> calibrationTasks) {
        return service.copyCalibrationTasks(id, type, calibrationTasks);
    }

    @GET
    @Path("/getTaskTypeOptions")
    public List<String> getTaskTypeOptions() {
        return service.getTaskTypeOptions();
    }

    @POST
    @Path("/getSiteMaintenanceProcedures")
    public SearchResult<MaintenanceProcedure> getSiteMaintenanceProcedures(@NotNull SearchInput searchInput) {
        return service.getSiteMaintenanceProcedures(searchInput);
    }

    @GET
    @Path("/getMiscellaneousSupplies")
    public List<MiscellaneousSupply> getMiscellaneousSupplies() {
        return service.getMiscellaneousSupplies();
    }

    @POST
    @Path("/addMiscellaneousSupply")
    public MiscellaneousSupply addMiscellaneousSupply(@NotNull MiscellaneousSupply miscellaneousSupply) {
        return service.addMiscellaneousSupply(miscellaneousSupply);
    }

    @POST
    @Path("/updateMiscellaneousSupply")
    public MiscellaneousSupply updateMiscellaneousSupply(@NotNull MiscellaneousSupply miscellaneousSupply) {
        return service.updateMiscellaneousSupply(miscellaneousSupply);
    }

    @GET
    @Path("/deleteMiscellaneousSupply")
    public boolean deleteMiscellaneousSupply(@NotNull @QueryParam("id") String id) {
        return service.deleteMiscellaneousSupply(id);
    }

    @GET
    @Path("/getSpecialCharacters")
    public List<SpecialCharacter> getSpecialCharacters() {
        return service.getSpecialCharacters();
    }

    @POST
    @Path("/addPreventiveMaintenanceTask")
    public MaintenanceProcedure addPreventiveMaintenanceTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.addPreventiveMaintenanceTask(id, task);
    }

    @POST
    @Path("/updatePreventiveMaintenanceTask")
    public MaintenanceProcedure updatePreventiveMaintenanceTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.updatePreventiveMaintenanceTask(id, task);
    }

    @POST
    @Path("/deletePreventiveMaintenanceTask")
    public MaintenanceProcedure deletePreventiveMaintenanceTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.deletePreventiveMaintenanceTask(id, task);
    }

    @POST
    @Path("/addMaintenanceProcedureTestEquipmentSpecialTool")
    public MaintenanceProcedure addMaintenanceProcedureTestEquipmentSpecialTool(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        return service.addMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @POST
    @Path("/updateMaintenanceProcedureTestEquipmentSpecialTool")
    public MaintenanceProcedure updateMaintenanceProcedureTestEquipmentSpecialTool(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        return service.updateMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @POST
    @Path("/deleteMaintenanceProcedureTestEquipmentSpecialTool")
    public MaintenanceProcedure deleteMaintenanceProcedureTestEquipmentSpecialTool(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        return service.deleteMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @POST
    @Path("/createMaintenanceProcedureTestEquipmentSpecialTool")
    public MaintenanceProcedure createMaintenanceProcedureTestEquipmentSpecialTool(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureTestEquipmentSpecialTool testEquipmentSpecialTool) {
        return service.createMaintenanceProcedureTestEquipmentSpecialTool(id, testEquipmentSpecialTool);
    }

    @POST
    @Path("/addMaintenanceProcedureMiscellaneousSupply")
    public MaintenanceProcedure addMaintenanceProcedureMiscellaneousSupply(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        return service.addMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @POST
    @Path("/updateMaintenanceProcedureMiscellaneousSupply")
    public MaintenanceProcedure updateMaintenanceProcedureMiscellaneousSupply(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        return service.updateMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @POST
    @Path("/deleteMaintenanceProcedureMiscellaneousSupply")
    public MaintenanceProcedure deleteMaintenanceProcedureMiscellaneousSupply(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        return service.deleteMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @POST
    @Path("/createMaintenanceProcedureMiscellaneousSupply")
    public MaintenanceProcedure createMaintenanceProcedureMiscellaneousSupply(@NotNull @QueryParam("id") String id, @NotNull MaintenanceProcedureMiscellaneousSupply miscellaneousSupply) {
        return service.createMaintenanceProcedureMiscellaneousSupply(id, miscellaneousSupply);
    }

    @POST
    @Path("/addCalibrationTask")
    public MaintenanceProcedure addCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask) {
        return service.addCalibrationTask(id, calibrationTask);
    }

    @POST
    @Path("/updateCalibrationTask")
    public MaintenanceProcedure updateCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask) {
        return service.updateCalibrationTask(id, calibrationTask);
    }

    @POST
    @Path("/deleteCalibrationTask")
    public MaintenanceProcedure deleteCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask) {
        return service.deleteCalibrationTask(id, calibrationTask);
    }

    @POST
    @Path("/addInspectionTask")
    public MaintenanceProcedure addInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.addInspectionTask(id, task);
    }

    @POST
    @Path("/updateInspectionTask")
    public MaintenanceProcedure updateInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.updateInspectionTask(id, task);
    }

    @POST
    @Path("/deleteInspectionTask")
    public MaintenanceProcedure deleteInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.deleteInspectionTask(id, task);
    }

    @POST
    @Path("/addScheduledPartsReplacementTask")
    public MaintenanceProcedure addScheduledPartsReplacementTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.addScheduledPartsReplacementTask(id, task);
    }

    @POST
    @Path("/updateScheduledPartsReplacementTask")
    public MaintenanceProcedure updateScheduledPartsReplacementTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.updateScheduledPartsReplacementTask(id, task);
    }

    @POST
    @Path("/deleteScheduledPartsReplacementTask")
    public MaintenanceProcedure deleteScheduledPartsReplacementTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.deleteScheduledPartsReplacementTask(id, task);
    }

    @POST
    @Path("/addAcceptanceInspectionTask")
    public MaintenanceProcedure addAcceptanceInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.addAcceptanceInspectionTask(id, task);
    }

    @POST
    @Path("/updateAcceptanceInspectionTask")
    public MaintenanceProcedure updateAcceptanceInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.updateAcceptanceInspectionTask(id, task);
    }

    @POST
    @Path("/deleteAcceptanceInspectionTask")
    public MaintenanceProcedure deleteAcceptanceInspectionTask(@NotNull @QueryParam("id") String id, @NotNull Task task) {
        return service.deleteAcceptanceInspectionTask(id, task);
    }

    @POST
    @Path("/addAcceptanceCalibrationTask")
    public MaintenanceProcedure addAcceptanceCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask) {
        return service.addAcceptanceCalibrationTask(id, calibrationTask);
    }

    @POST
    @Path("/updateAcceptanceCalibrationTask")
    public MaintenanceProcedure updateAcceptanceCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask) {
        return service.updateAcceptanceCalibrationTask(id, calibrationTask);
    }

    @POST
    @Path("/deleteAcceptanceCalibrationTask")
    public MaintenanceProcedure deleteAcceptanceCalibrationTask(@NotNull @QueryParam("id") String id, @NotNull CalibrationTask calibrationTask) {
        return service.deleteAcceptanceCalibrationTask(id, calibrationTask);
    }

    @GET
    @Path("/promoteMaintenanceProcedureToAgencyLevel")
    public MaintenanceProcedure promoteMaintenanceProcedureToAgencyLevel(@NotNull @QueryParam("id") String id) {
        return service.promoteMaintenanceProcedureToAgencyLevel(id);
    }

    @POST
    @Path("/uploadFile")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Upload a file")
    @ApiImplicitParams(
            {
                    @ApiImplicitParam(value = "Select a file to upload",
                            dataType = "java.io.File", name = "file",
                            paramType = "formData", required = true)
            })
    public FileManager uploadFile(
            @ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form) {
        InputStream inputStream;
        byte[] content;
        InputPart inputPart = uploadUtil.getInputPart(form, "file");
        String uploadedFileName = uploadUtil.getFileName(inputPart.getHeaders());

        try {
            inputStream = inputPart.getBody(InputStream.class, null);
            content = IOUtils.toByteArray(inputStream);
        } catch (IOException ioe) {
            throw new FatalProcessingException(
                    "Was not able to extract file from request " + uploadedFileName);
        }

        Integer maxUploadSize = service.getMaxUploadSize();

        if (content.length > maxUploadSize) {
            throw new FatalProcessingException(
                    "Uploaded file size exceeds server max POST Size value  of " + maxUploadSize
                            + " bytes");
        }

        return service.uploadFile(content, uploadedFileName);
    }

    @GET
    @Path("/getMaxUploadSize")
    public Integer getMaxUploadSize() {
        return service.getMaxUploadSize();
    }

    @POST
    @Path("/addAttachment")
    public List<Attachment> addAttachment(@QueryParam("id") String id, Attachment attachment) {
        return service.addAttachment(id, attachment);
    }

    @POST
    @Path("/saveAttachment")
    public List<Attachment> saveAttachment(@QueryParam("id") String id, Attachment attachment) {
        return service.saveAttachment(id, attachment);
    }

    @GET
    @Path("/removeAttachment")
    public List<Attachment> removeAttachment(@QueryParam("id") String id, @QueryParam("fileId") String fileId)
            throws IOException {
        return service.removeAttachment(id, fileId);
    }
}
