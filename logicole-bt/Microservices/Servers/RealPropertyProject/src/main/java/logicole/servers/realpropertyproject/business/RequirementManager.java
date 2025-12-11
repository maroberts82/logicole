package logicole.servers.realpropertyproject.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Journal;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.management.Assessment;
import logicole.common.datamodels.asset.management.Asset;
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
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertyproject.*;
import logicole.common.datamodels.realpropertyproject.lookupdata.*;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowStepName;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementLevelProcess;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementWorkflowProcess;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.space.AssociatedRecordsWithRoom;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.datamodels.user.UserProfile;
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
import logicole.servers.realpropertyproject.dao.ConfigurationDao;
import logicole.servers.realpropertyproject.dao.CustomFieldDao;
import logicole.servers.realpropertyproject.dao.requirement.RequirementDao;
import logicole.servers.realpropertyproject.mapper.WorkOrderToRequirementMapper;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class RequirementManager extends BaseManager {

    @Inject
    private RequirementDao requirementDao;
    @Inject
    private ConfigurationDao configurationDao;
    @Inject
    private CustomFieldDao customFieldDao;
    @Inject
    private CustomFieldUtil customFieldUtil;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private RequirementLookupManager requirementLookupManager;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private JournalManager<Requirement> journalManager;
    @Inject
    private RequirementNotificationManager notificationManager;
    @Inject
    private WorkOrderToRequirementMapper workOrderToRequirementMapper;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    
    private static final String PACKAGE_PREFIX = "RP-";
    private static final String REQUIREMENT_PREFIX = "RQ-";
    private static final String REQUIREMENT_NOT_FOUND = "Requirement not found";
    private static final String REQUIREMENT_CUSTOMIZABLE_TYPE_ID = "5fe20011b3f3bf470e0e13f4";

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = requirementDao;
        journalManager.setBaseDao(baseMongoDao);
        setDatabaseProperties(BaseProjectDao.DBNAME);

    }

    public Requirement updateRequirementWorkflowProcess(String requirementId, RequirementWorkflowProcess requirementWorkflowProcess) {
        return requirementDao.updateRequirementWorkflowProcess(requirementId, requirementWorkflowProcess);
    }

    public List<EmailMessage> notifyWorkflowReviewStatusChange(Requirement requirement, String reviewId) {
    	RequirementLevelProcess workflowLevelProcess = RequirementWorkflowProcess.findProcessLevelByReviewId(requirement.requirementWorkflowProcess, reviewId);
        return notificationManager.notifyAwaitingManagerReview(requirement, workflowLevelProcess, reviewId);
    }

    public List<EmailMessage> notifyWorkflowReviewResultChange(Requirement requirement, String reviewId) {
    	RequirementLevelProcess workflowLevelProcess = RequirementWorkflowProcess.findProcessLevelByReviewId(requirement.requirementWorkflowProcess, reviewId);
        return notificationManager.notifyReviewResultChange(requirement, workflowLevelProcess, reviewId);
    }

    public String getUserName() {
        return getCurrentUser().fullName;
    }

    public List<String> getRequirementProgramFiscalYears() {
        return requirementDao.getRequirementProgramFiscalYears();
    }

    public List<Requirement> getUnfundedRequirementsByProgramFiscalYear(RequirementPrioritizationActionInfo prioritization) {
        return requirementDao.getUnfundedRequirementsByProgramFiscalYear(prioritization);
    }

    public List<Requirement> saveRequirementPrioritization(RequirementPrioritizationActionInfo prioritization) {
        int numUpdates = requirementDao.saveRequirementPrioritization(prioritization);
        if (numUpdates == 0) {
            throw new ApplicationException("No requirement priority updates made.");
        } else {
            return requirementDao.getUnfundedRequirementsByProgramFiscalYear(prioritization);
        }
    }

    public List<Requirement> getAllRequirements() {
        return requirementDao.findAll();
    }

    public List<Requirement> getRequirementsByFacilityId(String facilityId) {
        return requirementDao.findRequirementsByFacilityId(facilityId);
    }

    public List<Requirement> getRequirementsList(List<RequirementSummary> list) {
        List<String> idList = new ArrayList<>();
        List<Requirement> result = new ArrayList<>();
        if (list.size() > 0) {
            list.forEach((record) -> {
                if (record.packageRefId == null || (record.isPackageInd != null && !record.isPackageInd)) {
                    idList.add(record.id);
                }
            });
            result = requirementDao.findByIds(idList);
        }
        return result;

    }

    public Requirement populatePackageChildren(String requirementId) {
        Requirement packageRqt = getRequirementById(requirementId);
        if (packageRqt == null || packageRqt.isPackageInd == null || Boolean.FALSE.equals(packageRqt.isPackageInd)) {
            throw new ApplicationException("Requirement not found, or it is not a Package");
        }

        List<PackageChild> childList = new ArrayList<>();
        List<Requirement> childRqts = getRequirementsByPackageIds(Collections.singletonList(requirementId));
        if (!ListUtil.isEmpty(childRqts)) {
            for (Requirement r : childRqts) {
                PackageChild packageChild = new PackageChild();
                packageChild.requirementRef = (RequirementRef) r.getRef();
                packageChild.facilityRef = r.facilityRef;
                childList.add(packageChild);
            }
        }
        return requirementDao.setPackageChildList(requirementId, childList);
    }

    public List<Requirement> getRequirementsByPackageIds(List<String> packageIds) {
        return requirementDao.findRequirementsByPackageIds(packageIds);
    }

    public List<Requirement> getAvailableRequirementsToPackage(String packageId, String facilityId) {
        return requirementDao.findAvailableRequirementsToPackage(packageId, facilityId);
    }

    public List<Requirement> getAvailableRequirementsForProject(RealPropertyProject project) {
        List<String> facilityList = new ArrayList<>();
        if (project.facilityRefList.size() > 0) {
            project.facilityRefList.forEach((record) -> {
                facilityList.add(record.id);
            });
        }
        return requirementDao.findAvailableRequirementsForProject(project.getId(), facilityList);
    }

    public Requirement getRequirementById(String id) {
        Requirement requirement = requirementDao.findById(id);

        if (requirement != null) {
            // sort out comments based on created date
            if ( !ListUtil.isEmpty(requirement.comments)) {
                requirement.comments.sort(Comparator.comparing(comment -> comment.created));
            }
            // sort out legacyWorkflowHistories based on created date
            if ( !ListUtil.isEmpty(requirement.legacyWorkflowHistories)) {
                Collections.sort(requirement.legacyWorkflowHistories);;
            }
        }

        return requirement;
    }

    public List<Requirement> findbySiteDodaacAndDmlssRequirementNumber(String siteDodaac,
                                                                       String dmlssRequirementNumber) {
        return requirementDao.findBySiteDodaacAndDmlssRequirementNumber(siteDodaac, dmlssRequirementNumber);
    }

    public List<Requirement> getRequirementsByRequirementRefs(List<RequirementRef> list) {
        List<String> idList = new ArrayList<>();
        List<Requirement> result = new ArrayList<>();
        if (list.size() > 0) {
            list.forEach((record) -> {
                idList.add(record.id);
            });
        }
        return requirementDao.findByIds(idList);

    }

    public List<Requirement> getRequirementsByIds(List<String> requirementIds) {
        return requirementDao.findByIds(requirementIds);
    }

    public List<Requirement> getRequirementsByWorkOrderId(String workOrderId) {
        return requirementDao.findRequirementsByWorkOrderId(workOrderId);
    }

    public Requirement createRequirement(Requirement requirement) {
        StringBuilder errMsg = new StringBuilder("Failed to create ! Missing");
        if (!validateRequiredFieldsForCreate(requirement, errMsg)) {
            throw new ApplicationException(errMsg.toString());
        }

        if (!validateLegacyRequirementIsUnique(requirement, errMsg)) {
            throw new ApplicationException(errMsg.toString());
        }

        String prefix;
        if (Boolean.TRUE.equals(requirement.isPackageInd)) {
            prefix = PACKAGE_PREFIX;
        } else {
            prefix = REQUIREMENT_PREFIX;
        }
        requirement.requirementNumber = prefix + stringUtil.getUniqueIdentifier();
        // sort out comments based on created date
        if ( !ListUtil.isEmpty(requirement.comments)) {
        	requirement.comments.sort(Comparator.comparing(comment -> comment.created)); 
        }
        // sort out legacyWorkflowHistories based on created date
        if ( !ListUtil.isEmpty(requirement.legacyWorkflowHistories)) {
        	Collections.sort(requirement.legacyWorkflowHistories);;
        }
        return requirementDao.insert(requirement);
    }

    private boolean validateRequiredFieldsForCreate(Requirement requirement, StringBuilder errMsg) {
        boolean isValid = true;
        if (!Boolean.TRUE.equals(requirement.isPackageInd) && (requirement.facilityRef == null) && (StringUtil.isEmptyOrNull(requirement.interimFacilityNumber))) {
            errMsg.append(" Facility information");
            isValid = false;
        }
        if (!StringUtil.isEmptyOrNull(requirement.interimFacilityNumber)
                && (requirement.facilityTypeRef == null || StringUtil.isEmptyOrNull(requirement.facilityTypeRef.getId()))) {
            errMsg.append(" Interim Facility Type is required");
            isValid = false;
        }
        if (StringUtil.isEmptyOrNull(requirement.title)) {
            errMsg.append(" Requirement title");
            isValid = false;
        }

        if (StringUtil.isEmptyOrNull(requirement.requesterName) || StringUtil.isEmptyOrNull(requirement.requesterPhoneNumber)) {
            errMsg.append(" Request details");
            isValid = false;
        }

        if (StringUtil.isEmptyOrNull(requirement.description)) {
            errMsg.append(" Description");
            isValid = false;
        }
        if (requirement.typeRef == null) {
            errMsg.append(" Requirement type");
            isValid = false;
        }
        if (requirement.requirementClass == null) {
            errMsg.append(" Requirement class");
            isValid = false;
        }
        if (requirement.codeRef == null) {
            errMsg.append(" Requirement code");
            isValid = false;
        }
        if (requirement.priority == null) {
            errMsg.append(" Priority");
            isValid = false;
        }

        return isValid;
    }

    private boolean validateLegacyRequirementIsUnique(Requirement requirement, StringBuilder errMsg) {
        boolean isUnique = true;
        if (!StringUtil.isBlankOrNull(requirement.siteDodaac) && requirement.dmlssRequirementSerial != null) {
            List<Requirement> persistedRequirements = findBySiteDodaacAndDmlssRequirementSerial(
                    requirement.siteDodaac, requirement.dmlssRequirementSerial);
            if (!ListUtil.isEmpty(persistedRequirements)) {
                errMsg.append(
                        String.format(
                                " Requirement already exists (siteDodaac %s, dmlssRequirementSerial %d)",
                                requirement.siteDodaac, requirement.dmlssRequirementSerial));
                isUnique = false;
            }
        }
        return isUnique;
    }

    public List<Requirement> findBySiteDodaacAndDmlssRequirementSerial(String siteDodaac, Integer dmlssRequirementSerial) {
        return requirementDao.findBySiteDodaacAndDmlssRequirementSerial(siteDodaac, dmlssRequirementSerial);
    }

    public Requirement updateRequirementHeader(RequirementHeader requirementHeader) {
        Requirement requirement = getRequirementByIdForUpdate(requirementHeader.id);

        String currentFacilityId = requirement.facilityRef == null ? "" : requirement.facilityRef.id;
        String newFacilityId = requirementHeader.facilityRef == null ? "" : requirementHeader.facilityRef.id;

        if (!requirement.isPackageInd && (newFacilityId == "" || (!currentFacilityId.equals(newFacilityId))))
        {
            requirement.assetRefList = null;
            requirement.sectionRefList = null;
            requirement.spaceRefList = null;
            requirement.zoneRefList = null;
        }

        requirement.title = handleStringValue(requirementHeader.title);
        requirement.facilityRef = requirementHeader.facilityRef;
        requirement.siteRef = requirementHeader.siteRef;
        requirement.interimFacilityNumber = requirementHeader.interimFacilityNumber;
        requirement.facilityTypeRef = requirementHeader.facilityTypeRef;
        if (requirementHeader.managedByNodeRef != null && !StringUtil.isEmptyOrNull(requirementHeader.managedByNodeRef.id)) {
            requirement.managedByNodeRef = requirementHeader.managedByNodeRef;
        }

        return updateRequirement(requirement);
    }

    public Requirement updateRequirementDescription(RequirementDescription requirementDescription) {
        Requirement requirement = getRequirementByIdForUpdate(requirementDescription.id);
        requirement.description = handleStringValue(requirementDescription.description);
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementRequest(RequirementRequest requirementRequest) {

        Requirement requirement = getRequirementByIdForUpdate(requirementRequest.id);
        requirement.requesterName = handleStringValue(requirementRequest.requesterName);
        requirement.requesterPhoneNumber = handleStringValue(requirementRequest.requesterPhoneNumber);
        requirement.requesterDesignation = handleStringValue(requirementRequest.requesterDesignation);
        requirement.requesterEmail = handleStringValue(requirementRequest.requesterEmail);
        requirement.requestDate = requirementRequest.requestDate;
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementJustification(RequirementJustification requirementJustification) {
        Requirement requirement = getRequirementByIdForUpdate(requirementJustification.id);
        requirement.justification = handleStringValue(requirementJustification.justification);
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementClassification(RequirementClassification requirementClassification) {

        Requirement requirement = getRequirementByIdForUpdate(requirementClassification.id);

        requirement.typeRef = requirementClassification.typeRef;
        requirement.codeRef = requirementClassification.codeRef;
        requirement.priority = requirementClassification.priority;
        requirement.probability = requirementClassification.probability;
        requirement.criticality = requirementClassification.criticality;
        requirement.hazardSeverity = requirementClassification.hazardSeverity;
        requirement.categoryRef = requirementClassification.categoryRef;
        requirement.workMethodRef = requirementClassification.workMethodRef;
        requirement.requirementClass = requirementClassification.requirementClass;
        requirement.primarySystemRef = requirementClassification.primarySystemRef;
        requirement.primarySubsystemRef = requirementClassification.primarySubsystemRef;
        requirement.isFciIndicator = requirementClassification.isFciIndicator;


        return updateRequirement(requirement);
    }

    public Requirement updateRequirementProgram(RequirementProgram requirementProgram) {

        Requirement requirement = getRequirementByIdForUpdate(requirementProgram.id);

        // if the fiscal year changes, we need to clear out the priority list.
        if (StringUtil.isEmptyOrNull(requirement.programFiscalYear) || !requirement.programFiscalYear.equals(requirementProgram.programFiscalYear)) {
            requirement.priorityList = new ArrayList<>();
        }

        requirement.programType = requirementProgram.programType;
        requirement.programFiscalYear = handleStringValue(requirementProgram.programFiscalYear);
        requirement.designFiscalYear = handleStringValue(requirementProgram.designFiscalYear);
        requirement.engineeringNumber = handleStringValue(requirementProgram.engineeringNumber);
        requirement.isFciIndicator = requirementProgram.isFciIndicator;
        requirement.requirementSource = requirementProgram.requirementSource;
        requirement.localProjectNumber = handleStringValue(requirementProgram.localProjectNumber);
        requirement.otherLocation = handleStringValue(requirementProgram.otherLocation);
        requirement.designStatusExplanation = requirementProgram.designStatusExplanation;
        requirement.designStatus = requirementProgram.designStatus;
        requirement = updateRequirement(requirement);
        
        //any local project number(s) entered in the individual requirements (in the package) will then be set to null
        if ( requirement.isPackageInd && !StringUtil.isBlankOrNull(requirement.localProjectNumber)) {
        	requirementDao.unsetLocalProjectNumInPackage(requirement.getId());
        }
        
        return requirement;
    }

    public Requirement updateRequirementArea(RequirementArea area) {

        Requirement requirement = getRequirementByIdForUpdate(area.id);
        requirement.requirementArea = area.requirementArea;
        requirement.requirementAreaUom = area.requirementAreaUom;
        requirement.substandardArea = area.substandardArea;
        requirement.substandardAreaUom = area.substandardAreaUom;
        requirement.adequateArea = area.adequateArea;
        requirement.adequateAreaUom = area.adequateAreaUom;

        return updateRequirement(requirement);
    }

    public Requirement updateRequirementAudit(RequirementAudit requirementAudit) {

        Requirement requirement = getRequirementByIdForUpdate(requirementAudit.id);
        requirement.lastAuditDate = requirementAudit.lastAuditDate;
        requirement.lastAuditBy = handleStringValue(requirementAudit.lastAuditBy);
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementAdditional(RequirementAdditional requirementAdditional) {

        Requirement requirement = getRequirementByIdForUpdate(requirementAdditional.id);
        requirement.tagRefList = requirementAdditional.tagRefList;
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementAnalysis(RequirementAnalysis requirementAnalysis) {

        Requirement requirement = getRequirementByIdForUpdate(requirementAnalysis.id);
        requirement.impactNotProvided = handleStringValue(requirementAnalysis.impactNotProvided);
        requirement.currentSituation = handleStringValue(requirementAnalysis.currentSituation);
        requirement.requirementExplanation = handleStringValue(requirementAnalysis.requirementExplanation);
        requirement.hazmatInfo = handleStringValue(requirementAnalysis.hazmatInfo);
        requirement.projectExplanation = handleStringValue(requirementAnalysis.projectExplanation);
        requirement.economicAnalysis = handleStringValue(requirementAnalysis.economicAnalysis);
        requirement.phasingSummary = handleStringValue(requirementAnalysis.phasingSummary);
        requirement.otherProposedProjects = handleStringValue(requirementAnalysis.otherProposedProjects);
        return updateRequirement(requirement);
    }

    public Requirement updateImpactNotProvided(String id, String impactNotProvided) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.impactNotProvided = handleStringValue(impactNotProvided);
        return updateRequirement(requirement);
    }

    public Requirement updateCurrentSituation(String id, String currentSituation) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.currentSituation = handleStringValue(currentSituation);
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementExplanation(String id, String requirementExplanation) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.requirementExplanation = handleStringValue(requirementExplanation);
        return updateRequirement(requirement);
    }

    public Requirement updateHazmatInfo(String id, String hazmatInfo) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.hazmatInfo = handleStringValue(hazmatInfo);
        return updateRequirement(requirement);
    }

    public Requirement updateProjectExplanation(String id, String projectExplanation) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.projectExplanation = handleStringValue(projectExplanation);
        return updateRequirement(requirement);
    }

    public Requirement updateEconomicAnalysis(String id, String economicAnalysis) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.economicAnalysis = handleStringValue(economicAnalysis);
        return updateRequirement(requirement);
    }

    public Requirement updatePhasingSummary(String id, String phasingSummary) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.phasingSummary = handleStringValue(phasingSummary);
        return updateRequirement(requirement);
    }

    public Requirement updateOtherProposedProjects(String id, String otherProposedProjects) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.otherProposedProjects = handleStringValue(otherProposedProjects);
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementAssets(String id, List<AssetRef> requirementAssets) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.assetRefList = requirementAssets;
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementSections(String id, List<SectionRef> sectionRefList) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.sectionRefList = sectionRefList;
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementRooms(String id, List<SpaceRef> requirementRooms) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.spaceRefList = requirementRooms;
        return updateRequirement(requirement);
    }

    public Requirement updateRequirementZones(String id, List<ZoneRef> requirementZones) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        requirement.zoneRefList = requirementZones;
        return updateRequirement(requirement);
    }

    public Attachment saveRequirementAttachment(String requirementId, Attachment attachmentToSave) {
        requirementDao.saveRequirementAttachment(requirementId, attachmentToSave);
        return attachmentToSave;
    }

    public boolean removeRequirementAttachment(String requirementId, String fileId) {
        Requirement requirement = getRequirementByIdForUpdate(requirementId);
        boolean attachmentFound = false;
        if (requirement.attachments != null) {
            for (int i = 0; i < requirement.attachments.size(); i++) {
                if (fileId.equals(requirement.attachments.get(i).fileRef.fileId)) {
                    requirement.attachments.remove(i);
                    attachmentFound = true;
                    break;
                }
            }
        }
        if (attachmentFound) {
            updateRequirement(requirement);
        }
        return attachmentFound;
    }

    public Integer getMaxRequirementAttachmentSize() {
        Configuration config = configurationDao.getMaxRequirementAttachmentSize();
        return Integer.valueOf(config.value);
    }

    public Requirement updateEstimateHeader(RequirementEstimateHeader estimateHeader) {
        Requirement requirement = getRequirementByIdForUpdate(estimateHeader.id);
        requirement.estimateSourceType = estimateHeader.estimateSourceType;
        requirement.estimateSource = handleStringValue(estimateHeader.estimateSource);
        requirement.estimateDate = estimateHeader.estimateDate;
        requirement.estimatorName = estimateHeader.estimatorName;
        requirement.estimatorPhone = estimateHeader.estimatorPhone;
        requirement.estimatorEmail = estimateHeader.estimatorEmail;
        requirement.estimateDesignAmt = estimateHeader.estimateDesignAmt;
        requirement.estimateWorkAmt = estimateHeader.estimateWorkAmt;
        requirement.temporaryFacilityCostAmt = estimateHeader.temporaryFacilityCostAmt;
        requirement.equipmentCostAmt = estimateHeader.equipmentCostAmt;
        requirement.fundingSourceRef = estimateHeader.fundingSourceRef;
        requirement.executionMethodRef = estimateHeader.executionMethodRef;
        requirement.isIncludeOverheadInd = estimateHeader.isIncludeOverheadInd;
        requirement.estimateAdjustmentFactor = estimateHeader.estimateAdjustmentFactor;
        updateRequirement(requirement);
        return requirement;
    }

    public Requirement updateCostEstimates(RequirementEstimateCost requirement) {
        Requirement requirementEstimate = getRequirementByIdForUpdate(requirement.id);
        if (requirement.estimateList != null) {
            requirementEstimate.estimateList = requirement.estimateList;

        }
        requirementEstimate.estimateWorkAmt = requirement.estimateWorkAmt;
        updateRequirement(requirementEstimate);
        return requirementEstimate;
    }

    public Requirement updateOverhead(String id, List<RequirementOverhead> overheadList) {
        Requirement requirement = getRequirementByIdForUpdate(id);
        if (overheadList != null) {
            requirement.overheadList = overheadList;
        }
        updateRequirement(requirement);
        return requirement;
    }

    public Requirement updateValidation(String id, RequirementValidation requirementValidation) {
        Requirement requirement = getRequirementById(id);
        requirement.validationDate = requirementValidation.validationDate;
        requirement.validationSource = requirementValidation.validationSource;
        updateRequirement(requirement);
        return requirement;
    }

    protected Requirement getRequirementByIdForUpdate(String id) {
        Requirement requirement = requirementDao.findById(id);
        if (requirement == null) {
            String errorMsg = String.format("Requirement %s does not exist", id);
            logger.error(errorMsg);
            throw new ApplicationException(errorMsg);
        }
        return requirement;
    }

    protected String handleStringValue(String value) {
        if (!StringUtil.isBlankOrNull(value)) {
            return value.trim();
        }
        return null;
    }

    protected Requirement updateRequirement(Requirement requirement) {
        return requirementDao.update(requirement);
    }

    private List<String> getRoomTextSearchFields() {
        return searchHelper.getSearchConfigValue(getConfigValue("requirementTextSearchFields"));
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public SearchResult<Requirement> aggregateSearchRequirement(SearchInput searchInput) {
        SearchResult<Requirement> searchResult = new SearchResult<>();
        if (StringUtil.isEmptyOrNull(searchInput.searchText))
            return searchResult;

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("requirementTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("requirementTextSearchFacetCategories"));

        List<String> textSearchFields = getRoomTextSearchFields();
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("requirementTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("requirementTextSearchSortFields"));

        List<Document> rtnDocs = requirementDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);

        searchHelper.parseSearchResult(rtnDocs, facetCategoryMap, Requirement.class, searchResult);

        return searchResult;
    }


    public ESearchEngine getRequirementSearchEngine() {
        return searchHelper.getSearchEngine(getConfigValue("requirementSearchEngine"));
    }

    public Requirement updatePackageRequirements(String packageId, RequirementPackage requirementPackage) {
        Requirement packageToUpdate = requirementDao.findById(packageId);
        packageToUpdate.packageChildList = requirementPackage.packageChildList;
        List<Requirement> requirementsCurrentlyInPackage = requirementDao.findRequirementsByPackageIds(Collections.singletonList(packageId));

        List<RequirementEstimate> estimates = new ArrayList<>();

        // remove requirements from package that aren't selected
        for (Requirement requirement : requirementsCurrentlyInPackage) {
            if (requirementPackage.packageChildList.stream().noneMatch(sReq -> sReq.requirementRef.id.equals(requirement.getId()))) {
                if (requirement.projectRef != null) {
                    requirementDao.removePackageRefId(requirement.getId(), true);
                } else {
                    requirementDao.removePackageRefId(requirement.getId(), false);
                }
            }
        }

        // remove spaces that are associated with removed requirement facilities
        if (!ListUtil.isEmpty(requirementPackage.spaceIdsToRemove)) {
                packageToUpdate.spaceRefList.removeIf(spaceRef -> requirementPackage.spaceIdsToRemove.stream()
                    .anyMatch(spaceId -> spaceRef.id.equals(spaceId)));
        }

        // remove zones that are associated with removed requirement facilities
        if (!ListUtil.isEmpty(requirementPackage.zoneIdsToRemove)) {
            packageToUpdate.zoneRefList.removeIf(zoneRef -> requirementPackage.zoneIdsToRemove.stream()
                    .anyMatch(zoneId -> zoneRef.id.equals(zoneId)));
        }

        // remove sections that are associated with removed requirement facilities
        if (!ListUtil.isEmpty(requirementPackage.sectionIdsToRemove)) {
            packageToUpdate.sectionRefList.removeIf(sectionRef -> requirementPackage.sectionIdsToRemove.stream()
                    .anyMatch(sectionId -> sectionRef.id.equals(sectionId)));
        }

        // remove assets that are associated with removed requirement facilities
        if (!ListUtil.isEmpty(packageToUpdate.assetRefList)) {
            packageToUpdate.assetRefList.removeIf(assetRef -> requirementPackage.packageChildList.stream()
                    .noneMatch(req -> req.facilityRef != null && req.facilityRef.id.equals(assetRef.facilityRef.id)));
        }

        OrganizationRef managedByNodeRef = null;
        // add requirements to package that are selected
        if (null != requirementPackage.packageChildList) {
            for (PackageChild selection : requirementPackage.packageChildList) {
                if (!StringUtil.isBlankOrNull(selection.requirementRef.requirementNumber)) {
                    Requirement requirement = getRequirementByIdForUpdate(selection.requirementRef.getId());
                    
                    // add requested funds from individual requirement into package
                    addFundsToPackage(requirement, packageToUpdate);
                   
                    requirement.packageRefId = packageId;
                    if (requirement.projectRef == null) {
                        requirement.projectRef = packageToUpdate.projectRef;
                    }
                    if (requirement.workOrderRef == null) {
                        requirement.workOrderRef = packageToUpdate.workOrderRef;
                    }

                    // Accumulate all estimates from package requirements
                    if (!ListUtil.isEmpty(requirement.estimateList)) {
                        estimates.addAll(requirement.estimateList);
                    }

                    requirementDao.update(requirement);

                    if (managedByNodeRef == null && requirement.managedByNodeRef != null) {
                        managedByNodeRef = requirement.managedByNodeRef;
                    }
                }
            }
        }

        // If there are estimates in requirements, add them to package
        if (!ListUtil.isEmpty(estimates)) {
            packageToUpdate.estimateList = estimates;
        }

        if (managedByNodeRef != null) {
            packageToUpdate.managedByNodeRef = managedByNodeRef;
        }

        this.requirementDao.update(packageToUpdate);

        return packageToUpdate;
    }

    private void addFundsToPackage(Requirement requirement, Requirement packageToUpdate) {
	    if ( requirement == null || packageToUpdate == null || !StringUtil.isEmptyOrNull(requirement.packageRefId) || ListUtil.isEmpty(requirement.requestFundList)) 
	    	return;
	    
	    for( RealPropertyProjectFund fund : requirement.requestFundList ) {
		    List<RealPropertyProjectFund> foundedFunds = null;

	    	if ( fund.funding != null && fund.funding.projectFundingNodeRef != null 
	    			&& fund.funding.expenseFundingNodeRef != null
	    			&& fund.funding.commodityCodeRef != null ) {
	    		foundedFunds = packageToUpdate.requestFundList.stream().filter(rqFund -> rqFund.contractType.equals(fund.contractType)
						&& rqFund.fiscalYear.equals(fund.fiscalYear)
						&& DateUtil.getFriendlyDateString(rqFund.createdDate).equals(DateUtil.getFriendlyDateString(fund.createdDate))
						&& fund.funding.projectFundingNodeRef.id.equals(rqFund.funding.projectFundingNodeRef.id)
						&& fund.funding.expenseFundingNodeRef.id.equals(rqFund.funding.expenseFundingNodeRef.id)
						&& fund.funding.commodityCodeRef.id.equals(rqFund.funding.commodityCodeRef.id)
                        && fund.organizationCodeRef.getId().equals(rqFund.organizationCodeRef.getId())).collect(Collectors.toList());
	    	}
	    	
	    	if ( ListUtil.isEmpty(foundedFunds)) {
	    		packageToUpdate.requestFundList.add(fund);
	    	}
	    	else {
	    		foundedFunds.get(0).amount = foundedFunds.get(0).amount.add(fund.amount);
	    	}
	    }
    }
    
    public List<Requirement> getRequirementsByEquipmentId(String equipmentId) {
        return requirementDao.findRequirementsByEquipmentId(equipmentId);
    }

    public List<Requirement> getRequirementsByRoomId(String roomId) {
        return requirementDao.findRequirementsByRoomIds(Collections.singletonList(roomId), getCurrentUser().currentOrgId);
    }

    public long getRequirementCountInSpace(String spaceId, String spaceIdentifier) {
        return requirementDao.countRequirementsInSpace(spaceId, spaceIdentifier, getCurrentUser().currentOrgId);
    }

    public List<AssociatedRecordsWithRoom<Requirement>> getRequirementsByRoomIds(List<String> roomIds) {
        List<AssociatedRecordsWithRoom<Requirement>> rtnList = new ArrayList<>();
        List<Requirement> requirements = requirementDao.findRequirementsByRoomIds(roomIds, getCurrentUser().currentOrgId);

        for (String roomId : roomIds) {
            AssociatedRecordsWithRoom<Requirement> associatedRequirements = new AssociatedRecordsWithRoom<>();
            associatedRequirements.roomId = roomId;
            associatedRequirements.associatedRecords = requirements.stream().filter(requirement ->
                    requirement.spaceRefList.stream().anyMatch(space -> space.id.equals(roomId))).collect(Collectors.toList());
            rtnList.add(associatedRequirements);
        }

        return rtnList;
    }

    public boolean deletePackage(String requirementId) {
        requirementDao.removePackageRefIds(requirementId);
        requirementDao.deleteById(requirementId);
        return true;
    }

    public boolean deleteRequirement(Requirement requirement) {
        requirementDao.delete(requirement);
        return true;
    }

    public Requirement removeParentPackageRefIdFromRequirement(String requirementId) {
        requirementDao.removePackageRefId(requirementId, false);
        return requirementDao.findById(requirementId);
    }

    public List<Requirement> getAvailableRequirementsToPackageByFacilityIds(String packageId, List<String> facilityIds) {
        return requirementDao.findAvailableRequirementsToPackageByFacilityIds(packageId, facilityIds);
    }


    public List<Requirement> getAvailableRequirementsToPackageBySite(String packageId, String siteId) {
        return requirementDao.findAvailableRequirementsToPackageBySite(packageId, siteId);
    }

    public List<CustomField> getAllCustomFields(@NotNull String customizableTypeId) {
        return customFieldDao.getAllCustomFields(customizableTypeId);
    }

    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        List<CustomField> availableCustomFields = customFieldDao.getAllCustomFields(REQUIREMENT_CUSTOMIZABLE_TYPE_ID);

        Requirement requirement = StringUtil.isEmptyOrNull(id) ? null : requirementDao.findById(id);
        List<CustomFieldValue> savedCustomFieldValues = requirement == null ? new ArrayList<>() : requirement.customFieldValues;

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
            requirementDao.deleteCustomFieldRefs(customFieldRef);
        }

        return customFieldDao.update(customField);
    }

    public void deleteCustomField(@NotNull CustomField customField) {
        customFieldDao.delete(customField);
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        return requirementDao.checkIfCustomFieldValuesExist(customFieldId);
    }

    public boolean checkDuplicateLabel(String customizableTypeId,
                                       @NotNull String label) {
        List<CustomField> labels = customFieldDao.findByLabel(customizableTypeId, label);

        return !(labels == null || labels.isEmpty());
    }

    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        customFieldUtil.stripNullAndEmptyCustomFieldValues(customFieldValues);
        Requirement requirement = requirementDao.saveCustomFieldValues(id, customFieldValues);
        return requirement.customFieldValues;
    }

    public Requirement createRequirementFromAsset(RequirementAssetWrapper requirementAssetWrapper) {
        String fiscalYear = String.valueOf(DateUtil.getFiscalYear(DateUtil.localDateFromDate(new Date())));
        Requirement requirement = new Requirement();
        Asset asset = requirementAssetWrapper.asset;
        Nomenclature nomenclature = requirementAssetWrapper.nomenclature;

        String prefix = REQUIREMENT_PREFIX;
        requirement.requirementNumber = prefix + stringUtil.getUniqueIdentifier();

        requirement.title = "Condition Requirement For " + asset.identifier;
        if (asset.locationInformation != null) {
            requirement.facilityRef = asset.locationInformation.facilityRef;
            requirement.siteRef = asset.locationInformation.installationSiteRef;

            if (asset.locationInformation.spaceRef != null && !StringUtil.isEmptyOrNull(asset.locationInformation.spaceRef.id)) {
                requirement.spaceRefList = new ArrayList<>();
                requirement.spaceRefList.add(asset.locationInformation.spaceRef);
            }
        }

        if (requirementAssetWrapper.managedByNodeRef != null) {
            requirement.managedByNodeRef = requirementAssetWrapper.managedByNodeRef;
        }

        requirement.requestDate = new Date();

        if (nomenclature != null) {
            requirement.primarySystemRef = nomenclature.facilitySystemRef;
            requirement.primarySubsystemRef = nomenclature.facilitySubsystemRef;
        }

        Assessment latestAssessment = null;
        if (asset.conditionInformation != null) {
            for (Assessment assessment : asset.conditionInformation.assessments) {
                if (latestAssessment == null) {
                    latestAssessment = assessment;
                } else if (latestAssessment.conditionDeterminationDate.compareTo(assessment.conditionDeterminationDate) < 0) {
                    latestAssessment = assessment;
                }
            }
        }

        StringBuilder description = new StringBuilder();
        description.append("RPE: " + asset.identifier);
        if (latestAssessment != null) {
            description.append("\nCondition Code: " + latestAssessment.condition.displayText);
            description.append("\nCondition Observations: " + latestAssessment.conditionObservations);
            description.append("\nCondition Recommendations: " + latestAssessment.conditionRecommendations);
        }

        requirement.description = description.toString();

        RequirementType requirementType = requirementLookupManager.getRequirementType("Sustainment");
        if (requirementType != null) {
            requirement.typeRef = (RequirementTypeRef) requirementType.getRef();
        }
        RequirementCode requirementCode = requirementLookupManager.getRequirementCode("Integrity");
        if (requirementCode != null) {
            requirement.codeRef = (RequirementCodeRef) requirementCode.getRef();
        }

        requirement.requirementClass = ERequirementClass.CONDITION;
        requirement.priority = ERequirementPriority.PRIORITY_3;
        requirement.criticality = ERequirementCriticality.MODERATE;
        requirement.estimateSourceType = ERequirementEstimateSourceType.LOCAL;
        requirement.requirementSource = ERequirementSource.LOCAL;

        requirement.assetRefList = new ArrayList<>();
        requirement.assetRefList.add(asset.getRef());
        requirement.siteDodaac = asset.locationInformation.facilityRef.siteDodaac;
        requirement.isRecordActive = true;

        requirement.isFciIndicator = false;
        requirement.programFiscalYear = fiscalYear;
        requirement.isPackageInd = false;
        requirement.designStatus = ERequirementProgramDesignStatus.NONE;

        requirement.comments = new ArrayList<>();
        RequirementComment commentObj = new RequirementComment();
        commentObj.text = "Created from Equipment " + asset.identifier + " for Condition Assessment.";
        commentObj.id = stringUtil.getUUID();
        commentObj.created = new Date();
        commentObj.userId = getCurrentUser().id;
        commentObj.userName = getUserName();
        requirement.comments.add(commentObj);

        return requirementDao.save(requirement);
    }

    public Requirement updateAssociatedProject(String requirementId, RealPropertyProjectRef projectRef) {
        if (projectRef == null) {
            throw new ApplicationException("The associated project is not defined");
        }

        Requirement requirement = getRequirementByIdForUpdate(requirementId);
        if (requirement == null) {
            throw new ApplicationException(String.format("Requirement %s does not exist", requirementId));
        }

        requirement.projectRef = projectRef;
        Requirement rtnRequirement = updateRequirement(requirement);

        if (requirement.isPackageInd) {
            List<Requirement> requirements = getRequirementsByPackageIds(Collections.singletonList(requirement.getId()));
            if (!ListUtil.isEmpty(requirements)) {
                List<String> requirementIds = requirements.stream().map(r -> r.getId()).collect(Collectors.toList());
                requirementDao.updateProjectRef(requirementIds, projectRef);
                requirementDao.clearLocalProjectNumbers(requirementIds);
            }

        }

        return rtnRequirement;
    }

    public void removeAssociatedProject(List<String> requirementIds) {
        List<String> allRequirementIds = new ArrayList<>(requirementIds);
        allRequirementIds.addAll(getRequirementsByPackageIds(requirementIds).stream().map(Requirement::getId).collect(Collectors.toList()));
        requirementDao.updateProjectRef(allRequirementIds, null);
    }

    public BulkUpdateResult bulkUpdateRequirementsActive(List<String> ids, boolean isActive, boolean cascade) {
        if (ListUtil.isEmpty(ids))
            throw new ApplicationException(REQUIREMENT_NOT_FOUND);

        List<Requirement> requirements = requirementDao.findByIds(ids);
        if (ListUtil.isEmpty(requirements))
            throw new ApplicationException(REQUIREMENT_NOT_FOUND);

        String genericErrorMsg = "Requirement status could not be set to " + (isActive ? "Active" : "Inactive");

        BulkUpdateResult result = new BulkUpdateResult();

        List<String> idsToUpdate = new ArrayList<>();
        List<String> idsDeferredToPackageUpdate = new ArrayList<>();
        String errMsg;
        for (Requirement requirement : requirements) {
            String id = requirement.getId();
            boolean deferToPackageUpdate = false;
            errMsg = null;
            if (requirement.workflowState != null) {
                if (!requirement.workflowState.currentStep.name.equals(ERequirementWorkflowStepName.CLOSED.displayText)) {
                    errMsg = "Requirement must be closed before setting the requirement to inactive";
                } else if (requirement.packageRefId != null) {
                    if (requirements.stream().anyMatch(req -> req.getId().equals(requirement.packageRefId)) && cascade) {
                        deferToPackageUpdate = true;
                    } else {
                        // throw error if the requirement is part of a package and that package is not also being updated in
                        // this bulk update operation.
                        errMsg = "Requirement is part of package and may not be individually set to inactive or active";
                    }
                }
            } else {
                errMsg = "Failed to find Workflow State. Add Workflow to Requirement.";
            }

            if (!StringUtil.isEmptyOrNull(errMsg)) {
                FailedItem failedItem = new FailedItem();
                failedItem.id = id;
                failedItem.errorMsg = errMsg;
                result.failedItems.add(failedItem);
            } else {
                if (deferToPackageUpdate) {
                    idsDeferredToPackageUpdate.add(id);
                } else {
                    idsToUpdate.add(id);
                }
            }
        }

        if (!ListUtil.isEmpty(idsToUpdate)) {
            int succeedCount = requirementDao.updateRequirementsActive(idsToUpdate, isActive);

            if (succeedCount == 0) {
                for (String id : idsToUpdate) {
                    FailedItem failedItem = new FailedItem();
                    failedItem.id = id;
                    failedItem.errorMsg = genericErrorMsg;
                    result.failedItems.add(failedItem);
                }
            } else if (succeedCount == idsToUpdate.size()) {
                result.succeedItems.addAll(idsToUpdate);
                if (cascade) {
                    int succeedPackageCascadeCount = requirementDao.updateRequirementActiveByPackageRefIds(idsToUpdate, isActive);
                    if (!idsDeferredToPackageUpdate.isEmpty()) {
                        if (succeedPackageCascadeCount == 0) {
                            for (String id : idsDeferredToPackageUpdate) {
                                FailedItem failedItem = new FailedItem();
                                failedItem.id = id;
                                failedItem.errorMsg = genericErrorMsg;
                                result.failedItems.add(failedItem);
                            }
                        } else {
                            List<Requirement> updatedRequirements = requirementDao.findByIds(idsDeferredToPackageUpdate);
                            idsDeferredToPackageUpdate.forEach(id -> {
                                if (updatedRequirements.stream().noneMatch(requirement -> requirement.getId().equals(id) && requirement.isRecordActive.equals(isActive))) {
                                    FailedItem failedItem = new FailedItem();
                                    failedItem.id = id;
                                    failedItem.errorMsg = genericErrorMsg;
                                    result.failedItems.add(failedItem);
                                } else {
                                    result.succeedItems.add(id);
                                }
                            });
                        }
                    }
                }
            } else {
                List<Requirement> updatedRequirements = requirementDao.findByIds(idsToUpdate);
                updatedRequirements.stream().filter(requirement -> !requirement.isRecordActive.equals(isActive)).forEach(requirement -> {
                    FailedItem failedItem = new FailedItem();
                    failedItem.id = requirement.getId();
                    failedItem.errorMsg = genericErrorMsg;
                    result.failedItems.add(failedItem);
                });
            }
        }

        return result;
    }

    public long getRequirementStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return requirementDao.getRequirementStatusCountByFacilityId(facilityId, isActive);
    }

    public long getActiveRequirementCountByAsset(String assetId) {
        return requirementDao.getActiveRequirementCountByAsset(assetId);
    }

    public void saveWorkOrderRef(String requirementId, WorkOrderRef workOrderRef) {
        requirementDao.saveWorkOrderRef(requirementId, workOrderRef);
    }

    public List<Requirement> getRequirementsBySectionId(String sectionId, Boolean isActive) {
        return requirementDao.getRequirementsBySectionId(sectionId, isActive);
    }

    public List<Journal> getRequirementJournals(String requirementId) {
        return journalManager.getJournals(requirementId);
    }

    public Requirement saveRequirementJournal(String requirementId, Journal journal) {
        return journalManager.saveJournal(requirementId, journal);
    }

    public Requirement deleteRequirementJournal(String requirementId, String journalId) {
        return journalManager.deleteJournal(requirementId, journalId);
    }

    public Requirement updateRequirementActive(String id, boolean isActive, boolean cascade) {
        if (cascade) {
            List<String> packageIds = new ArrayList<>();
            packageIds.add(id);
            requirementDao.updateRequirementActiveByPackageRefIds(packageIds, isActive);
        }

        Requirement requirement = getRequirementById(id);
        requirement.isRecordActive = isActive;
        return updateRequirement(requirement);
    }

    public long updateRequirementsActiveByFacilityIds(List<String> facilityIds) {
        return requirementDao.updateRequirementsActiveByFacilityIds(facilityIds);
    }

    public List<RequirementComment> addComment(String requirementId, RequirementComment reqComment) {
        reqComment.id = stringUtil.getUUID();
        reqComment.created = new Date();
        reqComment.userId = getCurrentUser().id;
        reqComment.userName = getUserName();

        Requirement requirement = getRequirementById(requirementId);
        if (null == requirement.comments) {
            requirement.comments = new ArrayList<>();
        }
        requirement.comments.add(reqComment);
        requirement = updateRequirement(requirement);
        return requirement.comments;
    }

    public List<RequirementComment> saveComment(String requirementId, Comment reqComment) {
        Requirement requirement = getRequirementById(requirementId);
        for (RequirementComment comment : requirement.comments) {
            if (comment.id.equals(reqComment.id)) {
                comment.text = reqComment.text;
                break;
            }
        }
        requirement = updateRequirement(requirement);
        return requirement.comments;
    }

    public List<RequirementComment> removeComment(String requirementId, Comment reqComment) {
        Requirement requirement = getRequirementById(requirementId);
        for (RequirementComment comment : requirement.comments) {
            if (comment.id.equals(reqComment.id)) {
                requirement.comments.remove(comment);
                break;
            }
        }

        requirement = updateRequirement(requirement);
        if (requirement.comments.size() == 0) {
            return new ArrayList<>();
        }
        return requirement.comments;
    }

    public Requirement convertWorkOrderToRequirement(WorkOrder workOrder) {
        Requirement requirement = workOrderToRequirementMapper.map(workOrder);

        var description = "WO#: " + workOrder.workOrderNumber + System.lineSeparator() + "Request Date: ";
        if (workOrder.requestDate != null) {
            description += formatDate(workOrder.requestDate) + ", " + formatTime(workOrder.requestDate);
        }
        description += System.lineSeparator() + "Classification: ";
        if (workOrder.classificationTypeRef != null) {
            description += workOrder.classificationTypeRef.name;
        }
        description += System.lineSeparator() + workOrder.description;
        requirement.description = description;

        RequirementCode requirementCode = requirementLookupManager.getRequirementCode("Integrity");
        if (requirementCode != null) {
            requirement.codeRef = (RequirementCodeRef) requirementCode.getRef();
        }

        RequirementType requirementType = requirementLookupManager.getRequirementType("Sustainment");
        if (requirementType != null) {
            requirement.typeRef = (RequirementTypeRef) requirementType.getRef();
        }

        return createRequirement(requirement);
    }

    public Requirement getRequirementFromWorkOrderId(String workOrderId) {
        return requirementDao.getRequirementFromWorkOrderId(workOrderId);
    }

    public Requirement addLegacyWorkflowHistory(String requirementId,
                                                RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        legacyWorkflowHistory.historyId = stringUtil.getUUID();
        return requirementDao.addLegacyWorkflowHistory(requirementId, legacyWorkflowHistory);
    }

    public Requirement addReplaceLegacyWorkflowHistories(String requirementId,
                                                         List<RequirementLegacyWorkflowHistory> legacyWorkflowHistories) {
        for (RequirementLegacyWorkflowHistory history : legacyWorkflowHistories) {
            history.historyId = stringUtil.getUUID();
        }
        return requirementDao.addReplaceLegacyWorkflowHistories(requirementId, legacyWorkflowHistories);
    }

    public Requirement removeLegacyWorkflowHistory(String requirementId,
                                                   RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        return requirementDao.removeLegacyWorkflowHistory(requirementId, legacyWorkflowHistory);
    }

    public Requirement removeAllLegacyWorkflowHistories(String requirementId) {
        return requirementDao.removeAllLegacyWorkflowHistories(requirementId);
    }

    public RequirementDashboardInfo getRequirementDashboardStats(String currentUserNodeRefId, List<String> facilityIds) {
        Date fromDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -30);
        return requirementDao.getRequirementDashboardStats(fromDate, currentUserNodeRefId, facilityIds);
    }

    public List<RequirementJournalActionInfo> getRequirementsByJournalActionInfo(List<String> facilityIds) {
        Date fromDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -30);
        return requirementDao.getRequirementsByJournalActionInfo(facilityIds, fromDate);
    }

    public List<RequirementRequestActionInfo> getRequirementsByRequestActionInfo(UserProfile userProfile) {
        return requirementDao.getRequirementsByRequestActionInfo(userProfile);
    }

    public long getOpenRequirementCountByFacilityId(String facilityId) {
        return requirementDao.getOpenRequirementCountByFacilityId(facilityId);
    }

    public List<Requirement> removeAssociatedWorkOrder(String workOrderId) {
        List<String> requirementIds = requirementDao.getRequirementIdsByWorkOrderId(workOrderId);
        List<Requirement> requirements = new ArrayList<>();
        if (requirementIds.size() > 0) {
            requirementDao.removeAssociatedWorkOrder(workOrderId);
            requirements = requirementDao.findByIds(requirementIds);
        }
        return requirements;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;
        String updateMessage = "Updated {} {} in {} Requirement(s)";
        String deletedMessage = "Deleted {} {} from {} Requirement(s)";

        switch (refObjectName) {
            case "CustomFieldRef":
                var customFieldRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), CustomFieldRef.class);
                id = customFieldRef.getId();

                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    count = requirementDao.deleteCustomFieldRefs(customFieldRef);
                    logger.info(deletedMessage, refObjectName, id, count);
                } else {
                    count = requirementDao.updateCustomFieldRefs(customFieldRef);
                    logger.info(updateMessage, refObjectName, id, count);
                }

                break;
            case "FacilityRef":
                var facilityRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FacilityRef.class);
                id = facilityRef.getId();

                count = requirementDao.updateFacilityRefsInRequirements(facilityRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = requirementDao.updateFacilityRefsInPackages(facilityRef);
                logger.info("Updated {} {} in {} Package(s).", refObjectName, id, count);

                break;
            case "FundingNodeRef":
                // Expense Centers aren't "real" FundingNodeRefs even though they look that way, so we are only
                // syncing the Project Centers.

                var fundingNodeRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FundingNodeRef.class);
                id = fundingNodeRef.getId();

                count = requirementDao.updateRequestedProjectCenterFundingNodeRefs(fundingNodeRef);
                logger.info("Updated Requested Project Center {} {} in {} Requirement(s)", refObjectName, id, count);

                count = requirementDao.updateProgrammedProjectCenterFundingNodeRefs(fundingNodeRef);
                logger.info("Updated Programmed Project Center {} {} in {} Requirement(s)", refObjectName, id, count);

                break;
            case "FundingSourceRef":
                var fundingSourceRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FundingSourceRef.class);
                id = fundingSourceRef.getId();

                count = requirementDao.updateRequestedProjectCenterFundingSourceRefs(fundingSourceRef);
                logger.info("Updated Requested Project Center {} {} in {} Requirement(s)", refObjectName, id, count);

                count = requirementDao.updateProgrammedProjectCenterFundingSourceRefs(fundingSourceRef);
                logger.info("Updated Programmed Project Center {} {} in {} Requirement(s)", refObjectName, id, count);

                count = requirementDao.updateRequestedExpenseCenterFundingSourceRefs(fundingSourceRef);
                logger.info("Updated Requested Expense Center {} {} in {} Requirement(s)", refObjectName, id, count);

                count = requirementDao.updateProgrammedExpenseCenterFundingSourceRefs(fundingSourceRef);
                logger.info("Updated Programmed Expense Center {} {} in {} Requirement(s)", refObjectName, id, count);

                break;
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = requirementDao.updateOrganizationRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            case "SiteRef":
                var siteRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SiteRef.class);
                id = siteRef.getId();

                count = requirementDao.updateSiteRefs(siteRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            case "SpaceRef":
                var spaceRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), SpaceRef.class);
                id = spaceRef.getId();

                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    count = requirementDao.deleteSpaceRefs(spaceRef);
                    logger.info(deletedMessage, refObjectName, id, count);
                } else {
                    count = requirementDao.updateSpaceRefs(spaceRef);
                    logger.info(updateMessage, refObjectName, id, count);
                }

                break;
            case "TagRef":
                var tagRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), TagRef.class);
                id = tagRef.getId();

                count = requirementDao.updateTagRefs(tagRef);
                logger.info(updateMessage, refObjectName, id, count);
                break;
            default:
                logger.warn("no {} case found for switch to update Requirement data reference", refObjectName);
                break;
        }
    }

    String formatDate(Date date) {
        DateTimeFormatter datePattern = DateTimeFormatter.ofPattern("dd MMM yyyy");
        return date != null ? DateUtil.localDateFromDate(date).format(datePattern) : "";
    }

    String formatTime(Date date) {
        String formattedTime = "";
        DateTimeFormatter timePattern = DateTimeFormatter.ofPattern("HH:mm:ss");

        if (date != null) {
            LocalDateTime localDateTime = DateUtil.localDateTimeFromDate(date);
            formattedTime = localDateTime.toLocalTime().format(timePattern);
        }


        return formattedTime;
    }
    
    public Requirement updateRequirementFundsActive(@NotNull String requirementId, @NotNull boolean isActive) {
		return this.requirementDao.updateRequirementFundsActive(requirementId, isActive);
	}
    
	public Requirement saveRequestFunds(@NotNull String requirementId, List<RealPropertyProjectFund> requestFundList) {
       return requirementDao.saveRequestFunds(requirementId, requestFundList);
    }
	
	public Requirement saveProgrammedFunds(@NotNull String requirementId, List<RealPropertyProjectFund> programmedFundList) {
		return requirementDao.saveProgrammedFunds(requirementId, programmedFundList);
	}
	
	public BusinessEventHistory saveFundUpdateBusinessEvent(String requirementId, String eventType, RPRequirementBusinessEvent requirementEvent) {
		Requirement requirement = getRequirementById(requirementId);
		if ( requirement != null && requirementEvent != null) {
			return businessEventProcessor.handleEvent(this, businessEventHistory -> {
				businessEventHistory.microservice = EMicroservice.RPRequirement;
				businessEventHistory.businessEventType = EBusinessEventType.fromName(eventType);
				businessEventHistory.documentId = requirement.requirementNumber;
				businessEventHistory.fiscalYear = requirementEvent.realPropertyProjectFund.fiscalYear.trim();
				businessEventHistory.managedByNodeRef = requirement.managedByNodeRef;
	
				RPRequirementBusinessEvent event = requirementEvent;
				businessEventHistory.rpRequirementBusinessEvent = event;
				return businessEventHistory;
			});
		} else {
            logger.error("Failed to save fund update business event for Requirement {}", requirementId);
			return null;
		}
	}
	
	public String getBusinessEventConfPropertySuffix() {
		return "_requirement";
	}

	public EMicroservice getEMicroservice() {
		return EMicroservice.RPRequirement;
	}
}
