package logicole.servers.realpropertyproject.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Journal;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.Comment;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.general.FailedItem;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.EProjectContractType;
import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectTypeRef;
import logicole.common.datamodels.realpropertyproject.project.ProjectAdditional;
import logicole.common.datamodels.realpropertyproject.project.ProjectAssign;
import logicole.common.datamodels.realpropertyproject.project.ProjectAudit;
import logicole.common.datamodels.realpropertyproject.project.ProjectBusinessContact;
import logicole.common.datamodels.realpropertyproject.project.ProjectCapitalImprovement;
import logicole.common.datamodels.realpropertyproject.project.ProjectChangeOrder;
import logicole.common.datamodels.realpropertyproject.project.ProjectChecklist;
import logicole.common.datamodels.realpropertyproject.project.ProjectClassification;
import logicole.common.datamodels.realpropertyproject.project.ProjectComment;
import logicole.common.datamodels.realpropertyproject.project.ProjectContract;
import logicole.common.datamodels.realpropertyproject.project.ProjectDashboardInfo;
import logicole.common.datamodels.realpropertyproject.project.ProjectDescription;
import logicole.common.datamodels.realpropertyproject.project.ProjectDonate;
import logicole.common.datamodels.realpropertyproject.project.ProjectEstimate;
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
import logicole.common.datamodels.realpropertyproject.project.ProjectWorkOrderMigration;
import logicole.common.datamodels.realpropertyproject.project.ProjectWorkOrderMigrationResult;
import logicole.common.datamodels.realpropertyproject.project.RPProjectBusinessEvent;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.EProjectWorkflowActionName;
import logicole.common.datamodels.realpropertyproject.workflow.ProjectWorkflowActionInput;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.datamodels.space.AssociatedRecordsWithRoom;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.workorder.EnvironmentalImpactSummary;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.CustomFieldUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.realpropertyproject.dao.BaseProjectDao;
import logicole.servers.realpropertyproject.dao.BusinessEventHistoryDao;
import logicole.servers.realpropertyproject.dao.ConfigurationDao;
import logicole.servers.realpropertyproject.dao.CustomFieldDao;
import logicole.servers.realpropertyproject.dao.RealPropertyProjectDao;
import logicole.servers.realpropertyproject.dao.requirement.RequirementDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class ProjectManager extends BaseManager {

    private static final String PROJECT_CUSTOMIZABLE_TYPE_ID = "5fcfd9ae9a22284461b12493";
    private static final String PROJECT_NOT_FOUND = "The project does not exist";
    private static final String UPDATE_REQUIREMENT_REFS_MESSAGE = "Updated {} {} in {} Requirement documents";

    @Inject
    private RealPropertyProjectDao realPropertyProjectDao;
    @Inject
    private RequirementDao requirementDao;
    @Inject
    private ConfigurationDao configurationDao;
    @Inject
    private CustomFieldDao customFieldDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private JournalManager<RealPropertyProject> journalManager;
    @Inject
    private CustomFieldUtil customFieldUtil;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    @Inject
    private BusinessEventHistoryDao businessEventHistoryDao;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = realPropertyProjectDao;
        journalManager.setBaseDao(baseMongoDao);
        setDatabaseProperties(BaseProjectDao.DBNAME);
    }

    private List<String> getProjectTextSearchFields() {
        return searchHelper.getSearchConfigValue(getConfigValue("projectTextSearchFields"));
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public SearchResult<RealPropertyProject> aggregateSearchProject(SearchInput searchInput) {
        SearchResult<RealPropertyProject> searchResult = new SearchResult<>();
        if (StringUtil.isEmptyOrNull(searchInput.searchText))
            return searchResult;

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        customizedCriteriaTranslation(searchInput);
        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("projectTextSearchCriteriaFields"));
        customizedSearchCategoryMap(criteriaMap, searchInput);
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("projectTextSearchFacetCategories"));
        customizedFacetCategoryMap(facetCategoryMap);

        List<String> textSearchFields = getProjectTextSearchFields();
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("projectTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("projectTextSearchSortFields"));

        List<Document> rtnDocs = realPropertyProjectDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, RealPropertyProject.class, searchResult);

        return searchResult;
    }

    private void customizedCriteriaTranslation(SearchInput searchInput) {
        SearchCriterion searchCriterion = searchInput.searchCriteria.stream()
                .filter(criterion -> criterion.propName.equals("assignmentPoc"))
                .findFirst()
                .orElse(null);

        if (searchCriterion != null && searchCriterion.propValues.length > 0) {
            List<String> ids = realPropertyProjectDao.getContactIdsForAssignmentPocNames(
                    Arrays.asList(Arrays.copyOf(searchCriterion.propValues, searchCriterion.propValues.length, String[].class))
            );

            if (Arrays.asList(searchCriterion.propValues).contains("")) {
                ids.add("");
            }

            if (ids.size() > 0) {
                searchCriterion.propValues = ids.toArray();
            }
        }
    }

    private void customizedSearchCategoryMap(Map<String, SearchCategory> searchCategoryMap, SearchInput searchInput) {
        SearchCriterion searchCriterion = searchInput.searchCriteria.stream()
                .filter(criterion -> criterion.propName.equals("assignmentPoc"))
                .findFirst()
                .orElse(null);

        if (searchCriterion != null) {
            SearchCategory pocName = searchCategoryMap.get("assignmentPoc");

            if (Arrays.asList(searchCriterion.propValues).contains("")) {
                pocName.customizedBson = "$or: [{'assignList': { $size: 0 }}, {'assignList': null}, {'assignList.businessContact.contact.contactId': null}, {'assignList.businessContact.contact.contactId': {$in: [%s]}}]";
            }
        }
    }

    private void customizedFacetCategoryMap(Map<String, SearchCategory> facetCategoryMap) {
        SearchCategory projectCode = facetCategoryMap.get("projectCode");
        projectCode.customizedBson = "{$unwind: {path:'$projectClassification.codeRefList', preserveNullAndEmptyArrays: true}}, {$sortByCount:'$projectClassification.codeRefList.code'}";

        SearchCategory projectType = facetCategoryMap.get("projectType");
        projectType.customizedBson = "{$unwind: {path:'$projectClassification.typeRefList', preserveNullAndEmptyArrays: true}}, {$sortByCount:'$projectClassification.typeRefList.type'}";

        SearchCategory rpirProjectType = facetCategoryMap.get("rpirProjectType");
        rpirProjectType.customizedBson = "{$unwind: {path:'$projectClassification.rpirTypeRefList', preserveNullAndEmptyArrays: true}}, {$sortByCount:'$projectClassification.rpirTypeRefList.type'}";

        SearchCategory pocName = facetCategoryMap.get("assignmentPoc");
        pocName.customizedBson = "{" +
                "	$project: {" +
                "		pocName: {" +
                "			$map: {" +
                "				'input': '$assignList'," +
                "				'as': 'assign'," +
                "				'in': {$concat: ['$$assign.businessContact.contact.firstName', ' ', '$$assign.businessContact.contact.lastName']}" +
                "			}" +
                "		}" +
                "	}" +
                "}," +
                "{$unwind: {path:'$pocName', preserveNullAndEmptyArrays: true}}," +
                "{$sortByCount:'$pocName'}";
    }
   
    public ESearchEngine getProjectSearchEngine() {
        return searchHelper.getSearchEngine(getConfigValue("projectSearchEngine"));
    }

    public RealPropertyProject getProjectById(String id) {
        return realPropertyProjectDao.findById(id);
    }

    public List<RealPropertyProject> getProjectsByIds(List<String> ids) {
        return realPropertyProjectDao.findByIds(ids);
    }

    public List<RealPropertyProject> getProjectByIds(List<RealPropertyProject> projects) {
        List<String> idList = new ArrayList<>();
        if (projects.size() > 0) {
            projects.forEach((record) -> {
                idList.add(record.getId());
            });
        }
        return realPropertyProjectDao.findByIds(idList);

    }

    protected RealPropertyProject getProjectByIdForUpdate(String id) {
        RealPropertyProject project = getProjectById(id);
        if (project == null) {
            String errorMsg = String.format("Project %s does not exist", id);
            logger.error(errorMsg);
            throw new ApplicationException(errorMsg);
        }
        return project;
    }


    public List<RealPropertyProject> getProjectsByFacilityId(String facilityId) {
        return realPropertyProjectDao.getProjectsByFacilityId(facilityId);
    }

    public List<RealPropertyProject> getProjectsByFacilityIds(RealPropertyProject project) {
        List<String> facilityList = new ArrayList<>();
        if (project.facilityRefList.size() > 0) {
            project.facilityRefList.forEach((record) -> {
                facilityList.add(record.id);
            });
        }
        return realPropertyProjectDao.getProjectsByFacilityIds(project.getId(), facilityList);
    }

    public List<RealPropertyProject> getProjectsByRoomId(String roomId) {
        return realPropertyProjectDao.getProjectsByRoomIds(Collections.singletonList(roomId), getCurrentUser().currentOrgId);
    }

    public long getProjectCountInSpace(String spaceId, String spaceIdentifier) {
        return realPropertyProjectDao.countProjectsInSpace(spaceId, spaceIdentifier, getCurrentUser().currentOrgId);
    }

    public List<RealPropertyProject> getProjectsByRequirmentId(String requirementId) {
        return realPropertyProjectDao.getProjectsByRequirmentId(requirementId);
    }

    public List<AssociatedRecordsWithRoom<RealPropertyProject>> getProjectsByRoomIds(List<String> roomIds) {
        List<AssociatedRecordsWithRoom<RealPropertyProject>> rtnList = new ArrayList<>();
        List<RealPropertyProject> projects = realPropertyProjectDao.getProjectsByRoomIds(roomIds, getCurrentUser().currentOrgId);

        for (String roomId : roomIds) {
            AssociatedRecordsWithRoom<RealPropertyProject> associatedProjects = new AssociatedRecordsWithRoom<>();
            associatedProjects.roomId = roomId;
            associatedProjects.associatedRecords = projects.stream().filter(project -> project.spaceRefList.stream().anyMatch(space -> space.id.equals(roomId))).collect(Collectors.toList());
            rtnList.add(associatedProjects);
        }

        return rtnList;
    }

    public RealPropertyProject createProject(RealPropertyProject project) {
    	  // sort out comments based on created date, if possible
        if (commentsAreSortable(project)) {
        	project.comments.sort(Comparator.comparing(comment -> comment.created)); 
        }
        return realPropertyProjectDao.insert(project);
    }

    private boolean commentsAreSortable(RealPropertyProject project) {
        boolean retVal = true;
        if (ListUtil.isEmpty(project.comments)) {
            retVal = false;
        } else {
            for (ProjectComment comment : project.comments) {
                if (comment.created == null) {
                    retVal = false;
                    break;
                }
            }
        }
        return retVal;
    }

    public List<CustomField> getAllCustomFields(@NotNull String customizableTypeId) {
        return customFieldDao.getAllCustomFields(customizableTypeId);
    }

    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        List<CustomField> availableCustomFields = customFieldDao.getAllCustomFields(PROJECT_CUSTOMIZABLE_TYPE_ID);

        RealPropertyProject project = StringUtil.isEmptyOrNull(id) ? null : realPropertyProjectDao.findById(id);
        List<CustomFieldValue> savedCustomFieldValues = project == null ? new ArrayList<>() : project.customFieldValues;

        return customFieldUtil.buildAvailableCustomFieldValues(availableCustomFields, savedCustomFieldValues);
    }

    public CustomField addCustomField(Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        Integer customFieldRecordCount = customFieldDao.getCustomFieldRecordCount(customField.customizableTypeId);

        if (customFieldRecordCount >= maxCustomFieldRecords) {
            throw new ApplicationException("Custom Field limit has been reached. Only " + maxCustomFieldRecords.toString() + " Custom Fields are allowed");
        }

        CustomField newCustomField = customFieldDao.insert(customField);

        CustomFieldValue newCustomFieldValue = new CustomFieldValue();
        newCustomFieldValue.customFieldRef = new CustomFieldRef();
        newCustomFieldValue.customFieldRef.id = newCustomField.getId();
        newCustomFieldValue.customFieldRef.label = newCustomField.label;
        newCustomFieldValue.customFieldRef.fieldType = newCustomField.fieldType;

        return newCustomField;
    }

    public CustomField updateCustomField(@NotNull CustomField customField) {
        CustomField persistedCustomField = customFieldDao.findById(customField.getId());
        CustomFieldRef customFieldRef = persistedCustomField.getRef();

        if (!persistedCustomField.fieldType.equals(customField.fieldType)) {
            realPropertyProjectDao.deleteCustomFieldRefs(customFieldRef);
        }

        return customFieldDao.update(customField);
    }

    public void deleteCustomField(@NotNull CustomField customField) {
        customFieldDao.delete(customField);
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        return realPropertyProjectDao.checkIfCustomFieldValuesExist(customFieldId);
    }

    public boolean checkDuplicateLabel(String customizableTypeId,
                                       @NotNull String label) {
        List<CustomField> labels = customFieldDao.findByLabel(customizableTypeId, label);

        return !(labels == null || labels.isEmpty());
    }

    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        customFieldUtil.stripNullAndEmptyCustomFieldValues(customFieldValues);
        RealPropertyProject project = realPropertyProjectDao.saveCustomFieldValues(id, customFieldValues);
        return project.customFieldValues;
    }

    protected String handleStringValue(String value) {
        if (!StringUtil.isBlankOrNull(value)) {
            return value.trim();
        }
        return null;
    }

    protected RealPropertyProject updateProject(RealPropertyProject project) {
        return realPropertyProjectDao.update(project);
    }

    public RealPropertyProject updateProjectAudit(String id, ProjectAudit projectAudit) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        if (project.projectAudit == null) {
            project.projectAudit = new ProjectAudit();
        }
        project.projectAudit.lastAuditBy = projectAudit.lastAuditBy;
        project.projectAudit.lastAuditDate = projectAudit.lastAuditDate;
        return updateProject(project);
    }

    public RealPropertyProject updateProjectClassification(String id, ProjectClassification projectClassification) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        if (project.projectClassification == null) {
            project.projectClassification = new ProjectClassification();
        }

        project.projectClassification.typeRefList = projectClassification.typeRefList;
        project.projectClassification.rpirTypeRefList = projectClassification.rpirTypeRefList;
        project.projectClassification.codeRefList = projectClassification.codeRefList;
        project.projectClassification.workOrderNumber = projectClassification.workOrderNumber;

        if (!ListUtil.isEmpty(projectClassification.rpirTypeRefList) && !foundCapitalImprovementTypeRef(projectClassification) && project.capitalImprovement != null) {
            project.capitalImprovement = null;
        }

        return updateProject(project);
    }

    public RealPropertyProject updateProjectPriority(String id, List<ProjectPriority> projectPriorityList) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        project.priorityList = projectPriorityList;
        return updateProject(project);
    }
    public RealPropertyProject updateProjectAdditional(String id, ProjectAdditional projectAdditional) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        project.tagRefList = new ArrayList<>();
        project.tagRefList.addAll(projectAdditional.tagRefList);
        return updateProject(project);
    }

    private boolean foundCapitalImprovementTypeRef(ProjectClassification projectClassification) {
        for (ProjectTypeRef projectTypeRef : projectClassification.rpirTypeRefList) {
            if ("Capital Improvement".equals(projectTypeRef.type)) {
                return true;
            }
        }

        return false;
    }

    public RealPropertyProject updateProjectProgramPlans(String id, ProjectProgramPlans projectProgramPlans) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        if (project.projectClassification == null) {
            project.projectClassification = new ProjectClassification();
        }
        project.projectClassification.designFiscalYear = projectProgramPlans.designFiscalYear;
        project.projectClassification.workFiscalYear = projectProgramPlans.workFiscalYear;
        project.estimatedStartDate = projectProgramPlans.estimatedStartDate;
        project.estimatedEndDate = projectProgramPlans.estimatedEndDate;
        project.projectCompleteDate = projectProgramPlans.projectCompleteDate;
        project.projectCancelDate = projectProgramPlans.projectCancelDate;
        return updateProject(project);
    }

    public RealPropertyProject updateProjectDescription(ProjectDescription projectDescription) {
        RealPropertyProject project = getProjectByIdForUpdate(projectDescription.id);
        project.description = handleStringValue(projectDescription.description);
        return updateProject(project);
    }

    public RealPropertyProject updateProjectJustification(ProjectJustification projectJustification) {
        RealPropertyProject project = getProjectByIdForUpdate(projectJustification.id);
        project.justification = handleStringValue(projectJustification.justification);
        return updateProject(project);
    }

    public RealPropertyProject updateProjectRequestInfo(String id, ProjectRequest projectRequest) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        if (project.projectRequest == null) {
            project.projectRequest = new ProjectRequest();
        }
        project.projectRequest.requesterName = projectRequest.requesterName;
        project.projectRequest.requesterPhoneNumber = projectRequest.requesterPhoneNumber;
        project.projectRequest.requesterEmail = projectRequest.requesterEmail;
        project.projectRequest.requesterDesignation = projectRequest.requesterDesignation;
        project.projectRequest.requestDate = projectRequest.requestDate;
        return updateProject(project);
    }

    public RealPropertyProject updateProjectRooms(String id, List<SpaceRef> projectRooms) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        project.spaceRefList = projectRooms;
        return updateProject(project);
    }

    public RealPropertyProject updateProjectZones(String id, List<ZoneRef> projectZones) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        project.zoneRefList = projectZones;
        return updateProject(project);
    }

    public RealPropertyProject updateProjectEnvironmentalImpacts(String id, EnvironmentalImpactSummary environmentalImpactSummary) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        project.environmentalImpactSummary = environmentalImpactSummary;
        return updateProject(project);
    }

    public RealPropertyProject updateProjectAssets(String id, List<AssetRef> projectAssets) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        project.assetRefList = projectAssets;
        return updateProject(project);
    }

    public RealPropertyProject updateProjectAssociatedProjects(String id, List<RealPropertyProjectRef> associatedProjects) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        project.associatedProjectRefList = associatedProjects;
        return updateProject(project);
    }

    public RealPropertyProject addAssociatedProject(String projectId, String associatedProjectId) {
        RealPropertyProject project = realPropertyProjectDao.findById(projectId);
        if (project == null) {
            throw new ApplicationException(
                    String.format("Project %s not found", projectId));
        }

        RealPropertyProject associatedProject = realPropertyProjectDao.findById(associatedProjectId);
        if (associatedProject == null) {
            throw new ApplicationException(
                    String.format("Associated Project %s not found", associatedProjectId));
        }

        if (projectAlreadyHasThisAssociatedProject(project, associatedProject)) {
            return project;
        }

        return realPropertyProjectDao.addAssociatedProjectRef(
                projectId, (RealPropertyProjectRef) associatedProject.getRef());
    }

    private boolean projectAlreadyHasThisAssociatedProject(RealPropertyProject project,
                                                           RealPropertyProject associatedProject) {
        boolean retVal = false;
        if (!ListUtil.isEmpty(project.associatedProjectRefList)) {
            for (RealPropertyProjectRef existingRef: project.associatedProjectRefList) {
                if (existingRef.getId().equals(associatedProject.getId())) {
                    retVal = true;
                    break;
                }
            }
        }
        return retVal;
    }

    public RealPropertyProject updateProjectAssignments(String id, List<ProjectAssign> projectAssignments) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        project.assignList = projectAssignments;
        return updateProject(project);
    }

    public RealPropertyProject updateProjectActive(String id, boolean isActive) {
        return realPropertyProjectDao.updateProjectActive(id, isActive);
    }

    public RealPropertyProject cancelLegacyProject(String id) {
        RealPropertyProject project = getProjectById(id);
        if (project == null) {
            throw new ApplicationException(
                    String.format("Legacy Project %s not found for inactivation", id));
        }
        
        Date cancelDate = getLatestMilestoneCommentDate(project, RealPropertyProject.LEGACY_CANCELLED_COMMENT);

        if (cancelDate != null) {
            project = realPropertyProjectDao.cancelLegacyProject(id, cancelDate);
        }
        		
        return project;
    }

    public RealPropertyProject completeLegacyProject(String id) {
        RealPropertyProject project = getProjectById(id);
        if (project == null) {
            throw new ApplicationException(
                    String.format("Legacy Project %s not found for inactivation", id));
        }
        
        Date completeDate = getLatestMilestoneCommentDate(project, RealPropertyProject.LEGACY_COMPLETED_COMMENT);

        if (completeDate != null) {
            project = realPropertyProjectDao.completeLegacyProject(id, completeDate);
        }
        		
        return project;
    }

    private Date getLatestMilestoneCommentDate(RealPropertyProject project, String milestone) {
        Date latestDate = null;
        if ( !ListUtil.isEmpty(project.comments)) {
	        for (ProjectComment comment : project.comments) {
	            if (StringUtil.safeEqualsIgnoreCase(comment.text, milestone) &&
	                    DateUtil.safeDateCompare(comment.created, latestDate) > 0) {
	                latestDate = comment.created;
	            }
	        }
        }
        return latestDate;
    }
    
    public long updateProjectsActiveByFacilityIds(List<String> facilityIds) {
        return realPropertyProjectDao.updateProjectsActiveByFacilityIds(facilityIds);
    }

    public BulkUpdateResult bulkUpdateProjectsActive(List<String> ids, boolean isActive) {
        if (ListUtil.isEmpty(ids))
            throw new ApplicationException(PROJECT_NOT_FOUND);

        List<RealPropertyProject> projects = realPropertyProjectDao.findByIds(ids);
        if (ListUtil.isEmpty(projects))
            throw new ApplicationException(PROJECT_NOT_FOUND);

        List<String> foundIds = projects.stream().map(RealPropertyProject::getId).collect(Collectors.toList());

        int succeedCount = realPropertyProjectDao.updateProjectsActive(foundIds, isActive);

        BulkUpdateResult result = new BulkUpdateResult();
        if (succeedCount == 0) {
            for (String id : ids) {
                FailedItem failedItem = new FailedItem();
                failedItem.id = id;
                failedItem.errorMsg = "Project status could not be set to " + (isActive ? "Active" : "Inactive");
                result.failedItems.add(failedItem);
            }
        } else if (succeedCount == ids.size()) {
            result.succeedItems = ids;
        } else {
            throw new ApplicationException("The active status for some selected projects failed to update");
        }

        return result;
    }

    public RealPropertyProject saveProjectContacts(String id, List<ProjectBusinessContact> contact) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        project.businessContactList = contact;
        return updateProject(project);
    }

    public RealPropertyProject updateProjectChangeOrders(String id, ProjectChangeOrder projectChangeOrders) {
        RealPropertyProject project = getProjectByIdForUpdate(id);

        if (StringUtil.isEmptyOrNull(projectChangeOrders.id)) {
            projectChangeOrders.id = stringUtil.getUUID();
        }

        int index = -1;
        String idToCheck = "";
        if (project.changeOrdersList != null && projectChangeOrders.id != null) {
            int found = -1;
            int bound = project.changeOrdersList.size();
            for (int i = 0; i < bound; i++) {
                idToCheck = project.changeOrdersList.get(i).id;
                if (!StringUtil.isEmptyOrNull(idToCheck)) {
                    if (project.changeOrdersList.get(i).id.equals(projectChangeOrders.id)) {
                        found = i;
                        break;
                    }
                }
            }
            index = found;
        }

        if (index == -1) {
            project.changeOrdersList.add(projectChangeOrders);
        } else {
            project.changeOrdersList.set(index, projectChangeOrders);
        }
        return updateProject(project);
    }

    public RealPropertyProject saveProjectImpact(String id, ProjectImpact projectImpact) {
        RealPropertyProject project = getProjectByIdForUpdate(id);

        if (StringUtil.isEmptyOrNull(projectImpact.id)) {
            projectImpact.id = stringUtil.getUUID();
        }

        if (projectImpact.impactOccupantList != null) {
            if (projectImpact.impactOccupantList.size() > 0) {
                projectImpact.impactOccupantList.stream().filter(impactOccupant -> impactOccupant.id == null)
                        .forEach(impactOccupant -> impactOccupant.id = stringUtil.getUUID());
            }
        }

        if (projectImpact.impactAreaList != null) {
            if (projectImpact.impactAreaList.size() > 0) {
                projectImpact.impactAreaList.stream().filter(impactArea -> impactArea.id == null)
                        .forEach(impactArea -> impactArea.id = stringUtil.getUUID());
            }
        }

        int index = -1;
        String idToCheck = "";
        if (project.impactList != null && projectImpact.id != null) {
            int found = -1;
            int bound = project.impactList.size();
            for (int i = 0; i < bound; i++) {
                idToCheck = project.impactList.get(i).id;
                if (!StringUtil.isEmptyOrNull(idToCheck)) {
                    if (project.impactList.get(i).id.equals(projectImpact.id)) {
                        found = i;
                        break;
                    }
                }
            }
            index = found;
        }

        if (index == -1) {
            project.impactList.add(projectImpact);
        } else {
            project.impactList.set(index, projectImpact);
        }
        return updateProject(project);
    }

    public RealPropertyProject removeProjectImpact(String id, String impactId) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        if (project.impactList != null) {
			project.impactList.removeIf(impact -> impact.id.equals(impactId));
		}
	    return updateProject(project);
    }

	public RealPropertyProject removeProjectChangeOrder(String id, String changeOrderId) {
		RealPropertyProject project = getProjectByIdForUpdate(id);
		if (project.changeOrdersList != null) {
			project.changeOrdersList.removeIf(impact -> impact.id.equals(changeOrderId));
		}
		return updateProject(project);
	}

	public Attachment saveProjectAttachment(String projectId, Attachment attachmentToSave) {
        realPropertyProjectDao.saveProjectAttachment(projectId, attachmentToSave);
        return attachmentToSave;
    }

	public List<Journal> getProjectJournals(String projectId) {
		return journalManager.getJournals(projectId);
	}

	public RealPropertyProject saveProjectJournal(String projectId, Journal journal) {
		return journalManager.saveJournal(projectId, journal);
	}

	public RealPropertyProject deleteProjectJournal(String projectId, String journalId) {
		return journalManager.deleteJournal(projectId, journalId);
	}

	public boolean removeProjectAttachment(String projectId, String fileId) {
		RealPropertyProject project = getProjectByIdForUpdate(projectId);
		boolean attachmentFound = false;
		if (project.attachments != null) {
			for (int i = 0; i < project.attachments.size(); i++) {
				if (fileId.equals(project.attachments.get(i).fileRef.fileId)) {
					project.attachments.remove(i);
					attachmentFound = true;
					break;
				}
			}
		}
		if (attachmentFound) {
			updateProject(project);
		}
		return attachmentFound;
	}

	public Integer getMaxProjectAttachmentSize() {
		Configuration config = configurationDao.getMaxProjectAttachmentSize();
		return Integer.valueOf(config.value);
	}

	public RealPropertyProject updateProjectRequirements(String id, List<RequirementRef> projectRequirements) {
		RealPropertyProject project = getProjectByIdForUpdate(id);
		project.requirementRefList = projectRequirements;
		return updateProject(project);
	}

	public ProjectRequirementMigrationResult migrateProjectRequirementAssociation(String requirementId, String projectId) {
		ProjectRequirementMigrationResult result = new ProjectRequirementMigrationResult();
		result.requirementId = requirementId;
		result.id = projectId;

		Requirement requirement = requirementDao.findById(requirementId);
		RealPropertyProject project = realPropertyProjectDao.findById(projectId);

		if (requirement == null) {
			throw new ApplicationException("Requirement not found");
		}
		if (project == null) {
			throw new ApplicationException(PROJECT_NOT_FOUND);
		}

		List<String> requirementFacilityIds = new ArrayList<>();
		if (requirement.facilityRef != null && requirement.facilityRef.getId() != null) {
			requirementFacilityIds.add(requirement.facilityRef.id);
		}
		if (Boolean.TRUE.equals(requirement.isPackageInd) && !ListUtil.isEmpty(requirement.packageChildList)) {
			requirementFacilityIds.addAll(requirement.packageChildList.stream().map(child -> child.facilityRef.getId()).collect(Collectors.toList()));
		}
		if (requirementFacilityIds.isEmpty()) {
			throw new ApplicationException("Unable to determine Requirement Facility");
		}

		List<String> projectFacilityIds = new ArrayList<>();
		if (!ListUtil.isEmpty(project.facilityRefList)) {
			projectFacilityIds.addAll(project.facilityRefList.stream().map(ReferenceObject::getId).collect(Collectors.toList()));
		}
		if (projectFacilityIds.isEmpty()) {
			throw new ApplicationException("Unable to determine Project Facility");
		}

		//if (projectFacilityIds.stream().noneMatch(requirementFacilityIds::contains)) {
		//	throw new ApplicationException("Project and Requirement must be associated with the same Facility");
		//}

		if (requirement.projectRef != null && !requirement.projectRef.getId().equals(projectId)) {
			result.status = "Warning";
			result.msg = String.format("Requirement was previously associated with Project id: %s", requirement.projectRef.getId());
		}

		if (requirement.workOrderRef != null && requirement.workOrderRef.getId() != null) {
			throw new ApplicationException("Requirement is already associated with a Work Order");
		}

        // Update RealPropertyProject record
        RequirementRef requirementRef = (RequirementRef) requirement.getRef();
        if (!projectAlreadyHasThisRequirementRef(project, requirementRef)) {
            realPropertyProjectDao.addRequirementRef(project.getId(), requirementRef);
        }

		// Update Requirement record
        requirementDao.updateProjectRef(List.of(requirement.getId()), (RealPropertyProjectRef) project.getRef());

		// Finish Result object and return
		if (StringUtil.isBlankOrNull(result.msg)) {
			result.status = "Success";
			result.msg = "OK";
		}
		return result;
	}

	private boolean projectAlreadyHasThisRequirementRef(RealPropertyProject project, RequirementRef requirementRef) {
        boolean retVal = false;
        if (!ListUtil.isEmpty(project.requirementRefList)) {
            for (RequirementRef existingRef: project.requirementRefList) {
                if (existingRef.getId().equals(requirementRef.getId())) {
                    retVal = true;
                    break;
                }
            }
        }
        return retVal;
    }

	public ProjectWorkOrderMigrationResult migrateProjectWorkOrderAssociation(ProjectWorkOrderMigration projectWorkOrderMigration) {
		RealPropertyProject project = projectWorkOrderMigration.project;
		WorkOrderRef workOrderRef = projectWorkOrderMigration.workOrder.getRef();

		if (!projectAlreadyHasThisWorkOrderRef(project, workOrderRef)) {
		    realPropertyProjectDao.addWorkOrderRef(project.getId(), workOrderRef);
        }

		if (StringUtil.isBlankOrNull(projectWorkOrderMigration.projectWorkOrderMigrationResult.msg)) {
			projectWorkOrderMigration.projectWorkOrderMigrationResult.status = "Success";
			projectWorkOrderMigration.projectWorkOrderMigrationResult.msg = "OK";
		}

		return projectWorkOrderMigration.projectWorkOrderMigrationResult;
	}

    private boolean projectAlreadyHasThisWorkOrderRef(RealPropertyProject project, WorkOrderRef workOrderRef) {
        boolean retVal = false;
        if (!ListUtil.isEmpty(project.workOrderRefList)) {
            for (WorkOrderRef existingRef: project.workOrderRefList) {
                if (existingRef.getId().equals(workOrderRef.getId())) {
                    retVal = true;
                    break;
                }
            }
        }
        return retVal;
    }

    public RealPropertyProject updateProjectCapitalImprovement(String id, ProjectCapitalImprovement projectCapitalImprovement) {
		RealPropertyProject project = getProjectByIdForUpdate(id);
		project.capitalImprovement = projectCapitalImprovement;
		return updateProject(project);
	}

	public RealPropertyProject getProjectByProjectNumber(String projectNumber) {
		return realPropertyProjectDao.findByUniqueField("projectNumber", projectNumber);
	}

	public RealPropertyProject updateProjectHeader(ProjectHeader projectHeader) {
		RealPropertyProject project = getProjectByIdForUpdate(projectHeader.id);
		project.title = projectHeader.title;
		project.projectNumber = projectHeader.projectNumber;
		project.facilityRefList = projectHeader.facilityRefList;
		project.siteRef = projectHeader.siteRef;
		project.managedByNodeRef = projectHeader.managedByNodeRef;

		if (!ListUtil.isEmpty(project.assetRefList)) {
			List<AssetRef> removedAssetRefs = new ArrayList<>();
			for (AssetRef assetRef : project.assetRefList) {
				if (!foundFacilityRef(project.facilityRefList, assetRef.facilityRef)) {
					removedAssetRefs.add(assetRef);
				}
			}
			if(!ListUtil.isEmpty(removedAssetRefs)) {
				project.assetRefList.removeAll(removedAssetRefs);
			}
		}

		if (!ListUtil.isEmpty(projectHeader.allowedSpaceIds)) {
			if (!ListUtil.isEmpty(project.spaceRefList)) {
				project.spaceRefList.removeIf(space -> !projectHeader.allowedSpaceIds.contains(space.id));
			}
		} else {
			project.spaceRefList = new ArrayList<>();
		}

		if (!ListUtil.isEmpty(projectHeader.allowedZoneIds)) {
			if (!ListUtil.isEmpty(project.zoneRefList)) {
				project.zoneRefList.removeIf(zone -> !projectHeader.allowedZoneIds.contains(zone.id));
			}
		} else {
			project.zoneRefList = new ArrayList<>();
		}

		if (!ListUtil.isEmpty(project.impactList)) {
			for (ProjectImpact projectImpact : project.impactList) {
				if (!ListUtil.isEmpty(projectImpact.impactAreaList)) {
					if (!ListUtil.isEmpty(projectHeader.allowedZoneIds)) {
						projectImpact.impactAreaList.removeIf(area -> !projectHeader.allowedZoneIds.contains(area.zoneRef.id));
					} else {
						projectImpact.impactAreaList = new ArrayList<>();
					}
				}

				if (!ListUtil.isEmpty(projectImpact.impactOccupantList)) {
					if (!ListUtil.isEmpty(projectHeader.allowedOccupantIds)) {
						projectImpact.impactOccupantList.removeIf(occupant -> !projectHeader.allowedOccupantIds.contains(occupant.occupantRef.id));
					} else {
						projectImpact.impactOccupantList = new ArrayList<>();
					}
				}
			}
		}

		return updateProject(project);
	}

	private boolean foundFacilityRef(List<FacilityRef> facilityRefList, FacilityRef facilityRef) {
		if (!ListUtil.isEmpty(facilityRefList) && facilityRef != null) {
			for (FacilityRef item : facilityRefList) {
				if (item.id.equals(facilityRef.id))
					return true;
			}
		}

		return false;
	}

	public RealPropertyProject updateProjectEstimate(@NotNull String id, List<ProjectEstimate> projectEstimate) {
		RealPropertyProject realPropertyProject = getProjectByIdForUpdate(id);

		if (realPropertyProject == null) {
			throw new ApplicationException("Project not found");
		}
		realPropertyProject.projectEstimateList = projectEstimate;
		return updateProject(realPropertyProject);
	}

	public RealPropertyProject updateProjectDonate(@NotNull String id, @NotNull ProjectDonate projectDonate) {
		RealPropertyProject realPropertyProject = realPropertyProjectDao.findById(id);

		if (realPropertyProject == null) {
			throw new ApplicationException("Project not found");
		}

		return realPropertyProjectDao.updateProjectDonate(id, projectDonate);
	}

	public RealPropertyProject updateProjectMilestones(String id, List<ProjectMilestone> projectMilestones) {
		RealPropertyProject project = getProjectByIdForUpdate(id);
		project.milestoneList = projectMilestones;
		return updateProject(project);
	}

	public RealPropertyProject updateProjectContracts(String id, List<ProjectContract> projectContracts) {
		RealPropertyProject project = getProjectByIdForUpdate(id);

		if (!ListUtil.isEmpty(project.changeOrdersList) && projectContracts.stream().noneMatch(c -> c.contractType.equals(EProjectContractType.CONSTRUCTION))) {
    		project.changeOrdersList.clear();
		}
		project.projectContractList = projectContracts;
		return updateProject(project);
	}

	public RealPropertyProject updateProjectChecklist(String id, List<ProjectChecklist> projectChecklists) {
		RealPropertyProject project = getProjectByIdForUpdate(id);
		project.checklists = projectChecklists;
		return updateProject(project);
	}

	public List<RealPropertyProject> getProjectsByRequirement(Requirement requirement){
		return realPropertyProjectDao.getProjectsByRequirement(requirement);
	}

	public ProjectDashboardInfo getProjectDashboardStats(List<String> facilityIds) {
		Date fromDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -30);
		return realPropertyProjectDao.getProjectDashboardStats(facilityIds, fromDate);
	}

	public List<ProjectJournalActionInfo> getProjectsByJournalActionInfo(List<String> facilityIds) {
		Date fromDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -30);
	    return realPropertyProjectDao.getProjectsByJournalActionInfo(facilityIds, fromDate);
    }

	public List<ProjectMilestoneDueInfo> getProjectProjectedMilestoneDueDateInfo(List<String> facilityIds) {
		Date fromDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -30);
		return realPropertyProjectDao.getProjectProjectedMilestoneDueDateInfo(facilityIds, fromDate);
	}

    public RealPropertyProject assignWorkOrderToProject(String id, WorkOrder workOrder) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        Set<String> existingSpaceRefIds = new HashSet<>();

        if (project.spaceRefList != null && !project.spaceRefList.isEmpty()) {
            existingSpaceRefIds = project.spaceRefList.stream().map(SpaceRef::getId).collect(Collectors.toSet());
        } else {
            project.spaceRefList = new ArrayList<>();
        }

        for (SpaceRef spaceRef : workOrder.spaceRefs) {
            if (spaceRef != null && spaceRef.id != null && !existingSpaceRefIds.contains(spaceRef.id)) {
                project.spaceRefList.add(spaceRef);
            }
        }

        Set<String> existingWorkOrderIds = new HashSet<>();
        if (project.workOrderRefList != null) {
            existingWorkOrderIds = project.workOrderRefList.stream().map(WorkOrderRef::getId).collect(Collectors.toSet());
        } else {
            project.workOrderRefList = new ArrayList<>();
        }

        if (!existingWorkOrderIds.contains(workOrder.getId())) {
            project.workOrderRefList.add(workOrder.getRef());
            var description = project.description + System.lineSeparator() + System.lineSeparator() + workOrder.workOrderNumber + " - " + workOrder.subject;
            if (workOrder.description != null) {
                description += System.lineSeparator() + workOrder.description;
            }
            project.description = description;
        }

        return updateProject(project);
    }

    public long getProjectStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return realPropertyProjectDao.getProjectStatusCountByFacilityId(facilityId, isActive);
    }

    public long getActiveProjectCountByAssetId(String assetId) {
        return realPropertyProjectDao.getActiveProjectCountByAssetId(assetId);
    }

    public List<RealPropertyProject> getProjectsByAssetId(String assetId) {
        return realPropertyProjectDao.getProjectsByAssetId(assetId);
    }

    public RealPropertyProject updateProjectCompleteOrCancelDate(String id, EProjectWorkflowActionName action, String fromStepName) {
        RealPropertyProject project = getProjectByIdForUpdate(id);
        if (action.equals(EProjectWorkflowActionName.CANCEL)) {
            project.projectCancelDate = new Date();
            project.projectCompleteDate = null;
        } else if (action.equals(EProjectWorkflowActionName.COMPLETE)) {
            project.projectCancelDate = null;
            project.projectCompleteDate = new Date();
        } else if (action.equals(EProjectWorkflowActionName.REJECT)) {
            if (fromStepName.equals("Cancellation")) {
                project.projectCancelDate = null;
            }
            project.projectCompleteDate = null;
        }
        return updateProject(project);
    }

    public List<RealPropertyProject> getProjectsBySiteDodaacAndDmlssProjectSerial(String siteDodaac, Integer dmlssProjectSerial) {
        return realPropertyProjectDao.findBySiteDodaacAndDmlssProjectSerial(siteDodaac, dmlssProjectSerial);
    }

    public String getUserName() {
        return getCurrentUser().fullName;
    }

    public RealPropertyProject updateProjectOnWorkflowAction(ProjectWorkflowActionInput actionInput) {
        RealPropertyProject project = getProjectByIdForUpdate(actionInput.projectId);
        EProjectWorkflowActionName action = actionInput.action;

        if (action.equals(EProjectWorkflowActionName.CANCEL)) {
            project.projectCancelDate = new Date();
            project.projectCompleteDate = null;
        } else if (action.equals(EProjectWorkflowActionName.COMPLETE)) {
            project.projectCancelDate = null;
            project.projectCompleteDate = new Date();
        } else if (action.equals(EProjectWorkflowActionName.REJECT)) {
            project.projectCancelDate = null;
            project.projectCompleteDate = null;
        }

        // add comments for cancel, reject or hold action
        if (action.equals(EProjectWorkflowActionName.CANCEL) ||
                action.equals(EProjectWorkflowActionName.REJECT) ||
                action.equals(EProjectWorkflowActionName.HOLD)) {
            ProjectComment reqComment = new ProjectComment();
            reqComment.workflowStep = project.getWorkflowState().currentStep.name;
            reqComment.text = actionInput.comments;
            addCommentToProject(project, reqComment);
        }

        return updateProject(project);
    }

    private RealPropertyProject addCommentToProject(RealPropertyProject project, ProjectComment reqComment) {
        reqComment.id = stringUtil.getUUID();
        reqComment.created = new Date();
        reqComment.userId = getCurrentUser().id;
        reqComment.userName = getUserName();

        if (null == project.comments) {
            project.comments = new ArrayList<>();
        }
        project.comments.add(reqComment);

        return project;
    }

    public List<ProjectComment> addComment(String projectId, ProjectComment reqComment) {
        RealPropertyProject project = getProjectById(projectId);
        addCommentToProject(project, reqComment);

        project = updateProject(project);
        return project.comments;
    }

    public List<ProjectComment> saveComment(String projectId, Comment reqComment) {
        RealPropertyProject project = getProjectById(projectId);
        for (ProjectComment comment : project.comments) {
            if (comment.id.equals(reqComment.id)) {
                comment.text = reqComment.text;
                break;
            }
        }
        project = updateProject(project);
        return project.comments;
    }

    public List<ProjectComment> removeComment(String projectId, Comment reqComment) {
        RealPropertyProject project = getProjectById(projectId);
        for (ProjectComment comment : project.comments) {
            if (comment.id.equals(reqComment.id)) {
                project.comments.remove(comment);
                break;
            }
        }

        project = updateProject(project);
        if (project.comments.size() == 0) {
            return new ArrayList<>();
        }
        return project.comments;
    }

    public long getOpenProjectCountByFacilityId(String facilityId) {
        return realPropertyProjectDao.getOpenProjectCountByFacilityId(facilityId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;
        String updateMessage = "Updated {} {} in {} Project(s)";
        String deleteMessage = "Deleted {} {} from {} Project(s)";

        switch (refObjectName) {
            case "AssetRef":
                var assetRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), AssetRef.class);
                id = assetRef.getId();

                count = realPropertyProjectDao.updateAssetRefs(assetRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            case "CustomFieldRef":
                var customFieldRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), CustomFieldRef.class);
                id = customFieldRef.getId();

                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    count = realPropertyProjectDao.deleteCustomFieldRefs(customFieldRef);
                    logger.info(deleteMessage, refObjectName, id, count);
                } else {
                    count = realPropertyProjectDao.updateCustomFieldRefs(customFieldRef);
                    logger.info(updateMessage, refObjectName, id, count);
                }

                break;
            case "FacilityRef":
                var facilityRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FacilityRef.class);
                id = facilityRef.getId();

                count = realPropertyProjectDao.updateFacilityRefs(facilityRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            case "FundingNodeRef":
                // Expense Centers aren't "real" FundingNodeRefs even though they look that way, so we are only
                // syncing the Project Centers.

                var fundingNodeRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FundingNodeRef.class);
                id = fundingNodeRef.getId();

                count = realPropertyProjectDao.updateRequestedProjectCenterFundingNodeRefs(fundingNodeRef);
                logger.info("Updated Requested Project Center {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateProgrammedProjectCenterFundingNodeRefs(fundingNodeRef);
                logger.info("Updated Programmed Project Center {} {} in {} Project(s)", refObjectName, id, count);

                break;
            case "FundingSourceRef":
                var fundingSourceRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FundingSourceRef.class);
                id = fundingSourceRef.getId();

                count = realPropertyProjectDao.updateRequestedProjectCenterFundingSourceRefs(fundingSourceRef);
                logger.info("Updated Requested Project Center {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateProgrammedProjectCenterFundingSourceRefs(fundingSourceRef);
                logger.info("Updated Programmed Project Center {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateRequestedExpenseCenterFundingSourceRefs(fundingSourceRef);
                logger.info("Updated Requested Expense Center {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateProgrammedExpenseCenterFundingSourceRefs(fundingSourceRef);
                logger.info("Updated Programmed Expense Center {} {} in {} Project(s)", refObjectName, id, count);

                break;
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = businessEventHistoryDao.updateManagedByNodeRefs(organizationRef);
                logger.info("Updated {} {} in {} BusinessEventHistory documents", refObjectName, id, count);

                count = businessEventHistoryDao.updateExpenseFundingSourceRefsOwningOrgRef(organizationRef);
                logger.info("Updated {} {} in {} BusinessEventHistory Expense Funding Source documents", refObjectName, id, count);

                count = businessEventHistoryDao.updateProjectFundingSourceRefsOwningOrgRef(organizationRef);
                logger.info("Updated {} {} in {} BusinessEventHistory Project Funding Source  documents", refObjectName, id, count);

                count = businessEventHistoryDao.updateRequirementExpenseFundingSourceRefsOwningOrgRef(organizationRef);
                logger.info("Updated {} {} in {} BusinessEventHistory Requirement Expense Funding Source documents", refObjectName, id, count);

                count = businessEventHistoryDao.updateRequirementProjectFundingSourceRefsOwningOrgRef(organizationRef);
                logger.info("Updated {} {} in {} BusinessEventHistory Requirement Project Funding Source documents", refObjectName, id, count);

                count = customFieldDao.updateManagedByNodeRefs(organizationRef);
                logger.info("Updated {} {} in {} CustomFields", refObjectName, id, count);

                count = realPropertyProjectDao.updateManagedByNodeRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = requirementDao.updateExpenseRefFundingSourceRefsOwningOrg(organizationRef);
                logger.info(UPDATE_REQUIREMENT_REFS_MESSAGE, refObjectName, id, count);

                count = requirementDao.updateProjectRefFundingSourceRefsOwningOrg(organizationRef);
                logger.info(UPDATE_REQUIREMENT_REFS_MESSAGE, refObjectName, id, count);

                count = requirementDao.updateRequestFundExpenseRefFundingSourceRefsOwningOrg(organizationRef);
                logger.info(UPDATE_REQUIREMENT_REFS_MESSAGE, refObjectName, id, count);

                count = requirementDao.updateRequestFundProjectRefFundingSourceRefsOwningOrg(organizationRef);
                logger.info(UPDATE_REQUIREMENT_REFS_MESSAGE, refObjectName, id, count);

                count = requirementDao.updateCurrentOrganizationRefs(organizationRef);
                logger.info(UPDATE_REQUIREMENT_REFS_MESSAGE, refObjectName, id, count);

                count = requirementDao.updateWorkflowHistoriesCurrentUserBtRefOrganizationRef(organizationRef);
                logger.info(UPDATE_REQUIREMENT_REFS_MESSAGE, refObjectName, id, count);

                count = requirementDao.updateWorkflowStateOrganizationRef(organizationRef);
                logger.info(UPDATE_REQUIREMENT_REFS_MESSAGE, refObjectName, id, count);

                count = requirementDao.updateWorkflowProcessOrganizationRef(organizationRef);
                logger.info(UPDATE_REQUIREMENT_REFS_MESSAGE, refObjectName, id, count);


                count = realPropertyProjectDao.updateProgrammedFundListFundingExpenseFundingNodeRefFundingSourceRefsOwningOrg(organizationRef);
                logger.info("Updated ProgrammedFundList Expense Owning Organization {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateProgrammedFundListFundingProjectFundingNodeRefFundingSourceRefsOwningOrg(organizationRef);
                logger.info("Updated ProgrammedFundList Project Owning Organization {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateChangeOrderListChangeOrderExpenseOrganizationRefs(organizationRef);
                logger.info("Updated Change Order List Change Order Expense Owning Organization {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateChangeOrderListChangeOrderProjectOrganizationRefs(organizationRef);
                logger.info("Updated Change Order List Change Order Project Owning Organization {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.projectContractListAwardFundListFundingExpenseFundingNodeRefFundingSourceRefsOwningOrgRef(organizationRef);
                logger.info("Updated Project Contract List Award Fund Expense Center Owning Organization {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.projectContractListAwardFundListFundingProjectFundingNodeRefFundingSourceRefsOwningOrgRef(organizationRef);
                logger.info("Updated Project Contract List Award Fund Project Center Owning Organization {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateRequestFundListFundingExpenseFundingNodeRefFundingSourceRefsOwningOrg(organizationRef);
                logger.info("Updated Request Fund List Award Fund Expense Owning Organization {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateRequestFundListFundingProjectFundingNodeRefFundingSourceRefsOwningOrg(organizationRef);
                logger.info("Updated Request Fund List Award Fund Project Owning Organization {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateWorkflowStateWorkflowStepHistoriesCurrentUserBtRefOrganizationRef(organizationRef);
                logger.info("Updated Workflow Step Histories Current User BT OrganizationRef {} {} in {} Project(s)", refObjectName, id, count);

                count = realPropertyProjectDao.updateWorkflowStateOrganizationRef(organizationRef);
                logger.info("Updated Workflow State Organization Ref {} {} in {} Project(s)", refObjectName, id, count);

                break;
            case "RealPropertyProjectRef":
                var realPropertyProjectRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), RealPropertyProjectRef.class);
                id = realPropertyProjectRef.getId();

                count = realPropertyProjectDao.updateRealPropertyProjectRefs(realPropertyProjectRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            case "SiteRef":
                var siteRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SiteRef.class);
                id = siteRef.getId();

                count = realPropertyProjectDao.updateSiteRefs(siteRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            case "SpaceRef":
                var spaceRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SpaceRef.class);
                id = spaceRef.getId();

                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    count = realPropertyProjectDao.deleteSpaceRefs(spaceRef);
                    logger.info(deleteMessage, refObjectName, id, count);
                } else {
                    count = realPropertyProjectDao.updateSpaceRefs(spaceRef);
                    logger.info(updateMessage, refObjectName, id, count);
                }

                break;
            case "TagRef":
                var tagRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), TagRef.class);
                id = tagRef.getId();

                count = realPropertyProjectDao.updateTagRefs(tagRef);
                logger.info(updateMessage, refObjectName, id, count);
                break;
            case "ZoneRef":
                var zoneRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), ZoneRef.class);
                id = zoneRef.getId();

                count = realPropertyProjectDao.updateZoneRefs(zoneRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update Project data reference", refObjectName);
                break;
        }
    }

    public boolean isContactInProject(String contactId) {
        return realPropertyProjectDao.isContactInProject(contactId);
    }
    
    public RealPropertyProject saveRequestFunds(@NotNull String projectId, List<RealPropertyProjectFund> requestFundList) {
        return realPropertyProjectDao.saveRequestFunds(projectId, requestFundList);
     }
 	
 	public RealPropertyProject saveProgrammedFunds(@NotNull String projectId, List<RealPropertyProjectFund> programmedFundList) {
 		return realPropertyProjectDao.saveProgrammedFunds(projectId, programmedFundList);
 	}

    public BusinessEventHistory saveFundUpdateBusinessEvent(String projectId, String eventType, RPProjectBusinessEvent projectEvent) {
        RealPropertyProject project = getProjectById(projectId);
        if ( project != null && projectEvent != null) {
            return businessEventProcessor.handleEvent(this, businessEventHistory -> {
                businessEventHistory.microservice = EMicroservice.RPProject;
                businessEventHistory.businessEventType = EBusinessEventType.fromName(eventType);
                businessEventHistory.documentId = project.projectNumber;
                businessEventHistory.fiscalYear = projectEvent.realPropertyProjectFund.fiscalYear.trim();
                businessEventHistory.managedByNodeRef = project.managedByNodeRef;

                RPProjectBusinessEvent event = projectEvent;
                businessEventHistory.rpProjectBusinessEvent = event;
                return businessEventHistory;
            });
        } else {
            logger.error("Failed to save fund update business event for Project {}", projectId);
            return null;
        }
    }
    
    public String getBusinessEventConfPropertySuffix() {
    	return "_project";
    }

    public EMicroservice getEMicroservice() {
    	return EMicroservice.RPProject;
    }
    
    public void customizedBusinessEventFacetCategoryMap(Map<String, SearchCategory> facetCategoryMap) {
		SearchCategory facilityNumber = facetCategoryMap.get("facilityNumber");
		facilityNumber.customizedBson = "{$unwind: {path:'$rpProjectBusinessEvent.projectFacilityRefList', preserveNullAndEmptyArrays: true}}, {$sortByCount:'$rpProjectBusinessEvent.projectFacilityRefList.facilityNumber'}";
		
		SearchCategory facilityName = facetCategoryMap.get("facilityName");
		facilityName.customizedBson = "{$unwind: {path:'$rpProjectBusinessEvent.projectFacilityRefList', preserveNullAndEmptyArrays: true}}, {$sortByCount:'$rpProjectBusinessEvent.projectFacilityRefList.name'}";
		
		SearchCategory milestoneCode = facetCategoryMap.get("milestoneCode");
		milestoneCode.customizedBson = "{$unwind: {path:'$rpProjectBusinessEvent.projectMilestoneList', preserveNullAndEmptyArrays: true}}, {$sortByCount:'$rpProjectBusinessEvent.projectMilestoneList.milestoneRef.code'}";
		
    }

}
