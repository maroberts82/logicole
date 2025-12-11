package logicole.gateway.services.realpropertyproject;

import logicole.apis.realpropertyproject.IProjectMicroserviceApi;
import logicole.common.crossservice.sync.EDataReferenceEventType;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Journal;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.BusinessContactRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.AssetSummary;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.ECommodityCodeUsageType;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.FundingNodeDTO;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.datamigration.CommodityCodeRefMigrationWrapper;
import logicole.common.datamodels.finance.request.CommonFinanceRequest;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.FmFinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.FailedItem;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.realproperty.DmlssRealPropertyFunding;
import logicole.common.datamodels.realproperty.RealPropertyFunding;
import logicole.common.datamodels.realproperty.RealPropertyFundingNodeSummary;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCodeRef;
import logicole.common.datamodels.realpropertyproject.RPPlanFinanceRequestFundInfo;
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.RequirementSummary;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectContractType;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectEstimateType;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectPriorityType;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectCode;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectCodeRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectType;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectTypeRef;
import logicole.common.datamodels.realpropertyproject.project.ConstructionFundDetail;
import logicole.common.datamodels.realpropertyproject.project.ProjectAdditional;
import logicole.common.datamodels.realpropertyproject.project.ProjectAssign;
import logicole.common.datamodels.realpropertyproject.project.ProjectAudit;
import logicole.common.datamodels.realpropertyproject.project.ProjectBulkUpdate;
import logicole.common.datamodels.realpropertyproject.project.ProjectBusinessContact;
import logicole.common.datamodels.realpropertyproject.project.ProjectCapitalImprovement;
import logicole.common.datamodels.realpropertyproject.project.ProjectChangeOrder;
import logicole.common.datamodels.realpropertyproject.project.ProjectChangeOrderFunding;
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
import logicole.common.datamodels.realpropertyproject.project.ProjectWorkOrderMigration;
import logicole.common.datamodels.realpropertyproject.project.ProjectWorkOrderMigrationResult;
import logicole.common.datamodels.realpropertyproject.project.RPProjectBusinessEvent;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.EProjectWorkflowActionName;
import logicole.common.datamodels.realpropertyproject.workflow.EProjectWorkflowStepName;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowActionName;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowStepName;
import logicole.common.datamodels.realpropertyproject.workflow.ProjectWorkflowActionInput;
import logicole.common.datamodels.realpropertysection.Section;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.realpropertysection.SectionSummary;
import logicole.common.datamodels.space.AssociatedRecordsWithRoom;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorPlanLegendEntry;
import logicole.common.datamodels.space.GraphicalSearchRecord;
import logicole.common.datamodels.space.Occupant;
import logicole.common.datamodels.space.OccupantRef;
import logicole.common.datamodels.space.RoomMetadata;
import logicole.common.datamodels.space.RoomRelatedRecordCounts;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.Zone;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.space.lookupdata.FloorPlanLayer;
import logicole.common.datamodels.system.EBusinessArea;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStepSummary;
import logicole.common.datamodels.workorder.Comment;
import logicole.common.datamodels.workorder.EEnvironmentalImpact;
import logicole.common.datamodels.workorder.EnvironmentalImpactSummary;
import logicole.common.datamodels.workorder.ImpactArea;
import logicole.common.datamodels.workorder.ImpactOccupant;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.UnauthorizedException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.asset.AssetService;
import logicole.gateway.services.asset.BusinessContactService;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import logicole.gateway.services.finance.FinanceAdminService;
import logicole.gateway.services.finance.FinanceDataMigrationService;
import logicole.gateway.services.finance.FinanceProcessingService;
import logicole.gateway.services.finance.FinanceReferenceDataService;
import logicole.gateway.services.finance.FinanceValidationService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.FacilityService;
import logicole.gateway.services.realproperty.RealPropertyLookupService;
import logicole.gateway.services.realpropertyproject.workflow.ProjectWorkflowService;
import logicole.gateway.services.realpropertyproject.workflow.util.ProjectLegacyWorkflowUtil;
import logicole.gateway.services.realpropertysection.SectionService;
import logicole.gateway.services.spacemanagement.DrawingService;
import logicole.gateway.services.spacemanagement.SpaceManagementService;
import logicole.gateway.services.system.TagService;
import logicole.gateway.services.workorder.WorkOrderService;
import org.apache.commons.collections.CollectionUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.QueryParam;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@ApplicationScoped
public class ProjectService extends BaseGatewayService<IProjectMicroserviceApi> {

	public static final String FM_COMMODITY_USAGE_TYPE = "Facility Management";

	@Inject
	private ProjectLegacyWorkflowUtil legacyWorkflowUtil;

	@Inject
	AssetService assetService;

	@Inject
	BusinessContactService businessContactService;

	@Inject
	DrawingService drawingService;

	@Inject
	FacilityService facilityService;

	@Inject
	FileManagerAdminService fileManagerAdminService;

	@Inject
	OrganizationService organizationService;

	@Inject
	ProjectLookupService projectLookupService;

	@Inject
	RequirementService requirementService;

	@Inject
	ProjectWorkflowService workflowService;

	@Inject
	SectionService sectionService;

	@Inject
	SpaceManagementService spaceManagementService;

	@Inject
	TagService tagService;

	@Inject
	WorkOrderService workOrderService;

	@Inject
    private FinanceAdminService financeAdminService;

	@Inject
	private FinanceReferenceDataService financeReferenceDataService;
	@Inject
	private FinanceProcessingService financeProcessingService;

	@Inject
	private FinanceValidationService financeValidationService;
	
	@Inject
    private FinanceDataMigrationService financeDataMigrationService;
	@Inject
    private RealPropertyLookupService realPropertyLookupService;

	private static final String INVALID_ATTACHMENT_MSG  = "Attachment is missing or is not valid";

	public ProjectService() {
        super("Project");
    }

    private String getFirstFacilityRefsName(RealPropertyProject propertyProject){
        String facilityName = null;
        if(propertyProject.facilityRefList != null && !propertyProject.facilityRefList.isEmpty()){
            FacilityRef facilityRef = propertyProject.facilityRefList.get(0);
            if(facilityRef != null && !StringUtil.isEmptyOrNull(facilityRef.name)){
                facilityName = facilityRef.name;
            }
        }
        return facilityName;
    }

	private void validateProjectUserAccess(@NotNull RealPropertyProject project) {
		if (!OrganizationConstants.isRootOrDevUser(currentUserBT.getCurrentNodeId())
				&& !project.managedByNodeRef.ancestry.contains(currentUserBT.getCurrentNodeId())) {
			throw new UnauthorizedException("Unauthorized access");
		}
	}

    public List<ProjectSummary> getAllProjectsByFacilityId(@NotNull String facilityId) {
        List<RealPropertyProject> propertyProjects = microservice.getProjectsByFacilityId(facilityId);
        List<ProjectSummary> projectSummaries = new ArrayList<>();

        for(RealPropertyProject propertyProject : propertyProjects){
            ProjectSummary projectSummary = convertProjectToProjectSummary(propertyProject);
            projectSummaries.add(projectSummary);
        }
        return projectSummaries;
    }

    public SearchResult<ProjectSummary> getProjectSearchResults( SearchInput searchInput) {
        ESearchEngine searchEngine = microservice.getProjectSearchEngine();
        if ( searchEngine.equals(ESearchEngine.ELASTIC) ) {
            throw new ApplicationException("Elastic search is not supported now");
        }
        else {
        	if (StringUtil.isEmptyOrNull(searchInput.searchText) ||
        			searchInput.searchText.trim().length() < 3) {
        		throw new ApplicationException("Search criteria must be at least 3 characters");
        	}

            organizationService.setRPFuncFilterInSearch(searchInput);
            SearchResult<RealPropertyProject> searchResult = microservice.getProjectSearchResults(searchInput);
            SearchResult<ProjectSummary> convertedResult = new SearchResult<>();
            convertedResult.aggregations = searchResult.aggregations;

            if (!ListUtil.isEmpty(searchResult.results)) {
                List<ProjectSummary> allProjectSummaries = new ArrayList<>();

                for (RealPropertyProject project : searchResult.results) {
                     allProjectSummaries.add(convertProjectToProjectSummary(project));
                }

                convertedResult.results = allProjectSummaries;
                convertedResult.total = searchResult.total;
                convertedResult.limit = searchResult.limit;
            }
            return convertedResult;
        }

    }

    public SearchResult<ProjectSummary> getProjectSearchResultsByRoomId(String roomId, SearchInput searchInput) {
        ESearchEngine searchEngine = microservice.getProjectSearchEngine();
        if (searchEngine.equals(ESearchEngine.ELASTIC)) {
            throw new ApplicationException("Elastic search is not supported now");
        } else {
            SearchResult<RealPropertyProject> searchResult = microservice.getProjectSearchResults(searchInput);
            SearchResult<ProjectSummary> convertedResult = new SearchResult<>();
            convertedResult.aggregations = searchResult.aggregations;

            if (!ListUtil.isEmpty(searchResult.results)) {
                List<ProjectSummary> allProjectSummaries = new ArrayList<>();

                for (RealPropertyProject project : searchResult.results) {
                    if (project.spaceRefList != null){
                        for (SpaceRef spaceRef : project.spaceRefList) {
                            if (roomId == null || roomId.equals(spaceRef.id)) {
                                allProjectSummaries.add(convertProjectToProjectSummary(project));
                            }
                        }
                    }
                }

                convertedResult.results = allProjectSummaries;
                convertedResult.total = (long) convertedResult.results.size();
            }
            return convertedResult;
        }
    }

	private ProjectSummary convertProjectToProjectSummary(RealPropertyProject project) {
		ProjectSummary summary = new ProjectSummary();
		summary.id = project.getId();
		summary.projectNumber = project.projectNumber;
		summary.dmlssProjectNumber = project.dmlssProjectNumber;
		summary.projectTitle = project.title;
		summary.isProjectActive = project.isRecordActive;

		if (project.projectCompleteDate != null) {
			summary.projectCompleteDate = project.projectCompleteDate;
			summary.projectActualCompOrCancelDate = project.projectCompleteDate;
		}

		if (project.capitalImprovement != null) {
			summary.placedInServiceDate = project.capitalImprovement.placedInServiceDate;
			summary.recordedCost = project.capitalImprovement.recordedCost;
			summary.estimatedUsefulQuantity = project.capitalImprovement.estimatedUsefulQuantity;
			if (project.capitalImprovement.capitalImproveReasonRef != null) {
				summary.capitalImprovementCode = project.capitalImprovement.capitalImproveReasonRef.code;
			}
		}

		if ( project.projectClassification != null ) {
			if (!ListUtil.isEmpty(project.projectClassification.typeRefList)) {
				Set<String> allTypes = project.projectClassification.typeRefList.stream().map(typeRef -> typeRef.type).collect(Collectors.toSet()) ;
				summary.projectType = String.join(", ", allTypes);
			}

			if (!ListUtil.isEmpty(project.projectClassification.rpirTypeRefList)) {
				Set<String> allTypes = project.projectClassification.rpirTypeRefList.stream().map(typeRef -> typeRef.type).collect(Collectors.toSet()) ;
				summary.rpirProjectType = String.join(", ", allTypes);
			}

			if (!ListUtil.isEmpty(project.projectClassification.codeRefList)) {
				Set<String> allCodes = project.projectClassification.codeRefList.stream().map(codeRef -> codeRef.code).collect(Collectors.toSet()) ;
				summary.projectCode = String.join(", ", allCodes);
			}

			summary.designFiscalYear = project.projectClassification.designFiscalYear;
			summary.constructionFiscalYear = project.projectClassification.workFiscalYear;
            summary.projectCancelDate = project.projectCancelDate;
		}

		if (project.milestoneList != null) {
			ProjectMilestone lastMilestone = getLastCompletedMilestone(project.milestoneList);
			if (lastMilestone != null) {
				if (lastMilestone.milestoneRef != null) {
					summary.lastCompletedMilestoneCode = lastMilestone.milestoneRef.code;
				}
			}
		}

		if (project.siteRef != null)
			summary.siteName = project.siteRef.name;

		summary.roomIdList = new ArrayList<>();
		if (project.spaceRefList != null) {
			for (SpaceRef spaceRef: project.spaceRefList){
				summary.roomIdList.add(spaceRef.id);
			}
		}
        if (summary.projectCompleteDate != null) {
		   summary.projectActualCompOrCancelDate = summary.projectCompleteDate;
	    } else {
        	if (summary.projectCancelDate != null) {
				summary.projectActualCompOrCancelDate = summary.projectCancelDate;
			}
		}

        summary.workflowCurrentStepName = getWorkflowCurrentStepName(project.getWorkflowState());
		summary.workflowPreviousActionName = getWorkflowPreviousActionName(project.getWorkflowState());

		return summary;
	}

    private ProjectMilestone getLastCompletedMilestone(List<ProjectMilestone> milestoneList) {
    	if ( ListUtil.isEmpty(milestoneList))
    		return null;

    	ProjectMilestone lastMilestone = null;
    	for ( ProjectMilestone milestone : milestoneList ) {
    		if (lastMilestone == null || lastMilestone.projectedCompletionDate.before(milestone.projectedCompletionDate))
    			lastMilestone = milestone;
    	}

    	return lastMilestone;
    }

	public RealPropertyProject buildWorkflowFromLegacyData(String projectId, boolean refreshWorkflow) {
		RealPropertyProject project = microservice.getProjectById(projectId);
		validateProject(project);

		if (project.isRecordActive == null) {
			throw new ApplicationException(
					String.format(
							"RealPropertyProject isRecordActive is not populated, Project %s", projectId));
		}

	/*	if (ListUtil.isEmpty(project.comments)) {
			throw new ApplicationException(
					String.format(
							"RealPropertyProject comments not populated (necessary to build workflow), Project %s", projectId));
		}*/

		if (refreshWorkflow) {
			project.workflowState = null;
		}

		try {
			buildWorkflowFromLegacyData(project);
		} catch (Exception e) { // Must be Exception; ApplicationException doesn't bubble up properly from workflow code
			// Perform one retry in case exception was due to DB replica set sync issue
			project.workflowState = null;
			buildWorkflowFromLegacyData(project);
		}

		return microservice.getProjectById(projectId);
	}

	private void buildWorkflowFromLegacyData(RealPropertyProject project) {
		if (project.workflowState == null) {
			startWorkflow(project);
		}

		ProjectLegacyWorkflowUtil.ELegacyStatus status = legacyWorkflowUtil.getProjectStatus(project);
		if (status == null) {
			throw new ApplicationException(
					String.format("Unable to determine legacy status, Project %s", project.getId()));
		}
		logger.info("Latest status for legacy Project {} determined to be {}. Current workflowState is {}",
				project.getId(), status.getDisplayText(), project.workflowState.currentStep.name);

		buildWorkflowFromLegacyData(project, status);
	}

	private void buildWorkflowFromLegacyData(RealPropertyProject project, ProjectLegacyWorkflowUtil.ELegacyStatus status) {
		switch (status) {
			case CREATED:  // no action needed, already taken care of when Project was created
				break;
			case IN_PROGRESS:
				legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.SEND_FOR_FUNDS_APPROVAL);
				break;
			case COMPLETED:
				legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.SEND_FOR_FUNDS_APPROVAL);
				legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.COMPLETE);
				//legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.ACCEPT);
				microservice.completeLegacyProject(project.getId());
				break;
			case CANCELLED:
				legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.CANCEL);
				//legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.ACCEPT);
				microservice.cancelLegacyProject(project.getId());
				break;
			case COMPLETED_INACTIVE:
				legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.SEND_FOR_FUNDS_APPROVAL);
				legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.COMPLETE);
				legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.ACCEPT);
				microservice.completeLegacyProject(project.getId());
				microservice.updateProjectActive(project.getId(), false);
				break;
			case CANCELLED_INACTIVE:
				legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.CANCEL);
				legacyExecuteWorkflowAction(project.getId(), EProjectWorkflowActionName.ACCEPT);
				microservice.cancelLegacyProject(project.getId());
				microservice.updateProjectActive(project.getId(), false);
				break;
			default:
				throw new ApplicationException(String.format(
						"Unable to build legacy Workflow for Project %s", project.getId()));
		}
	}

	private void legacyExecuteWorkflowAction(String projectId, EProjectWorkflowActionName actionName) {
		RealPropertyProject project = microservice.getProjectById(projectId);
		ProjectWorkflowActionInput actionInput = new ProjectWorkflowActionInput();
		actionInput.projectId = project.getId();
		actionInput.action = actionName;
		actionInput.comments = "Populating workflow information based on legacy DMLSS milestone data";
		logger.info("Executing workflow action {} for legacy Project {}", actionName.displayText, projectId);
		executeWorkflowAction(actionInput);
	}

	private Facility findFacilityById(String facilityId, List<Facility> facilityList) {
        Predicate<Facility> facilityFilter = facility -> facility.getId().equals(facilityId);
        Optional<Facility> facility = facilityList.stream().filter(facilityFilter).findAny();

        return facility.isPresent() ? facility.get() : null;
    }

	public RealPropertyProject getProjectById(String id) {
		RealPropertyProject project = microservice.getProjectById(id);
		validateProjectUserAccess(project);
		return project;
	}

	public List<ProjectSummary> getProjectByIds(List<RealPropertyProject> projects) {
		List<RealPropertyProject> projectList = microservice.getProjectByIds(projects);
		List<ProjectSummary> projectSummaries = new ArrayList<>();

		if (projectList != null) {
			for (RealPropertyProject project : projectList) {
				ProjectSummary summary = new ProjectSummary();
				summary = convertProjectToProjectSummary(project);
				projectSummaries.add(summary);
			}
		}
		return projectSummaries;
	}

	public List<RealPropertyProject> getProjectsByFacilityId(String facilityId) {
		return microservice.getProjectsByFacilityId(facilityId);
	}

    public List<ProjectSummary> getProjectsByFacilityIds(RealPropertyProject project) {
		List<RealPropertyProject> availableProjects = microservice.getProjectsByFacilityIds(project);
		List<ProjectSummary> projectSummaries = new ArrayList<>();

		if (availableProjects != null) {
			for (RealPropertyProject projects : availableProjects) {
				ProjectSummary summary = new ProjectSummary();
				summary = convertProjectToProjectSummary(projects);
				projectSummaries.add(summary);
			}
		}
		return projectSummaries;
	}

	public List<OccupantRef> getOccupantRefsByFacilityIds(List<String> facilityIds, boolean isActive) {
    	List<SiteRef> siteRefs = facilityService.getSiteRefsByFacilityIds(facilityIds, isActive);
    	List<String> siteIds = new ArrayList<>();
		for (SiteRef siteRef : siteRefs) {
			siteIds.add(siteRef.id);
		}
		List<Occupant> occupants = spaceManagementService.getActiveOccupantsBySiteIds(siteIds, isActive);
		return occupants.stream().map(Occupant::getRef).collect(Collectors.toList());
	}

	public List<RealPropertyProject> getProjectsByRoomId(String roomId) {
		return microservice.getProjectsByRoomId(roomId);
	}

	public long getProjectCountInSpace(String spaceId, String spaceIdentifier) {
		return microservice.getProjectCountInSpace(spaceId, spaceIdentifier);
	}

    public List<ProjectSummary> getProjectSummariesByRoomId(String roomId) {
        List<RealPropertyProject> projects = getProjectsByRoomId(roomId);
        List<ProjectSummary> projectSummaries = new ArrayList<>();

        if (projects != null) {
            for (RealPropertyProject project : projects) {
                ProjectSummary summary = new ProjectSummary();
                summary = convertProjectToProjectSummary(project);
                projectSummaries.add(summary);
            }
        }
        return projectSummaries;
    }

	public List<RealPropertyProject> getProjectsByRequirmentId(String requirementId) {
		return microservice.getProjectsByRequirmentId(requirementId);
	}

	public List<RequirementSummary> getAvailableRequirementsForProject(RealPropertyProject project) {
		return requirementService.getAvailableRequirementsForProject(project);
	}

	public List<Requirement> getRequirementsByIds(List<String> ids) {
		return requirementService.getRequirementsByIds(ids);
	}

	public List<RequirementSummary> getRequirementSummariesByProject(RealPropertyProject project) {
		return requirementService.getRequirementSummariesByRequirementRefs(project.facilityRefList.get(0).id,project.requirementRefList);
	}

	public List<ZoneRef> getZoneRefsByFacilityIds(List<String> facilityIds) {
    	List<Zone> zones = spaceManagementService.getZonesByFacilityIds(facilityIds);
    	List<ZoneRef> zoneRefs = new ArrayList<>();
		for (Zone zone : zones) {
			zoneRefs.add((ZoneRef) zone.getRef());
		}
		return zoneRefs;
	}

	public List<BusinessContactRef> getBusinessContactRefs(String isActive) {
    	List<BusinessContact> businessContacts = businessContactService.getBusinessContacts(isActive);
    	List<BusinessContactRef> businessContactRefs = new ArrayList<>();

		for (BusinessContact businessContact: businessContacts) {
			businessContactRefs.add(businessContact.getRef());
		}
    	return businessContactRefs;
	}

	public BusinessContact getProjectContactByBusinessContactId(String businessContactId) {
		return businessContactService.getBusinessContactById(businessContactId);
	}

	public List<ProjectBusinessContact> getProjectContactsByIds(List<ProjectBusinessContact> contacts) {
    	return businessContactService.getBusinessContactsByBusinessContactIds(contacts);
	}

	public List<SectionSummary> getSectionSummariesByRequirementIds(List<String> requirementIds) {
    	List<Requirement> requirements = requirementService.getRequirementsByIds(requirementIds);
		List<SectionRef> sectionRefs = new ArrayList<>();
		List<Section> sections = new ArrayList<>();
		List<SectionSummary> sectionSummaries = new ArrayList<>();
		for (Requirement requirement : requirements) {
			if (requirement.sectionRefList != null) {
				for (SectionRef sectionRef : requirement.sectionRefList) {
					sectionRefs.add(sectionRef);
				}
			}
		}
		if (sectionRefs.size() > 0) {
			sections = sectionService.getSectionsByIds(sectionRefs);
		}
		if (sections.size() > 0) {
			for (Section section : sections) {
				sectionSummaries.add(sectionService.convertSectionToSectionSummary(section));
			}
		}
		return sectionSummaries;
	}

	public List<WorkOrder> getAvailableWorkOrdersByProjectFacilityIds(List<String> facilityIdList) {
		return workOrderService.getWorkOrdersByFacilityIds(facilityIdList);
	}

	public List<WorkOrder> getAssociatedWorkOrdersByIds(List<String> ids) {
		return workOrderService.findByIds(ids);
	}

	public List<ProjectBulkUpdate> getProjectBulkUpdatesByIds(List<String> ids) {
		if (ids.size() == 0) {
			throw new ApplicationException("At least one project id is required");
		}

		List<RealPropertyProject> projects = microservice.getProjectsByIds(ids);
		List<ProjectBulkUpdate> projectBulkUpdates = new ArrayList<>();

		for (RealPropertyProject project : projects) {
			ProjectBulkUpdate projectBulkUpdate = new ProjectBulkUpdate();
			projectBulkUpdate.id = project.getId();
			projectBulkUpdate.projectNumber = project.projectNumber;
			projectBulkUpdate.projectTitle = project.title;
			projectBulkUpdate.isProjectActive = project.isRecordActive;
			projectBulkUpdate.siteName = project.siteRef.name;

			if ( project.projectClassification != null ) {
				if ( !ListUtil.isEmpty(project.projectClassification.typeRefList) ) {
					Set<String> allTypes = project.projectClassification.typeRefList.stream().map(typeRef -> typeRef.type).collect(Collectors.toSet()) ;
					projectBulkUpdate.projectType = String.join(",", allTypes);
				}

				if ( !ListUtil.isEmpty(project.projectClassification.codeRefList) ) {
					Set<String> allCodes = project.projectClassification.codeRefList.stream().map(codeRef -> codeRef.code).collect(Collectors.toSet()) ;
					projectBulkUpdate.projectCode = String.join(",", allCodes);
				}

				projectBulkUpdate.designFiscalYear = project.projectClassification.designFiscalYear;
				projectBulkUpdate.constructionFiscalYear = project.projectClassification.workFiscalYear;
			}

			if (project.milestoneList != null) {
				ProjectMilestone lastMilestone = getLastCompletedMilestone(project.milestoneList);
				if (lastMilestone != null) {
					projectBulkUpdate.lastCompletedMilestoneCode = lastMilestone.milestoneRef.code;
				}
			}

			if ( project.requirementRefList != null ) {
				projectBulkUpdate.requirementRefList = project.requirementRefList;
			}

			projectBulkUpdates.add(projectBulkUpdate);
		}

		return projectBulkUpdates;
	}

	public List<AssociatedRecordsWithRoom<RealPropertyProject>> getProjectsByRoomIds(List<String> roomIds) {
		return microservice.getProjectsByRoomIds(roomIds);
	}

    public RealPropertyProject createProject(RealPropertyProject project) {
		if (StringUtil.isEmptyOrNull(project.title)) {
			throw new ApplicationException("Project Title is required");
		}
		if (ListUtil.isEmpty(project.facilityRefList)) {
			throw new ApplicationException("Facility is required");
		}
		if (StringUtil.isEmptyOrNull(project.projectNumber)) {
			throw new ApplicationException("Project Number is required");
		}
		if (StringUtil.isEmptyOrNull(project.description)) {
			throw new ApplicationException("Project Description is required");
		}
		if (project.projectRequest.requestDate == null) {
			throw new ApplicationException("Project Request Date is required");
		}

		List<String> facilityIds = new ArrayList<>();
		project.facilityRefList.forEach(facilityRef -> facilityIds.add(facilityRef.id));
		if ( !isSameOrganization(facilityIds) ) {
			throw new ApplicationException("Cannot add Facilities between different Responsible Organizations to one project");
		}

    	if ((project.siteRef == null || StringUtil.isBlankOrNull(project.siteRef.id)) &&
    			ListUtil.isEmpty(project.facilityRefList)) {
			throw new ApplicationException("Installation/Site is required");
		}
		else {
    		String facilityId = project.facilityRefList.get(0).id;
        	if (StringUtil.isEmptyOrNull(facilityId)) {
				throw new ApplicationException("Invalid FacilityId !");
			}
            Facility facility = facilityService.getFacilityById(facilityId);
        	if (facility == null) {
				throw new ApplicationException("Unable to find the Facility record!");
			}
        	if (facility.siteRef == null) {
				throw new ApplicationException("Unable to find the SiteRef in the Facility record!");
			}
        	project.siteRef = facility.siteRef;
			project.managedByNodeRef = facility.managedByNodeRef;
 		}

		ensureLegacyProjectIsUnique(project);

		try {
			fillDmlssRealPropertyFunding(project);
		} catch (Exception e ) {
			logger.warn("failed in populating finance funding information: ", e.getMessage());
		}
		
    	RealPropertyProject newProject = microservice.createProject(project);
    	return startWorkflow(newProject);
   }

    private void fillDmlssRealPropertyFunding(RealPropertyProject project) {
    	String organizationId = project.managedByNodeRef.id;
   	 	List<OrganizationCode> orgCodes = realPropertyLookupService.getOrganizationCodes();

    	if( !ListUtil.isEmpty( project.requestFundList) )  {
    		for(RealPropertyProjectFund rpFund : project.requestFundList ) {
    			populateDmlssFunding(organizationId, rpFund,  orgCodes);
    		}
    	}
    	
    	if( !ListUtil.isEmpty( project.programmedFundList) )  {
    		for(RealPropertyProjectFund rpFund : project.programmedFundList ) {
    			populateDmlssFunding(organizationId, rpFund, orgCodes );
    		}
    	}
    	
		if(!ListUtil.isEmpty(project.projectContractList))  {
			for(ProjectContract contract : project.projectContractList) {
				if (!ListUtil.isEmpty(contract.awardFundList)) {
					for(RealPropertyProjectFund rpFund : contract.awardFundList) {
						populateDmlssFunding(organizationId, rpFund, orgCodes);
					}
				}
			}
		}

		fillRealPropertyFundingChangeOrder(project);
    }
    
    private void populateDmlssFunding(String organizationId,  RealPropertyProjectFund rpFund, List<OrganizationCode> orgCodes ) {
    	DmlssRealPropertyFunding dmlssFunding = rpFund.dmlssRealPropertyFunding;

		if ( dmlssFunding == null ) {
			return;
		}

    	if ( rpFund.funding == null ) {
			rpFund.funding = new RealPropertyFunding();
		}
    	
		RealPropertyFunding funding = rpFund.funding;

    	 if (dmlssFunding.projectCenterSerial > 0) {
             funding.projectFundingNodeRef = financeDataMigrationService.getProjectCenterByMigrationId(dmlssFunding.siteDodaac + "." +
                     dmlssFunding.projectCenterSerial);

         }
         if (dmlssFunding.expenseCenterSerial > 0) {
             funding.expenseFundingNodeRef = financeDataMigrationService.getExpenseCenterByMigrationId(dmlssFunding.siteDodaac + "." +
                     dmlssFunding.expenseCenterSerial);
         }
         if (!StringUtil.isEmptyOrNull(dmlssFunding.eorCode)) {
             CommodityCodeRefMigrationWrapper codeRefMigrationWrapper = new CommodityCodeRefMigrationWrapper();

             CommodityCodeRef migrationCode = new CommodityCodeRef();
             migrationCode.code = dmlssFunding.eorCode;
             migrationCode.name = dmlssFunding.eorName;
             codeRefMigrationWrapper.commodityCodeRef = migrationCode;

             codeRefMigrationWrapper.commodityUsageType = FM_COMMODITY_USAGE_TYPE;
             codeRefMigrationWrapper.organizationId = organizationId;

             funding.commodityCodeRef = financeDataMigrationService.getCommodityCodeRef(codeRefMigrationWrapper);
         }
         
         if ( !ListUtil.isEmpty(orgCodes) && !StringUtil.isEmptyOrNull(dmlssFunding.dodOrgCode)) {
        	 Optional<OrganizationCode>  foundOrgCode = orgCodes.stream().filter(orgCode -> dmlssFunding.dodOrgCode.equals(orgCode.code)).findAny();
        	 if ( foundOrgCode.isPresent() ) {
        		 rpFund.organizationCodeRef = foundOrgCode.get().getRef();
        	 } else  {
     			logger.warn("failed in populating organization code for finance funding: ", dmlssFunding.dodOrgCode);
        	 }
         }
    }
    
   private void ensureLegacyProjectIsUnique(RealPropertyProject project) {
		if (!StringUtil.isBlankOrNull(project.siteDodaac) && project.dmlssProjectSerial != null) {
			List<RealPropertyProject> persistedProjects = getProjectsBySiteDodaacAndDmlssProjectSerial(
							project.siteDodaac, project.dmlssProjectSerial);
			if (!ListUtil.isEmpty(persistedProjects)) {
				throw new ApplicationException(
						String.format("Project already exists (siteDodaac %s, dmlssProjectSerial %d)",
								project.siteDodaac, project.dmlssProjectSerial));
			}
		}
   }

   public List<RealPropertyProject> getProjectsBySiteDodaacAndDmlssProjectSerial(String siteDodaac, Integer dmlssProjectSerial) {
		return microservice.getProjectsBySiteDodaacAndDmlssProjectSerial(siteDodaac, dmlssProjectSerial);
   }

	public List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId) {
		return microservice.getAllCustomFields(customizableTypeId);
	}

	public List<CustomFieldValue> getAllCustomFieldValues(String id) {
		return microservice.getAllCustomFieldValues(id);
	}

	public CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
									  @NotNull CustomField customField) {
		return microservice.addCustomField(maxCustomFieldRecords, customField);
	}

	public CustomField updateCustomField(@NotNull CustomField customField) {
		return microservice.updateCustomField(customField);
	}

	public void deleteCustomField(@NotNull CustomField customField) {
		microservice.deleteCustomField(customField);
	}

	public boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId) {
		return microservice.checkIfCustomFieldValuesExist(customFieldId);
	}

	public boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
									   @QueryParam("label") String label) {
		return microservice.checkDuplicateLabel(customizableTypeId, label);
	}

	public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
		return microservice.saveCustomFieldValues(id, customFieldValues);
	}

    public RealPropertyProject addToWorkflow(@NotNull String projectId) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
        return startWorkflow(project);
    }

    private RealPropertyProject startWorkflow(RealPropertyProject project) {
    	validateProject(project);
    	if (project.workflowState != null  && project.workflowState.workflowDefinitionRef != null ) {
    		throw new ApplicationException("Workflow already started");
    	}

    	if ( ListUtil.isEmpty(project.facilityRefList) ) {
    		throw new ApplicationException("Missing facility information in the project");
    	}

        Facility facility = facilityService.getFacilityById(project.facilityRefList.get(0).id);
    	Organization organization = organizationService.getOrganization(facility.managedByNodeRef.id);

    	workflowService.startAction(project, ProjectWorkflowService.WORKFLOW_NAME, EProjectWorkflowStepName.CREATION.position, organization.getRef());

    	try {
			putStartProjectInfoIntoWorkflowStepHistories(project.getId());
		} catch(Exception e) {  // Must be Exception; ApplicationException doesn't bubble up properly from workflow code
    		// do one retry to handle Mongo data issues that occasionally occur in validateWorkflowState()
			putStartProjectInfoIntoWorkflowStepHistories(project.getId());
		}
    	return microservice.getProjectById(project.getId());
    }

    private void putStartProjectInfoIntoWorkflowStepHistories(String projectId) {
		ProjectWorkflowActionInput actionInput = new ProjectWorkflowActionInput();
		actionInput.action = EProjectWorkflowActionName.START;
		actionInput.projectId = projectId;
		executeWorkflowAction(actionInput);
	}
    
    private void validateProject(RealPropertyProject project) {
    	if ( project == null ) {
            throw new ApplicationException("Project not found");
    	}
    }

    public List<WorkflowStepSummary> buildWorkflowStepSummary(@NotNull String projectId) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

        List<WorkflowStepSummary> workflowStepSummaryList = new ArrayList<>();
        if (project.workflowState != null && project.workflowState.workflowDefinitionRef != null) {
            workflowStepSummaryList = workflowService.buildWorkflowStepSummary(project);
        }
        return workflowStepSummaryList;
    }

    public RealPropertyProject executeWorkflowAction(ProjectWorkflowActionInput actionInput) {
    	if ( actionInput == null || StringUtil.isEmptyOrNull(actionInput.projectId) ) {
            throw new ApplicationException("Invalid Project ID");
    	}
    	if ( actionInput.action == null ) {
            throw new ApplicationException("Invalid Action");
    	}

    	String projectId = actionInput.projectId;

    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);
        validateWorkflowState(project.workflowState);

        WorkflowAction workflowAction = workflowService.getSpecificWorkflowStepAction(project.workflowState.currentStep, actionInput.action.displayText);
        validateWorkflowAction(workflowAction);

        String previousStepName = this.getWorkflowCurrentStepName(project.workflowState);

        workflowService.takeAction(project, workflowAction.name, currentUserBT.getCurrentUser());

        if ((actionInput.action.equals(EProjectWorkflowActionName.CANCEL)) ||
			(actionInput.action.equals(EProjectWorkflowActionName.COMPLETE)) ||
			(actionInput.action.equals(EProjectWorkflowActionName.REJECT)) ||
			actionInput.action.equals(EProjectWorkflowActionName.HOLD)) {
        	return microservice.updateProjectOnWorkflowAction(actionInput);
		}

        if (actionInput.action.equals(EProjectWorkflowActionName.ACCEPT)) {
        	if ( EProjectWorkflowStepName.COMPLETION.displayText.equals(previousStepName) ) {
        		closeAssociatedRequirements(project);
        	} else if ( EProjectWorkflowStepName.CANCELLATION.displayText.equals(previousStepName) ) {
        		updateProjectRequirements(project.getId(), null);
        	}
        }

    	return microservice.getProjectById(project.getId());
    }

    private void closeAssociatedRequirements(RealPropertyProject project) {
        if (project != null && !ListUtil.isEmpty(project.requirementRefList)) {
            List<String> requirementIds = project.requirementRefList.stream().map(RequirementRef::getId).collect(Collectors.toList());
            for (String requirementId : requirementIds) {
                requirementService.closeWorkflow(requirementId, ERequirementWorkflowActionName.CLOSED_BY_PROJECT);
            }
        }
    }

  /*  public RealPropertyProject cancelWorkflow(@NotNull String projectId) {
        return takeWorkflowAction(projectId, EProjectWorkflowActionName.CANCEL.getValue());
    }

    public RealPropertyProject startProjectWorkflow(@NotNull String projectId) {
        return takeWorkflowAction(projectId, EProjectWorkflowActionName.START.getValue());
    }

    public RealPropertyProject sendForFundWorkflow(@NotNull String projectId) {
        return takeWorkflowAction(projectId, EProjectWorkflowActionName.SEND_FOR_FUNDS_APPROVAL.getValue());
    }

    public RealPropertyProject completeWorkflow(@NotNull String projectId) {
        return takeWorkflowAction(projectId, EProjectWorkflowActionName.COMPLETE.getValue());
    }

    public RealPropertyProject holdWorkflow(@NotNull String projectId) {
        return takeWorkflowAction(projectId, EProjectWorkflowActionName.HOLD.getValue());
    }

    public RealPropertyProject resumeWorkflow(@NotNull String projectId) {
        return takeWorkflowAction(projectId, EProjectWorkflowActionName.RESUME.getValue());
    }

    public RealPropertyProject acceptWorkflow(@NotNull String projectId) {
        return takeWorkflowAction(projectId, EProjectWorkflowActionName.ACCEPT.getValue());
    }

    public RealPropertyProject rejectWorkflow(@NotNull String projectId) {
        return takeWorkflowAction(projectId, EProjectWorkflowActionName.REJECT.getValue());
    }

     private RealPropertyProject takeWorkflowAction(String projectId, String actionName) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);
        validateWorkflowState(project.workflowState);

        WorkflowAction workflowAction = workflowService.getSpecificWorkflowStepAction(project.workflowState.currentStep, actionName);
        validateWorkflowAction(workflowAction);

        workflowService.takeAction(project, workflowAction.name, currentUserBT.getCurrentUser());

    	return microservice.getProjectById(project.getId());

    }
*/
    private void validateWorkflowState(WorkflowState workflowState) {
        if (null == workflowState || null == workflowState.currentStep) {
            throw new ApplicationException("Workflow not found");
        }
    }

    private void validateWorkflowAction(WorkflowAction workflowAction) {
        if (null == workflowAction) {
            throw new ApplicationException("Action not found");
        }
    }

    public List<WorkflowAction> getWorkflowActions(@NotNull String projectId) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);
        return workflowService.determineActions(project.workflowState, currentUserBT.getCurrentUser().profile);
    }


	public RealPropertyProject updateProjectAudit(String id, ProjectAudit projectAudit) {
		return microservice.updateProjectAudit(id, projectAudit);
	}

    public RealPropertyProject updateProjectClassification(String id, ProjectClassification projectClassification) {
        return microservice.updateProjectClassification(id, projectClassification);
    }

	public RealPropertyProject updateProjectPriority(String id, List<ProjectPriority> projectPriorityList) {
		return microservice.updateProjectPriority(id, projectPriorityList);
	}

    public RealPropertyProject updateProjectAdditional(String id, ProjectAdditional projectAdditional) {
		projectAdditional.tagRefList = tagService.verifyAndAddTags(projectAdditional.tagRefList, EBusinessArea.REAL_PROPERTY_PROJECTS);
		return microservice.updateProjectAdditional(id, projectAdditional);
	}

    public RealPropertyProject updateProjectProgramPlans(String id, ProjectProgramPlans projectProgramPlans) {
		RealPropertyProject project = microservice.getProjectById(id);
		validateProject(project);
		if ((projectProgramPlans.estimatedStartDate == null) &&
			((projectProgramPlans.estimatedEndDate != null))) {
			throw new ApplicationException("A project cannot have an Estimated End Date without an Estimated Start Date");
		}
		if (projectProgramPlans.estimatedStartDate != null) {
			if ((projectProgramPlans.estimatedEndDate != null) && (projectProgramPlans.estimatedEndDate.before(projectProgramPlans.estimatedStartDate))){
				throw new ApplicationException("Estimated end date cannot be before estimated start date");
			}
			if ((projectProgramPlans.projectCompleteDate != null) && (projectProgramPlans.projectCompleteDate.before(projectProgramPlans.estimatedStartDate))){
				throw new ApplicationException("Actual completion date cannot be before estimated start date");
			}
			if ((projectProgramPlans.projectCancelDate != null) && (projectProgramPlans.projectCancelDate.before(projectProgramPlans.estimatedStartDate))){
				throw new ApplicationException("Project cancel date cannot be before estimated start date");
			}
		}
		if ((projectProgramPlans.projectCancelDate != null) &&
		     (project.workflowState != null &&
		      project.workflowState.currentStep != null &&
			  !project.workflowState.currentStep.name.equals("Cancellation"))){
		throw new ApplicationException("A project must be Cancelled prior to receiving a Cancel Date");
		}
		if ((projectProgramPlans.projectCancelDate == null) &&
				(project.workflowState != null &&
						project.workflowState.currentStep != null &&
						project.workflowState.currentStep.name.equals("Cancellation"))){
			throw new ApplicationException("A Cancel Date is required if the project has been cancelled");
		}
	    if	((projectProgramPlans.projectCompleteDate != null) &&
			 (project.workflowState != null &&
			  project.workflowState.currentStep != null &&
			  !project.workflowState.currentStep.name.equals("Completion"))){
			throw new ApplicationException("A project must be Complete prior to receiving an Actual Completion Date");
		}
		if	((projectProgramPlans.projectCompleteDate == null) &&
				(project.workflowState != null &&
						project.workflowState.currentStep != null &&
						project.workflowState.currentStep.name.equals("Completion"))){
			throw new ApplicationException("An Actual Completion Date is required if the project is complete");
		}
        return microservice.updateProjectProgramPlans(id, projectProgramPlans);
    }

    public RealPropertyProject updateProjectDescription(ProjectDescription projectDescription) {
        return microservice.updateProjectDescription(projectDescription);
    }

    public RealPropertyProject updateProjectJustification(ProjectJustification projectJustification) {
        return microservice.updateProjectJustification(projectJustification);
    }

    public RealPropertyProject updateProjectRequestInfo(String id, ProjectRequest projectRequest) {
        return microservice.updateProjectRequestInfo(id, projectRequest);
    }

    public RealPropertyProject updateProjectRooms(String id, List<SpaceRef> projectRooms) {
        return microservice.updateProjectRooms(id, projectRooms);
    }

	public RealPropertyProject updateProjectZones(String id, List<ZoneRef> projectZones) {
		return microservice.updateProjectZones(id, projectZones);
	}

	public RealPropertyProject updateProjectAssociatedProjects(String id, List<RealPropertyProjectRef> associatedProjects) {
		return microservice.updateProjectAssociatedProjects(id, associatedProjects);
	}

	public RealPropertyProject addAssociatedProject(String projectId, String associatedProjectId) {
    	if (StringUtil.safeEquals(projectId, associatedProjectId)) {
    		throw new ApplicationException("Cannot associate a Project to itself");
		}
		return microservice.addAssociatedProject(projectId, associatedProjectId);
	}

    public RealPropertyProject updateProjectEnvironmentalImpacts(String id, EnvironmentalImpactSummary environmentalImpactSummary) {
        return microservice.updateProjectEnvironmentalImpacts(id, environmentalImpactSummary);
    }

	public RealPropertyProject updateProjectAssignments(String id, List<ProjectAssign> projectAssignments) {
        return microservice.updateProjectAssignments(id, projectAssignments);
    }

	public RealPropertyProject updateProjectChangeOrders(String id, ProjectChangeOrder projectChangeOrder) {
		RealPropertyProject project =  microservice.getProjectById(id);

		if ( project ==  null ) {
			throw new ApplicationException(String.format(
					"Unable to find Project %s", id));
		}

		if (StringUtil.isEmptyOrNull(projectChangeOrder.changeOrderDescription)) {
			throw new ApplicationException("Change Order Description must not be blank or null");
		}

		if (StringUtil.isEmptyOrNull(projectChangeOrder.changeOrderNumber)) {
			throw new ApplicationException("Change Order Number must not be blank or null");
		}

		List<RealPropertyProjectFund> previousChangeOrderFundList = new ArrayList<>();
		if ( projectChangeOrder != null && !ListUtil.isEmpty(projectChangeOrder.changeOrderFundingList)) {
			for(ProjectChangeOrderFunding orderFunding : projectChangeOrder.changeOrderFundingList) {
				if ( orderFunding.fundingInfo != null) {
					workOrderService.populateRealPropertyFunding(orderFunding.fundingInfo);
				}
			}
		}

		int index = -1;
		String idToCheck = "";
		if (project.changeOrdersList != null && projectChangeOrder.id != null) {
			int found = -1;
			int bound = project.changeOrdersList.size();
			for (int i = 0; i < bound; i++) {
				idToCheck = project.changeOrdersList.get(i).id;
				if (!StringUtil.isEmptyOrNull(idToCheck) && project.changeOrdersList.get(i).id.equals(projectChangeOrder.id)) {
					found = i;
					break;
				}
			}
			index = found;
			if (index != -1){
				previousChangeOrderFundList.addAll(convertChangeOrderToRPProjectFund(project.changeOrdersList.get(index).changeOrderFundingList));
			}
		}

		project = microservice.updateProjectChangeOrders(id, projectChangeOrder);
		processFinanceRequests(project, previousChangeOrderFundList, convertChangeOrderToRPProjectFund(projectChangeOrder.changeOrderFundingList), RPProjectBusinessEvent.ACTION_CHANGE_ORDER_UPDATE);

		return project;
	}

	public RealPropertyProject updateProjectActive(String id, boolean isActive, boolean cascade) throws ApplicationException {
		RealPropertyProject project = microservice.getProjectById(id);
		List<String> requirementIds = new ArrayList<>();
		List<Requirement> requirements;
		RealPropertyProject updatedProject;

		if (!isActive) cascade = true; // we always do the cascade if setting to inActive.

		if (!isActive && !this.getWorkflowCurrentStepName(project.workflowState).equals(EProjectWorkflowStepName.CLOSE.displayText)) {
			throw new ApplicationException("A Project must be Closed before setting its Status to Inactive");
		}

		if (project.requirementRefList.size() > 0) {
			requirementIds = project.requirementRefList.stream().map(RequirementRef::getId).collect(Collectors.toList());
			requirements = requirementService.getRequirementsByIds(requirementIds);

			for (Requirement requirement : requirements) {
				if (!isActive && !this.getWorkflowCurrentStepName(requirement.workflowState).equals(ERequirementWorkflowStepName.CLOSED.displayText)) {
					throw new ApplicationException("A Project may not be set to Inactive until all associated Requirement(s) are set to Closed");
				}
			}
		}

		updatedProject = microservice.updateProjectActive(id, isActive);

		if (updatedProject != null && cascade && requirementIds.size() > 0) {
			requirementService.bulkUpdateRequirementsActive(requirementIds, isActive, false);
		}

		return updatedProject;
	}

	public long updateProjectsActiveByFacilityIds(List<String> facilityIds) {
    	return microservice.updateProjectsActiveByFacilityIds(facilityIds);
	}

	private void setFailedItem(List<FailedItem> failedItems, String id, String errorMessage) {
		Optional<FailedItem> failedItem = failedItems.stream().filter(f -> f.id.equals(id)).findFirst();
		if (failedItem.isPresent()) {
			failedItem.get().errorMsg += (" " + errorMessage);
		} else {
			FailedItem newFailedItem = new FailedItem();
			newFailedItem.id = id;
			newFailedItem.errorMsg = errorMessage;
			failedItems.add(newFailedItem);
		}
	}

	public BulkUpdateResult bulkUpdateProjectsActive(List<String> ids, boolean isActive, boolean cascade) {
		var result = new BulkUpdateResult();
		List<RealPropertyProject> projectsToUpdate = new ArrayList<>();
		List<RealPropertyProject> projects = microservice.getProjectsByIds(ids);
		List<String> requirementIds = new ArrayList<>();
		List<Requirement> requirements = new ArrayList<>();

		if (!projects.isEmpty() && !isActive) {
			for (RealPropertyProject project : projects) {
				if (!project.requirementRefList.isEmpty()) {
					requirementIds.addAll(project.requirementRefList.stream().map(RequirementRef::getId).collect(Collectors.toList()));
				}
			}
			// get all the needed requirements once up front instead of making repeated calls to the db in the loop.
			if (!requirementIds.isEmpty()) {
				requirements = requirementService.getRequirementsByIds(requirementIds);
			}
		}

		if (!isActive) cascade = true; // we always do the cascade if setting to inActive.

		for (RealPropertyProject project : projects) {
			String projectId = project.getId();
			if (!this.getWorkflowCurrentStepName(project.getWorkflowState()).equals(EProjectWorkflowStepName.CLOSE.displayText) && !isActive) {
				var errorMessage = String.format("Project \"%s - %s\" must be Closed before its Status can be set to Inactive.", project.projectNumber, project.title);
				this.setFailedItem(result.failedItems, projectId, errorMessage);
			}

			if (!project.requirementRefList.isEmpty() && !isActive) {
				List<String> projectRequirementIds = project.requirementRefList.stream().map(RequirementRef::getId).collect(Collectors.toList());

				long notClosedRequirements = requirements.stream().filter(r -> projectRequirementIds.contains(r.getId())
						&& !this.getWorkflowCurrentStepName(r.workflowState).equals(ERequirementWorkflowStepName.CLOSED.displayText)).count();

				if (notClosedRequirements > 0) {
					var errorMessage = String.format(
							"Project \"%s - %s\" may not be set to Inactive until %d associated Requirement%s set to Closed.",
							project.projectNumber,
							project.title,
							notClosedRequirements,
							(notClosedRequirements == 1) ? " is" : "s are"
					);
					this.setFailedItem(result.failedItems, projectId, errorMessage);
				}
			}

			if (result.failedItems.stream().noneMatch(item -> item.id.equals(projectId))) {
				projectsToUpdate.add(project);
			}
		}

		List<String> projectIdsToUpdate = projectsToUpdate.stream().map(RealPropertyProject::getId).collect(Collectors.toList());

		if (!projectIdsToUpdate.isEmpty()) {
			BulkUpdateResult dbResult = microservice.bulkUpdateProjectsActive(isActive, projectIdsToUpdate);
			result.succeedItems.addAll(dbResult.succeedItems);
			result.failedItems.addAll(dbResult.failedItems);

			if (cascade && !result.succeedItems.isEmpty()) {
				List<String> requirementIdsToCascade = new ArrayList<>();
				for (RealPropertyProject project : projectsToUpdate) {
					if (result.succeedItems.stream().anyMatch(item -> item.equals(project.getId()))) {
						for (RequirementRef requirementRef : project.requirementRefList) {
							requirementIdsToCascade.add(requirementRef.getId());
						}
					}
				}

				if (!requirementIdsToCascade.isEmpty()) {
					requirementService.bulkUpdateRequirementsActive(requirementIdsToCascade, isActive, false);
				}
			}
		}

		return result;
	}

	private String getWorkflowCurrentStepName(WorkflowState workflowState) {
		String workflowStepName = "";
		if (workflowState != null) {
			workflowStepName = workflowState.currentStep.name;
		}
		return workflowStepName;
	}

	private String getWorkflowPreviousActionName(WorkflowState workflowState) {
		String workflowPreviousActionName = "";
		if (workflowState != null) {
			workflowPreviousActionName = workflowState.currentStep.previousActionName;
		}
		return workflowPreviousActionName;
	}

    public List<ProjectBusinessContact> saveProjectContacts(String id, List<ProjectBusinessContact> contacts) {
    	RealPropertyProject project = microservice.saveProjectContacts(id, contacts);
		return businessContactService.getBusinessContactsByBusinessContactIds(contacts);
	}

	public RealPropertyProject saveProjectImpact(String id, ProjectImpact projectImpact) {

		if (!DateUtil.isDateOrderCorrect(projectImpact.impactStartDate, projectImpact.impactEndDate)) {
			throw new ApplicationException(String.format("End Date (%2$s) must be before Start Date (%1$s).", projectImpact.impactStartDate.toString(), projectImpact.impactEndDate.toString()));
		}
		if (StringUtil.isEmptyOrNull(projectImpact.impactReason.toString())) {
			throw new ApplicationException("Impact reason must not be blank or null.");
		}
		if (StringUtil.isEmptyOrNull(projectImpact.impactType.toString())) {
			throw new ApplicationException("Impact type must not be blank or null.");
		}

		for (ImpactArea impactArea : projectImpact.impactAreaList) {
			if (impactArea.zoneRef == null) {
				throw new ApplicationException("Impact zone must not be blank or null.");
			}
		}

		for (ImpactOccupant impactOccupant : projectImpact.impactOccupantList) {
			if (impactOccupant.occupantRef == null) {
				throw new ApplicationException("Impact occupant must not be blank or null.");
			}
		}

		return microservice.saveProjectImpact(id, projectImpact);
	}

	public RealPropertyProject removeProjectImpact(String id, String impactId) {
    	return microservice.removeProjectImpact(id, impactId);
	}

	public RealPropertyProject removeProjectChangeOrder(String id, String changeOrderId) {
		return microservice.removeProjectChangeOrder(id, changeOrderId);
	}

	public Attachment saveProjectAttachment(String projectId, Attachment attachmentToSave) {
		if (attachmentToSave == null ||
				attachmentToSave.fileRef == null ||
				(StringUtil.isBlankOrNull(attachmentToSave.fileRef.id) && StringUtil.isBlankOrNull(attachmentToSave.fileRef.fileId))) {
			throw new ApplicationException(INVALID_ATTACHMENT_MSG);
		}

		String theFileId = ((!StringUtil.isBlankOrNull(attachmentToSave.fileRef.id) ? attachmentToSave.fileRef.id : attachmentToSave.fileRef.fileId));

		FileRef theFileRef;
		if (!StringUtil.isBlankOrNull(attachmentToSave.fileRef.filePath)) {
			theFileRef = attachmentToSave.fileRef;
		} else {
			theFileRef = fileManagerAdminService.getFileRefById(theFileId);
			if (theFileRef == null) {
				throw new ApplicationException(INVALID_ATTACHMENT_MSG);
			}
		}

		makeFileIdsConsistent(theFileRef, theFileId);
		attachmentToSave.fileRef = theFileRef;
        return microservice.saveProjectAttachment(projectId, attachmentToSave);
    }

	private void makeFileIdsConsistent(FileRef fileRef, String fileId) {
		fileRef.id = fileId;
		fileRef.fileId = fileId;
	}

	public RealPropertyProject saveAssociatedWorkOrders(String id, List<WorkOrderRef> workOrderRefs) {
    	List<String> woIdsToAdd = workOrderRefs.stream().map(WorkOrderRef::getId).collect(Collectors.toList());
    	List<WorkOrder> wosToAdd = workOrderService.findByIds(woIdsToAdd);

    	if (!wosToAdd.isEmpty()) {
			RealPropertyProject project = microservice.getProjectById(id);
			wosToAdd.forEach(woToAdd -> {
				if (project.workOrderRefList == null || project.workOrderRefList.stream().noneMatch(wo -> wo.getId().equals(woToAdd.getId()))) {
					woToAdd.projectRef = (RealPropertyProjectRef)project.getRef();
					woToAdd.newComment = new Comment();
					woToAdd.newComment.text = String.format("Work order associated with project: %s - %s", project.projectNumber, project.title);
					workOrderService.assignToProject(woToAdd);
				}
			});
		}

		return microservice.getProjectById(id);
	}

    public boolean removeProjectAttachment(String projectId, String fileId) {
        try {
            fileManagerAdminService.removeFile(fileId);
        } catch (IOException | ApplicationException e) {
            throw new ApplicationException("Was not able to upload the file");
        }

        return microservice.removeProjectAttachment(projectId, fileId);
    }

    public Integer getMaxProjectAttachmentSize() {
        return microservice.getMaxProjectAttachmentSize();
    }

    public FileManager uploadFile(byte[] fileContent, String uploadedFileName) {
        FileManager uploadedFile;

        try {
            uploadedFile = fileManagerAdminService.uploadManaged(fileContent, uploadedFileName);
        } catch (FatalProcessingException e) {
            throw new ApplicationException("Unable to upload the file");
        } catch (BadRequestException e) {
            throw e;
        }

        return uploadedFile;
    }

	public FileManager uploadFileWithCustomValues(byte[] fileContent,
												  String uploadedFileName,
												  String uploadedByUserId,
												  Date uploadedDateTime) {
		FileManager uploadedFile;

		try {
			uploadedFile = fileManagerAdminService.uploadManagedWithCustomValues(
					fileContent,
					uploadedFileName,
					uploadedByUserId,
					uploadedDateTime);
		} catch (FatalProcessingException e) {
			throw new ApplicationException("Unable to upload the file");
		} catch (BadRequestException e) {
			throw e;
		}

		return uploadedFile;
	}

    public RealPropertyProject updateProjectRequirements(String id, List<RequirementRef> projectRequirements) {
       	RealPropertyProject project = microservice.getProjectById(id);
		List<String> requirementRemove = new ArrayList<>();

		if ( !ListUtil.isEmpty(projectRequirements) ) {
			List<String> requirementAdd = projectRequirements.stream().map(r -> r.getId()).collect(Collectors.toList());
			for (RequirementRef ref : project.requirementRefList) {
				if (!requirementAdd.contains(ref.getId())){
					requirementRemove.add(ref.getId());
				}
			}
		}
		if ((!ListUtil.isEmpty(project.requirementRefList)) && (ListUtil.isEmpty(projectRequirements))) {
			requirementRemove =  project.requirementRefList.stream().map(r -> r.getId()).collect(Collectors.toList());
		}

		if (requirementRemove.size() > 0){
		    requirementService.removeAssociatedProject(requirementRemove);
		}

        if (projectRequirements != null) {
			for (RequirementRef requirementRef : projectRequirements) {
			    Requirement requirement = requirementService.getRequirementById(requirementRef.getId());
				requirementService.updateAssociatedProject(requirement.getId(), (RealPropertyProjectRef)project.getRef());
			}
		}
        return microservice.updateProjectRequirements(id, projectRequirements);
    }

	public ProjectRequirementMigrationResult migrateProjectRequirementAssociation(String requirementId, String projectId) {
		return microservice.migrateProjectRequirementAssociation(requirementId, projectId);
	}

	public ProjectWorkOrderMigrationResult migrateProjectWorkOrderAssociation(String workOrderId, String projectId) {
		RealPropertyProject project = microservice.getProjectById(projectId);
		WorkOrder workOrder = workOrderService.findById(workOrderId);

		if (project == null) {
			throw new ApplicationException("Project not found");
		}
		if (workOrder == null) {
			throw new ApplicationException("Work order not found");
		}

		if (workOrder.facilityRef == null || workOrder.facilityRef.getId() == null) {
			throw new ApplicationException("Unable to determine Work Order Facility");
		}

		if (project.facilityRefList == null || project.facilityRefList.isEmpty()) {
			throw new ApplicationException("Unable to determine Project Facility");
		}

		if (project.facilityRefList.stream().noneMatch(ref -> ref.getId().equals(workOrder.facilityRef.getId()))) {
			throw new ApplicationException("Project and Work Order must be associated with the same Facility");
		} else {
			ProjectWorkOrderMigration projectWorkOrderMigration = new ProjectWorkOrderMigration();

			projectWorkOrderMigration.projectWorkOrderMigrationResult = new ProjectWorkOrderMigrationResult();
			projectWorkOrderMigration.projectWorkOrderMigrationResult.id = projectId;
			projectWorkOrderMigration.projectWorkOrderMigrationResult.workOrderId = workOrderId;
			projectWorkOrderMigration.project = project;
			projectWorkOrderMigration.workOrder = workOrder;

			if (workOrder.projectRef != null &&
					!StringUtil.isBlankOrNull(workOrder.projectRef.getId()) &&
					!workOrder.projectRef.getId().equals(projectId)) {
				projectWorkOrderMigration.projectWorkOrderMigrationResult.status = "Warning";
				projectWorkOrderMigration.projectWorkOrderMigrationResult.msg =
						String.format("Work Order was previously associated with Project id: %s", workOrder.projectRef.getId());
			}

			workOrderService.updateWorkOrderProject(workOrderId, (RealPropertyProjectRef) project.getRef());

 			return microservice.migrateProjectWorkOrderAssociation(projectWorkOrderMigration);
		}
	}

    public RealPropertyProject updateProjectAssets(String id, List<AssetRef> projectAssets) {
        return microservice.updateProjectAssets(id, projectAssets);
    }

    public RealPropertyProject updateProjectCapitalImprovement(String id, ProjectCapitalImprovement projectCapitalImprovement) {
        return microservice.updateProjectCapitalImprovement(id, projectCapitalImprovement);
    }

    public RealPropertyProject getProjectByProjectNumber(String projectNumber) {
    	return microservice.getProjectByProjectNumber(projectNumber);
    }

	public RealPropertyProject updateProjectMilestones(String id, List<ProjectMilestone> projectMilestones) {
		return microservice.updateProjectMilestones(id, projectMilestones);
	}

	public ProjectContractResult updateProjectContracts(String id, String contractType, List<ProjectContract> projectContracts) {
    	ProjectContractResult result = new ProjectContractResult();
		RealPropertyProject project;

		EProjectContractType eProjectContractType = EProjectContractType.fromString(contractType);

		if ( !ListUtil.isEmpty(projectContracts) ) {
			for(ProjectContract projectContract : projectContracts) {
				if ( !ListUtil.isEmpty(projectContract.awardFundList)) {
					for(RealPropertyProjectFund rqFund : projectContract.awardFundList ) {
		    			if ( rqFund != null ) {
		    				if (rqFund.amount == null) {
		    					rqFund.amount = new MonetaryValue(0.00);
							}
		    				workOrderService.populateRealPropertyFunding(rqFund.funding);
	    					rqFund.contractType = eProjectContractType;
		    			}
		    		}
				}
			}
		}

		project = microservice.getProjectById(id);
		List<RealPropertyProjectFund> previousAwardFundList = getContractAwardsByType(project, eProjectContractType);

		project = microservice.updateProjectContracts(id, projectContracts);

		List<String> financeMessages = new ArrayList<>();

		if (EProjectContractType.DESIGN == eProjectContractType) {
			financeMessages.addAll(processFinanceRequests(project, previousAwardFundList, getContractAwardsByType(project, EProjectContractType.DESIGN), RPProjectBusinessEvent.ACTION_DESIGN_AWARD_UPDATE));
		} else if (EProjectContractType.CONSTRUCTION == eProjectContractType) {
			financeMessages.addAll(processFinanceRequests(project, previousAwardFundList, getContractAwardsByType(project, EProjectContractType.CONSTRUCTION), RPProjectBusinessEvent.ACTION_CONSTRUCTION_AWARD_UPDATE));
		}

		result.project = project;
		result.financeMessages = financeMessages.stream().distinct().collect(Collectors.toList());

		return result;
	}

	private List<RealPropertyProjectFund> getContractAwardsByType(RealPropertyProject project, EProjectContractType eProjectContractType) {
		return project.projectContractList.stream()
				.filter(contract -> eProjectContractType.equals(contract.contractType) && !ListUtil.isEmpty(contract.awardFundList))
				.flatMap(contract -> contract.awardFundList.stream())
				.collect(Collectors.toList());
	}

	public RealPropertyProject createProjectFromRequirement(String requirementId) {
    	Requirement requirement = requirementService.getRequirementById(requirementId);

    	if ( requirement == null ) {
    		throw new ApplicationException(String.format("Requirement %s does not exist", requirementId));
    	}

    	if (Boolean.FALSE.equals(requirement.isRecordActive)) {
    		throw new ApplicationException("A project cannot be created for a requirement with the inactive status");
    	}

    	if ( requirement.facilityRef == null || StringUtil.isEmptyOrNull(requirement.facilityRef.id)) {
    		throw new ApplicationException("A project can only be created for a requirement if a Facility has been selected.");
    	}

    	if (Boolean.TRUE.equals(requirement.isPackageInd) || !StringUtil.isEmptyOrNull(requirement.packageRefId)) {
    		throw new ApplicationException("A project cannot be created from the Requirements that are associated to a Package. Return to the Package to create a Project.");
    	}

    	if (requirement.workOrderRef != null && !StringUtil.isEmptyOrNull(requirement.workOrderRef.id)) {
			throw new ApplicationException("A project cannot be created for a requirement that is associated with a work order.");
		}

    	RealPropertyProjectRef associatedProjectRef = requirement.projectRef;
    	if ( associatedProjectRef != null && !StringUtil.isEmptyOrNull(associatedProjectRef.getId()) &&
    			getProjectById(associatedProjectRef.getId()) != null ) {
    		throw new ApplicationException("A project has already been associated to this Requirement.");
    	}

    	RealPropertyProject project = new RealPropertyProject();

		if ( StringUtil.isEmptyOrNull(requirement.localProjectNumber)) {
			project.projectNumber = requirement.requirementNumber;
		} else {
			project.projectNumber = requirement.localProjectNumber;
		}

    	if ( getProjectByProjectNumber(project.projectNumber) != null ) {
    		throw new ApplicationException(String.format("Project number: %s already exists. Please enter a Local Project number and then create the Project.", project.projectNumber));
    	}

    	setProjectFieldsFromRequirement(project, requirement);

    	project = createProject(project);

    	requirementService.updateAssociatedProject(requirement.getId(), (RealPropertyProjectRef)project.getRef());

    	return project;
    }

    private ProjectType determineProjectTypeByRequirement(Requirement requirement) {
    	String requirementCode = requirement.codeRef.code;
    	String requirementType = requirement.typeRef.code;

		if ("SUSTAINMENT".equalsIgnoreCase(requirementType)) {
			if ("ENVIRONMENTAL".equalsIgnoreCase(requirementCode))
				requirementType = "Environmental";
			else
				requirementType = "Sustainment";
		}

		List<ProjectType> projectTypeList = projectLookupService.getProjectTypes();
		for (ProjectType projectType : projectTypeList) {
			if (projectType.type.equalsIgnoreCase(requirementType)) {
				return projectType;
			}
		}
		for (ProjectType projectType : projectTypeList) {
			if (projectType.type.equalsIgnoreCase("UNKNOWN")){
				return projectType;
			}
		}
        return null;
    }

    private ProjectCodeRef determineProjectCodeByRequirement(Requirement requirement) {
    	String requirementCode = requirement.codeRef.code;

    	//TODO: need to map requirement code to project code since they have different values
    	String projectCodeStr = requirementCode;

		List<ProjectCode> projectCodeList = projectLookupService.getProjectCode();
		for (ProjectCode projectCode : projectCodeList) {
			if (projectCode.description.equalsIgnoreCase(projectCodeStr))
				return projectCode.getRef();
		}
    	return null;
    }

    public RealPropertyProject updateProjectHeader(ProjectHeader projectHeader) {
		if (StringUtil.isEmptyOrNull(projectHeader.title)) {
			throw new ApplicationException("Project Title is required");
		}
		if (projectHeader.siteRef == null) {
			throw new ApplicationException("Installation/Site is required");
		}
		if (projectHeader.facilityRefList == null || projectHeader.facilityRefList.size() == 0) {
			throw new ApplicationException("Facility is required");
		}
		if (StringUtil.isEmptyOrNull(projectHeader.projectNumber)) {
			throw new ApplicationException("Project Number is required");
		}

		List<FacilityRef> facilityRefList = projectHeader.facilityRefList;

		List<String> facilityIds = new ArrayList<>();
		facilityRefList.forEach(facilityRef -> facilityIds.add(facilityRef.id));
		if ( !isSameOrganization(facilityIds) ) {
			throw new ApplicationException("Cannot add Facilities between different Responsible Organizations to one project");
		}

		RealPropertyProject project = this.getProjectById(projectHeader.id);

		List<String> siteIds = new ArrayList<>();
		List<String> allowedZoneIds = new ArrayList<>();
		List<String> allowedOccupantIds = new ArrayList<>();
		List<String> allowedSpaceIds = new ArrayList<>();

    	if (!ListUtil.isEmpty(facilityRefList)) {
			boolean projectHasImpactZones = false;
			boolean projectHasImpactOccupants = false;
			if (!ListUtil.isEmpty(project.impactList)) {
				for (ProjectImpact projectImpact : project.impactList) {
					if (!ListUtil.isEmpty(projectImpact.impactAreaList)) {
						projectHasImpactZones = true;
					}
					if (!ListUtil.isEmpty(projectImpact.impactOccupantList)) {
						projectHasImpactOccupants = true;
					}
					if (projectHasImpactZones && projectHasImpactOccupants) break;
				}
			}

			if (projectHasImpactZones || projectHasImpactOccupants || !ListUtil.isEmpty(project.zoneRefList) || !ListUtil.isEmpty(project.spaceRefList)) {

				if (projectHasImpactZones ||!ListUtil.isEmpty(project.zoneRefList)) {
					spaceManagementService.getZonesByFacilityIds(facilityIds).forEach(zone -> allowedZoneIds.add(zone.getId()));
					projectHeader.allowedZoneIds = allowedZoneIds;
				}

				if (projectHasImpactOccupants) {
					facilityService.getSiteRefsByFacilityIds(facilityIds, true).forEach(siteRef -> siteIds.add(siteRef.id));
					spaceManagementService.getActiveOccupantsBySiteIds(siteIds, true).forEach(occupant -> allowedOccupantIds.add(occupant.getId()));
					projectHeader.allowedOccupantIds = allowedOccupantIds;
				}

    			if (!ListUtil.isEmpty(project.spaceRefList)) {
					spaceManagementService.getRoomsByFacilityIds(facilityIds).forEach(room -> allowedSpaceIds.add(room.getId()));
					projectHeader.allowedSpaceIds = allowedSpaceIds;
				}
    		}

			projectHeader.managedByNodeRef = facilityService.getManagedByNodeRef(facilityRefList.get(0));
    	}

      return microservice.updateProjectHeader(projectHeader);
    }

    private boolean foundFacilityRef(List<FacilityRef> facilityRefList, FacilityRef facilityRef ) {
    	if (!ListUtil.isEmpty(facilityRefList) && facilityRef != null ) {
    		for(FacilityRef item : facilityRefList ) {
    			if (item.id.equals(facilityRef.id))
    				return true;
    		}
    	}

    	return false;
    }

    private boolean isSameOrganization(List<String> facilityIds) {
    	if ( ListUtil.isEmpty(facilityIds))
    		return false;

    	List<Facility> facilities = facilityService.getFacilitiesByIds(facilityIds);
    	if ( ListUtil.isEmpty(facilities))
    		return false;


    	for( Facility facility : facilities ) {
    		if ( facility.managedByNodeRef == null || StringUtil.isBlankOrNull(facility.managedByNodeRef.id) ||
    				!facility.managedByNodeRef.id.equals(facilities.get(0).managedByNodeRef.id)) {
    			return false;
    		}
    	}
    	return true;
    }

    public List<String> getEnvironmentalImpactOptions() {
        return EEnvironmentalImpact.getDisplayTextList();
    }

   	public RealPropertyProject createProjectFromPackage(String packageId) {
    	Requirement rpackage = requirementService.getRequirementById(packageId);

    	if ( rpackage == null || !rpackage.isPackageInd ) {
    		throw new ApplicationException(String.format("Package %s does not exist", rpackage));
    	}

    	if ( !rpackage.isRecordActive ) {
    		throw new ApplicationException("A project cannot be created for a package with the inactive status");
    	}

    	RealPropertyProjectRef associatedProjectRef = rpackage.projectRef;
    	if ( associatedProjectRef != null && !StringUtil.isEmptyOrNull(associatedProjectRef.getId()) &&
    			getProjectById(associatedProjectRef.getId()) != null ) {
    		throw new ApplicationException("A project has already been associated to this package.");
    	}

    	RealPropertyProject project = new RealPropertyProject();

    	if ( StringUtil.isEmptyOrNull(rpackage.localProjectNumber))
    		project.projectNumber = rpackage.requirementNumber;
    	else
    		project.projectNumber = rpackage.localProjectNumber;

    	if ( getProjectByProjectNumber(project.projectNumber) != null ) {
    		throw new ApplicationException(String.format("Project number: %s already exists. Please enter a Local Project number and then create the Project.", project.projectNumber));
    	}

    	setProjectFieldsFromRequirement(project, rpackage);

    	List<Requirement> requirementsInPackage = requirementService.getAllRequirementsByPackageId(rpackage.getId());
    	if ( !ListUtil.isEmpty(requirementsInPackage)) {
    		combineAllValuesInPackage(project, requirementsInPackage);
    	}

		// Get facilityRefList from the requirements and add to Project.
		List<FacilityRef> facilityRefsInPackage = new ArrayList<>();
		for (Requirement requirement : requirementsInPackage) {
			facilityRefsInPackage.add(requirement.facilityRef);
		}
		project.facilityRefList = facilityRefsInPackage.stream().distinct().collect(Collectors.toList());

		project = createProject(project);

    	requirementService.updateAssociatedProject(rpackage.getId(), (RealPropertyProjectRef)project.getRef());

    	return project;
    }

    private void setProjectFieldsFromRequirement(RealPropertyProject project, Requirement requirement) {
    	project.description = requirement.description;
    	project.justification = requirement.justification;
		project.facilityRefList = new ArrayList<FacilityRef>();
		project.facilityRefList.add(requirement.facilityRef);

		project.isRecordActive = true;
		project.dmlssProjectNumber = requirement.dmlssRequirementNumber;
    	project.title = requirement.title;
    	project.siteDodaac = requirement.siteDodaac;

    	ProjectRequest projectRequest = new ProjectRequest();
		if (null == requirement.requestDate) {
			projectRequest.requestDate = new Date();
		} else {
			projectRequest.requestDate = requirement.requestDate;
		}
		projectRequest.requesterName = requirement.requesterName;
    	projectRequest.requesterEmail = requirement.requesterEmail;
    	projectRequest.requesterPhoneNumber = requirement.requesterPhoneNumber;
    	projectRequest.requesterDesignation = requirement.requesterDesignation;
    	project.projectRequest = projectRequest;
    	project.projectClassification = new ProjectClassification();
    	ProjectType type = determineProjectTypeByRequirement(requirement);
		if (type != null) {
			if (Boolean.TRUE.equals(type.isRpir)) {
				project.projectClassification.rpirTypeRefList = new ArrayList<>();
				project.projectClassification.rpirTypeRefList.add((ProjectTypeRef) type.getRef());
			} else {
				project.projectClassification.typeRefList = new ArrayList<>();
				project.projectClassification.typeRefList.add((ProjectTypeRef) type.getRef());
			}
		}
    	ProjectCodeRef codeRef = determineProjectCodeByRequirement(requirement);
    	if (codeRef != null) {
    		project.projectClassification.codeRefList = new ArrayList<>();
    		project.projectClassification.codeRefList.add(codeRef);
    	}
    	project.projectClassification.designFiscalYear = requirement.designFiscalYear;
    	project.projectClassification.workFiscalYear = requirement.programFiscalYear;
    	project.priorityList = new ArrayList<ProjectPriority>();
    	ProjectPriority priority = new ProjectPriority();
    	priority.priorityValue = "0";
    	priority.projectPriorityType = EProjectPriorityType.MTF;
    	project.priorityList.add(priority);

    	project.requirementRefList = new ArrayList<RequirementRef>();
    	project.requirementRefList.add((RequirementRef)requirement.getRef());
    	project.spaceRefList = requirement.spaceRefList;
    	project.assetRefList = requirement.assetRefList;
    	project.zoneRefList = requirement.zoneRefList;
    	project.attachments = requirement.attachments;
    	project.siteRef = requirement.siteRef;
    	project.managedByNodeRef = requirement.managedByNodeRef;


		// funding info from requirement package
		project.requestFundList = requirement.requestFundList;
		project.programmedFundList = requirement.programmedFundList;
    }

    private void combineAllValuesInPackage(RealPropertyProject project, List<Requirement> requirements) {
		if (ListUtil.isEmpty(requirements))
			return;

		for (Requirement requirement : requirements) {
			//project.requirementRefList.add((RequirementRef) requirement.getRef());

			if (!ListUtil.isEmpty(requirement.spaceRefList)) {
				if (project.spaceRefList == null) {
					project.spaceRefList = new ArrayList<SpaceRef>();
				}
				requirement.spaceRefList.removeAll(project.spaceRefList);
				project.spaceRefList.addAll(requirement.spaceRefList);
			}

			if (!ListUtil.isEmpty(requirement.assetRefList)) {
				if (project.assetRefList == null) {
					project.assetRefList = new ArrayList<AssetRef>();
				}
				requirement.assetRefList.removeAll(project.assetRefList);
				project.assetRefList.addAll(requirement.assetRefList);
			}

			if (!ListUtil.isEmpty(requirement.attachments)) {
				if (project.attachments == null) {
					project.attachments = new ArrayList<Attachment>();
				}
				requirement.attachments.removeAll(project.attachments);
				project.attachments.addAll(requirement.attachments);
			}
		}

	}

    public RealPropertyProject updateProjectEstimate(@NotNull String id, List<ProjectEstimate> projectEstimate) {
        return microservice.updateProjectEstimate(id, projectEstimate);
    }

    public RealPropertyProject updateProjectDonate(@NotNull String id, @NotNull ProjectDonate projectDonate) {
        return microservice.updateProjectDonate(id, projectDonate);
    }

    public List<AssetSummary> getAssetsByIds(List<AssetRef> assetList)
    {
        return assetService.getAssetsByIds(assetList);
    }

    public List<AssetSummary> getRpeAssetsByFacilityIds(List <FacilityRef> facilityList) {
        return assetService.getRpeAssetsByFacilityIds(facilityList);
    }

	public RealPropertyProject updateProjectChecklist(String id, List<ProjectChecklist> projectChecklists) {
		return microservice.updateProjectChecklist(id, projectChecklists);
	}

	public List<Journal> getProjectJournals(String projectId) {
		return microservice.getProjectJournals(projectId);
	}

	public RealPropertyProject saveProjectJournal(String projectId, Journal journal) {
		if (StringUtil.isEmptyOrNull(journal.journalSubject)) {
			throw new ApplicationException("Journal Subject must not be blank or null.");
		}
		if (StringUtil.isEmptyOrNull(journal.journalEntry)) {
			throw new ApplicationException("Journal Entry must not be blank or null.");
		}
		return microservice.saveProjectJournal(projectId, journal);
	}

	public RealPropertyProject deleteProjectJournal(String projectId, String journalId) {
		return microservice.deleteProjectJournal(projectId, journalId);
	}

	public List<RealPropertyProject> getProjectsByRequirement(Requirement requirement) {
		return microservice.getProjectsByRequirement(requirement);
	}

	public ProjectDashboardInfo getProjectDashboardStats() {
		return microservice.getProjectDashboardStats(facilityService.getUserFacilityIdList("ACTIVE"));
	}

	public List<ProjectJournalActionInfo> getProjectsByJournalActionInfo() {
		return microservice.getProjectsByJournalActionInfo(facilityService.getUserFacilityIdList("ACTIVE"));
	}

	public List<ProjectMilestoneDueInfo> getProjectProjectedMilestoneDueDateInfo() {
		return microservice.getProjectProjectedMilestoneDueDateInfo(facilityService.getUserFacilityIdList("ACTIVE"));
	}

	public RealPropertyProject assignWorkOrderToProject(String id, WorkOrder workOrder) {
		return microservice.assignWorkOrderToProject(id, workOrder);
	}

	public long getProjectStatusCountByFacilityId(String facilityId, Boolean isActive) {
    	return microservice.getProjectStatusCountByFacilityId(facilityId, isActive);
	}

	public long getActiveProjectCountByAssetId(String assetId) {
		return microservice.getActiveProjectCountByAssetId(assetId);
	}

	public List<ProjectSummary> getProjectsByAssetId(String assetId) {
    	List<RealPropertyProject> propertyProjects = microservice.getProjectsByAssetId(assetId);
		List<ProjectSummary> projectSummaries = new ArrayList<>();

		for(RealPropertyProject propertyProject : propertyProjects){
			ProjectSummary projectSummary = convertProjectToProjectSummary(propertyProject);
			projectSummaries.add(projectSummary);
		}
		return projectSummaries;
	}

	public List<ProjectComment> addComment(String projectId, ProjectComment comment) {
		return microservice.addComment(projectId, comment);
	}

	public List<ProjectComment> saveComment(String projectId, ProjectComment comment) {
		return microservice.saveComment(projectId, comment);
	}

	public List<ProjectComment> removeComment(String projectId, ProjectComment comment) {
		return microservice.removeComment(projectId, comment);
	}

	public List<FloorPlanLegendEntry> getDrawingLegend(String floorId, String legendType) {
		return drawingService.getDrawingLegend(floorId, legendType);
	}

	public List<FloorPlanLayer> getFloorPlanLayers() {
		return drawingService.getFloorPlanLayers();
	}

	public List<GraphicalSearchRecord> getGraphicalSearchRecordsByRoomIds(List<String> roomIds) {
		return drawingService.getGraphicalSearchRecordsByRoomIds(roomIds);
	}

	public Floor getFloorById(String id) {
		return drawingService.getFloorById(id);
	}

	public RoomMetadata getRoomMetadataByRoomNumber(String facilityId, String identifier) {
		return drawingService.getRoomMetadataByRoomNumber(facilityId, identifier);
	}

	public RoomRelatedRecordCounts getRelatedRecordCountsByRoomNumber(String facilityId, String identifier) {
		return drawingService.getRelatedRecordCountsByRoomNumber(facilityId, identifier);
	}

    public long getOpenProjectCountByFacilityId(String facilityId) {
    	return microservice.getOpenProjectCountByFacilityId(facilityId);
    }

	public List<String> getDocumentTypes() {
		return facilityService.getDocumentTypes();
	}

	public List<TagRef> getProjectTags() {
		return tagService.getTagRefsForBusinessArea(EBusinessArea.REAL_PROPERTY_PROJECTS);
	}

	public boolean isContactInProject(String contactId) {
		return microservice.isContactInProject(contactId);
	}

	public List<RealPropertyFundingNodeSummary> getProjectFundingNodeSummaries(String organizationNodeId, @NotNull String fiscalYear) {
		if (StringUtil.isEmptyOrNull(organizationNodeId)) {
			throw new ApplicationException("Organization node Id must be passed");
		}

		List<RealPropertyFundingNodeSummary> projectNodeSummaries = new ArrayList<>();
		List<FundingNodeDTO> projectNodes = financeAdminService.getMemorandumFunds(organizationNodeId);
		if ( !ListUtil.isEmpty(projectNodes)) {
			projectNodeSummaries = projectNodes.stream()
					.filter(fundingNodeDTO -> fiscalYear.equalsIgnoreCase(fundingNodeDTO.fundingNodeRef.fiscalYear))
					.map(fundingNodeDTO -> new RealPropertyFundingNodeSummary(fundingNodeDTO.fundingNodeRef, EFundingStatus.ACTIVE))
					.collect(Collectors.toList());
		}

		return projectNodeSummaries;
	}

	public List<RealPropertyFundingNodeSummary> getExpenseFundingNodeSummaries(String projectFundingNodeId, @NotNull String fiscalYear) {
		if (StringUtil.isEmptyOrNull(projectFundingNodeId)) {
			throw new ApplicationException("Project funding node Id must be passed");
		}

		ProcessingBalance projectFundingPB = financeAdminService.getFundingNodeById(projectFundingNodeId);
		List<RealPropertyFundingNodeSummary> expenseNodeSummaries = new ArrayList<>();
		 	            
		if ( projectFundingPB != null && !ListUtil.isEmpty(projectFundingPB.fundingNode.children)) {
			expenseNodeSummaries = projectFundingPB.fundingNode.children.stream()
					.filter(child -> fiscalYear.equalsIgnoreCase(child.fiscalYear)
							&& child.status == EFundingStatus.ACTIVE)
					.map(child -> new RealPropertyFundingNodeSummary(child.getRef(), child.status))
					.collect(Collectors.toList());
		}

		return expenseNodeSummaries;
	}

	public List<CommodityCodeRef> getCommodityCodeRefs(String organizationNodeId ) {
		if (StringUtil.isEmptyOrNull(organizationNodeId)) {
			throw new ApplicationException("Organization node Id must be passed");
		}

		List<CommodityCodeRef> commodityCodeRefs = new ArrayList<>();
		FinancialSystem financialSystem = financeAdminService.getFinancialSystemByNodeId(organizationNodeId);
		if ( financialSystem != null && !StringUtil.isEmptyOrNull(financialSystem.getId())) {
			commodityCodeRefs = financeReferenceDataService.getCommodityCodesBySystemAndUsage(financialSystem.getId(), ECommodityCodeUsageType.FM);

		}

		return commodityCodeRefs;
	}

	public List<String> getAllFundingFiscalYears() {
		List<String> fiscalYears = financeAdminService.getAllFundingNodeFiscalYears();
		String currentFiscalYear = financeAdminService.getCurrentFiscalYear();
		if (fiscalYears.indexOf(currentFiscalYear) < 0) {
			fiscalYears.add(currentFiscalYear);
		}
		fiscalYears.sort(Collections.reverseOrder());
		return fiscalYears;
	}

    public RealPropertyProject saveRequestFunds(@NotNull String projectId, List<RealPropertyProjectFund> requestFundList) {
		if ( !ListUtil.isEmpty(requestFundList)) {
			for(RealPropertyProjectFund rqFund : requestFundList ) {
				if ( rqFund != null ) {
					workOrderService.populateRealPropertyFunding(rqFund.funding);
				}
			}
		}

		return microservice.saveRequestFunds(projectId, requestFundList);

	}

    public RealPropertyProject saveProgrammedFunds(@NotNull String projectId, List<RealPropertyProjectFund> programmedFundList) {
		RealPropertyProject project =  microservice.getProjectById(projectId);
		if ( !ListUtil.isEmpty(programmedFundList)) {
			for(RealPropertyProjectFund rqFund : programmedFundList ) {
				if ( rqFund != null ) {
					workOrderService.populateRealPropertyFunding(rqFund.funding);
				}
			}
		}

		List<RealPropertyProjectFund> previousProgrammedFundList = project.programmedFundList;
		project = microservice.saveProgrammedFunds(projectId, programmedFundList);

		processFinanceRequests(project, previousProgrammedFundList, project.programmedFundList, RPProjectBusinessEvent.ACTION_PROGRAMMED_FUND_UPDATE);

		return project;
	}

	public List<String> processFinanceRequests(RealPropertyProject project, List<RealPropertyProjectFund> previousFundList, List<RealPropertyProjectFund> currentFundList, String event) {
    	List<String> financeMessages = new ArrayList<>();
		List<RPPlanFinanceRequestFundInfo> rpRequests = prepareRPFinanceRequests(previousFundList, currentFundList, event);
		List<CommonFinanceRequest> financeRequests = prepareCommonFinanceRequests(project, rpRequests);
		for(CommonFinanceRequest financeRequest : financeRequests) {
			financeMessages.addAll(financeValidationService.validateRequest(financeRequest));
			financeProcessingService.processFinanceRequest(financeRequest);
		}

		recordBusinessEvents(project, rpRequests);

		return financeMessages;
	}

	public List<RPPlanFinanceRequestFundInfo> prepareRPFinanceRequests(List<RealPropertyProjectFund> previousFundList, List<RealPropertyProjectFund> currentFundList, String rpProjectBusinessEvent) {
		String rpAddEvent;
		String rpUpdateEvent;
		String rpRemoveEvent;

		EBusinessEventType newEvent;
		EBusinessEventType increaseEvent;
		EBusinessEventType decreaseEvent;

		boolean checkContractType = true;

    	switch (rpProjectBusinessEvent) {
			case RPProjectBusinessEvent.ACTION_DESIGN_AWARD_UPDATE:
				rpAddEvent = RPProjectBusinessEvent.ACTION_DESIGN_AWARD_ADD;
				rpUpdateEvent = RPProjectBusinessEvent.ACTION_DESIGN_AWARD_UPDATE;
				rpRemoveEvent = RPProjectBusinessEvent.ACTION_DESIGN_AWARD_REMOVE;

				newEvent = EBusinessEventType.FM_CONTRACT_AWARD;
				increaseEvent = EBusinessEventType.FM_CONTRACT_MOD_INCREASE;
				decreaseEvent = EBusinessEventType.FM_CONTRACT_MOD_DECREASE;

				break;
			case RPProjectBusinessEvent.ACTION_CONSTRUCTION_AWARD_UPDATE:
				rpAddEvent = RPProjectBusinessEvent.ACTION_CONSTRUCTION_AWARD_ADD;
				rpUpdateEvent = RPProjectBusinessEvent.ACTION_CONSTRUCTION_AWARD_UPDATE;
				rpRemoveEvent = RPProjectBusinessEvent.ACTION_CONSTRUCTION_AWARD_REMOVE;

				newEvent = EBusinessEventType.FM_CONTRACT_AWARD;
				increaseEvent = EBusinessEventType.FM_CONTRACT_MOD_INCREASE;
				decreaseEvent = EBusinessEventType.FM_CONTRACT_MOD_DECREASE;

				break;
			case RPProjectBusinessEvent.ACTION_PROGRAMMED_FUND_UPDATE:
				rpAddEvent = RPProjectBusinessEvent.ACTION_PROGRAMMED_FUND_ADD;
				rpUpdateEvent = RPProjectBusinessEvent.ACTION_PROGRAMMED_FUND_UPDATE;
				rpRemoveEvent = RPProjectBusinessEvent.ACTION_PROGRAMMED_FUND_REMOVE;

				newEvent = EBusinessEventType.FM_RECEIVE_PROJECT_FUNDS_INCREASE;
				increaseEvent = EBusinessEventType.FM_RECEIVE_PROJECT_FUNDS_INCREASE;
				decreaseEvent = EBusinessEventType.FM_RECEIVE_PROJECT_FUNDS_DECREASE;

				break;
			case RPProjectBusinessEvent.ACTION_CHANGE_ORDER_UPDATE:
				rpAddEvent = RPProjectBusinessEvent.ACTION_CHANGE_ORDER_ADD;
				rpUpdateEvent = RPProjectBusinessEvent.ACTION_CHANGE_ORDER_UPDATE;
				rpRemoveEvent = RPProjectBusinessEvent.ACTION_CHANGE_ORDER_REMOVE;

				newEvent = EBusinessEventType.FM_CONTRACT_MOD_INCREASE;
				increaseEvent = EBusinessEventType.FM_CONTRACT_MOD_INCREASE;
				decreaseEvent = EBusinessEventType.FM_CONTRACT_MOD_DECREASE;

				checkContractType = false;

				break;
			default:
				rpAddEvent = null;
				rpUpdateEvent = null;
				rpRemoveEvent = null;

				newEvent = null;
				increaseEvent = null;
				decreaseEvent = null;
		}

		List<RPPlanFinanceRequestFundInfo> increasedFundList = new ArrayList<>();
		List<RPPlanFinanceRequestFundInfo> decreasedFundList = new ArrayList<>();

		MonetaryValue deltaValue;

		if (!ListUtil.isEmpty(currentFundList)) {
			if (ListUtil.isEmpty(previousFundList)) {
				increasedFundList.addAll(currentFundList.stream().map(fund -> new RPPlanFinanceRequestFundInfo(fund, fund.amount, true, rpAddEvent, newEvent) ).collect(Collectors.toList()));
			}
			else {
				for(RealPropertyProjectFund fund : currentFundList) {
					if (fund.amount == null) {
						fund.amount = new MonetaryValue(0.00);
					}
					RealPropertyProjectFund oldFund = findSameFund(fund, previousFundList, checkContractType);
					if (oldFund == null) {
						increasedFundList.add(new RPPlanFinanceRequestFundInfo(fund, fund.amount, true, rpAddEvent, increaseEvent));
					} else {
						if (oldFund.amount == null) {
							oldFund.amount = new MonetaryValue(0.00);
						}
						if (fund.amount.compareTo(oldFund.amount) != 0) {
							if (fund.amount.compareTo(oldFund.amount) > 0) {
								deltaValue = fund.amount.subtract(oldFund.amount);
								increasedFundList.add(new RPPlanFinanceRequestFundInfo(fund, deltaValue, true, rpUpdateEvent, increaseEvent));
							} else {
								deltaValue = oldFund.amount.subtract(fund.amount);
								decreasedFundList.add(new RPPlanFinanceRequestFundInfo(fund, deltaValue, false, rpUpdateEvent, decreaseEvent));
							}
						}
					}
				}

				for(RealPropertyProjectFund fund : previousFundList) {
					RealPropertyProjectFund currentFund = findSameFund(fund, currentFundList, checkContractType);
					if (currentFund == null) {
						decreasedFundList.add(new RPPlanFinanceRequestFundInfo(fund, fund.amount, false, rpRemoveEvent, decreaseEvent));
					}
				}
			}
		} else {
			if (!ListUtil.isEmpty(previousFundList)) {
				decreasedFundList.addAll(previousFundList.stream().map(fund -> new RPPlanFinanceRequestFundInfo(fund, fund.amount, false, rpRemoveEvent, decreaseEvent) ).collect(Collectors.toList()));
			}
		}

		return Stream.concat(increasedFundList.stream(), decreasedFundList.stream()).filter(fund -> fund.transactionalAmount.notEqualZero()).collect(Collectors.toList());
	}

	private List<CommonFinanceRequest> prepareCommonFinanceRequests(RealPropertyProject project, List<RPPlanFinanceRequestFundInfo> rpRequestFundInfo) {
		List<CommonFinanceRequest>  financeRequestList = new ArrayList<>();

		List<RPPlanFinanceRequestFundInfo> increasedFundList = rpRequestFundInfo.stream().filter(fund -> fund.isIncrease).collect(Collectors.toList());
		List<RPPlanFinanceRequestFundInfo> decreasedFundList = rpRequestFundInfo.stream().filter(fund -> !fund.isIncrease).collect(Collectors.toList());

		// Add decreases first so validations on increases already have the decreases committed.
		if (!ListUtil.isEmpty(decreasedFundList)) {
			EBusinessEventType decreaseEvent = decreasedFundList.get(0).businessEventType;
			decreasedFundList.forEach(decreasedFund -> {
				CommonFinanceRequest financeRequest = createFinanceRequest(project, decreaseEvent, Collections.singletonList(decreasedFund));
				if (financeRequest != null) {
					financeRequestList.add(financeRequest);
				}
			});
		}

		if (!ListUtil.isEmpty(increasedFundList)) {
			EBusinessEventType increaseEvent = increasedFundList.get(0).businessEventType;
			increasedFundList.forEach(increasedFund -> {
				CommonFinanceRequest financeRequest = createFinanceRequest(project, increaseEvent, Collections.singletonList(increasedFund));
				if (financeRequest != null) {
					financeRequestList.add(financeRequest);
				}
			});
		}

		return financeRequestList;
	}

	private List<RealPropertyProjectFund> convertChangeOrderToRPProjectFund(List<ProjectChangeOrderFunding> fundList) {
		List<RealPropertyProjectFund> ppFundList = new ArrayList<>();
		for(ProjectChangeOrderFunding orderFunding : fundList) {
			if (orderFunding.actualChangeOrderAmt.notEqualZero()){
			RealPropertyProjectFund fund = new RealPropertyProjectFund();
			fund.amount = orderFunding.actualChangeOrderAmt;
			fund.createdDate = orderFunding.fundedChangeOrderDate;
			fund.fiscalYear = orderFunding.fundedFiscalYear;
			fund.funding = orderFunding.fundingInfo;
			ppFundList.add(fund);}
		}
		return ppFundList;
	}

	private RealPropertyProjectFund findSameFund(RealPropertyProjectFund fund, List<RealPropertyProjectFund> fundList, boolean includeContractType) {
		if ( ListUtil.isEmpty( fundList) || fund == null || fund.funding == null ) {
			return null;
		}

		return fundList.stream()
				.filter(oneFund -> oneFund.funding != null
						&& ((oneFund.createdDate == null && fund.createdDate == null) || (oneFund.createdDate != null && oneFund.createdDate.equals(fund.createdDate)))
						&& oneFund.fiscalYear.equals(fund.fiscalYear)
						&& (!includeContractType || oneFund.contractType.equals(fund.contractType))
						&& oneFund.funding.projectFundingNodeRef.equals(fund.funding.projectFundingNodeRef)
						&& oneFund.funding.expenseFundingNodeRef.equals(fund.funding.expenseFundingNodeRef)
						&& oneFund.funding.commodityCodeRef.equals(fund.funding.commodityCodeRef))
				.findFirst().orElse(null);
	}

	private CommonFinanceRequest createFinanceRequest(RealPropertyProject project, EBusinessEventType eventType, List<RPPlanFinanceRequestFundInfo> fundList) {
		if ( project == null || StringUtil.isEmptyOrNull(project.getId()) || ListUtil.isEmpty(fundList) ) {
			return null;
		}

		//Building the finance request
		CommonFinanceRequest financeRequest = new CommonFinanceRequest();
		financeRequest.eventType = eventType;
		financeRequest.sourceType = "N/A"; // TODO: from FinanceDecision.financeDecisionCriteria.sourceType
		financeRequest.requestingOrg = project.managedByNodeRef;
		financeRequest.financialSystem = null;

		financeRequest.requestGroups = new ArrayList<>();

		for ( RPPlanFinanceRequestFundInfo fundInfo : fundList ) {
			if ( fundInfo.fund.funding != null && fundInfo.fund.funding.expenseFundingNodeRef != null ) {
				financeRequest.requestGroups.add(createRequestGroup(project, fundInfo.fund, fundInfo.transactionalAmount));
			}
		}

		return financeRequest;
	}

	private void recordBusinessEvents(RealPropertyProject project, List<RPPlanFinanceRequestFundInfo> rpRequests) {
		String projectId = project.getId();
		RealPropertyProjectRef realPropertyProjectRef = (RealPropertyProjectRef) project.getRef();
		
		rpRequests.forEach(fundInfo -> {
			RPProjectBusinessEvent event = new RPProjectBusinessEvent();
			event.action = fundInfo.action;
			event.realPropertyProjectRef = realPropertyProjectRef;
			event.realPropertyProjectFund = fundInfo.fund;
			event.transactionalAmount = fundInfo.transactionalAmount;
			
			event.projectSiteRef = project.siteRef;
			if ( project.projectClassification != null ) {
				event.projectWorkFiscalYear = project.projectClassification.workFiscalYear;
			}
			event.projectFacilityRefList = project.facilityRefList;
			event.projectMilestoneList = project.milestoneList;
			if (project.workflowState != null && project.workflowState.currentStep != null
					&& !StringUtil.isEmptyOrNull(project.workflowState.currentStep.name)) {
				event.projectWorkflowStepName = project.workflowState.currentStep.name;
			}
			microservice.saveFundUpdateBusinessEvent(projectId, fundInfo.businessEventType.name(), event);
		});
	}

	private RequestGroup createRequestGroup(RealPropertyProject project, RealPropertyProjectFund rpFunding, MonetaryValue amount) {
		RequestGroup requestGroup = new RequestGroup();
		requestGroup.fundingNodeRef = rpFunding.funding.expenseFundingNodeRef;
		requestGroup.currentNodeRef = project.managedByNodeRef;
		requestGroup.buyerRef = null;
		requestGroup.orderInformationRef = null;
		requestGroup.purchaseCardRef = null;
		requestGroup.throwExceptionOnError = true;
		requestGroup.overrideFundsAvailabilityCheck = true;

		requestGroup.items = new ArrayList<>();
		FinanceItem financeItem = new FinanceItem();
		financeItem.quantity = 1;
		financeItem.amount = amount;
		financeItem.documentNumber = project.projectNumber;
		financeItem.lineNumber = 1;
		financeItem.fiscalYear = rpFunding.fiscalYear;
		financeItem.product = null;
		financeItem.item = null;
		financeItem.catalog = null;
		financeItem.isReimbursable = true;
		financeItem.isReversal = false;
		financeItem.isStocked = false;
		financeItem.commodityCodeRef = rpFunding.funding.commodityCodeRef;

		FmFinanceItem fmFinanceItem = new FmFinanceItem();
		fmFinanceItem.projectNumber = project.projectNumber;
		fmFinanceItem.workRequirementNumber = "";
		fmFinanceItem.contractNumber = "";
		financeItem.fmFinanceItem = fmFinanceItem;

		requestGroup.items.add(financeItem);

		return requestGroup;
	}

    public RealPropertyProject fundsRequestedWorkflow(@NotNull String projectId, List<RealPropertyProjectFund> requestFundList) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);
        validateWorkflowState(project.workflowState);

        if ( !ListUtil.isEmpty(requestFundList)) {
    		for(RealPropertyProjectFund rqFund : requestFundList ) {
    			if ( rqFund != null ) {
    				workOrderService.populateRealPropertyFunding(rqFund.funding);
    			}
    		}

    		if ( !ListUtil.isEmpty(project.requestFundList) ) {
    			project.requestFundList.addAll(requestFundList);
    			requestFundList = project.requestFundList;
    		}
    		project = microservice.saveRequestFunds(projectId, requestFundList);
    	}


        WorkflowAction workflowAction = workflowService.getSpecificWorkflowStepAction(project.workflowState.currentStep, EProjectWorkflowActionName.FUNDS_REQUESTED.displayText);
        validateWorkflowAction(workflowAction);

        return workflowService.takeAction(project, workflowAction.name, currentUserBT.getCurrentUser());
    }


    public RealPropertyProject fundsProgrammedWorkflow(@NotNull String projectId, List<RealPropertyProjectFund> programmedFundList) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);
        validateWorkflowState(project.workflowState);

        if ( !ListUtil.isEmpty(programmedFundList)) {
    		for(RealPropertyProjectFund rqFund : programmedFundList ) {
    			if ( rqFund != null ) {
    				workOrderService.populateRealPropertyFunding(rqFund.funding);
    			}
    		}

    		if ( !ListUtil.isEmpty(project.programmedFundList) ) {
    			project.programmedFundList.addAll(programmedFundList);
    			programmedFundList = project.programmedFundList;
    		}
    		project = microservice.saveProgrammedFunds(projectId, programmedFundList);
    	}


        WorkflowAction workflowAction = workflowService.getSpecificWorkflowStepAction(project.workflowState.currentStep, EProjectWorkflowActionName.FUNDS_PROGRAMMED.displayText);
        validateWorkflowAction(workflowAction);

        return workflowService.takeAction(project, workflowAction.name, currentUserBT.getCurrentUser());
    }


    public List<ProjectFundSummary> getProjectFundSummaries(@NotNull String projectId ) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

    	List<ProjectFundSummary> fundSummaries = new ArrayList<>();

    	ProjectFundSummary workingEstimate = new ProjectFundSummary();
    	workingEstimate.type = ProjectFundSummary.CURRENT_WORKING_ESTIMATE;
    	if ( !ListUtil.isEmpty(project.projectEstimateList)) {
    		List<MonetaryValue> amountList = project.projectEstimateList.stream().filter(estimate -> EProjectEstimateType.CURRENTWORKINGESTIMATE.equals(estimate.estimateSourceType)).map(estimate->estimate.estimateDesignAmt).collect(Collectors.toList());
    		if (ListUtil.isEmpty(amountList)) {
    			amountList = project.projectEstimateList.stream().filter(estimate -> EProjectEstimateType.ENGINEERESTIMATE.equals(estimate.estimateSourceType)).map(estimate->estimate.estimateDesignAmt).collect(Collectors.toList());
    		}
    		if (ListUtil.isEmpty(amountList)) {
    			amountList = project.projectEstimateList.stream().filter(estimate -> EProjectEstimateType.FMESTIMATE.equals(estimate.estimateSourceType)).map(estimate->estimate.estimateDesignAmt).collect(Collectors.toList());
    		}

    		if (!ListUtil.isEmpty(amountList)) {
    			MonetaryValue total = new MonetaryValue(0);
    			for(MonetaryValue amount : amountList) {
    				total = total.add(amount);
    			}
    			workingEstimate.amount = total;
    		}
    	}
    	fundSummaries.add(workingEstimate);

    	ProjectFundSummary committed = new ProjectFundSummary();
    	committed.type = ProjectFundSummary.COMMITTED;
    	if ( !ListUtil.isEmpty(project.programmedFundList)) {
    		List<MonetaryValue> amountList = project.programmedFundList.stream().filter(fund -> EProjectContractType.CONSTRUCTION.equals(fund.contractType)).map(fund->fund.amount).collect(Collectors.toList());
    		if (!ListUtil.isEmpty(amountList)) {
    			MonetaryValue total = new MonetaryValue(0);
    			for(MonetaryValue amount : amountList) {
    				total = total.add(amount);
    			}
    			committed.amount = total;
    		}
    	}
    	fundSummaries.add(committed);

    	ProjectFundSummary designContract = new ProjectFundSummary();
    	designContract.type = ProjectFundSummary.DESIGN_CONTRACT;
    	if ( !ListUtil.isEmpty(project.projectContractList)) {
			List<MonetaryValue> amountList = project.projectContractList.stream()
					.filter(contract -> EProjectContractType.DESIGN.equals(contract.contractType) && !ListUtil.isEmpty(contract.awardFundList))
					.flatMap(contract -> contract.awardFundList.stream()).map(fund -> fund.amount)
					.collect(Collectors.toList());
    		if (!ListUtil.isEmpty(amountList)) {
    			MonetaryValue total = new MonetaryValue(0);
    			for(MonetaryValue amount : amountList) {
    				total = total.add(amount);
    			}
    			designContract.amount = total;
    		}
    	}
    	fundSummaries.add(designContract);

    	ProjectFundSummary constructionContract = new ProjectFundSummary();
    	constructionContract.type = ProjectFundSummary.CONSTRUCTION_CONTRACT;
    	if ( !ListUtil.isEmpty(project.projectContractList)) {
			List<MonetaryValue> amountList = project.projectContractList.stream()
					.filter(contract -> EProjectContractType.CONSTRUCTION.equals(contract.contractType) && !ListUtil.isEmpty(contract.awardFundList))
					.flatMap(contract -> contract.awardFundList.stream()).map(fund -> fund.amount)
					.collect(Collectors.toList());
    		if (!ListUtil.isEmpty(amountList)) {
    			MonetaryValue total = new MonetaryValue(0);
    			for(MonetaryValue amount : amountList) {
    				total = total.add(amount);
    			}
    			constructionContract.amount = total;
    		}
    	}
    	fundSummaries.add(constructionContract);

    	ProjectFundSummary changeOrders = new ProjectFundSummary();
    	changeOrders.type = ProjectFundSummary.CHANGE_ORDER_TOTAL;
    	if ( !ListUtil.isEmpty(project.changeOrdersList)) {
			List<MonetaryValue> amountList = project.changeOrdersList.stream()
					.filter(changeOrder -> !ListUtil.isEmpty(changeOrder.changeOrderFundingList))
					.flatMap(changeOrder -> changeOrder.changeOrderFundingList.stream()).map(fund -> fund.actualChangeOrderAmt)
					.collect(Collectors.toList());
    		if (!ListUtil.isEmpty(amountList)) {
    			MonetaryValue total = new MonetaryValue(0);
    			for(MonetaryValue amount : amountList) {
    				total = total.add(amount);
    			}
    			changeOrders.amount = total;
    		}
    	}
    	fundSummaries.add(changeOrders);

    	ProjectFundSummary obligated = new ProjectFundSummary();
    	obligated.type = ProjectFundSummary.OBLIGATED;
   		obligated.amount = constructionContract.amount.add(changeOrders.amount);
    	fundSummaries.add(obligated);

    	return fundSummaries;
    }

    public List<ConstructionFundDetail> getConstructionFundingDetails(@NotNull String projectId ) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

    	List<ConstructionFundDetail> detailList = new ArrayList<>();

    	if ( !ListUtil.isEmpty(project.programmedFundList)) {
    		List<RealPropertyProjectFund> programmedConstructionFunds = project.programmedFundList.stream().filter(fund -> EProjectContractType.CONSTRUCTION.equals(fund.contractType)).collect(Collectors.toList());
    		if (!ListUtil.isEmpty(programmedConstructionFunds)) {
    			for (RealPropertyProjectFund programmed :  programmedConstructionFunds ) {
	    			ConstructionFundDetail fundDetail = new ConstructionFundDetail();
	    			fundDetail.fiscalYear = programmed.fiscalYear;
	    			fundDetail.funding = programmed.funding;
	    			fundDetail.organizationCodeRef =  programmed.organizationCodeRef;
					if (programmed.amount != null) {
						fundDetail.committedAmount = programmed.amount;
					}
	    			fundDetail.obligatedAmount = getConstructionFundingObligatedAmt(project, programmed);
					if (programmed.amount != null) {
	    			    fundDetail.availableAmount = fundDetail.committedAmount.subtract(fundDetail.obligatedAmount);
					}
	    			detailList.add(fundDetail);
    			}
    		}
    	}

    	return detailList;
    }

    private MonetaryValue getConstructionFundingObligatedAmt(RealPropertyProject project, RealPropertyProjectFund programmedFund) {
		MonetaryValue totalAwardAmt = new MonetaryValue(0);
		MonetaryValue totalChangeOrderAmt = new MonetaryValue(0);

		if ( !ListUtil.isEmpty(project.projectContractList)) {

			Predicate<RealPropertyProjectFund> sameFundFilter = fund -> fund.fiscalYear.equals(programmedFund.fiscalYear)
					&& fund.organizationCodeRef.id.equals(programmedFund.organizationCodeRef.id)
					&& fund.funding.projectFundingNodeRef.id.equals(programmedFund.funding.projectFundingNodeRef.id)
					&& fund.funding.expenseFundingNodeRef.id.equals(programmedFund.funding.expenseFundingNodeRef.id)
					&& fund.funding.commodityCodeRef.id.equals(programmedFund.funding.commodityCodeRef.id);

			List<MonetaryValue> amountList = project.projectContractList.stream()
					.filter(contract -> EProjectContractType.CONSTRUCTION.equals(contract.contractType)
							&& !ListUtil.isEmpty(contract.awardFundList))
					.flatMap(contract -> contract.awardFundList.stream()).filter(sameFundFilter)
					.map(fund -> fund.amount).collect(Collectors.toList());

    		if (!ListUtil.isEmpty(amountList)) {
    			for(MonetaryValue amount : amountList) {
    				totalAwardAmt = totalAwardAmt.add(amount);
    			}
    		}
    	}

		if ( !ListUtil.isEmpty(project.changeOrdersList)) {
			Predicate<ProjectChangeOrderFunding> sameFundFilter = fund -> fund.fundedFiscalYear.equals(programmedFund.fiscalYear)
					&& fund.fundingInfo.projectFundingNodeRef.id.equals(programmedFund.funding.projectFundingNodeRef.id)
					&& fund.fundingInfo.expenseFundingNodeRef.id.equals(programmedFund.funding.expenseFundingNodeRef.id)
					&& fund.fundingInfo.commodityCodeRef.id.equals(programmedFund.funding.commodityCodeRef.id);

			List<MonetaryValue> amountList = project.changeOrdersList.stream()
					.filter(changeOrder -> !ListUtil.isEmpty(changeOrder.changeOrderFundingList))
					.flatMap(changeOrder -> changeOrder.changeOrderFundingList.stream()).filter(sameFundFilter).map(fund -> fund.actualChangeOrderAmt)
					.collect(Collectors.toList());
    		if (!ListUtil.isEmpty(amountList)) {
    			for(MonetaryValue amount : amountList) {
    				totalChangeOrderAmt = totalChangeOrderAmt.add(amount);
    			}
    		}
    	}

		return totalAwardAmt.add(totalChangeOrderAmt);
    }

    public List<String> getFiscalYearsForProgrammedFunds(@NotNull String projectId, String contractType) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

    	List<String> fiscalYears = new ArrayList<>();
    	if(!ListUtil.isEmpty(project.requestFundList)) {
			fiscalYears = project.requestFundList.stream()
					.filter(rqFund -> !StringUtil.isEmptyOrNull(rqFund.fiscalYear)
							&& ( StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText)))
					.map(rqFund -> rqFund.fiscalYear)
					.distinct().collect(Collectors.toList());
    	}

    	return fiscalYears;
    }

 	public List<RealPropertyFundingNodeSummary> getProjectFundingNodeStatuses(@NotNull String projectId, @NotNull String fundType) {

		// TODO: This method is very inefficient in the way it gets finance data. It should be re-worked in coordination with the finance team.

		RealPropertyProject project = microservice.getProjectById(projectId);
		validateProject(project);

		List<RealPropertyProjectFund> fundList = new ArrayList<>();

		if ("requested".equals(fundType) && !ListUtil.isEmpty(project.requestFundList)) {
			fundList.addAll(project.requestFundList);
		} else if ("programmed".equals(fundType) && !ListUtil.isEmpty(project.programmedFundList)) {
			fundList.addAll(project.programmedFundList);
		}

		List<RealPropertyFundingNodeSummary> projectNodeSummaries = new ArrayList<>();
		if(!ListUtil.isEmpty(fundList)) {
			List<ProcessingBalance> projectBalances = fundList.stream()
					.map(fund -> financeAdminService.getFundingNodeById(fund.funding.projectFundingNodeRef.getId())).collect(Collectors.toList());

			List<ProcessingBalance> expenseBalances = fundList.stream()
					.map(fund -> financeAdminService.getFundingNodeById(fund.funding.expenseFundingNodeRef.getId())).collect(Collectors.toList());

			fundList.forEach(rqFund -> projectBalances.stream().filter(pBalance -> pBalance.fundingNode.getId().equals(rqFund.funding.projectFundingNodeRef.getId())).findFirst()
							.ifPresent(balance -> projectNodeSummaries.add(new RealPropertyFundingNodeSummary(rqFund.funding.projectFundingNodeRef, balance.fundingNode.status))));

			fundList.forEach(rqFund -> expenseBalances.stream().filter(pBalance -> pBalance.fundingNodeRef.getId().equals(rqFund.funding.expenseFundingNodeRef.getId())).findFirst()
					.ifPresent(balance -> projectNodeSummaries.add(new RealPropertyFundingNodeSummary(rqFund.funding.expenseFundingNodeRef, balance.fundingNodeChild.status))));
		}

		return projectNodeSummaries;
	}

    public List<RealPropertyFundingNodeSummary> getProjectCentersForProgrammedFunds(@NotNull String projectId, @NotNull String fiscalYear, String contractType) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

		List<RealPropertyFundingNodeSummary> projectNodeSummaries = new ArrayList<>();
    	if(!ListUtil.isEmpty(project.requestFundList)) {

			projectNodeSummaries = project.requestFundList.stream()
                    .filter(rqFund -> (StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText)) && fiscalYear.equals(rqFund.fiscalYear))
					.map(rqFund -> new RealPropertyFundingNodeSummary(rqFund.funding.projectFundingNodeRef))
					.distinct()
					.collect(Collectors.toList());

			if (CollectionUtils.isNotEmpty(projectNodeSummaries)) {
				List<ProcessingBalance> balances = project.requestFundList.stream()
						.map(fund -> financeAdminService.getFundingNodeById(fund.funding.projectFundingNodeRef.getId()))
						.collect(Collectors.toList());

				projectNodeSummaries.forEach(node -> balances.stream()
						.filter(eBalance -> node.id.equals(eBalance.fundingNode.getId()))
						.findFirst()
						.ifPresentOrElse(
								balance -> node.status = balance.fundingNode.status,
								() -> node.status = EFundingStatus.ACTIVE));

			}
		}

    	return projectNodeSummaries;
    }

    public List<RealPropertyFundingNodeSummary> getExpenseCentersForProgrammedFunds(@NotNull String projectId,  @NotNull String fiscalYear, @NotNull String projectFundingNodeId, String contractType) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

		List<RealPropertyFundingNodeSummary> expenseNodeSummaries = new ArrayList<>();
		if(!ListUtil.isEmpty(project.requestFundList)) {

			expenseNodeSummaries = project.requestFundList.stream()
					.filter(rqFund -> (StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText))
							&& fiscalYear.equals(rqFund.fiscalYear) && projectFundingNodeId.equals(rqFund.funding.projectFundingNodeRef.id))
					.map(rqFund -> new RealPropertyFundingNodeSummary(rqFund.funding.expenseFundingNodeRef))
					.distinct()
					.collect(Collectors.toList());

			if (CollectionUtils.isNotEmpty(expenseNodeSummaries)) {
				List<ProcessingBalance> balances = project.requestFundList.stream()
						.map(fund -> financeAdminService.getFundingNodeById(fund.funding.projectFundingNodeRef.getId()))
						.collect(Collectors.toList());

				expenseNodeSummaries.forEach(node -> balances.stream()
						.flatMap(pBalance -> pBalance.children.stream())
						.filter(eBalance -> node.id.equals(eBalance.fundingNodeChild.id))
						.findFirst()
						.ifPresentOrElse(
								balance -> node.status = balance.fundingNodeChild.status,
								() -> node.status = EFundingStatus.ACTIVE));
			}
    	}

		return expenseNodeSummaries;
    }

    public List<CommodityCodeRef> getCommodityCodesForProgrammedFunds(@NotNull String projectId,  @NotNull String fiscalYear, @NotNull String projectFundingNodeId, @NotNull String expenseFundingNodeId, String contractType) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

		List<CommodityCodeRef> commodityCodeRefs = new ArrayList<>();
		if(!ListUtil.isEmpty(project.requestFundList)) {
			commodityCodeRefs = project.requestFundList.stream()
					.filter(rqFund -> ( StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText))
							&& fiscalYear.equals(rqFund.fiscalYear)
							&& projectFundingNodeId.equals(rqFund.funding.projectFundingNodeRef.id)
							&& expenseFundingNodeId.equals(rqFund.funding.expenseFundingNodeRef.id))
					.map(rqFund -> rqFund.funding.commodityCodeRef).distinct()
					.collect(Collectors.toList());
    	}
		return commodityCodeRefs;
    }

    public List<OrganizationCodeRef> getOrganizationCodesForProgrammedFunds(
			@NotNull String projectId,
			@NotNull String fiscalYear,
			@NotNull String projectFundingNodeId,
			@NotNull String expenseFundingNodeId,
			@NotNull String commodityCodeId,
			String contractType ) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

    	List<OrganizationCodeRef> organizationCodeRefs = new ArrayList<>();
    	if(!ListUtil.isEmpty(project.requestFundList)) {
    		organizationCodeRefs = project.requestFundList.stream()
					.filter(rqFund -> ( StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText))
							&& fiscalYear.equals(rqFund.fiscalYear)
							&& projectFundingNodeId.equals(rqFund.funding.projectFundingNodeRef.id)
							&& expenseFundingNodeId.equals(rqFund.funding.expenseFundingNodeRef.id)
							&& commodityCodeId.equals(rqFund.funding.commodityCodeRef.id))
					.map(rqFund -> rqFund.organizationCodeRef).distinct()
					.collect(Collectors.toList());
    	}
		return organizationCodeRefs;
    }

    public List<String> getFiscalYearsFromProgrammedFunds(@NotNull String projectId, String contractType) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

    	List<String> fiscalYears = new ArrayList<>();
    	if(!ListUtil.isEmpty(project.programmedFundList)) {
			fiscalYears = project.programmedFundList.stream()
					.filter(rqFund -> !StringUtil.isEmptyOrNull(rqFund.fiscalYear)
							&& ( StringUtil.isEmptyOrNull(contractType) || rqFund.contractType !=null && contractType.equals(rqFund.contractType.displayText))
							&& rqFund.createdDate != null )
					.map(rqFund -> rqFund.fiscalYear).distinct().collect(Collectors.toList());
    	}
    	return fiscalYears;
    }

    public List<RealPropertyFundingNodeSummary> getProjectCentersFromProgrammedFunds(@NotNull String projectId, @NotNull String fiscalYear, String contractType) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

    	List<RealPropertyFundingNodeSummary> projectNodeSummaries = new ArrayList<>();
    	if(!ListUtil.isEmpty(project.programmedFundList)) {
			projectNodeSummaries = project.programmedFundList.stream()
					.filter(rqFund -> ( StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText))
							&& fiscalYear.equals(rqFund.fiscalYear))
					.map(rqFund -> new RealPropertyFundingNodeSummary(rqFund.funding.projectFundingNodeRef)).distinct()
					.collect(Collectors.toList());
    	}
    	return projectNodeSummaries;
    }

    public List<RealPropertyFundingNodeSummary> getExpenseCentersFromProgrammedFunds(@NotNull String projectId,  @NotNull String fiscalYear, @NotNull String projectFundingNodeId, String contractType) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

    	List<RealPropertyFundingNodeSummary> expenseNodeSummaries = new ArrayList<>();
    	if(!ListUtil.isEmpty(project.programmedFundList)) {
			expenseNodeSummaries = project.programmedFundList.stream()
					.filter(rqFund -> ( StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText))
							&& fiscalYear.equals(rqFund.fiscalYear)
							&& projectFundingNodeId.equals(rqFund.funding.projectFundingNodeRef.id))
					.map(rqFund -> new RealPropertyFundingNodeSummary(rqFund.funding.expenseFundingNodeRef)).distinct()
					.collect(Collectors.toList());
    	}
		return expenseNodeSummaries;
    }

    public List<CommodityCodeRef> getCommodityCodesFromProgrammedFunds(@NotNull @QueryParam("projectId") String projectId,  @NotNull String fiscalYear, @NotNull String projectFundingNodeId, @NotNull String expenseFundingNodeId, String contractType) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

    	List<CommodityCodeRef> commodityCodeRefs = new ArrayList<>();
    	if(!ListUtil.isEmpty(project.programmedFundList)) {
			commodityCodeRefs = project.programmedFundList.stream()
					.filter(rqFund -> ( StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText))
							&& fiscalYear.equals(rqFund.fiscalYear)
							&& projectFundingNodeId.equals(rqFund.funding.projectFundingNodeRef.id)
							&& expenseFundingNodeId.equals(rqFund.funding.expenseFundingNodeRef.id))
					.map(rqFund -> rqFund.funding.commodityCodeRef).distinct()
					.collect(Collectors.toList());
    	}
		return commodityCodeRefs;
    }

    public List<OrganizationCodeRef> getOrganizationCodesFromProgrammedFunds(
			@NotNull String projectId,
			@NotNull String fiscalYear,
			@NotNull String projectFundingNodeId,
			@NotNull String expenseFundingNodeId,
			@NotNull String commodityCodeId,
			String contractType ) {
    	RealPropertyProject project = microservice.getProjectById(projectId);
    	validateProject(project);

    	List<OrganizationCodeRef> organizationCodeRefs = new ArrayList<>();
    	if(!ListUtil.isEmpty(project.programmedFundList)) {
    		organizationCodeRefs = project.programmedFundList.stream()
					.filter(rqFund -> ( StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText))
							&& fiscalYear.equals(rqFund.fiscalYear)
							&& projectFundingNodeId.equals(rqFund.funding.projectFundingNodeRef.id)
							&& expenseFundingNodeId.equals(rqFund.funding.expenseFundingNodeRef.id)
							&& commodityCodeId.equals(rqFund.funding.commodityCodeRef.id))
					.map(rqFund -> rqFund.organizationCodeRef).distinct()
					.collect(Collectors.toList());
    	}
		return organizationCodeRefs;
    }
	private boolean migrateFundingFromDMLSS(ProjectChangeOrderFunding changeOrderFunding) {
		return (changeOrderFunding.dmlssRealPropertyFunding != null
				&& (changeOrderFunding.fundingInfo == null || changeOrderFunding.fundingInfo.projectFundingNodeRef == null));
	}

	private void fillRealPropertyFundingChangeOrder(RealPropertyProject project) {
		if (ListUtil.isEmpty(project.changeOrdersList) )
			return;
		
		// Added for DMLSS=>LC Data migration...
		for (ProjectChangeOrder changeOrder : project.changeOrdersList) {
			for (ProjectChangeOrderFunding changeOrderFunding : changeOrder.changeOrderFundingList) {
				if (migrateFundingFromDMLSS(changeOrderFunding)) {
					try {
						List<RealPropertyProjectFund> previousChangeOrderFundList = new ArrayList<>();
						FundingNodeRef projectFundingNodeRef = null;
						FundingNodeRef expenseFundingNodeRef = null;
						CommodityCodeRef commodityCodeRef = null;

						if (changeOrderFunding.dmlssRealPropertyFunding.projectCenterSerial > 0) {
							projectFundingNodeRef = financeDataMigrationService.getProjectCenterByMigrationId(changeOrderFunding.dmlssRealPropertyFunding.siteDodaac + "." +
									changeOrderFunding.dmlssRealPropertyFunding.projectCenterSerial);
						}
						if (changeOrderFunding.dmlssRealPropertyFunding.expenseCenterSerial > 0) {
							expenseFundingNodeRef = financeDataMigrationService.getExpenseCenterByMigrationId(changeOrderFunding.dmlssRealPropertyFunding.siteDodaac + "." +
									changeOrderFunding.dmlssRealPropertyFunding.expenseCenterSerial);
						}
						if (changeOrderFunding.dmlssRealPropertyFunding.eorCode != null) {
							CommodityCodeRefMigrationWrapper codeRefMigrationWrapper = new CommodityCodeRefMigrationWrapper();

							CommodityCodeRef migrationCode = new CommodityCodeRef();
							migrationCode.code = changeOrderFunding.dmlssRealPropertyFunding.eorCode;
							migrationCode.name = changeOrderFunding.dmlssRealPropertyFunding.eorName;
							codeRefMigrationWrapper.commodityCodeRef = migrationCode;

							codeRefMigrationWrapper.commodityUsageType = FM_COMMODITY_USAGE_TYPE;
							codeRefMigrationWrapper.organizationId = project.managedByNodeRef.id;

							commodityCodeRef = financeDataMigrationService.getCommodityCodeRef(codeRefMigrationWrapper);
						}

						if (projectFundingNodeRef != null && expenseFundingNodeRef != null && commodityCodeRef != null) {
							RealPropertyFunding funding = new RealPropertyFunding();

							funding.projectFundingNodeRef = projectFundingNodeRef;
							funding.expenseFundingNodeRef = expenseFundingNodeRef;
							funding.commodityCodeRef = commodityCodeRef;

							changeOrderFunding.fundingInfo = funding;
					//		processFinanceRequests(project, previousChangeOrderFundList, convertChangeOrderToRPProjectFund(changeOrder.changeOrderFundingList), RPProjectBusinessEvent.ACTION_CHANGE_ORDER_UPDATE);
						}
					} catch (ApplicationException e) {
						logger.error("An error occurred while migrating the DMLSS Funds:",
								e.getMessage());
					}
				}
			}
		}
	}
}
