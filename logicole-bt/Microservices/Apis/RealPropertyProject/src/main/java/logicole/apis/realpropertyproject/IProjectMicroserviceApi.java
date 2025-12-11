package logicole.apis.realpropertyproject;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Journal;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.RPRequirementBusinessEvent;
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.project.*;
import logicole.common.datamodels.realpropertyproject.workflow.EProjectWorkflowActionName;
import logicole.common.datamodels.realpropertyproject.workflow.ProjectWorkflowActionInput;
import logicole.common.datamodels.space.AssociatedRecordsWithRoom;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.workorder.EnvironmentalImpactSummary;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/project")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IProjectMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/getProjectSearchResults")
    SearchResult<RealPropertyProject> getProjectSearchResults(SearchInput searchInput);
    
    @GET
    @Path("getProjectSearchEngine")
    ESearchEngine getProjectSearchEngine();
    
    @GET
    @Path("/getProjectById")
    RealPropertyProject getProjectById(@QueryParam("id") String id);

    @POST
    @Path("/getProjectsByIds")
    List<RealPropertyProject> getProjectsByIds(List<String> ids);

    @POST
    @Path("/getProjectByIds")
    List<RealPropertyProject> getProjectByIds(List<RealPropertyProject> projects);

    @GET
    @Path("/getProjectByProjectNumber")
    RealPropertyProject getProjectByProjectNumber(@QueryParam("projectNumber") String projectNumber);
    
    @GET
    @Path("/getProjectsByFacilityId")
    List<RealPropertyProject> getProjectsByFacilityId(@QueryParam("facilityId") String facilityId);

    @POST
    @Path("/getProjectsByFacilityIds")
    List<RealPropertyProject> getProjectsByFacilityIds(RealPropertyProject project);

    @GET
    @Path("/getProjectsByRoomId")
    List<RealPropertyProject> getProjectsByRoomId(@QueryParam("roomId") String roomId);

    @GET
    @Path("/getProjectCountInSpace")
    long getProjectCountInSpace(@QueryParam("spaceId") String spaceId, @QueryParam("spaceIdentifier") String spaceIdentifier);

    @GET
    @Path("/getProjectsByRequirmentId")
    List<RealPropertyProject> getProjectsByRequirmentId(@QueryParam("requirementId") String requirementId);

    @POST
    @Path("/getProjectsByRoomIds")
    List<AssociatedRecordsWithRoom<RealPropertyProject>> getProjectsByRoomIds(List<String> roomIds);

    @POST
    @Path("/createProject")
    RealPropertyProject createProject(RealPropertyProject project);

    @GET
    @Path("/getAllCustomFields")
    List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId);

    @GET
    @Path("/getAllCustomFieldValues")
    List<CustomFieldValue> getAllCustomFieldValues(@QueryParam("id") String id);

    @POST
    @Path("/addCustomField")
    CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                               @NotNull CustomField customField);

    @POST
    @Path("/updateCustomField")
    CustomField updateCustomField(@NotNull CustomField customField);

    @POST
    @Path("/deleteCustomField")
    void deleteCustomField(@NotNull CustomField customField);

    @GET
    @Path("/checkIfCustomFieldValuesExist")
    boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId);

    @GET
    @Path("/checkDuplicateLabel")
    boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                @QueryParam("label") String label);

    @POST
    @Path("/saveCustomFieldValues")
    List<CustomFieldValue> saveCustomFieldValues(@QueryParam("id") String id, List<CustomFieldValue> customFieldValues);

    @POST
    @Path("/updateProjectAudit")
    RealPropertyProject updateProjectAudit(@NotNull @QueryParam("id") String id, ProjectAudit projectAudit);

    @POST
    @Path("/updateProjectClassification")
    RealPropertyProject updateProjectClassification(@NotNull @QueryParam("id") String id, ProjectClassification projectClassification);

    @POST
    @Path("/updateProjectPriority")
    RealPropertyProject updateProjectPriority(@NotNull @QueryParam("id") String id, List<ProjectPriority> projectPriorityList);

    @POST
    @Path("/updateProjectAdditional")
    RealPropertyProject updateProjectAdditional(@NotNull @QueryParam("id") String id, ProjectAdditional projectAdditional);

    @POST
    @Path("/updateProjectProgramPlans")
    RealPropertyProject updateProjectProgramPlans(@NotNull @QueryParam("id") String id, ProjectProgramPlans projectProgramPlans);

    @POST
    @Path("/updateProjectDescription")
    RealPropertyProject updateProjectDescription(ProjectDescription projectDescription);

    @POST
    @Path("/updateProjectJustification")
    RealPropertyProject updateProjectJustification(ProjectJustification projectJustification);

    @POST
    @Path("/updateProjectRequestInfo")
    RealPropertyProject updateProjectRequestInfo(@NotNull @QueryParam("id") String id, ProjectRequest projectRequest);

    @POST
    @Path("/updateProjectRooms")
    RealPropertyProject updateProjectRooms(@NotNull @QueryParam("id") String id, List<SpaceRef> projectRooms);

    @POST
    @Path("/updateProjectZones")
    RealPropertyProject updateProjectZones(@NotNull @QueryParam("id") String id, List<ZoneRef> projectZones);

    @POST
    @Path("/updateProjectAssociatedProjects")
    RealPropertyProject updateProjectAssociatedProjects(@NotNull @QueryParam("id") String id, List<RealPropertyProjectRef> associatedProjects);

    @POST
    @Path("/updateProjectEnvironmentalImpacts")
    RealPropertyProject updateProjectEnvironmentalImpacts(@NotNull @QueryParam("id") String id, EnvironmentalImpactSummary environmentalImpactSummary);

    @POST
    @Path("/updateProjectAssignments")
    RealPropertyProject updateProjectAssignments(@NotNull @QueryParam("id") String id, List<ProjectAssign> projectAssignments);

    @POST
    @Path("/updateProjectChangeOrders")
    RealPropertyProject updateProjectChangeOrders(@NotNull @QueryParam("id") String id, ProjectChangeOrder projectChangeOrders);

    @GET
    @Path("/updateProjectActive")
    RealPropertyProject updateProjectActive(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("isActive") boolean isActive);

    @POST
    @Path("/updateProjectsActiveByFacilityIds")
    long updateProjectsActiveByFacilityIds(List<String> facilityIds);

    @POST
    @Path("/bulkUpdateProjectsActive")
    BulkUpdateResult bulkUpdateProjectsActive(@NotNull @QueryParam("isActive") boolean isActive, List<String> ids);

    @POST
    @Path("/saveProjectContacts")
    RealPropertyProject saveProjectContacts(@NotNull @QueryParam("id") String id, List<ProjectBusinessContact> contacts);

    @POST
    @Path("/saveProjectImpact")
    RealPropertyProject saveProjectImpact(@NotNull @QueryParam("id") String id, ProjectImpact projectImpact);

    @GET
    @Path("/removeProjectImpact")
    RealPropertyProject removeProjectImpact(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("impactId") String impactId);

    @GET
    @Path("/removeProjectChangeOrder")
    RealPropertyProject removeProjectChangeOrder(@NotNull @QueryParam("id") String id, @NotNull @QueryParam("changeOrderId") String changeOrderId);

    @POST
    @Path("/saveProjectAttachment")
    Attachment saveProjectAttachment(@QueryParam("projectId") String projectId, Attachment attachmentToSave);

    @GET
    @Path("/removeProjectAttachment")
    boolean removeProjectAttachment(@QueryParam("projectId") String projectId, @QueryParam("fileId") String fileId);

    @GET
    @Path("/getMaxProjectAttachmentSize")
    Integer getMaxProjectAttachmentSize();

    @POST
    @Path("/updateProjectRequirements")
    RealPropertyProject updateProjectRequirements(@NotNull @QueryParam("id") String id, List<RequirementRef> projectRequirements);

    @GET
    @Path("/migrateProjectRequirementAssociation")
    ProjectRequirementMigrationResult migrateProjectRequirementAssociation(
            @NotNull @QueryParam("requirementId") String requirementId, @NotNull @QueryParam("projectId") String projectId);

    @POST
    @Path("/migrateProjectWorkOrderAssociation")
    ProjectWorkOrderMigrationResult migrateProjectWorkOrderAssociation(ProjectWorkOrderMigration projectWorkOrderMigration);

    @GET
    @Path("/addAssociatedProject")
    RealPropertyProject addAssociatedProject(@NotNull @QueryParam("projectId") String projectId,
                                             @NotNull @QueryParam("associatedProjectId") String associatedProjectId);

    @POST
    @Path("/updateProjectAssets")
    RealPropertyProject updateProjectAssets(@NotNull @QueryParam("id") String id, List<AssetRef> projectAssets);

    @POST
    @Path("/updateProjectCapitalImprovement")
    RealPropertyProject updateProjectCapitalImprovement(@QueryParam("id") String id, ProjectCapitalImprovement projectCapitalImprovement);

    @POST
    @Path("/updateProjectHeader")
    RealPropertyProject updateProjectHeader(ProjectHeader projectHeader);

    @POST
    @Path("/updateProjectEstimate")
    RealPropertyProject updateProjectEstimate(@QueryParam("id")  String id, List<ProjectEstimate> projectEstimate);

    @POST
    @Path("/updateProjectDonate")
    RealPropertyProject updateProjectDonate(@QueryParam("id")  String id, ProjectDonate projectDonate);

    @POST
    @Path("/updateProjectMilestones")
    RealPropertyProject updateProjectMilestones(@NotNull @QueryParam("id") String id, List<ProjectMilestone> projectMilestones);

    @POST
    @Path("/updateProjectContracts")
    RealPropertyProject updateProjectContracts(@NotNull @QueryParam("id") String id, List<ProjectContract> projectContracts);

    @POST
    @Path("/updateProjectChecklist")
    RealPropertyProject updateProjectChecklist(@NotNull @QueryParam("id") String id, List<ProjectChecklist> projectChecklists);

    @GET
    @Path("/getProjectJournals")
    List<Journal> getProjectJournals(@QueryParam("projectId") String projectId);

    @POST
    @Path("/saveProjectJournal")
    RealPropertyProject saveProjectJournal(@QueryParam("projectId") String projectId, Journal journal);

    @GET
    @Path("/deleteProjectJournal")
    RealPropertyProject deleteProjectJournal(@QueryParam("projectId") String projectId, @QueryParam("journalId") String journalId);

    @POST
    @Path("/getProjectsByRequirement")
    List<RealPropertyProject> getProjectsByRequirement(Requirement requirement);

    @POST
    @Path("/getProjectDashboardStats")
    ProjectDashboardInfo getProjectDashboardStats(List<String> facilityIds);

    @POST
    @Path("/getProjectsByJournalActionInfo")
    List<ProjectJournalActionInfo> getProjectsByJournalActionInfo(List<String> facilityIds);

    @POST
    @Path("/getProjectProjectedMilestoneDueDateInfo")
    List<ProjectMilestoneDueInfo> getProjectProjectedMilestoneDueDateInfo(List<String> facilityIds);

    @POST
    @Path("/assignWorkOrderToProject")
    RealPropertyProject assignWorkOrderToProject(@NotNull @QueryParam("id") String id, WorkOrder workOrder);

    @GET
    @Path("/getProjectStatusCountByFacilityId")
    long getProjectStatusCountByFacilityId(@QueryParam("facilityId") String facilityId, @QueryParam("isActive") Boolean isActive);

    @GET
    @Path("/getActiveProjectCountByAssetId")
    long getActiveProjectCountByAssetId(@NotNull @QueryParam("assetId") String assetId);

    @GET
    @Path("/getProjectsByAssetId")
    List<RealPropertyProject> getProjectsByAssetId(@NotNull @QueryParam("assetId") String assetId);

    @POST
    @Path("/updateProjectCompleteOrCancelDate")
    RealPropertyProject updateProjectCompleteOrCancelDate(@NotNull @QueryParam("id") String id,
                                                          @NotNull @QueryParam("action") EProjectWorkflowActionName action,
                                                          @QueryParam("fromStepName") String fromStepName);

    @POST
    @Path("updateProjectOnWorkflowAction")
    public RealPropertyProject updateProjectOnWorkflowAction(ProjectWorkflowActionInput actionInput);

    @GET
    @Path("/cancelLegacyProject")
    RealPropertyProject cancelLegacyProject(@NotNull @QueryParam("id") String id);
    
    @GET
    @Path("/completeLegacyProject")
    RealPropertyProject completeLegacyProject(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/addComment")
    List<ProjectComment> addComment(@QueryParam("projectId") String projectId, ProjectComment comment);

    @POST
    @Path("/saveComment")
    List<ProjectComment> saveComment(@QueryParam("projectId") String projectId, ProjectComment comment);

    @POST
    @Path("/removeComment")
    List<ProjectComment> removeComment(@QueryParam("projectId") String projectId, ProjectComment comment);

    @GET
    @Path("/getOpenProjectCountByFacilityId")
    long getOpenProjectCountByFacilityId(@NotNull @QueryParam("facilityId") String facilityId);

    @GET
    @Path("getProjectsBySiteDodaacAndDmlssProjectSerial")
    List<RealPropertyProject> getProjectsBySiteDodaacAndDmlssProjectSerial(
            @NotNull @QueryParam("siteDodaac") String siteDodaac,
            @NotNull @QueryParam("dmlssProjectSerial") Integer dmlssProjectSerial);

    @GET
    @Path("isContactInProject")
    boolean isContactInProject(@NotNull @QueryParam("contactId") String contactId);

    
    @POST
    @Path("/saveRequestFunds")
    RealPropertyProject saveRequestFunds(@NotNull @QueryParam("projectId") String projectId, List<RealPropertyProjectFund> requestFundList);
    
    @POST
    @Path("/saveProgrammedFunds")
    RealPropertyProject saveProgrammedFunds(@NotNull @QueryParam("projectId") String projectId, List<RealPropertyProjectFund> programmedFundList);

    @POST
    @Path("/saveFundUpdateBusinessEvent")
    BusinessEventHistory saveFundUpdateBusinessEvent(@NotNull @QueryParam("projectId") String projectId, @NotNull @QueryParam("eventType") String eventType, RPProjectBusinessEvent event);

}
