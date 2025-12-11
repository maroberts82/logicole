package logicole.servers.realpropertyproject;

import logicole.apis.realpropertyproject.IProjectMicroserviceApi;
import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.HealthCheckResult;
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
import logicole.common.servers.servers.Microservice;
import logicole.servers.realpropertyproject.business.ProjectManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class ProjectMicroservice extends Microservice implements IProjectMicroserviceApi {

    public ProjectMicroservice() {
        super("Real Property Project");
    }

    @Inject
    private ProjectManager projectManager;

	@Override
	@PostConstruct
	protected void postConstruct(){
		manager = projectManager;
	}

	
	@Override
    public HealthCheckResult checkHealth() {
        return projectManager.checkHealth();
    }

	@Override
	public SearchResult<RealPropertyProject> getProjectSearchResults(SearchInput searchInput) {
		return projectManager.aggregateSearchProject(searchInput);
	}

	@Override
	public ESearchEngine getProjectSearchEngine() {
		return projectManager.getProjectSearchEngine();
	}

	@Override
	public RealPropertyProject getProjectById(String id) {
		return projectManager.getProjectById(id);
	}

	@Override
	public List<RealPropertyProject> getProjectsByIds(List<String> ids) {
		return projectManager.getProjectsByIds(ids);
	}

	@Override
	public List<RealPropertyProject> getProjectByIds(List<RealPropertyProject> projects) {
		return projectManager.getProjectByIds(projects);
	}

	@Override
	public List<RealPropertyProject> getProjectsByFacilityId(String facilityId) {
		return projectManager.getProjectsByFacilityId(facilityId);
	}

	@Override
	public List<RealPropertyProject> getProjectsByFacilityIds(RealPropertyProject project) {
		return projectManager.getProjectsByFacilityIds(project);
	}

	@Override
	public List<RealPropertyProject> getProjectsByRoomId(String roomId) {
		return projectManager.getProjectsByRoomId(roomId);
	}

	@Override
	public long getProjectCountInSpace(String spaceId, String spaceIdentifier) {
		return projectManager.getProjectCountInSpace(spaceId, spaceIdentifier);
	}

	@Override
	public List<RealPropertyProject> getProjectsByRequirmentId(String requirementId) {
		return projectManager.getProjectsByRequirmentId(requirementId);
	}

	@Override
	public List<AssociatedRecordsWithRoom<RealPropertyProject>> getProjectsByRoomIds(List<String> roomIds) {
		return projectManager.getProjectsByRoomIds(roomIds);
	}

	@Override
	public RealPropertyProject createProject(RealPropertyProject project) {
    	return projectManager.createProject(project);
	}

	@Override
	public List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId) {
		return projectManager.getAllCustomFields(customizableTypeId);
	}

	@Override
	public List<CustomFieldValue> getAllCustomFieldValues(String id) {
		return projectManager.getAllCustomFieldValues(id);
	}

	@Override
	public CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
									  @NotNull CustomField customField) {
		return projectManager.addCustomField(maxCustomFieldRecords, customField);
	}

	@Override
	public CustomField updateCustomField(@NotNull CustomField customField) {
		return projectManager.updateCustomField(customField);
	}

	@Override
	public void deleteCustomField(@NotNull CustomField customField) {
		projectManager.deleteCustomField(customField);
	}

	@Override
	public boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId) {
		return projectManager.checkIfCustomFieldValuesExist(customFieldId);
	}

	@Override
	public boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
									   String label) {
		return projectManager.checkDuplicateLabel(customizableTypeId, label);
	}

	@Override
	public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
		return projectManager.saveCustomFieldValues(id, customFieldValues);
	}

	@Override
	public RealPropertyProject updateProjectAudit(String id, ProjectAudit projectAudit) {
		return projectManager.updateProjectAudit(id, projectAudit);
	}

	@Override
	public RealPropertyProject updateProjectClassification(String id, ProjectClassification projectClassification) {
		return projectManager.updateProjectClassification(id, projectClassification);
	}

	@Override
	public RealPropertyProject updateProjectPriority(String id, List<ProjectPriority> projectPriorityList) {
		return projectManager.updateProjectPriority(id, projectPriorityList);
	}

	@Override
	public RealPropertyProject updateProjectAdditional(String id, ProjectAdditional projectAdditional) {
		return projectManager.updateProjectAdditional(id, projectAdditional);
	}

	@Override
	public RealPropertyProject updateProjectProgramPlans(String id, ProjectProgramPlans projectProgramPlans) {
		return projectManager.updateProjectProgramPlans(id, projectProgramPlans);
	}

	@Override
	public RealPropertyProject updateProjectDescription(ProjectDescription projectDescription) {
		return projectManager.updateProjectDescription(projectDescription);
	}

	@Override
	public RealPropertyProject updateProjectJustification(ProjectJustification projectJustification) {
		return projectManager.updateProjectJustification(projectJustification);
	}

	@Override
	public RealPropertyProject updateProjectRequestInfo(String id, ProjectRequest projectRequest) {
		return projectManager.updateProjectRequestInfo(id, projectRequest);
	}

	@Override
	public RealPropertyProject updateProjectRooms(String id, List<SpaceRef> projectRooms) {
		return projectManager.updateProjectRooms(id, projectRooms);
	}

	@Override
	public RealPropertyProject updateProjectZones(String id, List<ZoneRef> projectZones) {
		return projectManager.updateProjectZones(id, projectZones);
	}

	@Override
	public RealPropertyProject updateProjectAssociatedProjects(String id, List<RealPropertyProjectRef> associatedProjects) {
		return projectManager.updateProjectAssociatedProjects(id, associatedProjects);
	}

	@Override
	public RealPropertyProject updateProjectEnvironmentalImpacts(String id, EnvironmentalImpactSummary environmentalImpactSummary) {
		return projectManager.updateProjectEnvironmentalImpacts(id, environmentalImpactSummary);
	}

	@Override
	public RealPropertyProject updateProjectAssignments(String id, List<ProjectAssign> projectAssignments) {
		return projectManager.updateProjectAssignments(id, projectAssignments);
	}

	@Override
	public RealPropertyProject updateProjectChangeOrders(String id, ProjectChangeOrder projectChangeOrders) {
		return projectManager.updateProjectChangeOrders(id, projectChangeOrders);
	}

	@Override
    public RealPropertyProject updateProjectActive(String id, boolean isActive) {
    	return projectManager.updateProjectActive(id, isActive);
    }

    @Override
	public RealPropertyProject cancelLegacyProject(String id) {
		return projectManager.cancelLegacyProject(id);
	}

    @Override
	public RealPropertyProject completeLegacyProject(@NotNull String id) {
		return projectManager.completeLegacyProject(id);
	}
    
    @Override
	public long updateProjectsActiveByFacilityIds(List<String> facilityIds) {
		return projectManager.updateProjectsActiveByFacilityIds(facilityIds);
	}

    @Override
    public BulkUpdateResult bulkUpdateProjectsActive(boolean isActive, List<String> ids) {
		return projectManager.bulkUpdateProjectsActive(ids, isActive);
    }

    @Override
	public RealPropertyProject saveProjectContacts(String id, List<ProjectBusinessContact> contacts) {
    	return projectManager.saveProjectContacts(id, contacts);
	}

    @Override
    public RealPropertyProject saveProjectImpact(String id, ProjectImpact projectImpact) {
		return projectManager.saveProjectImpact(id, projectImpact);
    }

    @Override
	public RealPropertyProject removeProjectImpact(String id, String impactId) {
		return projectManager.removeProjectImpact(id, impactId);
	}

	@Override
	public RealPropertyProject removeProjectChangeOrder(String id, String changeOrderId) {
		return projectManager.removeProjectChangeOrder(id, changeOrderId);
	}

	@Override
	public Attachment saveProjectAttachment(String projectId, Attachment attachmentToSave) {
		return projectManager.saveProjectAttachment(projectId, attachmentToSave);
	}

	@Override
	public boolean removeProjectAttachment(String projectId, String fileId) {
		return projectManager.removeProjectAttachment(projectId, fileId);
	}

	@Override
	public Integer getMaxProjectAttachmentSize() {
		return projectManager.getMaxProjectAttachmentSize();
	}

	@Override
	public RealPropertyProject updateProjectRequirements(String id, List<RequirementRef> projectRequirements) {
		return projectManager.updateProjectRequirements(id, projectRequirements);
	}

	@Override
	public ProjectRequirementMigrationResult migrateProjectRequirementAssociation(String requirementId, String projectId) {
		return projectManager.migrateProjectRequirementAssociation(requirementId, projectId);
	}

	@Override
	public ProjectWorkOrderMigrationResult migrateProjectWorkOrderAssociation(ProjectWorkOrderMigration projectWorkOrderMigration) {
		return projectManager.migrateProjectWorkOrderAssociation(projectWorkOrderMigration);
	}

	@Override
	public RealPropertyProject updateProjectAssets(String id, List<AssetRef> projectAssets) {
		return projectManager.updateProjectAssets(id, projectAssets);
	}

	@Override
	public RealPropertyProject addAssociatedProject(String projectId, String associatedProjectId) {
		return projectManager.addAssociatedProject(projectId, associatedProjectId);
	}

	@Override
	public RealPropertyProject updateProjectCapitalImprovement(String id, ProjectCapitalImprovement projectCapitalImprovement) {
		return projectManager.updateProjectCapitalImprovement(id, projectCapitalImprovement);
	}

	@Override
	public RealPropertyProject getProjectByProjectNumber(String projectNumber) {
		return projectManager.getProjectByProjectNumber(projectNumber);
	}

	@Override
	public RealPropertyProject updateProjectHeader(ProjectHeader projectHeader) {
		return projectManager.updateProjectHeader(projectHeader);
	}

	@Override
	public RealPropertyProject updateProjectEstimate(String id, List<ProjectEstimate> projectEstimate) {
		return projectManager.updateProjectEstimate(id, projectEstimate);
	}
	@Override
	public RealPropertyProject updateProjectDonate(String id, ProjectDonate projectDonate) {
		return projectManager.updateProjectDonate(id, projectDonate);
	}

	@Override
	public RealPropertyProject updateProjectMilestones(String id, List<ProjectMilestone> projectMilestones) {
		return projectManager.updateProjectMilestones(id, projectMilestones);
	}

	@Override
	public RealPropertyProject updateProjectContracts(String id, List<ProjectContract> projectContracts) {
		return projectManager.updateProjectContracts(id, projectContracts);
	}

	@Override
	public RealPropertyProject updateProjectChecklist(String id, List<ProjectChecklist> projectChecklists) {
		return projectManager.updateProjectChecklist(id, projectChecklists);
	}
	@Override
	public List<Journal> getProjectJournals(String projectId) {
		return projectManager.getProjectJournals(projectId);
	}

	@Override
	public RealPropertyProject saveProjectJournal(String projectId, Journal journal) {
		return projectManager.saveProjectJournal(projectId, journal);
	}

	@Override
	public RealPropertyProject deleteProjectJournal(String projectId, String journalId) {
		return projectManager.deleteProjectJournal(projectId, journalId);
	}

	@Override
	public List<RealPropertyProject> getProjectsByRequirement(Requirement requirement) {
		return projectManager.getProjectsByRequirement(requirement);
	}

	@Override
	public ProjectDashboardInfo getProjectDashboardStats(List<String> facilityIds) {
		return projectManager.getProjectDashboardStats(facilityIds);
	}

	@Override
	public List<ProjectJournalActionInfo> getProjectsByJournalActionInfo(List<String> facilityIds) {
		return projectManager.getProjectsByJournalActionInfo(facilityIds);
	}

	@Override
	public List<ProjectMilestoneDueInfo> getProjectProjectedMilestoneDueDateInfo(List<String> facilityIds) {
		return projectManager.getProjectProjectedMilestoneDueDateInfo(facilityIds);
	}

    @Override
    public RealPropertyProject assignWorkOrderToProject(String id, WorkOrder workOrder) {
        return projectManager.assignWorkOrderToProject(id, workOrder);
    }

    @Override
	public long getProjectStatusCountByFacilityId(String facilityId, Boolean isActive){
    	return projectManager.getProjectStatusCountByFacilityId(facilityId, isActive);
	}

    @Override
	public long getActiveProjectCountByAssetId(String assetId) {
		return projectManager.getActiveProjectCountByAssetId(assetId);
	}

	@Override
	public List<RealPropertyProject> getProjectsByAssetId(String assetId) {
		return projectManager.getProjectsByAssetId(assetId);
	}

	@Override
	public RealPropertyProject updateProjectCompleteOrCancelDate(String id, EProjectWorkflowActionName action, String fromStepName) {
		return projectManager.updateProjectCompleteOrCancelDate(id, action, fromStepName);
	}


	@Override
	public List<ProjectComment> addComment(String projectId, ProjectComment comment) {
		return projectManager.addComment(projectId,comment);
	}

	@Override
	public List<ProjectComment> saveComment(String projectId, ProjectComment comment) {
		return projectManager.saveComment(projectId,comment);
	}

	@Override
	public List<ProjectComment> removeComment(String projectId, ProjectComment comment) {
		return projectManager.removeComment(projectId,comment);
	}

	@Override
	public long getOpenProjectCountByFacilityId(String facilityId) {
		return projectManager.getOpenProjectCountByFacilityId(facilityId);
	}

	@Override
	public RealPropertyProject updateProjectOnWorkflowAction(ProjectWorkflowActionInput actionInput) {
		return projectManager.updateProjectOnWorkflowAction(actionInput);
	}

	@Override
	public List<RealPropertyProject> getProjectsBySiteDodaacAndDmlssProjectSerial(String siteDodaac, Integer dmlssProjectSerial) {
		return projectManager.getProjectsBySiteDodaacAndDmlssProjectSerial(siteDodaac, dmlssProjectSerial);
	}

	@Override
	public boolean isContactInProject(String contactId) {
		return projectManager.isContactInProject(contactId);
	}


	@Override
	public RealPropertyProject saveRequestFunds(@NotNull String projectId, List<RealPropertyProjectFund> requestFundList) {
		return projectManager.saveRequestFunds(projectId, requestFundList);
	}

	@Override
	public RealPropertyProject saveProgrammedFunds(@NotNull String projectId, List<RealPropertyProjectFund> programmedFundList) {
		return projectManager.saveProgrammedFunds(projectId, programmedFundList);
	}

	@Override
	public BusinessEventHistory saveFundUpdateBusinessEvent(@NotNull String projectId,
															@NotNull String eventType, RPProjectBusinessEvent event) {
		return projectManager.saveFundUpdateBusinessEvent(projectId, eventType, event);
	}

}
