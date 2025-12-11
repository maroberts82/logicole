package logicole.gateway.services.realpropertyproject;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Journal;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.AssetSummary;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.realproperty.RealPropertyFundingNodeSummary;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCodeRef;
import logicole.common.datamodels.realpropertyproject.*;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementLevelProcess;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementReview;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementReviewSummary;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementWorkflowActionInput;
import logicole.common.datamodels.realpropertysection.Section;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.realpropertysection.SectionSummary;
import logicole.common.datamodels.report.ExportFileInfo;
import logicole.common.datamodels.space.AssociatedRecordsWithRoom;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorPlanLegendEntry;
import logicole.common.datamodels.space.GraphicalSearchRecord;
import logicole.common.datamodels.space.RoomMetadata;
import logicole.common.datamodels.space.RoomRelatedRecordCounts;
import logicole.common.datamodels.space.RoomSummary;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.Zone;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.space.lookupdata.FloorPlanLayer;
import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowStepSummary;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.MultiPartFormUtil;
import logicole.gateway.rest.ExternalRestApi;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.jboss.resteasy.annotations.providers.multipart.PartType;
import org.jboss.resteasy.plugins.providers.multipart.InputPart;
import org.jboss.resteasy.plugins.providers.multipart.MultipartFormDataInput;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Api(tags = {"RealPropertyProject"})
@ApplicationScoped
@Path("/requirement")
public class RequirementRestApi extends ExternalRestApi<RequirementService> {

    @Inject
    private MultiPartFormUtil uploadUtil;

    @GET
    @Path("getCurrentRequirementLevelProcess")
    public RequirementLevelProcess getCurrentRequirementLevelProcess(@QueryParam("requirementId") String requirementId) {
        return service.getCurrentRequirementLevelProcess(requirementId);
    }

    @GET
    @Path("addToWorkflow")
    public Requirement addToWorkflow(@QueryParam("requirementId") String requirementId) {
        return service.addToWorkflow(requirementId);
    }

    @POST
    @Path("buildWorkflowStepSummary")
    public List<WorkflowStepSummary> buildWorkflowStepSummary(Requirement requirement) {
        return service.buildWorkflowStepSummary(requirement);
    }

    @GET
    @Path("getReviewStatusList")
    public List<RequirementReviewSummary> getReviewStatusList(@QueryParam("requirementId") String requirementId) {
        return service.getReviewStatusList(requirementId);
    }

    @GET
    @Path("getReviews")
    public List<RequirementReview> getReviews(@QueryParam("requirementId") String requirementId) {
        return service.getReviews(requirementId);
    }

    @GET
    @Path("addReview")
    public RequirementReview addReview(@QueryParam("requirementId") String requirementId) {
        return service.addReview(requirementId);
    }

    @GET
    @Path("removeReview")
    public List<RequirementReview> removeReview(@QueryParam("requirementId") String requirementId,
                                                @QueryParam("reviewId") String reviewId) {
        return service.removeReview(requirementId, reviewId);
    }

    @GET
    @Path("skipReview")
    public RequirementReview skipReview(@QueryParam("requirementId") String requirementId,
                                        @QueryParam("reviewId") String reviewId,
                                        @QueryParam("isSkipped") boolean isSkipped) {
        return service.skipReview(requirementId, reviewId, isSkipped);
    }

    @GET
    @Path("getReviewSubmitOptions")
    public List<String> getReviewSubmitOptions(@QueryParam("requirementId") String requirementId, @QueryParam("reviewId") String reviewId) {
        return service.getReviewSubmitOptions(requirementId, reviewId);
    }

    @POST
    @Path("submitReviewResult")
    public RequirementReview submitReviewResult(@QueryParam("requirementId") String requirementId, RequirementReview review) {
        return service.submitReviewResult(requirementId, review);
    }

    @POST
    @Path("submitReviewStatus")
    public RequirementReview submitReviewStatus(@QueryParam("requirementId") String requirementId, RequirementReview review) {
        return service.submitReviewStatus(requirementId, review);
    }

    @GET
    @Path("submitWorkflow")
    public Requirement startWorkflow(@QueryParam("requirementId") String requirementId) {
        return service.submitWorkflow(requirementId);
    }

    @POST
    @Path("cancelWorkflow")
    public Requirement cancelWorkflow(RequirementWorkflowActionInput workflowActionInput) {
        return service.cancelWorkflow(workflowActionInput);
    }

    @GET
    @Path("approveWorkflow")
    public Requirement approveWorkflow(@QueryParam("requirementId") String requirementId) {
        return service.approveWorkflow(requirementId);
    }

    @GET
    @Path("higherApprovalWorkflow")
    public Requirement higherApprovalWorkflow(@QueryParam("requirementId") String requirementId) {
        return service.higherApprovalWorkflow(requirementId);
    }

    @POST
    @Path("denyWorkflow")
    public Requirement denyWorkflow(RequirementWorkflowActionInput workflowActionInput) {
        return service.denyWorkflow(workflowActionInput);
    }

    @GET
    @Path("holdWorkflow")
    public Requirement holdWorkflow(@QueryParam("requirementId") String requirementId) {
        return service.holdWorkflow(requirementId);
    }

    @GET
    @Path("resumeWorkflow")
    public Requirement resumeWorkflow(@QueryParam("requirementId") String requirementId) {
        return service.resumeWorkflow(requirementId);
    }

    @GET
    @Path("retractWorkflow")
    public Requirement retractWorkflow(@QueryParam("requirementId") String requirementId) {
        return service.retractWorkflow(requirementId);
    }

    @POST
    @Path("reworkWorkflow")
    public Requirement reworkWorkflow(RequirementWorkflowActionInput workflowActionInput) {
        return service.reworkWorkflow(workflowActionInput);
    }

    @GET
    @Path("acceptWorkflow")
    public Requirement acceptWorkflow(@QueryParam("requirementId") String requirementId) {
        return service.acceptWorkflow(requirementId);
    }

    @GET
    @Path("rejectWorkflow")
    public Requirement rejectWorkflow(@QueryParam("requirementId") String requirementId) {
        return service.rejectWorkflow(requirementId);
    }

    @POST
    @Path("executeReqWorkflowAction")
    public Requirement executeReqWorkflowAction(RequirementWorkflowActionInput actionInput) {
    	return service.executeReqWorkflowAction(actionInput);
    }
    
    @GET
    @Path("getActions")
    public List<WorkflowAction> getActions(@QueryParam("requirementId") String requirementId) {
        return service.getActions(requirementId);
    }

    @POST
    @Path("/generate1391")
    public Response generate1391(@QueryParam("requirementId") String requirementId, @QueryParam("facilityId") String facilityId) {
        ExportFileInfo destFileInfo = service.generate1391(requirementId, facilityId);
        Response.ResponseBuilder response;

        if (destFileInfo != null) {
            response = Response.ok()
                    .header("Content-Disposition", "attachment; filename=" + destFileInfo.exportFileName)
                    .header("Content-Length", destFileInfo.contentSize)
                    .header("Content-Encoding", StandardCharsets.UTF_8)
                    .header("Access-Control-Expose-Headers", "Content-Disposition,Content-Type")
                    .header("Content-Type", destFileInfo.contentType);
            response.entity(ArrayUtils.toPrimitive(destFileInfo.fileContent));
        } else {
            response = Response.status(Response.Status.NOT_FOUND);
        }

        return response.build();
    }

    @GET
    @Path("/getRequirementProgramFiscalYears")
    public List<String> getRequirementProgramFiscalYears() {
        return service.getRequirementProgramFiscalYears();
    }

    @GET
    @Path("/getUnfundedRequirementsByProgramFiscalYear")
    public RequirementPrioritizationActionInfo getUnfundedRequirementsByProgramFiscalYear(@QueryParam("programFiscalYear") String programFiscalYear) {
        return service.getUnfundedRequirementsByProgramFiscalYear(programFiscalYear);
    }

    @POST
    @Path("/saveRequirementPrioritization")
    public RequirementPrioritizationActionInfo saveRequirementPrioritization(RequirementPrioritizationActionInfo requirementPrioritizationActionInfo) {
        return service.saveRequirementPrioritization(requirementPrioritizationActionInfo);
    }

    @GET
    @Path("/getAllRequirements")
    public List<Requirement> getAllRequirements() {
        return service.getAllRequirements();
    }

    @GET
    @Path("/getRequirementsByFacilityId")
    public List<Requirement> getRequirementsByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getRequirementsByFacilityId(facilityId);
    }

    @GET
    @Path("/getRpeAssetsByFacilityId")
    public List<AssetSummary> getRpeAssetsByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getRpeAssetsByFacilityId(facilityId);
    }

    @POST
    @Path("/getRequirementsList")
    public List<Requirement> getRequirementsList(List<RequirementSummary> list) {
        return service.getRequirementsList(list);
    }

    @GET
    @Path("/getRequirementPackagesByPackageId")
    public List<RequirementsPackage> getRequirementPackagesByPackageId(@QueryParam("requirementId") String requirementId) {
        return service.getRequirementPackagesByPackageId(requirementId);
    }

    @GET
    @Path("/getAssocFacilityRefsForPackage")
    public List<FacilityRef> getAssocFacilityRefsForPackage(@QueryParam("packageId") String packageId) {
        return service.getAssocFacilityRefsForPackage(packageId);
    }

    @GET
    @Path("/getAvailableRequirementsToPackage")
    public List<RequirementsPackage> getAvailableRequirementsToPackage(@QueryParam("requirementId") String requirementId) {
        return service.getAvailableRequirementsToPackage(requirementId);
    }

    @GET
    @Path("/getRequirementById")
    public Requirement getRequirementById(@QueryParam("id") String id) {
        return service.getRequirementById(id);
    }

    @POST
    @Path("/getAssetsByIds")
    public List<AssetSummary> getAssetsByIds(List<AssetRef> assetList) {
        return service.getAssetsByIds(assetList);
    }

    @POST
    @Path("/getAvailableRequirementsForProject")
    public List<RequirementSummary> getAvailableRequirementsForProject(RealPropertyProject project) {
        return service.getAvailableRequirementsForProject(project);
    }

    @GET
    @Path("/getRequirementsSummaryByFacilityId")
    public List<RequirementSummary> getRequirementsSummaryByFacilityId(@QueryParam("facilityId") String facilityId, @QueryParam("selectedStatus") String selectedStatus) {
        return service.getRequirementsSummaryByFacilityId(facilityId, selectedStatus);
    }

    @POST
    @Path("/createRequirement")
    public Requirement createRequirement(Requirement requirement,
                                         @DefaultValue("true") @QueryParam("startWorkflow") boolean startWorkflow) {
        return service.createRequirement(requirement, startWorkflow);
    }

    @POST
    @Path("/updateRequirementHeader")
    public Requirement updateRequirementHeader(RequirementHeader requirementHeader) {
        return service.updateRequirementHeader(requirementHeader);
    }

    @POST
    @Path("/updateRequirementDescription")
    public Requirement updateRequirementDescription(RequirementDescription requirementDescription) {
        return service.updateRequirementDescription(requirementDescription);
    }

    @POST
    @Path("/updateRequirementRequest")
    public Requirement updateRequirementRequest(RequirementRequest requirementRequest) {
        return service.updateRequirementRequest(requirementRequest);
    }

    @POST
    @Path("/updateRequirementJustification")
    public Requirement updateRequirementJustification(RequirementJustification requirementJustification) {
        return service.updateRequirementJustification(requirementJustification);
    }

    @POST
    @Path("/updateRequirementClassification")
    public Requirement updateRequirementClassification(RequirementClassification requirementClassification) {
        return service.updateRequirementClassification(requirementClassification);
    }

    @POST
    @Path("/updateRequirementProgram")
    public Requirement updateRequirementProgram(RequirementProgram requirementProgram) {
        return service.updateRequirementProgram(requirementProgram);
    }

    @POST
    @Path("/updateRequirementArea")
    public Requirement updateRequirementArea(RequirementArea area) {
        return service.updateRequirementArea(area);
    }

    @POST
    @Path("/updateRequirementAudit")
    public Requirement updateRequirementAudit(RequirementAudit requirementAudit) {
        return service.updateRequirementAudit(requirementAudit);
    }

    @POST
    @Path("/updateRequirementAdditional")
    public Requirement updateRequirementAdditional(RequirementAdditional requirementAdditional) {
        return service.updateRequirementAdditional(requirementAdditional);
    }

    @POST
    @Path("/updateRequirementAnalysis")
    public Requirement updateRequirementAnalysis(RequirementAnalysis requirementAnalysis) {
        return service.updateRequirementAnalysis(requirementAnalysis);
    }

    @POST
    @Path("/updateImpactNotProvided")
    public Requirement updateImpactNotProvided(@QueryParam("id") String id, String impactNotProvided) {
        return service.updateImpactNotProvided(id, impactNotProvided);
    }

    @POST
    @Path("/updateCurrentSituation")
    public Requirement updateCurrentSituation(@QueryParam("id") String id, String currentSituation) {
        return service.updateCurrentSituation(id, currentSituation);
    }

    @POST
    @Path("/updateRequirementExplanation")
    public Requirement updateRequirementExplanation(@QueryParam("id") String id, String requirementExplanation) {
        return service.updateRequirementExplanation(id, requirementExplanation);
    }

    @POST
    @Path("/updateHazmatInfo")
    public Requirement updateHazmatInfo(@QueryParam("id") String id, String hazmatInfo) {
        return service.updateHazmatInfo(id, hazmatInfo);
    }

    @POST
    @Path("/updateProjectExplanation")
    public Requirement updateProjectExplanation(@QueryParam("id") String id, String projectExplanation) {
        return service.updateProjectExplanation(id, projectExplanation);
    }

    @POST
    @Path("/updateEconomicAnalysis")
    public Requirement updateEconomicAnalysis(@QueryParam("id") String id, String economicAnalysis) {
        return service.updateEconomicAnalysis(id, economicAnalysis);
    }

    @POST
    @Path("/updatePhasingSummary")
    public Requirement updatePhasingSummary(@QueryParam("id") String id, String phasingSummary) {
        return service.updatePhasingSummary(id, phasingSummary);
    }

    @POST
    @Path("/updateOtherProposedProjects")
    public Requirement updateOtherProposedProjects(@QueryParam("id") String id, String otherProposedProjects) {
        return service.updateOtherProposedProjects(id, otherProposedProjects);
    }

    @POST
    @Path("/updatePackageRequirements")
    public Requirement updatePackageRequirements(@NotNull @QueryParam("id") String id, List<RequirementRef> selectedRequirements) {
        return service.updatePackageRequirements(id, selectedRequirements);
    }

    @POST
    @Path("/updateRequirementAssets")
    public Requirement updateRequirementAssets(@NotNull @QueryParam("id") String id, List<AssetRef> requirementAssets) {
        return service.updateRequirementAssets(id, requirementAssets);
    }

    @POST
    @Path("/updateRequirementSections")
    public Requirement updateRequirementSections(@NotNull @QueryParam("id") String id, List<SectionRef> sectionRefList) {
        return service.updateRequirementSections(id, sectionRefList);
    }

    @POST
    @Path("/updateRequirementRooms")
    public Requirement updateRequirementRooms(@NotNull @QueryParam("id") String id, List<SpaceRef> requirementRooms) {
        return service.updateRequirementRooms(id, requirementRooms);
    }

    @POST
    @Path("/updateRequirementZones")
    public Requirement updateRequirementZones(@NotNull @QueryParam("id") String id, List<ZoneRef> requirementZones) {
        return service.updateRequirementZones(id, requirementZones);
    }

    @POST
    @Path("/uploadFile")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Upload a file")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "Select a file to upload",
                    dataType = "java.io.File", name = "file",
                    paramType = "formData", required = true)
    })
    public FileManager uploadFile(@ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form) {
        byte[] content;
        InputPart inputPart = uploadUtil.getInputPart(form, "file");
        String uploadedFileName = uploadUtil.getFileName(inputPart.getHeaders());

        try {
            InputStream inputStream = inputPart.getBody(InputStream.class, null);
            content = IOUtils.toByteArray(inputStream);
        } catch (IOException ioe) {
            throw new ApplicationException("Unable to upload file " + uploadedFileName);
        }
        Integer maxUploadSize = service.getMaxRequirementAttachmentSize();
        if (content.length > maxUploadSize) {
            throw new ApplicationException("File size exceeds max size of " + maxUploadSize + " bytes");
        }

        return service.uploadFile(content, uploadedFileName);
    }

    @POST
    @Path("/uploadFileWithCustomValues")
    @PartType("form")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @ApiOperation(value = "Upload a file with custom uploadedByUserId and uploadedDateTime. Example dateTime format: Sat Jun 14 2019 03:55:07")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "Select a file to upload",
                    dataType = "java.io.File", name = "file",
                    paramType = "formData", required = true)
    })
    public FileManager uploadFileWithCustomValues(@ApiParam(name = "body", hidden = true, required = true) MultipartFormDataInput form,
                                                  @QueryParam("uploadedByUserId") String uploadedByUserId,
                                                  @QueryParam("uploadedDateTime") Date uploadedDateTime) {
        byte[] content;
        InputPart inputPart = uploadUtil.getInputPart(form, "file");
        String uploadedFileName = uploadUtil.getFileName(inputPart.getHeaders());

        try {
            InputStream inputStream = inputPart.getBody(InputStream.class, null);
            content = IOUtils.toByteArray(inputStream);
        } catch (IOException ioe) {
            throw new ApplicationException("Unable to upload file " + uploadedFileName);
        }
        Integer maxUploadSize = service.getMaxRequirementAttachmentSize();
        if (content.length > maxUploadSize) {
            throw new ApplicationException("File size exceeds max size of " + maxUploadSize + " bytes");
        }

        return service.uploadFileWithCustomValues(content, uploadedFileName, uploadedByUserId, uploadedDateTime);
    }

    @POST
    @Path("/saveRequirementAttachment")
    public Attachment saveRequirementAttachment(@QueryParam("requirementId") String requirementId, Attachment attachmentToSave) {
        return service.saveRequirementAttachment(requirementId, attachmentToSave);
    }

    @GET
    @Path("/removeRequirementAttachment")
    public boolean removeRequirementAttachment(@QueryParam("requirementId") String requirementId, @QueryParam("fileId") String fileId) {
        return service.removeRequirementAttachment(requirementId, fileId);
    }

    @GET
    @Path("/getMaxRequirementAttachmentSize")
    public Integer getMaxRequirementAttachmentSize() {
        return service.getMaxRequirementAttachmentSize();
    }

    @POST
    @Path("/updateEstimateHeader")
    public Requirement updateEstimateHeader(RequirementEstimateHeader estimateHeader) {
        return service.updateEstimateHeader(estimateHeader);
    }

    @POST
    @Path("/updateCostEstimates")
    public Requirement updateCostEstimates(RequirementEstimateCost requirement) {
        return service.updateCostEstimates(requirement);
    }

    @POST
    @Path("/updateOverhead")
    public Requirement updateOverhead(@QueryParam("id") String id, List<RequirementOverhead> overheadList) {
        return service.updateOverhead(id, overheadList);
    }

    @POST
    @Path("/updateValidation")
    public Requirement updateValidation(@QueryParam("id") String id, RequirementValidation requirementValidation) {
        return service.updateValidation(id, requirementValidation);
    }

    @POST
    @Path("/getRequirementSearchResults")
    public SearchResult<RequirementSummary> getRequirementSearchResults(SearchInput searchInput) {
        return service.getRequirementSearchResults(searchInput);
    }

    @POST
    @Path("/getRequirementSearchResultsByRoomId")
    public SearchResult<RequirementSummary> getRequirementSearchResultsByRoomId(@QueryParam("roomId") String roomId, SearchInput searchInput) {
        return service.getRequirementSearchResultsByRoomId(roomId, searchInput);
    }

    @GET
    @Path("/getRequirementsByEquipmentId")
    public List<Requirement> getRequirementsByEquipmentId(@QueryParam("equipmentId") String equipmentId) {
        return service.getRequirementsByEquipmentId(equipmentId);
    }

    @GET
    @Path("/getRequirementsByRoomId")
    public List<Requirement> getRequirementsByRoomId(@QueryParam("roomId") String roomId) {
        return service.getRequirementsByRoomId(roomId);
    }

    @POST
    @Path("/getRequirementsByRoomIds")
    public List<AssociatedRecordsWithRoom<Requirement>> getRequirementsByRoomIds(List<String> roomIds) {
        return service.getRequirementsByRoomIds(roomIds);
    }

    @GET
    @Path("/getRequirementCountInSpace")
    public long getRequirementCountInSpace(@QueryParam("spaceId") String spaceId, @QueryParam("spaceIdentifier") String spaceIdentifier) {
        return service.getRequirementCountInSpace(spaceId, spaceIdentifier);
    }

    @GET
    @Path("/getRequirementSummariesByEquipmentId")
    public List<RequirementSummary> getRequirementSummariesByEquipmentId(@QueryParam("equipmentId") String equipmentId) {
        return service.getRequirementSummariesByEquipmentId(equipmentId);
    }

    @GET
    @Path("/getRequirementSummariesByRoomId")
    public List<RequirementSummary> getRequirementSummariesByRoomId(@QueryParam("roomId") String roomId) {
        return service.getRequirementSummariesByRoomId(roomId);
    }

    @GET
    @Path("/getRequirementSummaryById")
    public RequirementSummary getRequirementSummaryById(@QueryParam("id") String id) {
        return service.getRequirementSummaryById(id);
    }

    @POST
    @Path("/generateDaForm4283Form")
    public List<DaForm4283Form> generateDaForm4283Form(List<String> requirementIds) {
        return service.generateDaForm4283Form(requirementIds);
    }

    @POST
    @Path("/generateDdForm1391Form")
    public List<DdForm1391Form> generateDdForm1391Form(List<String> requirementIds) {
        return service.generateDdForm1391Form(requirementIds);
    }

    @GET
    @Path("/deletePackage")
    public boolean deletePackage(@QueryParam("requirementId") String requirementId) {
        return service.deletePackage(requirementId);
    }

    @GET
    @Path("/deleteRequirement")
    public boolean deleteRequirement(@QueryParam("id") String requirementId) {
        return service.deleteRequirement(requirementId);
    }

    @GET
    @Path("/getAllCustomFieldValues")
    public List<CustomFieldValue> getAllCustomFieldValues(@QueryParam("id") String id) {
        return service.getAllCustomFieldValues(id);
    }

    @POST
    @Path("/saveCustomFieldValues")
    public List<CustomFieldValue> saveCustomFieldValues(@QueryParam("id") String id, List<CustomFieldValue> customFieldValues) {
        return service.saveCustomFieldValues(id, customFieldValues);
    }

    @GET
    @Path("/createRequirementFromAsset")
    public Requirement createRequirementFromAsset(@QueryParam("assetId") String assetId) {
        return service.createRequirementFromAsset(assetId);
    }

    @POST
    @Path("/updateAssociatedProject")
    public Requirement updateAssociatedProject(@QueryParam("requirementId") String requirementId, RealPropertyProjectRef projectRef) {
        return service.updateAssociatedProject(requirementId, projectRef);
    }

    @GET
    @Path("/createProjectFromRequirement")
    public RealPropertyProject createProjectFromRequirement(@QueryParam("requirementId") String requirementId) {
        return service.createProjectFromRequirement(requirementId);
    }

    @GET
    @Path("/createProjectFromPackage")
    public RealPropertyProject createProjectFromPackage(@QueryParam("packageId") String packageId) {
        return service.createProjectFromPackage(packageId);
    }

    @GET
    @Path("/createWorkOrderFromRequirement")
    public WorkOrder createWorkOrderFromRequirement(@NotNull @QueryParam("requirementId") String requirementId) {
        return service.createWorkOrderFromRequirement(requirementId);
    }


    @GET
    @Path("/getRpeAssetsByRequirementId")
    public List<AssetSummary> getRpeAssetsByRequirementId(@QueryParam("requirementId") String requirementId) {
        return service.getRpeAssetsByRequirementId(requirementId);
    }

    @GET
    @Path("/getRoomSummariesByRequirementId")
    public List<RoomSummary> getRoomSummariesByRequirementId(@QueryParam("requirementId") String requirementId) {
        return service.getRoomSummariesByRequirementId(requirementId);
    }

    @GET
    @Path("/getZonesByRequirementId")
    public List<Zone> getZonesByRequirementId(@QueryParam("requirementId") String requirementId) {
        return service.getZonesByRequirementId(requirementId);
    }

    @GET
    @Path("/getSectionById")
    public Section getSectionById(@QueryParam("sectionId") String sectionId) {
        return service.getSectionById(sectionId);
    }

    @POST
    @Path("/getSectionsByIds")
    public List<Section> getSectionsByIds(List<SectionRef> sectionRefList) {
        return service.getSectionsByIds(sectionRefList);
    }

    @POST
    @Path("/getSectionSummariesByFacilityIds")
    public List<SectionSummary> getSectionSummariesByFacilityIds(List<String> facilityIds) {
        return service.getSectionSummariesByFacilityIds(facilityIds);
    }

    @GET
    @Path("/getRequirementsBySectionId")
    public List<Requirement> getRequirementsBySectionId(@QueryParam("sectionId") String sectionId) {
        return service.getRequirementsBySectionId(sectionId);
    }

    @GET
    @Path("/getRequirementJournals")
    public List<Journal> getRequirementJournals(@QueryParam("requirementId") String requirementId) {
        return service.getRequirementJournals(requirementId);
    }

    @POST
    @Path("/saveRequirementJournal")
    public Requirement saveRequirementJournal(@QueryParam("requirementId") String requirementId, Journal journal) {
        return service.saveRequirementJournal(requirementId, journal);
    }

    @GET
    @Path("/deleteRequirementJournal")
    public Requirement deleteRequirementJournal(@QueryParam("requirementId") String requirementId, @QueryParam("journalId") String journalId) {
        return service.deleteRequirementJournal(requirementId, journalId);
    }

    @GET
    @Path("/updateRequirementActive")
    public Requirement updateRequirementActive(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("isActive") boolean isActive, @NotNull @QueryParam("cascade") boolean cascade) {
        return service.updateRequirementActive(id, isActive, cascade);
    }

    @POST
    @Path("/bulkUpdateRequirementsActive")
    public BulkUpdateResult bulkUpdateRequirementsActive(@NotNull @QueryParam("isActive") boolean isActive, @NotNull @QueryParam("cascade") boolean cascade, List<String> ids) {
        return service.bulkUpdateRequirementsActive(ids, isActive, cascade);
    }

    @POST
    @Path("/addComment")
    public List<RequirementComment> addComment(@NotNull @QueryParam("requirementId") String requirementId, RequirementComment comment) {
        return service.addComment(requirementId, comment);
    }

    @POST
    @Path("/saveComment")
    public List<RequirementComment> saveComment(@NotNull @QueryParam("requirementId") String requirementId, RequirementComment comment) {
        return service.saveComment(requirementId, comment);
    }

    @POST
    @Path("/removeComment")
    public List<RequirementComment> removeComment(@NotNull @QueryParam("requirementId") String requirementId, RequirementComment comment) {
        return service.removeComment(requirementId, comment);
    }

    @GET
    @Path("/getRequirementDashboardStats")
    public RequirementDashboardInfo getRequirementDashboardStats() {
        return service.getRequirementDashboardStats();
    }

    @GET
    @Path("/getRequirementsByJournalActionInfo")
    public List<RequirementJournalActionInfo> getRequirementsByJournalActionInfo() {
        return service.getRequirementsByJournalActionInfo();
    }

    @GET
    @Path("/getRequirementsByRequestActionInfo")
    public List<RequirementRequestActionInfo> getRequirementsByRequestActionInfo() {
        return service.getRequirementsByRequestActionInfo();
    }

    @GET
    @Path("/getDrawingLegend")
    public List<FloorPlanLegendEntry> getDrawingLegend(@QueryParam("floorId") String floorId, @QueryParam("legendType") String legendType) {
        return service.getDrawingLegend(floorId, legendType);
    }

    @GET
    @Path("/getFloorPlanLayers")
    public List<FloorPlanLayer> getFloorPlanLayers() {
        return service.getFloorPlanLayers();
    }

    @POST
    @Path("/getGraphicalSearchRecordsByRoomIds")
    public List<GraphicalSearchRecord> getGraphicalSearchRecordsByRoomIds(List<String> roomIds) {
        return service.getGraphicalSearchRecordsByRoomIds(roomIds);
    }

    @GET
    @Path("/getFloorById")
    public Floor getFloorById(@QueryParam("id") String id) {
        return service.getFloorById(id);
    }

    @GET
    @Path("/getRoomMetadataByRoomNumber")
    public RoomMetadata getRoomMetadataByRoomNumber(@QueryParam("facilityId") String facilityId, @QueryParam("identifier") String identifier) {
        return service.getRoomMetadataByRoomNumber(facilityId, identifier);
    }

    @GET
    @Path("/getRelatedRecordCountsByRoomNumber")
    public RoomRelatedRecordCounts getRelatedRecordCountsByRoomNumber(@QueryParam("facilityId") String facilityId, @QueryParam("identifier") String identifier) {
        return service.getRelatedRecordCountsByRoomNumber(facilityId, identifier);
    }

    @GET
    @Path("/getDocumentTypes")
    public List<String> getDocumentTypes() {
        return service.getDocumentTypes();
    }

    @GET
    @Path("/populatePackageChildren")
    public Requirement populatePackageChildren(@NotNull @QueryParam("requirementId") String requirementId) {
        return service.populatePackageChildren(requirementId);
    }

    @POST
    @Path("/addLegacyWorkflowHistory")
    public Requirement addLegacyWorkflowHistory(@NotNull @QueryParam("requirementId") String requirementId,
                                                RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        return service.addLegacyWorkflowHistory(requirementId, legacyWorkflowHistory);
    }

    @POST
    @Path("/addReplaceLegacyWorkflowHistories")
    public Requirement addReplaceLegacyWorkflowHistories(@NotNull @QueryParam("requirementId") String requirementId,
                                                         List<RequirementLegacyWorkflowHistory> legacyWorkflowHistories) {
        return service.addReplaceLegacyWorkflowHistories(requirementId, legacyWorkflowHistories);
    }

    @POST
    @Path("/removeLegacyWorkflowHistory")
    public Requirement removeLegacyWorkflowHistory(@NotNull @QueryParam("requirementId") String requirementId,
                                                   RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        return service.removeLegacyWorkflowHistory(requirementId, legacyWorkflowHistory);
    }

    @GET
    @Path("/removeAllLegacyWorkflowHistories")
    public Requirement removeAllLegacyWorkflowHistories(@NotNull @QueryParam("requirementId") String requirementId) {
        return service.removeAllLegacyWorkflowHistories(requirementId);
    }

    @GET
    @Path("/buildWorkflowFromLegacyWorkflowHistories")
    public Requirement buildWorkflowFromLegacyWorkflowHistories(@NotNull @QueryParam("requirementId") String requirementId) {
        return service.buildWorkflowFromLegacyWorkflowHistories(requirementId);
    }

    @GET
    @Path("/removeAssociatedWorkOrder")
    public void removeAssociatedWorkOrder(@NotNull @QueryParam("workOrderId") String workOrderId) {
        service.removeAssociatedWorkOrder(workOrderId);
    }
    
    @GET
    @Path("/getProjectFundingNodeSummaries")
    public List<RealPropertyFundingNodeSummary> getProjectFundingNodeSummaries(@NotNull @QueryParam("organizationNodeId") String organizationNodeId, @NotNull @QueryParam("fiscalYear") String fiscalYear) {
    	return service.getProjectFundingNodeSummaries(organizationNodeId, fiscalYear);
    }
    
    @GET
    @Path("/getExpenseFundingNodeSummaries") 
    public List<RealPropertyFundingNodeSummary> getExpenseFundingNodeSummaries(@NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId, @NotNull @QueryParam("fiscalYear") String fiscalYear) {
    	return service.getExpenseFundingNodeSummaries(projectFundingNodeId, fiscalYear);
    }
    
    @GET
    @Path("/getCommodityCodeRefs") 
    public List<CommodityCodeRef> getCommodityCodeRefs(@QueryParam("organizationNodeId") String organizationNodeId ) {
    	return service.getCommodityCodeRefs(organizationNodeId);
    }
    
    @POST
    @Path("/saveRequestFunds")
    public Requirement saveRequestFunds(@NotNull @QueryParam ("requirementId") String requirementId, List<RealPropertyProjectFund> requestFundList) {
    	return service.saveRequestFunds(requirementId, requestFundList );
    }
    
    @POST
    @Path("/saveProgrammedFunds")
    public Requirement saveProgrammedFunds(@NotNull @QueryParam("requirementId") String requirementId, List<RealPropertyProjectFund> programmedFundList) {
    	return service.saveProgrammedFunds(requirementId, programmedFundList );

    }

    @GET
    @Path("/getAllFundingFiscalYears")
    public List<String> getAllFundingFiscalYears() {
        return service.getAllFundingFiscalYears();
    }
    
    @POST
    @Path("fundsRequestedWorkflow")
    public Requirement fundsRequestedWorkflow(@NotNull @QueryParam("requirementId") String requirementId, List<RealPropertyProjectFund> requestFundList) {
        return service.fundsRequestedWorkflow(requirementId, requestFundList);
    }

    @POST
    @Path("fundsProgrammedWorkflow")
    public Requirement fundsProgrammedWorkflow(@NotNull @QueryParam("requirementId") String requirementId, List<RealPropertyProjectFund> requestFundList) {
        return service.fundsProgrammedWorkflow(requirementId, requestFundList);
    }

    @GET
    @Path("/getProjectFundingNodeStatuses")
    public List<RealPropertyFundingNodeSummary> getProjectFundingNodeStatuses(@NotNull @QueryParam("requirementId") String requirementId, @NotNull @QueryParam("fundType") String fundType) {
        return service.getProjectFundingNodeStatuses(requirementId, fundType);
    }

    @GET
    @Path("/getFiscalYearsForProgrammedFunds")
    public List<String> getFiscalYearsForProgrammedFunds(@NotNull @QueryParam("requirementId") String requirementId,  @QueryParam("contractType") String contractType) {
        return service.getFiscalYearsForProgrammedFunds(requirementId, contractType);
    }
    
    @GET
    @Path("/getProjectCentersForProgrammedFunds")
    public List<RealPropertyFundingNodeSummary> getProjectCentersForProgrammedFunds(@NotNull @QueryParam("requirementId") String requirementId, @NotNull @QueryParam("fiscalYear") String fiscalYear,  @QueryParam("contractType") String contractType) {
    	return service.getProjectCentersForProgrammedFunds(requirementId, fiscalYear, contractType);
    }


    @GET
    @Path("/getExpenseCentersForProgrammedFunds") 
    public List<RealPropertyFundingNodeSummary> getExpenseCentersForProgrammedFunds(@NotNull @QueryParam("requirementId") String requirementId,  @NotNull @QueryParam("fiscalYear") String fiscalYear, @NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId,  @QueryParam("contractType") String contractType) {
    	return service.getExpenseCentersForProgrammedFunds(requirementId, fiscalYear, projectFundingNodeId, contractType);
    }

    @GET
    @Path("/getCommodityCodesForProgrammedFunds") 
    public List<CommodityCodeRef> getCommodityCodesForProgrammedFunds(@NotNull @QueryParam("requirementId") String requirementId,  @NotNull @QueryParam("fiscalYear") String fiscalYear, @NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId, @NotNull @QueryParam("expenseFundingNodeId") String expenseFundingNodeId,  @QueryParam("contractType") String contractType) {
    	return service.getCommodityCodesForProgrammedFunds(requirementId, fiscalYear, projectFundingNodeId, expenseFundingNodeId, contractType);
    }

    @GET
    @Path("/getOrganizationCodesForProgrammedFunds") 
	public List<OrganizationCodeRef> getOrganizationCodesForProgrammedFunds(
			@NotNull @QueryParam("requirementId") String requirementId,
			@NotNull @QueryParam("fiscalYear") String fiscalYear,
			@NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId,
			@NotNull @QueryParam("expenseFundingNodeId") String expenseFundingNodeId,
			@NotNull @QueryParam("commodityCodeId") String commodityCodeId,
			@QueryParam("contractType") String contractType ) {
    	return service.getOrganizationCodesForProgrammedFunds(requirementId, fiscalYear, projectFundingNodeId, expenseFundingNodeId, commodityCodeId, contractType);
    }

}
