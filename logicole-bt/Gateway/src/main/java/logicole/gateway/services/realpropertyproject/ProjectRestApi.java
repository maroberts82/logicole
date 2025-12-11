
package logicole.gateway.services.realpropertyproject;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Journal;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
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
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.RequirementSummary;
import logicole.common.datamodels.realpropertyproject.project.ConstructionFundDetail;
import logicole.common.datamodels.realpropertyproject.project.ProjectAdditional;
import logicole.common.datamodels.realpropertyproject.project.ProjectAssign;
import logicole.common.datamodels.realpropertyproject.project.ProjectAudit;
import logicole.common.datamodels.realpropertyproject.project.ProjectBulkUpdate;
import logicole.common.datamodels.realpropertyproject.project.ProjectBusinessContact;
import logicole.common.datamodels.realpropertyproject.project.ProjectCapitalImprovement;
import logicole.common.datamodels.realpropertyproject.project.ProjectChangeOrder;
import logicole.common.datamodels.realpropertyproject.project.ProjectChecklist;
import logicole.common.datamodels.realpropertyproject.project.ProjectClassification;
import logicole.common.datamodels.realpropertyproject.project.ProjectComment;
import logicole.common.datamodels.realpropertyproject.project.ProjectContract;
import logicole.common.datamodels.realpropertyproject.project.ProjectContractResult;
import logicole.common.datamodels.realpropertyproject.project.ProjectDashboardInfo;
import logicole.common.datamodels.realpropertyproject.project.ProjectDescription;
import logicole.common.datamodels.realpropertyproject.project.ProjectDonate;
import logicole.common.datamodels.realpropertyproject.project.ProjectEstimate;
import logicole.common.datamodels.realpropertyproject.project.ProjectFundSummary;
import logicole.common.datamodels.realpropertyproject.project.ProjectHeader;
import logicole.common.datamodels.realpropertyproject.project.ProjectImpact;
import logicole.common.datamodels.realpropertyproject.project.ProjectJournalActionInfo;
import logicole.common.datamodels.realpropertyproject.project.ProjectJustification;
import logicole.common.datamodels.realpropertyproject.project.ProjectMilestone;
import logicole.common.datamodels.realpropertyproject.project.ProjectMilestoneDueInfo;
import logicole.common.datamodels.realpropertyproject.project.ProjectPriority;
import logicole.common.datamodels.realpropertyproject.project.ProjectProgramPlans;
import logicole.common.datamodels.realpropertyproject.project.ProjectRequest;
import logicole.common.datamodels.realpropertyproject.project.ProjectRequirementMigrationResult;
import logicole.common.datamodels.realpropertyproject.project.ProjectSummary;
import logicole.common.datamodels.realpropertyproject.project.ProjectWorkOrderMigrationResult;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.ProjectWorkflowActionInput;
import logicole.common.datamodels.realpropertysection.SectionSummary;
import logicole.common.datamodels.space.AssociatedRecordsWithRoom;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorPlanLegendEntry;
import logicole.common.datamodels.space.GraphicalSearchRecord;
import logicole.common.datamodels.space.OccupantRef;
import logicole.common.datamodels.space.RoomMetadata;
import logicole.common.datamodels.space.RoomRelatedRecordCounts;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.space.lookupdata.FloorPlanLayer;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowStepSummary;
import logicole.common.datamodels.workorder.EnvironmentalImpactSummary;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.general.exception.ApplicationException;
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
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;


@Api(tags = {"RealPropertyProject"})
@ApplicationScoped
@Path("/project")
public class ProjectRestApi extends ExternalRestApi<ProjectService> {

    @Inject
    private MultiPartFormUtil uploadUtil;

    @GET
    @Path("/getAllProjectsByFacilityId")
    public List<ProjectSummary> getAllProjectsByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getAllProjectsByFacilityId(facilityId);
    }

    @POST
    @Path("/getProjectSearchResults")
    public SearchResult<ProjectSummary> getProjectSearchResults(SearchInput searchInput) {
        return service.getProjectSearchResults(searchInput);
    }

    @GET
    @Path("/getProjectById")
    public RealPropertyProject getProjectById(@QueryParam("id") String id) {
        return service.getProjectById(id);
    }

    @POST
    @Path("/getProjectByIds")
    public List<ProjectSummary> getProjectByIds(List<RealPropertyProject> projects) {
        return service.getProjectByIds(projects);
    }

    @GET
    @Path("/getProjectByProjectNumber")
    public RealPropertyProject getProjectByProjectNumber(@QueryParam("projectNumber") String projectNumber) {
        return service.getProjectByProjectNumber(projectNumber);
    }

    @GET
    @Path("/getProjectsByFacilityId")
    public List<RealPropertyProject> getProjectsByFacilityId(@QueryParam("facilityId") String facilityId) {
        return service.getProjectsByFacilityId(facilityId);
    }

    @GET
    @Path("/addAssociatedProject")
    public RealPropertyProject addAssociatedProject(@NotNull @QueryParam("projectId") String projectId,
                                                    @NotNull @QueryParam("associatedProjectId") String associatedProjectId) {
        return service.addAssociatedProject(projectId, associatedProjectId);
    }

    @POST
    @Path("/getProjectsByFacilityIds")
    public List<ProjectSummary> getProjectsByFacilityIds(RealPropertyProject project) {
        return service.getProjectsByFacilityIds(project);
    }

    @POST
    @Path("/getOccupantRefsByFacilityIds")
    public List<OccupantRef> getOccupantRefsByFacilityIds(List<String> facilityIds, @QueryParam("isActive") boolean isActive) {
        return service.getOccupantRefsByFacilityIds(facilityIds, isActive);
    }

    @GET
    @Path("/getProjectsByRoomId")
    public List<RealPropertyProject> getProjectsByRoomId(@QueryParam("roomId") String roomId) {
        return service.getProjectsByRoomId(roomId);
    }

    @GET
    @Path("/getProjectCountInSpace")
    public long getProjectCountInSpace(@QueryParam("spaceId") String spaceId, @QueryParam("spaceIdentifier") String spaceIdentifier) {
        return service.getProjectCountInSpace(spaceId, spaceIdentifier);
    }

    @GET
    @Path("/getProjectSummariesByRoomId")
    public List<ProjectSummary> getProjectSummariesByRoomId(@QueryParam("roomId") String roomId) {
        return service.getProjectSummariesByRoomId(roomId);
    }

    @GET
    @Path("/getProjectsByRequirmentId")
    public List<RealPropertyProject> getProjectsByRequirmentId(@QueryParam("requirementId") String requirementId) {
        return service.getProjectsByRequirmentId(requirementId);
    }

    @POST
    @Path("/getProjectsByRoomIds")
    public List<AssociatedRecordsWithRoom<RealPropertyProject>> getProjectsByRoomIds(List<String> roomIds) {
        return service.getProjectsByRoomIds(roomIds);
    }

    @POST
    @Path("/getProjectSearchResultsByRoomId")
    public SearchResult<ProjectSummary> getProjectSearchResultsByRoomId(@QueryParam("roomId") String roomId, SearchInput searchInput) {
        return service.getProjectSearchResultsByRoomId(roomId, searchInput);
    }

    @POST
    @Path("/getAvailableRequirementsForProject")
    public List<RequirementSummary> getAvailableRequirementsForProject(RealPropertyProject project) {
        return service.getAvailableRequirementsForProject(project);
    }

    @POST
    @Path("/getAvailableWorkOrdersByProjectFacilityIds")
    public List<WorkOrder> getAvailableWorkOrdersByFacilityIds(List<String> facilityIds) {
        return service.getAvailableWorkOrdersByProjectFacilityIds(facilityIds);
    }

    @POST
    @Path("/getAssociatedWorkOrdersByIds")
    public List<WorkOrder> getAssociatedWorkOrdersByIds(List<String> ids) {
        return service.getAssociatedWorkOrdersByIds(ids);
    }

    @POST
    @Path("/getProjectBulkUpdatesByIds")
    public List<ProjectBulkUpdate> getProjectBulkUpdatesByIds(List<String> ids) {
        return service.getProjectBulkUpdatesByIds(ids);
    }

    @POST
    @Path("/getRequirementsByIds")
    public List<Requirement> getRequirementsByIds(List<String> ids) {
        return service.getRequirementsByIds(ids);
    }

    @POST
    @Path("/getRequirementSummariesByProject")
    public List<RequirementSummary> getRequirementSummariesByProject(RealPropertyProject project) {
        return service.getRequirementSummariesByProject(project);
    }

    @POST
    @Path("/getZoneRefsByFacilityIds")
    public List<ZoneRef> getZoneRefsByFacilityIds(List<String> facilityIds) {
        return service.getZoneRefsByFacilityIds(facilityIds);
    }

    @GET
    @Path("/getBusinessContactRefs")
    public List<BusinessContactRef> getBusinessContactRefs(@QueryParam("isActive") String isActive) {
        return service.getBusinessContactRefs(isActive);
    }

    @POST
    @Path("/getProjectContactByBusinessContactId")
    public BusinessContact getProjectContactByBusinessContactId(String businessContactId) {
        return service.getProjectContactByBusinessContactId(businessContactId);
    }

    @POST
    @Path("/getProjectContactsByIds")
    public List<ProjectBusinessContact> getProjectContactsByIds(List<ProjectBusinessContact> contacts) {
        return service.getProjectContactsByIds(contacts);
    }

    @POST
    @Path("/getSectionSummariesByRequirementIds")
    public List<SectionSummary> getSectionSummariesByRequirementIds(List<String> requirementIds) {
        return service.getSectionSummariesByRequirementIds(requirementIds);
    }

    @GET
    @Path("addToWorkflow")
    public RealPropertyProject addToWorkflow(@QueryParam("projectId") String projectId) {
        return service.addToWorkflow(projectId);
    }

    @GET
    @Path("buildWorkflowStepSummary")
    public List<WorkflowStepSummary> buildWorkflowStepSummary(@QueryParam("projectId") String projectId) {
        return service.buildWorkflowStepSummary(projectId);
    }
    
    @GET
    @Path("getWorkflowActions")
    public List<WorkflowAction> getWorkflowActions(@QueryParam("projectId") String projectId) {
        return service.getWorkflowActions(projectId);
    }
    
    @POST
    @Path("executeWorkflowAction")
    public RealPropertyProject executeWorkflowAction(ProjectWorkflowActionInput actionInput) {
    	return service.executeWorkflowAction(actionInput);
    }

    @GET
    @Path("buildWorkflowFromLegacyData")
    public RealPropertyProject buildWorkflowFromLegacyData(
            @NotNull @QueryParam("projectId") String projectId,
            @DefaultValue("false") @QueryParam("refreshWorkflow") boolean refreshWorkflow) {
        return service.buildWorkflowFromLegacyData(projectId, refreshWorkflow);
    }
   
   /* @GET
    @Path("cancelWorkflow")
    public RealPropertyProject cancelWorkflow(@QueryParam("projectId") String projectId) {
        return service.cancelWorkflow(projectId);
    }
    
    @GET
    @Path("startProjectWorkflow")
    public RealPropertyProject startWorkflow(@QueryParam("projectId") String projectId) {
        return service.startProjectWorkflow(projectId);
    }
    
    @GET
    @Path("sendForFundWorkflow")
    public RealPropertyProject sendForFundWorkflow(@QueryParam("projectId") String projectId) {
        return service.sendForFundWorkflow(projectId);
    }
    
    @GET
    @Path("completeWorkflow")
    public RealPropertyProject completeWorkflow(@QueryParam("projectId") String projectId) {
        return service.completeWorkflow(projectId);
    }
    
    @GET
    @Path("holdWorkflow")
    public RealPropertyProject holdWorkflow(@QueryParam("projectId") String projectId) {
        return service.holdWorkflow(projectId);
    }

    @GET
    @Path("resumeWorkflow")
    public RealPropertyProject resumeWorkflow(@QueryParam("projectId") String projectId) {
        return service.resumeWorkflow(projectId);
    }
    
    @GET
    @Path("acceptWorkflow")
    public RealPropertyProject acceptWorkflow(@QueryParam("projectId") String projectId) {
        return service.acceptWorkflow(projectId);
    }
    
    @GET
    @Path("rejectWorkflow")
    public RealPropertyProject rejectWorkflow(@QueryParam("projectId") String projectId) {
        return service.rejectWorkflow(projectId);
    }
    */
   
    
    @POST
    @Path("/createProject")
    public RealPropertyProject createProject(RealPropertyProject project) {
        return service.createProject(project);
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

    @POST
    @Path("/updateProjectAudit")
    public RealPropertyProject updateProjectAudit(@QueryParam("id") String id, ProjectAudit projectAudit) {
        return service.updateProjectAudit(id, projectAudit);
    }

    @POST
    @Path("/updateProjectClassification")
    public RealPropertyProject updateProjectClassification(@QueryParam("id") String id, ProjectClassification projectClassification) {
        return service.updateProjectClassification(id, projectClassification);
    }

    @POST
    @Path("/updateProjectPriority")
    public RealPropertyProject updateProjectPriority(@QueryParam("id") String id, List<ProjectPriority> projectPriorityList) {
        return service.updateProjectPriority(id, projectPriorityList);
    }

    @POST
    @Path("/updateProjectAdditional")
    public RealPropertyProject updateProjectAdditional(@QueryParam("id") String id, ProjectAdditional projectAdditional) {
        return service.updateProjectAdditional(id, projectAdditional);
    }

    @POST
    @Path("/updateProjectProgramPlans")
    public RealPropertyProject updateProjectProgramPlans(@QueryParam("id") String id, ProjectProgramPlans projectProgramPlans) {
        return service.updateProjectProgramPlans(id, projectProgramPlans);
    }

    @POST
    @Path("/updateProjectDescription")
    public RealPropertyProject updateProjectDescription(@QueryParam("id") String id, ProjectDescription projectDescription) {
        return service.updateProjectDescription(projectDescription);
    }

    @POST
    @Path("/updateProjectJustification")
    public RealPropertyProject updateProjectJustification(ProjectJustification projectJustification) {
        return service.updateProjectJustification(projectJustification);
    }

    @POST
    @Path("/updateProjectRequestInfo")
    public RealPropertyProject updateProjectRequestInfo(@QueryParam("id") String id, ProjectRequest projectRequest) {
        return service.updateProjectRequestInfo(id, projectRequest);
    }

    @POST
    @Path("/updateProjectRooms")
    public RealPropertyProject updateProjectRooms(@NotNull @QueryParam("id") String id, List<SpaceRef> projectRooms) {
        return service.updateProjectRooms(id, projectRooms);
    }

    @POST
    @Path("/updateProjectZones")
    public RealPropertyProject updateProjectZones(@NotNull @QueryParam("id") String id, List<ZoneRef> projectZones) {
        return service.updateProjectZones(id, projectZones);
    }

    @POST
    @Path("/updateProjectRequirements")
    public RealPropertyProject updateProjectRequirements(@NotNull @QueryParam("id") String id, List<RequirementRef> projectRequirements) {
        return service.updateProjectRequirements(id, projectRequirements);
    }

    @GET
    @Path("/migrateProjectRequirementAssociation")
    public ProjectRequirementMigrationResult migrateProjectRequirementAssociation(
            @NotNull @QueryParam("requirementId") String requirementId,
            @NotNull @QueryParam("projectId") String projectId) {
        return service.migrateProjectRequirementAssociation(requirementId, projectId);
    }

    @GET
    @Path("/migrateProjectWorkOrderAssociation")
    public ProjectWorkOrderMigrationResult migrateProjectWorkOrderAssociation(
            @NotNull @QueryParam("workOrderId") String workOrderId,
            @NotNull @QueryParam("projectId") String projectId) {
        return service.migrateProjectWorkOrderAssociation(workOrderId, projectId);
    }


    @POST
    @Path("/updateProjectAssociatedProjects")
    public RealPropertyProject updateProjectAssociatedProjects(@NotNull @QueryParam("id") String id, List<RealPropertyProjectRef> associatedProjects) {
        return service.updateProjectAssociatedProjects(id, associatedProjects);
    }

    @POST
    @Path("/updateProjectAssignments")
    public RealPropertyProject updateProjectAssignments(@NotNull @QueryParam("id") String id, List<ProjectAssign> projectAssignments) {
        return service.updateProjectAssignments(id, projectAssignments);
    }

    @GET
    @Path("/updateProjectActive")
    public RealPropertyProject updateProjectActive(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("isActive") boolean isActive, @NotNull @QueryParam("cascade") boolean cascade) {
        return service.updateProjectActive(id, isActive, cascade);
    }

    @POST
    @Path("/updateProjectChangeOrders")
    public RealPropertyProject updateProjectChangeOrders(@NotNull @QueryParam("id") String id, ProjectChangeOrder projectChangeOrders) {
        return service.updateProjectChangeOrders(id, projectChangeOrders);
    }

    @POST
    @Path("/bulkUpdateProjectsActive")
    public BulkUpdateResult bulkUpdateProjectsActive(@NotNull @QueryParam("isActive") boolean isActive, @NotNull @QueryParam("cascade") boolean cascade, List<String> ids)  {
        return service.bulkUpdateProjectsActive(ids, isActive, cascade);
    }

    @POST
    @Path("/saveProjectContacts")
    public List<ProjectBusinessContact> saveProjectContacts(@NotNull @QueryParam("id") String id, List<ProjectBusinessContact> contacts) {
        return service.saveProjectContacts(id, contacts);
    }

    @POST
    @Path("/saveProjectImpact")
    public RealPropertyProject saveProjectImpact(@NotNull @QueryParam("id") String id, ProjectImpact impact) {
        return service.saveProjectImpact(id, impact);
    }

    @GET
    @Path("/removeProjectImpact")
    public RealPropertyProject removeProjectImpact(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("impactId") String impactId) {
        return service.removeProjectImpact(id, impactId);
    }

    @GET
    @Path("/removeProjectChangeOrder")
    public RealPropertyProject removeProjectChangeOrder(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("changeOrderId") String changeOrderId) {
        return service.removeProjectChangeOrder(id, changeOrderId);
    }

    @POST
    @Path("/saveProjectAttachment")
    public Attachment saveProjectAttachment(@QueryParam("projectId") String projectId, Attachment attachmentToSave) {
        return service.saveProjectAttachment(projectId, attachmentToSave);
    }

    @GET
    @Path("/removeProjectAttachment")
    public boolean removeProjectAttachment(@QueryParam("projectId") String projectId, @QueryParam("fileId") String fileId) {
        return service.removeProjectAttachment(projectId, fileId);
    }

    @GET
    @Path("/getMaxProjectAttachmentSize")
    public Integer getMaxProjectAttachmentSize() {
        return service.getMaxProjectAttachmentSize();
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
        Integer maxUploadSize = service.getMaxProjectAttachmentSize();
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
        Integer maxUploadSize = service.getMaxProjectAttachmentSize();
        if (content.length > maxUploadSize) {
            throw new ApplicationException("File size exceeds max size of " + maxUploadSize + " bytes");
        }

        return service.uploadFileWithCustomValues(content, uploadedFileName, uploadedByUserId, uploadedDateTime);
    }

    @POST
    @Path("/updateProjectAssets")
    public RealPropertyProject updateProjectAssets(@NotNull @QueryParam("id") String id, List<AssetRef> projectAssets) {
        return service.updateProjectAssets(id, projectAssets);
    }

    @POST
    @Path("/updateProjectCapitalImprovement")
    public RealPropertyProject updateProjectCapitalImprovement(@QueryParam("id") String id, ProjectCapitalImprovement projectCapitalImprovement) {
        return service.updateProjectCapitalImprovement(id, projectCapitalImprovement);
    }

    @GET
    @Path("/createProjectFromRequirement")
    public RealPropertyProject createProjectFromRequirement(@QueryParam("requirementId") String requirementId) {
        return service.createProjectFromRequirement(requirementId);
    }

    @POST
    @Path("/updateProjectHeader")
    public RealPropertyProject updateProjectHeader(ProjectHeader projectHeader) {
        return service.updateProjectHeader(projectHeader);
    }

    @POST
    @Path("updateProjectEnvironmentalImpacts")
    public RealPropertyProject updateProjectEnvironmentalImpacts(@QueryParam("id") String id, EnvironmentalImpactSummary environmentalImpactSummary) {
        return service.updateProjectEnvironmentalImpacts(id, environmentalImpactSummary);
    }

    @GET
    @Path("/getEnvironmentalImpactOptions")
    public List<String> getEnvironmentalImpactOptions() {
        return service.getEnvironmentalImpactOptions();
    }

    @GET
    @Path("/createProjectFromPackage")
    public RealPropertyProject createProjectFromPackage(@QueryParam("packageId") String packageId) {
        return service.createProjectFromPackage(packageId);
    }

    @POST
    @Path("/saveAssociatedWorkOrders")
    public RealPropertyProject saveAssociatedWorkOrders(@QueryParam("id") String id, List<WorkOrderRef> workOrderRefs) {
        return service.saveAssociatedWorkOrders(id, workOrderRefs);
    }

    @POST
    @Path("/updateProjectEstimate")
    public RealPropertyProject updateProjectEstimate(@QueryParam("id")  String id, List<ProjectEstimate> projectEstimate){
        return service.updateProjectEstimate(id, projectEstimate);
    }

    @POST
    @Path("/updateProjectDonate")
    public RealPropertyProject updateProjectDonate(@QueryParam("id") String id, ProjectDonate projectDonate) {
        return service.updateProjectDonate(id, projectDonate);
    }

    @POST
    @Path("/updateProjectMilestones")
    public RealPropertyProject updateProjectMilestones(@NotNull @QueryParam("id") String id, List<ProjectMilestone> projectMilestones) {
        return service.updateProjectMilestones(id, projectMilestones);
    }

    @POST
    @Path("/updateProjectContracts")
    public ProjectContractResult updateProjectContracts(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("contractType") String contractType, List<ProjectContract> projectContracts) {
        return service.updateProjectContracts(id, contractType, projectContracts);
    }

    @POST
    @Path("/getAssetsByIds")
    public List<AssetSummary> getAssetsByIds(List<AssetRef> assetList) {
        return service.getAssetsByIds(assetList);
    }

    @POST
    @Path("/getRpeAssetsByFacilityIds")
    public List<AssetSummary> getRpeAssetsByFacilityIds(List<FacilityRef> facilityIds) {
        return service.getRpeAssetsByFacilityIds(facilityIds);
    }

    @POST
    @Path("/updateProjectChecklist")
    public RealPropertyProject updateProjectChecklist(@NotNull @QueryParam("id") String id, List<ProjectChecklist> projectChecklists) {
        return service.updateProjectChecklist(id, projectChecklists);
    }

    @GET
    @Path("/getProjectJournals")
    public List<Journal> getProjectJournals(@QueryParam("projectId") String projectId) {
        return service.getProjectJournals(projectId);
    }

    @POST
    @Path("/saveProjectJournal")
    public RealPropertyProject saveProjectJournal(@QueryParam("projectId") String projectId, Journal journal) {
        return service.saveProjectJournal(projectId, journal);
    }

    @GET
    @Path("/deleteProjectJournal")
    public RealPropertyProject deleteProjectJournal(@QueryParam("projectId") String projectId, @QueryParam("journalId") String journalId) {
        return service.deleteProjectJournal(projectId, journalId);
    }

    @GET
    @Path("/getProjectDashboardStats")
    public ProjectDashboardInfo getProjectDashboardStats() {
        return service.getProjectDashboardStats();
    }

    @GET
    @Path("/getProjectsByJournalActionInfo")
    public List<ProjectJournalActionInfo> getProjectsByJournalActionInfo() {
        return service.getProjectsByJournalActionInfo();
    }

    @GET
    @Path("/getProjectProjectedMilestoneDueDateInfo")
    public List<ProjectMilestoneDueInfo> getProjectProjectedMilestoneDueDateInfo() {
        return service.getProjectProjectedMilestoneDueDateInfo();
    }

    @POST
    @Path("/addComment")
    public List<ProjectComment> addComment(@NotNull @QueryParam("projectId") String projectId, ProjectComment comment) {
        return service.addComment(projectId, comment);
    }

    @POST
    @Path("/saveComment")
    public List<ProjectComment> saveComment(@NotNull @QueryParam("projectId") String projectId, ProjectComment comment) {
        return service.saveComment(projectId, comment);
    }

    @POST
    @Path("/removeComment")
    public List<ProjectComment> removeComment(@NotNull @QueryParam("projectId") String projectId, ProjectComment comment) {
        return service.removeComment(projectId, comment);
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
    @Path("/getProjectTags")
    public List<TagRef> getProjectTags() {
        return service.getProjectTags();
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
    
    @GET
    @Path("/getAllFundingFiscalYears")
    public List<String> getAllFundingFiscalYears() {
        return service.getAllFundingFiscalYears();
    }
    
    @POST
    @Path("/saveRequestFunds")
    public RealPropertyProject saveRequestFunds(@NotNull @QueryParam ("projectId") String projectId, List<RealPropertyProjectFund> requestFundList) {
    	return service.saveRequestFunds(projectId, requestFundList );
    }
    
    @POST
    @Path("/saveProgrammedFunds")
    public RealPropertyProject saveProgrammedFunds(@NotNull @QueryParam("projectId") String projectId, List<RealPropertyProjectFund> programmedFundList) {
    	return service.saveProgrammedFunds(projectId, programmedFundList );
    }
    
    @POST
    @Path("fundsRequestedWorkflow")
    public RealPropertyProject fundsRequestedWorkflow(@NotNull @QueryParam("projectId") String projectId, List<RealPropertyProjectFund> requestFundList) {
        return service.fundsRequestedWorkflow(projectId, requestFundList);
    }

    @POST
    @Path("fundsProgrammedWorkflow")
    public RealPropertyProject fundsProgrammedWorkflow(@NotNull @QueryParam("projectId") String projectId, List<RealPropertyProjectFund> programmedFundList) {
        return service.fundsProgrammedWorkflow(projectId, programmedFundList);
    }
    
    @GET
    @Path("/getProjectFundSummaries") 
    public List<ProjectFundSummary> getProjectFundSummaries(@NotNull @QueryParam("projectId") String projectId ) {
    	return service.getProjectFundSummaries(projectId);
    }
    
    @GET
    @Path("/getConstructionFundingDetails") 
    public List<ConstructionFundDetail> getConstructionFundingDetails(@NotNull @QueryParam("projectId") String projectId ) {
    	return service.getConstructionFundingDetails(projectId);
    }

    @GET
    @Path("/getProjectFundingNodeStatuses")
    public List<RealPropertyFundingNodeSummary> getProjectFundingNodeStatuses(@NotNull @QueryParam("projectId") String projectId, @NotNull @QueryParam("fundType") String fundType) {
        return service.getProjectFundingNodeStatuses(projectId, fundType);
    }

    @GET
    @Path("/getFiscalYearsForProgrammedFunds")
    public List<String> getFiscalYearsForProgrammedFunds(@NotNull @QueryParam("projectId") String projectId, @QueryParam("contractType") String contractType) {
        return service.getFiscalYearsForProgrammedFunds(projectId, contractType);
    }
    
    @GET
    @Path("/getProjectCentersForProgrammedFunds")
    public List<RealPropertyFundingNodeSummary> getProjectCentersForProgrammedFunds(@NotNull @QueryParam("projectId") String projectId, @NotNull @QueryParam("fiscalYear") String fiscalYear, @QueryParam("contractType") String contractType) {
    	return service.getProjectCentersForProgrammedFunds(projectId, fiscalYear, contractType);
    }

    @GET
    @Path("/getExpenseCentersForProgrammedFunds") 
    public List<RealPropertyFundingNodeSummary> getExpenseCentersForProgrammedFunds(@NotNull @QueryParam("projectId") String projectId,  @NotNull @QueryParam("fiscalYear") String fiscalYear, @NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId, @QueryParam("contractType") String contractType) {
    	return service.getExpenseCentersForProgrammedFunds(projectId, fiscalYear, projectFundingNodeId, contractType);
    }

    @GET
    @Path("/getCommodityCodesForProgrammedFunds") 
    public List<CommodityCodeRef> getCommodityCodesForProgrammedFunds(@NotNull @QueryParam("projectId") String projectId,  @NotNull @QueryParam("fiscalYear") String fiscalYear, @NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId, @NotNull @QueryParam("expenseFundingNodeId") String expenseFundingNodeId, @QueryParam("contractType") String contractType) {
    	return service.getCommodityCodesForProgrammedFunds(projectId, fiscalYear, projectFundingNodeId, expenseFundingNodeId, contractType);
    }
    
    @GET
    @Path("/getOrganizationCodesForProgrammedFunds") 
	public List<OrganizationCodeRef> getOrganizationCodesForProgrammedFunds(
			@NotNull @QueryParam("projectId") String projectId,
			@NotNull @QueryParam("fiscalYear") String fiscalYear,
			@NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId,
			@NotNull @QueryParam("expenseFundingNodeId") String expenseFundingNodeId,
			@NotNull @QueryParam("commodityCodeId") String commodityCodeId,
			@QueryParam("contractType") String contractType ) {
    	return service.getOrganizationCodesForProgrammedFunds(projectId, fiscalYear, projectFundingNodeId, expenseFundingNodeId, commodityCodeId, contractType);
    }

    
    @GET
    @Path("/getFiscalYearsFromProgrammedFunds")
    public List<String> getFiscalYearsFromProgrammedFunds(@NotNull @QueryParam("projectId") String projectId,  @QueryParam("contractType") String contractType) {
        return service.getFiscalYearsFromProgrammedFunds(projectId, contractType);
    }
    
    @GET
    @Path("/getProjectCentersFromProgrammedFunds")
    public List<RealPropertyFundingNodeSummary> getProjectCentersFromProgrammedFunds(@NotNull @QueryParam("projectId") String projectId, @NotNull @QueryParam("fiscalYear") String fiscalYear, @QueryParam("contractType") String contractType) {
    	return service.getProjectCentersFromProgrammedFunds(projectId, fiscalYear, contractType);
    }

    @GET
    @Path("/getExpenseCentersFromProgrammedFunds") 
    public List<RealPropertyFundingNodeSummary> getExpenseCentersFromProgrammedFunds(@NotNull @QueryParam("projectId") String projectId,  @NotNull @QueryParam("fiscalYear") String fiscalYear, @NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId,  @QueryParam("contractType") String contractType) {
    	return service.getExpenseCentersFromProgrammedFunds(projectId, fiscalYear, projectFundingNodeId, contractType);
    }

    @GET
    @Path("/getCommodityCodesFromProgrammedFunds") 
    public List<CommodityCodeRef> getCommodityCodesFromProgrammedFunds(@NotNull @QueryParam("projectId") String projectId,  @NotNull @QueryParam("fiscalYear") String fiscalYear, @NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId, @NotNull @QueryParam("expenseFundingNodeId") String expenseFundingNodeId,  @QueryParam("contractType") String contractType) {
    	return service.getCommodityCodesFromProgrammedFunds(projectId, fiscalYear, projectFundingNodeId, expenseFundingNodeId, contractType);
    }
    
    @GET
    @Path("/getOrganizationCodesFromProgrammedFunds") 
	public List<OrganizationCodeRef> getOrganizationCodesFromProgrammedFunds(
			@NotNull @QueryParam("projectId") String projectId,
			@NotNull @QueryParam("fiscalYear") String fiscalYear,
			@NotNull @QueryParam("projectFundingNodeId") String projectFundingNodeId,
			@NotNull @QueryParam("expenseFundingNodeId") String expenseFundingNodeId,
			@NotNull @QueryParam("commodityCodeId") String commodityCodeId,
			@QueryParam("contractType") String contractType ) {
    	return service.getOrganizationCodesFromProgrammedFunds(projectId, fiscalYear, projectFundingNodeId, expenseFundingNodeId, commodityCodeId, contractType);
    }
}