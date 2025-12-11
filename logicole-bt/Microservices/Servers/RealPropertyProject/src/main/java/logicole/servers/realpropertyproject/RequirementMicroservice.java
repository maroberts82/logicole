package logicole.servers.realpropertyproject;

import logicole.apis.realpropertyproject.IRequirementMicroserviceApi;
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
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.RPRequirementBusinessEvent;
import logicole.common.datamodels.realpropertyproject.RealPropertyProjectFund;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementAdditional;
import logicole.common.datamodels.realpropertyproject.RequirementAnalysis;
import logicole.common.datamodels.realpropertyproject.RequirementArea;
import logicole.common.datamodels.realpropertyproject.RequirementAssetWrapper;
import logicole.common.datamodels.realpropertyproject.RequirementAudit;
import logicole.common.datamodels.realpropertyproject.RequirementClassification;
import logicole.common.datamodels.realpropertyproject.RequirementComment;
import logicole.common.datamodels.realpropertyproject.RequirementDashboardInfo;
import logicole.common.datamodels.realpropertyproject.RequirementDescription;
import logicole.common.datamodels.realpropertyproject.RequirementEstimateCost;
import logicole.common.datamodels.realpropertyproject.RequirementEstimateHeader;
import logicole.common.datamodels.realpropertyproject.RequirementHeader;
import logicole.common.datamodels.realpropertyproject.RequirementJournalActionInfo;
import logicole.common.datamodels.realpropertyproject.RequirementJustification;
import logicole.common.datamodels.realpropertyproject.RequirementLegacyWorkflowHistory;
import logicole.common.datamodels.realpropertyproject.RequirementOverhead;
import logicole.common.datamodels.realpropertyproject.RequirementPackage;
import logicole.common.datamodels.realpropertyproject.RequirementPrioritizationActionInfo;
import logicole.common.datamodels.realpropertyproject.RequirementProgram;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.RequirementRequest;
import logicole.common.datamodels.realpropertyproject.RequirementRequestActionInfo;
import logicole.common.datamodels.realpropertyproject.RequirementSummary;
import logicole.common.datamodels.realpropertyproject.RequirementValidation;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementWorkflowProcess;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.space.AssociatedRecordsWithRoom;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.servers.servers.Microservice;
import logicole.servers.realpropertyproject.business.RequirementManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class RequirementMicroservice extends Microservice implements IRequirementMicroserviceApi {

    public RequirementMicroservice() {
        super("Real Property Project Requirement");
    }

    @Inject
    private RequirementManager requirementManager;

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = requirementManager;
    }

    @Override
    public Requirement updateRequirementWorkflowProcess(String requirementId, RequirementWorkflowProcess requirementWorkflowProcess) {
        return requirementManager.updateRequirementWorkflowProcess(requirementId, requirementWorkflowProcess);
    }

    @Override
    public List<EmailMessage> notifyWorkflowReviewStatusChange(String reviewId, Requirement requirement) {
        return requirementManager.notifyWorkflowReviewStatusChange(requirement, reviewId);
    }


    @Override
    public List<EmailMessage> notifyWorkflowReviewResultChange(String reviewId, Requirement requirement) {
        return requirementManager.notifyWorkflowReviewResultChange(requirement, reviewId);
    }

    @Override
    public String getUserName() {
        return requirementManager.getUserName();
    }

    @Override
    public List<String> getRequirementProgramFiscalYears() {
        return requirementManager.getRequirementProgramFiscalYears();
    }

    @Override
    public List<Requirement> getUnfundedRequirementsByProgramFiscalYear(RequirementPrioritizationActionInfo prioritization) {
        return requirementManager.getUnfundedRequirementsByProgramFiscalYear(prioritization);
    }

    @Override
    public List<Requirement> saveRequirementPrioritization(RequirementPrioritizationActionInfo requirementPrioritizationActionInfo) {
        return requirementManager.saveRequirementPrioritization(requirementPrioritizationActionInfo);
    }

    @Override
    public List<Requirement> getAllRequirements() {
        return requirementManager.getAllRequirements();
    }

    @Override
    public List<Requirement> getRequirementsByFacilityId(String facilityId) {
        return requirementManager.getRequirementsByFacilityId(facilityId);
    }

    @Override
    public List<Requirement> getRequirementsList(List<RequirementSummary> list) {
        return requirementManager.getRequirementsList(list);
    }

    @Override
    public List<Requirement> getRequirementsByPackageIds(List<String> packageIds) {
        return requirementManager.getRequirementsByPackageIds(packageIds);
    }

    @Override
    public List<Requirement> getAvailableRequirementsToPackage(String packageId, String facilityId) {
        return requirementManager.getAvailableRequirementsToPackage(packageId, facilityId);
    }

    @Override
    public List<Requirement> getAvailableRequirementsForProject(RealPropertyProject project) {
        return requirementManager.getAvailableRequirementsForProject(project);
    }

    @Override
    public Requirement getRequirementById(String id) {
        return requirementManager.getRequirementById(id);
    }

    @Override
    public List<Requirement> findBySiteDodaacAndDmlssRequirementSerial(String siteDodaac, Integer dmlssRequirementSerial) {
        return requirementManager.findBySiteDodaacAndDmlssRequirementSerial(siteDodaac, dmlssRequirementSerial);
    }

    @Override
    public List<Requirement> findbySiteDodaacAndDmlssRequirementNumber(String siteDodaac, String dmlssRequirementNumber) {
        return requirementManager.findbySiteDodaacAndDmlssRequirementNumber(siteDodaac, dmlssRequirementNumber);
    }

    @Override
    public List<Requirement> getRequirementsByRequirementRefs(List<RequirementRef> list) {
        return requirementManager.getRequirementsByRequirementRefs(list);
    }

    @Override
    public List<Requirement> getRequirementsByIds(List<String> requirementIds) {
        return requirementManager.getRequirementsByIds(requirementIds);
    }

    @Override
    public List<Requirement> getRequirementsByWorkOrderId(String workOrderId) {
        return requirementManager.getRequirementsByWorkOrderId(workOrderId);
    }

    @Override
    public Requirement createRequirement(Requirement requirement) {
        return requirementManager.createRequirement(requirement);
    }

    @Override
    public Requirement updateRequirementHeader(RequirementHeader requirementHeader) {
        return requirementManager.updateRequirementHeader(requirementHeader);
    }

    @Override
    public Requirement updateRequirementDescription(RequirementDescription requirementDescription) {
        return requirementManager.updateRequirementDescription(requirementDescription);
    }

    @Override
    public Requirement updateRequirementRequest(RequirementRequest requirementRequest) {
        return requirementManager.updateRequirementRequest(requirementRequest);
    }

    @Override
    public Requirement updateRequirementJustification(RequirementJustification requirementJustification) {
        return requirementManager.updateRequirementJustification(requirementJustification);
    }

    @Override
    public Requirement updateRequirementClassification(RequirementClassification requirementClassification) {
        return requirementManager.updateRequirementClassification(requirementClassification);
    }

    @Override
    public Requirement updateRequirementProgram(RequirementProgram requirementProgram) {
        return requirementManager.updateRequirementProgram(requirementProgram);
    }

    @Override
    public Requirement updateRequirementArea(RequirementArea area) {
        return requirementManager.updateRequirementArea(area);
    }

    @Override
    public Requirement updateRequirementAudit(RequirementAudit requirementAudit) {
        return requirementManager.updateRequirementAudit(requirementAudit);
    }

    @Override
    public Requirement updateRequirementAdditional(RequirementAdditional requirementAdditional) {
        return requirementManager.updateRequirementAdditional(requirementAdditional);
    }

    @Override
    public Requirement updateRequirementAnalysis(RequirementAnalysis requirementAnalysis) {
        return requirementManager.updateRequirementAnalysis(requirementAnalysis);
    }

    @Override
    public Requirement updateImpactNotProvided(String id, String impactNotProvided) {
        return requirementManager.updateImpactNotProvided(id, impactNotProvided);
    }

    @Override
    public Requirement updateCurrentSituation(String id, String currentSituation) {
        return requirementManager.updateCurrentSituation(id, currentSituation);
    }

    @Override
    public Requirement updateRequirementExplanation(String id, String requirementExplanation) {
        return requirementManager.updateRequirementExplanation(id, requirementExplanation);
    }

    @Override
    public Requirement updateHazmatInfo(String id, String hazmatInfo) {
        return requirementManager.updateHazmatInfo(id, hazmatInfo);
    }

    @Override
    public Requirement updateProjectExplanation(String id, String projectExplanation) {
        return requirementManager.updateProjectExplanation(id, projectExplanation);
    }

    @Override
    public Requirement updateEconomicAnalysis(String id, String economicAnalysis) {
        return requirementManager.updateEconomicAnalysis(id, economicAnalysis);
    }

    @Override
    public Requirement updatePhasingSummary(String id, String phasingSummary) {
        return requirementManager.updatePhasingSummary(id, phasingSummary);
    }

    @Override
    public Requirement updateOtherProposedProjects(String id, String otherProposedProjects) {
        return requirementManager.updateOtherProposedProjects(id, otherProposedProjects);
    }

    @Override
    public Requirement updateRequirementAssets(String id, List<AssetRef> requirementAssets) {
        return requirementManager.updateRequirementAssets(id, requirementAssets);
    }

    @Override
    public Requirement updateRequirementSections(String id, List<SectionRef> sectionRefList) {
        return requirementManager.updateRequirementSections(id, sectionRefList);
    }

    @Override
    public Requirement updateRequirementRooms(String id, List<SpaceRef> requirementRooms) {
        return requirementManager.updateRequirementRooms(id, requirementRooms);
    }

    @Override
    public Requirement updateRequirementZones(String id, List<ZoneRef> requirementZones) {
        return requirementManager.updateRequirementZones(id, requirementZones);
    }

    @Override
    public Attachment saveRequirementAttachment(String requirementId, Attachment attachmentToSave) {
        return requirementManager.saveRequirementAttachment(requirementId, attachmentToSave);
    }

    @Override
    public boolean removeRequirementAttachment(String requirementId, String fileId) {
        return requirementManager.removeRequirementAttachment(requirementId, fileId);
    }

    @Override
    public Requirement removeParentPackageRefIdFromRequirement(String requirementId) {
        return requirementManager.removeParentPackageRefIdFromRequirement(requirementId);
    }

    @Override
    public Integer getMaxRequirementAttachmentSize() {
        return requirementManager.getMaxRequirementAttachmentSize();
    }

    @Override
    public Requirement updateEstimateHeader(RequirementEstimateHeader estimateHeader) {
        return requirementManager.updateEstimateHeader(estimateHeader);
    }

    @Override
    public Requirement updateCostEstimates(RequirementEstimateCost requirement) {
        return requirementManager.updateCostEstimates(requirement);
    }

    @Override
    public Requirement updateOverhead(String id, List<RequirementOverhead> overheadList) {
        return requirementManager.updateOverhead(id, overheadList);
    }

    @Override
    public Requirement updateValidation(String id, RequirementValidation requirementValidation) {
        return requirementManager.updateValidation(id, requirementValidation);
    }

    @Override
    public SearchResult<Requirement> getRequirementSearchResults(SearchInput searchInput) {
        return requirementManager.aggregateSearchRequirement(searchInput);
    }

    @Override
    public ESearchEngine getRequirementSearchEngine() {
        return requirementManager.getRequirementSearchEngine();
    }

    @Override
    public Requirement updatePackageRequirements(String packageId, RequirementPackage requirementPackage) {
        return requirementManager.updatePackageRequirements(packageId, requirementPackage);
    }

    @Override
    public List<Requirement> getRequirementsByEquipmentId(String equipmentId) {
        return requirementManager.getRequirementsByEquipmentId(equipmentId);
    }

    @Override
    public List<Requirement> getRequirementsByRoomId(String roomId) {
        return requirementManager.getRequirementsByRoomId(roomId);
    }

    @Override
    public List<AssociatedRecordsWithRoom<Requirement>> getRequirementsByRoomIds(List<String> roomIds) {
        return requirementManager.getRequirementsByRoomIds(roomIds);
    }

    @Override
    public long getRequirementCountInSpace(String spaceId, String spaceIdentifier) {
        return requirementManager.getRequirementCountInSpace(spaceId, spaceIdentifier);
    }

    @Override
    public boolean deletePackage(String requirementId) {
        return requirementManager.deletePackage(requirementId);
    }

    @Override
    public boolean deleteRequirement(Requirement requirement) {
        return requirementManager.deleteRequirement(requirement);
    }

    @Override
    public List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId) {
        return requirementManager.getAllCustomFields(customizableTypeId);
    }

    @Override
    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        return requirementManager.getAllCustomFieldValues(id);
    }

    @Override
    public CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        return requirementManager.addCustomField(maxCustomFieldRecords, customField);
    }

    @Override
    public CustomField updateCustomField(@NotNull CustomField customField) {
        return requirementManager.updateCustomField(customField);
    }

    @Override
    public void deleteCustomField(@NotNull CustomField customField) {
        requirementManager.deleteCustomField(customField);
    }

    @Override
    public boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId) {
        return requirementManager.checkIfCustomFieldValuesExist(customFieldId);
    }

    @Override
    public boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                       String label) {
        return requirementManager.checkDuplicateLabel(customizableTypeId, label);
    }

    @Override
    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        return requirementManager.saveCustomFieldValues(id, customFieldValues);
    }

    @Override
    public Requirement createRequirementFromAsset(RequirementAssetWrapper requirementAssetWrapper) {
        return requirementManager.createRequirementFromAsset(requirementAssetWrapper);
    }

    @Override
    public List<Requirement> getAvailableRequirementsToPackageByFacilityIds(String packageId,
                                                                            List<String> facilityIds) {
        return requirementManager.getAvailableRequirementsToPackageByFacilityIds(packageId, facilityIds);
    }

    @Override
    public List<Requirement> getAvailableRequirementsToPackageBySite(String packageId, String siteId) {
        return requirementManager.getAvailableRequirementsToPackageBySite(packageId, siteId);
    }

    @Override
    public Requirement updateAssociatedProject(String requirementId, RealPropertyProjectRef projectRef) {
        return requirementManager.updateAssociatedProject(requirementId, projectRef);
    }

    @Override
    public void removeAssociatedProject(List<String> requirementList) {
        requirementManager.removeAssociatedProject(requirementList);
    }

    @Override
    public long getRequirementStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return requirementManager.getRequirementStatusCountByFacilityId(facilityId, isActive);
    }

    @Override
    public long getActiveRequirementCountByAsset(String assetId) {
        return requirementManager.getActiveRequirementCountByAsset(assetId);
    }

    @Override
    public void saveWorkOrderRef(String requirementId, WorkOrderRef workOrderRef) {
        requirementManager.saveWorkOrderRef(requirementId, workOrderRef);
    }
    
    @Override
	public List<Requirement> getRequirementsBySectionId(String sectionId, Boolean isActive) {
        return requirementManager.getRequirementsBySectionId(sectionId, isActive);
	}

    @Override
    public List<Journal> getRequirementJournals(String requirementId) {
        return requirementManager.getRequirementJournals(requirementId);
    }

    @Override
    public Requirement saveRequirementJournal(String requirementId, Journal journal) {
        return requirementManager.saveRequirementJournal(requirementId, journal);
    }

    @Override
    public Requirement deleteRequirementJournal(String requirementId, String journalId) {
        return requirementManager.deleteRequirementJournal(requirementId, journalId);
    }

    @Override
    public Requirement updateRequirementActive(String id, boolean isActive, boolean cascade) {
        return requirementManager.updateRequirementActive(id, isActive, cascade);
    }

    @Override
    public long updateRequirementsActiveByFacilityIds(List<String> facilityIds) {
        return requirementManager.updateRequirementsActiveByFacilityIds(facilityIds);
    }

    @Override
    public BulkUpdateResult bulkUpdateRequirementsActive(boolean isActive, boolean cascade, List<String> ids) {
        return requirementManager.bulkUpdateRequirementsActive(ids, isActive, cascade);
    }

    @Override
    public List<RequirementComment> addComment(String requirementId, RequirementComment comment) {
        return requirementManager.addComment(requirementId, comment);
    }

    @Override
    public List<RequirementComment> saveComment(String requirementId, RequirementComment comment) {
        return requirementManager.saveComment(requirementId, comment);
    }

    @Override
    public List<RequirementComment> removeComment(String requirementId, RequirementComment comment) {
        return requirementManager.removeComment(requirementId, comment);
    }

    @Override
    public Requirement convertWorkOrderToRequirement(WorkOrder workOrder) {
        return requirementManager.convertWorkOrderToRequirement(workOrder);
    }

    @Override
    public Requirement getRequirementFromWorkOrderId(String workOrderId) {
        return requirementManager.getRequirementFromWorkOrderId(workOrderId);
    }

    @Override
    public RequirementDashboardInfo getRequirementDashboardStats(String currentUserNodeRefId, List<String> facilityIds) {
        return requirementManager.getRequirementDashboardStats(currentUserNodeRefId, facilityIds);
    }

    @Override
    public List<RequirementJournalActionInfo> getRequirementsByJournalActionInfo(List<String> facilityIds) {
        return requirementManager.getRequirementsByJournalActionInfo(facilityIds);
    }

    @Override
    public List<RequirementRequestActionInfo> getRequirementsByRequestActionInfo(UserProfile userProfile) {
        return requirementManager.getRequirementsByRequestActionInfo(userProfile);
    }

    @Override
    public long getOpenRequirementCountByFacilityId(String facilityId) {
        return requirementManager.getOpenRequirementCountByFacilityId(facilityId);
    }

    @Override
    public Requirement populatePackageChildren(String requirementId) {
        return requirementManager.populatePackageChildren(requirementId);
    }

    @Override
    public Requirement addLegacyWorkflowHistory(String requirementId,
                                                RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        return requirementManager.addLegacyWorkflowHistory(requirementId, legacyWorkflowHistory);
    }

    @Override
    public Requirement addReplaceLegacyWorkflowHistories(String requirementId,
                                                         List<RequirementLegacyWorkflowHistory> legacyWorkflowHistories) {
        return requirementManager.addReplaceLegacyWorkflowHistories(requirementId, legacyWorkflowHistories);
    }

    @Override
    public Requirement removeLegacyWorkflowHistory(String requirementId,
                                                   RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        return requirementManager.removeLegacyWorkflowHistory(requirementId, legacyWorkflowHistory);
    }

    @Override
    public Requirement removeAllLegacyWorkflowHistories(String requirementId) {
        return requirementManager.removeAllLegacyWorkflowHistories(requirementId);
    }

    @Override
    public List<Requirement> removeAssociatedWorkOrder(String workOrderId) {
        return requirementManager.removeAssociatedWorkOrder(workOrderId);
    }

	@Override
	public Requirement updateRequirementFundsActive(@NotNull String requirementId, @NotNull boolean isActive) {
		return requirementManager.updateRequirementFundsActive(requirementId, isActive);
	}

	@Override
	public Requirement saveRequestFunds(@NotNull String requirementId, List<RealPropertyProjectFund> requestFundList) {
		return requirementManager.saveRequestFunds(requirementId, requestFundList);
	}

	@Override
	public Requirement saveProgrammedFunds(@NotNull String requirementId, List<RealPropertyProjectFund> programmedFundList) {
		return requirementManager.saveProgrammedFunds(requirementId, programmedFundList);
	}

	@Override
	public BusinessEventHistory saveFundUpdateBusinessEvent(@NotNull String requirementId,
			@NotNull String eventType, RPRequirementBusinessEvent event) {
		return requirementManager.saveFundUpdateBusinessEvent(requirementId, eventType, event);
	}
	
	

}
