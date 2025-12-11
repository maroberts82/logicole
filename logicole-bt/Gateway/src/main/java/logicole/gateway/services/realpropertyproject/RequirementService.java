package logicole.gateway.services.realpropertyproject;

import logicole.apis.realpropertyproject.IRequirementMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Journal;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.AssetSummary;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.finance.ECommodityCodeUsageType;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FundingNodeDTO;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.request.CommonFinanceRequest;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.FmFinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.RealPropertyFundingNodeSummary;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCodeRef;
import logicole.common.datamodels.realpropertyproject.DaForm4283Form;
import logicole.common.datamodels.realpropertyproject.DdForm1391Form;
import logicole.common.datamodels.realpropertyproject.PackageChild;
import logicole.common.datamodels.realpropertyproject.RPPlanFinanceRequestFundInfo;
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
import logicole.common.datamodels.realpropertyproject.RequirementPrioritization;
import logicole.common.datamodels.realpropertyproject.RequirementPrioritizationActionInfo;
import logicole.common.datamodels.realpropertyproject.RequirementProgram;
import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.RequirementRequest;
import logicole.common.datamodels.realpropertyproject.RequirementRequestActionInfo;
import logicole.common.datamodels.realpropertyproject.RequirementSummary;
import logicole.common.datamodels.realpropertyproject.RequirementValidation;
import logicole.common.datamodels.realpropertyproject.RequirementsPackage;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementOverheadType;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowActionName;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowStepName;
import logicole.common.datamodels.realpropertyproject.workflow.EReviewOptions;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementLevelProcess;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementReview;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementReviewSummary;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementWorkflowActionInput;
import logicole.common.datamodels.realpropertyproject.workflow.RequirementWorkflowProcess;
import logicole.common.datamodels.realpropertysection.Section;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.realpropertysection.SectionSummary;
import logicole.common.datamodels.report.ExportFileInfo;
import logicole.common.datamodels.report.ReportContainer;
import logicole.common.datamodels.space.AssociatedRecordsWithRoom;
import logicole.common.datamodels.space.Floor;
import logicole.common.datamodels.space.FloorPlanLegendEntry;
import logicole.common.datamodels.space.GraphicalSearchRecord;
import logicole.common.datamodels.space.RoomMetadata;
import logicole.common.datamodels.space.RoomRelatedRecordCounts;
import logicole.common.datamodels.space.RoomSummary;
import logicole.common.datamodels.space.Space;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.Zone;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.datamodels.space.lookupdata.FloorPlanLayer;
import logicole.common.datamodels.system.EBusinessArea;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStepSummary;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.asset.AssetService;
import logicole.gateway.services.filemanager.FileManagerAdminService;
import logicole.gateway.services.finance.FinanceAdminService;
import logicole.gateway.services.finance.FinanceProcessingService;
import logicole.gateway.services.finance.FinanceReferenceDataService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.realproperty.FacilityService;
import logicole.gateway.services.realproperty.InstallationService;
import logicole.gateway.services.realpropertyproject.formbuilder.DaForm4283FormBuilder;
import logicole.gateway.services.realpropertyproject.formbuilder.DdForm1391FormBuilder;
import logicole.gateway.services.realpropertyproject.workflow.RequirementWorkflowService;
import logicole.gateway.services.realpropertyproject.workflow.util.RequirementLegacyWorkflowHistoryUtil;
import logicole.gateway.services.realpropertysection.SectionService;
import logicole.gateway.services.report.ReportService;
import logicole.gateway.services.spacemanagement.DrawingService;
import logicole.gateway.services.spacemanagement.SpaceManagementService;
import logicole.gateway.services.system.NotificationService;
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
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@ApplicationScoped
public class RequirementService extends BaseGatewayService<IRequirementMicroserviceApi> {

    public static final String REQ_WORKFLOW_DEF_NAME = "requirementWorkflowDefinition";
    private static final int REQ_WORKFLOW_START_STEP = 0;
    private static final String REQUIREMENT_CLOSED_MSG = "Requirement must be closed before setting the requirement to inactive.";
    private static final String REQUIREMENT_RECORD_STATUS_MSG = "Requirement is part of package and may not be individually set to inactive or active.";
    private static final String INVALID_ATTACHMENT_MSG  = "Attachment is missing or is not valid";

    @Inject
    RequirementLegacyWorkflowHistoryUtil legacyWorkflowHistoryUtil;

    @Inject
    DDForm1391Builder ddForm1391Builder;

    @Inject
    AssetService assetService;

    @Inject
    AssetClassificationService assetClassificationService;

    @Inject
    DrawingService drawingService;

    @Inject
    FacilityService facilityService;

    @Inject
    FileManagerAdminService fileManagerAdminService;

    @Inject
    InstallationService installationService;

    @Inject
    NotificationService notificationService;

    @Inject
    OrganizationService organizationService;

    @Inject
    ProjectService projectService;

    @Inject
    RequirementWorkflowService reqWorkflowService;

    @Inject
    ReportService reportService;

    @Inject
    SectionService sectionService;

    @Inject
    SpaceManagementService spaceManagementService;

    @Inject
    TagService tagService;

    @Inject
    WorkOrderService workOrderService;

    @Inject
    private DaForm4283FormBuilder daForm4283FormBuilder;

    @Inject
    private DdForm1391FormBuilder ddForm1391FormBuilder;

    @Inject
    private FinanceAdminService financeAdminService;
    
    @Inject
    private FinanceProcessingService financeProcessingService;

    @Inject
    private FinanceReferenceDataService financeReferenceDataService;

    public RequirementService() {
        super("RealPropertyProject");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public Requirement createRequirement(Requirement requirement, boolean startWorkflow) {
        if (requirement.facilityRef != null) {
            requirement.managedByNodeRef = facilityService.getManagedByNodeRef(requirement.facilityRef);
        }

        Requirement requirementAdded = microservice.createRequirement(requirement);

        if (startWorkflow) {
            return startWorkflow(requirementAdded);
        }
        return requirementAdded;
    }

    public Requirement addToWorkflow(@NotNull String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        return startWorkflow(requirement);
    }

    private Requirement startWorkflow(Requirement requirement) {
    	return startWorkflow(requirement, RequirementWorkflowService.CREATE_STR);
    }

    private Requirement startWorkflow(Requirement requirement, String action) {
        validateRequirement(requirement);

        if (null != requirement.workflowState && null != requirement.workflowState.workflowDefinitionRef) {
            throw new ApplicationException("Workflow already started");
        }

        String nodeTypeId = currentUserBT.getCurrentUser().profile.nodeTypeRef.id;
        // TODO it can't be both - this does not check the current users node type
        if (StringUtil.isEmptyOrNull(nodeTypeId) && OrganizationConstants.RP_INSTALLATION_SITE_ORG_TYPE_ID.equals(nodeTypeId)) {
            throw new ApplicationException("Requirement Workflows can only be started at a Real Property Site");
        }

        // OrganizationRef currentNodeRef = currentUserBT.getCurrentUser().profile.currentNodeRef;
        OrganizationRef currentNodeRef = requirement.managedByNodeRef;
        requirement.requirementWorkflowProcess = new RequirementWorkflowProcess();
        requirement.requirementWorkflowProcess.currentOrganizationRef = currentNodeRef;

        reqWorkflowService.startAction(requirement, REQ_WORKFLOW_DEF_NAME, REQ_WORKFLOW_START_STEP,
                requirement.requirementWorkflowProcess.currentOrganizationRef);

        reqWorkflowService.buildProcessingLevel(requirement.requirementWorkflowProcess, requirement.workflowState);

        Requirement updatedRequirement = microservice.updateRequirementWorkflowProcess(requirement.getId(), requirement.requirementWorkflowProcess);

        // execute this action in order to put the creation information into workflow history
        reqWorkflowService.takeAction(updatedRequirement, action, currentUserBT.getCurrentUser());

        return microservice.getRequirementById(updatedRequirement.getId());
    }

    public RequirementLevelProcess getCurrentRequirementLevelProcess(@NotNull String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        validateWorkflowState(requirement.workflowState);

        if (null == requirement.workflowState || null == requirement.workflowState.currentStep) {
            return null;
        }

        return RequirementWorkflowService.findProcessingLevel(requirement.requirementWorkflowProcess, requirement.workflowState.currentStep.name);
    }

    public List<RequirementReviewSummary> getReviewStatusList(String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);

        return reqWorkflowService.getReviewStatusList(requirement.workflowState, requirement.requirementWorkflowProcess, currentUserBT.getCurrentUser().profile);
    }

    public List<RequirementReview> getReviews(String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        return reqWorkflowService.getReviews(requirement.workflowState, requirement.requirementWorkflowProcess, currentUserBT.getCurrentUser().profile);
    }

    public RequirementReview addReview(@NotNull String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        validateWorkflowState(requirement.workflowState);

        RequirementReview review = reqWorkflowService.addNewReview(requirement.requirementWorkflowProcess, requirement.workflowState, currentUserBT.getCurrentUser().profile);
        microservice.updateRequirementWorkflowProcess(requirement.getId(), requirement.requirementWorkflowProcess);

        return review;
    }

    public List<RequirementReview> removeReview(@NotNull String requirementId, @NotNull String reviewId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        validateWorkflowState(requirement.workflowState);

        reqWorkflowService.removeReview(requirement.requirementWorkflowProcess, requirement.workflowState, reviewId);
        microservice.updateRequirementWorkflowProcess(requirement.getId(), requirement.requirementWorkflowProcess);

        return getReviews(requirementId);
    }

    public RequirementReview skipReview(@NotNull String requirementId, @NotNull String reviewId, boolean isSkipped) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        validateWorkflowState(requirement.workflowState);

        RequirementReview review = reqWorkflowService.skipReview(requirement.requirementWorkflowProcess, requirement.workflowState, reviewId, isSkipped);
        microservice.updateRequirementWorkflowProcess(requirement.getId(), requirement.requirementWorkflowProcess);

        return review;
    }


    public List<String> getReviewSubmitOptions(@NotNull String requirementId, @NotNull String reviewId) {
        //TODO: different review may have different options.
        return EReviewOptions.getDisplayTextList();
    }

    public RequirementReview submitReviewResult(@NotNull String requirementId, RequirementReview review) {
        validateReviewInput(review);
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        validateWorkflowState(requirement.workflowState);

        RequirementReview updatedReview = reqWorkflowService.updateReviewResult(requirement.requirementWorkflowProcess, requirement.workflowState, review);
        Requirement updatedRequirement = microservice.updateRequirementWorkflowProcess(requirement.getId(), requirement.requirementWorkflowProcess);

        List<EmailMessage> emailMsgList = microservice.notifyWorkflowReviewResultChange(review.reviewId, updatedRequirement);
        notificationService.sendEmails(emailMsgList);
        return updatedReview;
    }

    private void validateReviewInput(RequirementReview review) {
        if (review == null || StringUtil.isEmptyOrNull(review.reviewId) || review.reviewStatus == null) {
            throw new ApplicationException("Invalid Review Input");
        }
    }

    public RequirementReview submitReviewStatus(String requirementId, RequirementReview review) {
        if (StringUtil.isEmptyOrNull(requirementId)) {
            throw new ApplicationException("Invalid Requirement ID");
        }
        validateReviewInput(review);

        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        validateWorkflowState(requirement.workflowState);

        RequirementReview updatedReview = reqWorkflowService.updateReviewStatus(requirement.requirementWorkflowProcess, requirement.workflowState, review);
        Requirement updatedRequirement = microservice.updateRequirementWorkflowProcess(requirement.getId(), requirement.requirementWorkflowProcess);

        List<EmailMessage> emailMsgList = microservice.notifyWorkflowReviewStatusChange(review.reviewId, updatedRequirement);
        notificationService.sendEmails(emailMsgList);
        return updatedReview;
    }


    public List<WorkflowStepSummary> buildWorkflowStepSummary(Requirement requirement) {
        List<WorkflowStepSummary> workflowStepSummaryList = new ArrayList<>();
        if (requirement.workflowState != null && requirement.workflowState.workflowDefinitionRef != null) {
            workflowStepSummaryList = reqWorkflowService.buildWorkflowStepSummary(requirement);
        }
        return workflowStepSummaryList;
    }

    public List<WorkflowAction> getActions(@NotNull String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);

        return reqWorkflowService.determineActions(requirement, currentUserBT.getCurrentUser().profile);
    }

    public Requirement submitWorkflow(@NotNull String requirementId) {
        return takeWorkflowAction(requirementId, RequirementWorkflowService.SUBMIT_STR);
    }

    public Requirement approveWorkflow(@NotNull String requirementId) {
        return takeWorkflowAction(requirementId, RequirementWorkflowService.APPROVE_STR);
    }

    public Requirement cancelWorkflow(RequirementWorkflowActionInput workflowActionInput) {
        validateWorkflowActionInput(workflowActionInput);

        Requirement requirement = microservice.getRequirementById(workflowActionInput.requirementId);
        String fromWorkflowStepName = requirement.getWorkflowState().currentStep.name;

        requirement = takeWorkflowAction(workflowActionInput.requirementId, RequirementWorkflowService.CANCEL_STR);
        requirement.comments = addWorkFlowComment(fromWorkflowStepName, workflowActionInput);

        if (requirement.isPackageInd) {
            List<Requirement> requirementList = this.getAllRequirementsByPackageId(requirement.getId());
            if (!ListUtil.isEmpty(requirementList)) {
                for (Requirement req : requirementList) {
                    try {
                        if (null == req.workflowState || null == req.workflowState.currentStep) {
                            startWorkflow(req);
                        }
                        takeWorkflowAction(req.getId(), RequirementWorkflowService.CANCEL_STR);
                    } catch (ApplicationException ex) {
                        logger.warn(String.format("Can not cancel associated requirement in the package %s", requirement.requirementNumber));
                    }
                }
            }
        }

        return requirement;
    }

    public Requirement higherApprovalWorkflow(@NotNull String requirementId) {
        return takeWorkflowAction(requirementId, RequirementWorkflowService.HIGHER_APPROVAL_STR);
    }

    public Requirement denyWorkflow(RequirementWorkflowActionInput workflowActionInput) {
        validateWorkflowActionInput(workflowActionInput);

        Requirement requirement = microservice.getRequirementById(workflowActionInput.requirementId);
        String fromWorkflowStepName = requirement.getWorkflowState().currentStep.name;

        requirement = takeWorkflowAction(workflowActionInput.requirementId, RequirementWorkflowService.DENY_STR);
        requirement.comments = addWorkFlowComment(fromWorkflowStepName, workflowActionInput);
        return requirement;
    }

    public Requirement holdWorkflow(@NotNull String requirementId) {
        return takeWorkflowAction(requirementId, RequirementWorkflowService.HOLD_STR);
    }

    public Requirement resumeWorkflow(@NotNull String requirementId) {
        return takeWorkflowAction(requirementId, RequirementWorkflowService.RESUME_STR);
    }

    public Requirement retractWorkflow(@NotNull String requirementId) {
        return takeWorkflowAction(requirementId, RequirementWorkflowService.RETRACT_STR);
    }

    public Requirement reworkWorkflow(RequirementWorkflowActionInput workflowActionInput) {
        validateWorkflowActionInput(workflowActionInput);

        Requirement requirement = microservice.getRequirementById(workflowActionInput.requirementId);
        validateRequirement(requirement);
        validateWorkflowState(requirement.workflowState);

        String fromWorkflowStepName = requirement.getWorkflowState().currentStep.name;

        requirement = takeWorkflowAction(requirement, RequirementWorkflowService.REWORK_STR);
        requirement.comments = addWorkFlowComment(fromWorkflowStepName, workflowActionInput);

        return requirement;
    }

    public Requirement acceptWorkflow(@NotNull String requirementId) {
        return closeWorkflow(requirementId, ERequirementWorkflowActionName.ACCEPT);
    }

    private Requirement closeWorkflow(@NotNull String requirementId, ERequirementWorkflowActionName action, boolean closeChildren) {
        Requirement requirement = takeWorkflowAction(requirementId, action.displayText);
        if (requirement.isPackageInd && closeChildren) {
            List<Requirement> requirementList = this.getAllRequirementsByPackageId(requirement.getId());
            if (!ListUtil.isEmpty(requirementList)) {
                for (Requirement req : requirementList) {
                    try {
                        takeWorkflowAction(req.getId(), action.displayText);
                    } catch (ApplicationException ex) {
                        logger.warn(String.format(
                                "The associated requirement %s in the package %s cannot be in the closed workflow step",
                                req.requirementNumber, requirement.requirementNumber));
                    }
                }
            }
        }

        return requirement;
    }

    public Requirement closeWorkflow(@NotNull String requirementId, ERequirementWorkflowActionName action) {
        return closeWorkflow(requirementId, action, true);
    }

    public Requirement rejectWorkflow(@NotNull String requirementId) {
        return takeWorkflowAction(requirementId, RequirementWorkflowService.REJECT_STR);
    }

    public Requirement executeReqWorkflowAction(RequirementWorkflowActionInput actionInput) {
        if (actionInput == null || StringUtil.isEmptyOrNull(actionInput.requirementId)) {
            throw new ApplicationException("Invalid Requirement ID");
        }
        if (actionInput.action == null) {
            throw new ApplicationException("Invalid Action");
        }

        String requirementId = actionInput.requirementId;
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        validateWorkflowState(requirement.workflowState);

        requirement = takeWorkflowAction(requirement, actionInput.action.displayText);
        return requirement;
    }


    private List<RequirementComment> addWorkFlowComment(String workflowStepName, RequirementWorkflowActionInput workflowActionInput) {
        RequirementComment commentObj = new RequirementComment();
        commentObj.text = workflowActionInput.comments;
        commentObj.workflowStep = workflowStepName;

        return microservice.addComment(workflowActionInput.requirementId, commentObj);
    }

    private void validateWorkflowActionInput(RequirementWorkflowActionInput workflowActionInput) {
        if (workflowActionInput.action == null) {
            throw new ApplicationException("Invalid Action");
        }
        if (StringUtil.isEmptyOrNull(workflowActionInput.requirementId)) {
            throw new ApplicationException("Invalid Requirement ID");
        }
        if (StringUtil.isEmptyOrNull(workflowActionInput.comments)) {
            throw new ApplicationException("A comment is required when cancelling a requirement");
        }
    }

    private Requirement takeWorkflowAction(String requirementId, String actionName) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        validateWorkflowState(requirement.workflowState);
        return takeWorkflowAction(requirement, actionName);
    }

    private Requirement takeWorkflowAction(Requirement requirement, String actionName) {
        if (RequirementWorkflowService.CANCEL_STR.equalsIgnoreCase(actionName) && !requirement.isPackageInd &&
                !StringUtil.isEmptyOrNull(requirement.packageRefId)) {
            Requirement packageRequirement = microservice.getRequirementById(requirement.packageRefId);
            if (packageRequirement != null &&
                    !RequirementWorkflowService.CANCEL_STR.equals(packageRequirement.workflowState.currentStep.previousActionName) &&
                    requirement.dmlssRequirementSerial == null) {
                throw new ApplicationException(
                        String.format("Requirement %s associated to a Package cannot be cancelled unless it is unassociated first", requirement.requirementNumber));
            }
        }

        if (ERequirementWorkflowStepName.CLOSED.displayText.equals(requirement.workflowState.currentStep.name)) {
            logger.warn(String.format("Requirement %s is in Closed step already", requirement.requirementNumber));
            return requirement;
        }

        WorkflowAction workflowAction = reqWorkflowService.getSpecificWorkflowStepAction(requirement.workflowState.currentStep, actionName);
        validateWorkflowAction(workflowAction);

        requirement = reqWorkflowService.takeAction(requirement, workflowAction.name, currentUserBT.getCurrentUser());

        // if the package is closed, we need to apply the action to associated requirements
        if (Boolean.TRUE.equals(requirement.isPackageInd) && ERequirementWorkflowStepName.CLOSED.displayText.equals(requirement.workflowState.currentStep.name)) {
            for (Requirement associatedRequirement : microservice.getRequirementsByPackageIds(Collections.singletonList(requirement.getId()))) {
                if (associatedRequirement.getWorkflowState() == null) {
                    associatedRequirement = this.addToWorkflow(associatedRequirement.getId());
                }
                this.takeWorkflowAction(associatedRequirement, RequirementWorkflowService.CLOSED_BY_PACKAGE_STR);
            }
        }
        
        if ( !requirement.showFunding &&
        		(ERequirementWorkflowActionName.FUNDS_REQUESTED.displayText.equals(actionName) || ERequirementWorkflowActionName.FUNDS_PROGRAMMED.displayText.equals(actionName)) ) {
        	requirement = microservice.updateRequirementFundsActive(requirement.getId(), true);
        }

        if (RequirementWorkflowService.SUBMIT_STR.equals(actionName)  ) {

            reqWorkflowService.buildProcessingLevel(requirement.requirementWorkflowProcess, requirement.workflowState);

        } else if (RequirementWorkflowService.HIGHER_APPROVAL_STR.equals(actionName)) {

            requirement.requirementWorkflowProcess.currentOrganizationRef = reqWorkflowService.determineNextOrg(requirement.workflowState,
                    RequirementWorkflowService.CURRENT_NODE_TYPE_ATTR_FIELD);

            reqWorkflowService.buildProcessingLevel(requirement.requirementWorkflowProcess, requirement.workflowState);

        } else if ( RequirementWorkflowService.APPROVE_STR.equals(actionName) ) {

        	// set to site level so that site users can do coordinate reviews in approved step
            requirement.requirementWorkflowProcess.currentOrganizationRef = requirement.managedByNodeRef;
            reqWorkflowService.buildProcessingLevel(requirement.requirementWorkflowProcess, requirement.workflowState);

        }
        else if (RequirementWorkflowService.REWORK_STR.equals(actionName)) {

            requirement.requirementWorkflowProcess.currentOrganizationRef = reqWorkflowService.determineNextOrg(requirement.workflowState,
                    RequirementWorkflowService.CURRENT_NODE_TYPE_ATTR_FIELD);

        } else if (RequirementWorkflowService.RETRACT_STR.equals(actionName)) {

            requirement.requirementWorkflowProcess.currentOrganizationRef = currentUserBT.getCurrentUser().profile.currentNodeRef;

        }

        return microservice.updateRequirementWorkflowProcess(requirement.getId(), requirement.requirementWorkflowProcess);
    }

    private void validateRequirement(Requirement requirement) {
        if (null == requirement) {
            throw new ApplicationException("Requirement not found");
        }
    }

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


    public ExportFileInfo generate1391(@NotNull String requirementId, @NotNull String facilityId) {

        Requirement requirement = getRequirementById(requirementId);
        Facility facility = facilityService.getFacilityById(facilityId);
        Organization serviceOrg = getServiceOrg(facility);
        ReportContainer reportContainer = ddForm1391Builder.build1391(requirement, facility, serviceOrg);

        return reportService.generateReport(reportContainer);
    }

    private Organization getServiceOrg(Facility facility) {
        Organization organization = null;
        if (facility.managedByNodeRef != null && !StringUtil.isEmptyOrNull(facility.managedByNodeRef.id)) {
            organization = organizationService.getAncestorOrgOfOrgType(facility.managedByNodeRef.id, OrganizationConstants.SERVICE_ORG_TYPE_ID);
        }
        return organization;
    }

    public List<String> getRequirementProgramFiscalYears() {
        return microservice.getRequirementProgramFiscalYears();
    }

    public RequirementPrioritizationActionInfo getUnfundedRequirementsByProgramFiscalYear(String programFiscalYear) {
        RequirementPrioritizationActionInfo prioritization = new RequirementPrioritizationActionInfo();
        UserProfile userProfile = getCurrentUser().profile;

        prioritization.programFiscalYear = programFiscalYear;
        prioritization.nodeTypeRef = userProfile.nodeTypeRef;
        prioritization.currentNodeRef = userProfile.currentNodeRef;
        organizationService.getOrganizationChildren(prioritization.currentNodeRef.id);
        prioritization.siteIds = installationService.getSitesByOrganizationId(prioritization.currentNodeRef.id).stream().map(Site::getId).collect(Collectors.toList());

        List<Requirement> requirements = microservice.getUnfundedRequirementsByProgramFiscalYear(prioritization);
        requirements = filterRequirementsWithRPDisabled(requirements);
        prioritization.requirementPrioritization = convertRequirementsToRequirementPrioritization(requirements);

        return prioritization;
    }
 
    private List<Requirement> filterRequirementsWithRPDisabled(List<Requirement> requirements){
    	 List<Requirement> filteredList = new ArrayList<>();
    	 if (!ListUtil.isEmpty(requirements)) {
	    	 List<String> nodesRPDisabled = organizationService.getOrgLabelsRPDisabledInDmlssHost();
	    	 if( !ListUtil.isEmpty(nodesRPDisabled)) {
		         for (Requirement requirement : requirements) {
		         	if( requirement.managedByNodeRef != null && !StringUtil.isBlankOrNull(requirement.managedByNodeRef.nodeIdentifier) &&
		         		nodesRPDisabled.contains(requirement.managedByNodeRef.nodeIdentifier)) {
		         		continue;
		         	}
		         	
		         	filteredList.add(requirement);
		         }
	         } else {
	        	 return requirements;
	         }
    	 }
         
         return filteredList;
    }
   
    public RequirementPrioritizationActionInfo saveRequirementPrioritization(RequirementPrioritizationActionInfo prioritization) {
        UserProfile userProfile = getCurrentUser().profile;

        if (!prioritization.nodeTypeRef.level.equals(userProfile.nodeTypeRef.level)) {
            throw new ApplicationException(String.format("User may not edit requirement prioritization node type level: %d", prioritization.nodeTypeRef.level));
        }
        if (!prioritization.currentNodeRef.name.equals(userProfile.currentNodeRef.name)) {
            throw new ApplicationException(String.format("User may not edit requirement prioritization node: %s", prioritization.currentNodeRef.name));
        }

        prioritization.nodeTypeRef = userProfile.nodeTypeRef;
        prioritization.currentNodeRef = userProfile.currentNodeRef;
        organizationService.getOrganizationChildren(prioritization.currentNodeRef.id);
        prioritization.siteIds = installationService.getSitesByOrganizationId(prioritization.currentNodeRef.id).stream().map(Site::getId).collect(Collectors.toList());

        prioritization.requirementPrioritization = convertRequirementsToRequirementPrioritization(
                microservice.saveRequirementPrioritization(prioritization));

        return prioritization;
    }

    public List<Requirement> getAllRequirements() {
        return microservice.getAllRequirements();
    }

    public List<Requirement> getRequirementsByFacilityId(String facilityId) {
        return microservice.getRequirementsByFacilityId(facilityId);
    }

    public List<AssetSummary> getRpeAssetsByFacilityId(String facilityId) {
        return assetService.getRpeAssetsByFacilityId(facilityId);
    }

    public List<Requirement> getRequirementsList(List<RequirementSummary> list) {
        return microservice.getRequirementsList(list);
    }

    public List<RequirementsPackage> getRequirementPackagesByPackageId(String packageId) {
        List<Requirement> requirements = getAllRequirementsByPackageId(packageId);
        List<RequirementsPackage> requirementsPackages = new ArrayList<>();

        List<Facility> facilities = null;
        if (requirements.stream().anyMatch(requirement -> requirement.facilityRef != null)) {
            facilities = facilityService.getFacilitiesByIds(requirements.stream()
                    .filter(requirement -> requirement.facilityRef != null)
                    .map(requirement -> requirement.facilityRef.getId())
                    .collect(Collectors.toList()));
        }

        for (Requirement requirement : requirements) {
            Facility facility = (requirement.facilityRef == null) ? null : findFacilityById(requirement.facilityRef.id, facilities);
            var reqPackage = convertRequirementToRequirementsPackage(requirement, facility);
            requirementsPackages.add(reqPackage);
        }

        return requirementsPackages;
    }

    public List<FacilityRef> getAssocFacilityRefsForPackage(String packageId) {
        List<Requirement> requirementList = getAllRequirementsByPackageId(packageId);
        List<String> facilityIds = new ArrayList<>();
        requirementList.forEach(requirement -> facilityIds.add(requirement.facilityRef.getId()));
        List<FacilityRef> facilityRefList = facilityService.getFacilityRefsByIds(facilityIds);
        return facilityRefList;
    }

    public List<Requirement> getAllRequirementsByPackageId(String packageId) {
        return microservice.getRequirementsByPackageIds(Collections.singletonList(packageId));
    }

    public List<RequirementsPackage> getAvailableRequirementsToPackage(String packageId) {
        Requirement requirementPackage = getRequirementById(packageId);
        if (requirementPackage == null)
            throw new ApplicationException("cannot find package");

        List<Requirement> requirements = microservice.getAvailableRequirementsToPackageBySite(packageId, requirementPackage.siteRef.id);

        List<Facility> facilities = null;
        if (requirements.stream().anyMatch(requirement -> requirement.facilityRef != null)) {
            facilities = facilityService.getFacilitiesByIds(requirements.stream()
                    .filter(requirement -> requirement.facilityRef != null)
                    .map(requirement -> requirement.facilityRef.getId())
                    .collect(Collectors.toList()));
        }

        List<RequirementsPackage> requirementsPackages = new ArrayList<>();
        for (Requirement requirement : requirements) {
            RequirementsPackage summary;
            Facility facility = (requirement.facilityRef == null) ? null : findFacilityById(requirement.facilityRef.id, facilities);
            summary = convertRequirementToRequirementsPackage(requirement, facility);
            requirementsPackages.add(summary);
        }

        return requirementsPackages;
    }

    public List<RequirementSummary> getAvailableRequirementsForProject(RealPropertyProject project) {
        List<Requirement> requirements = microservice.getAvailableRequirementsForProject(project);

        List<Facility> facilities = null;
        if (requirements.stream().anyMatch(requirement -> requirement.facilityRef != null)) {
            facilities = facilityService.getFacilitiesByIds(requirements.stream()
                    .filter(requirement -> requirement.facilityRef != null)
                    .map(requirement -> requirement.facilityRef.getId())
                    .collect(Collectors.toList()));
        }

        List<RequirementSummary> requirementSummaries = new ArrayList<>();
        for (Requirement requirement : requirements) {
            Facility facility = (requirement.facilityRef == null) ? null : findFacilityById(requirement.facilityRef.id, facilities);
            RequirementSummary summary;
            summary = convertRequirementToRequirementSummary(requirement, facility);
            requirementSummaries.add(summary);
        }

        return requirementSummaries;
    }

    public Requirement getRequirementById(String id) {
        return microservice.getRequirementById(id);
    }

    public Requirement getRequirementBySiteDodaacAndDmlssRequirementSerial(String siteDodaac, Integer dmlssRequirementSerial) {
        Requirement retVal;
        List<Requirement> requirements = microservice.findBySiteDodaacAndDmlssRequirementSerial(siteDodaac, dmlssRequirementSerial);

        if (ListUtil.isEmpty(requirements)) {
            retVal = null;
        } else if (requirements.size() == 1) {
            retVal = requirements.get(0);
        } else {
            throw new ApplicationException(
                    String.format("More than one Requirement found (siteDodaac %s, dmlssRequirementNumber %d)", siteDodaac, dmlssRequirementSerial));
        }

        return retVal;
    }

    public Requirement getRequirementBySiteDodaacAndDmlssRequirementNumber(String siteDodaac, String dmlssRequirementNumber) {
        Requirement retVal;
        List<Requirement> requirements = microservice.findbySiteDodaacAndDmlssRequirementNumber(siteDodaac, dmlssRequirementNumber);

        if (ListUtil.isEmpty(requirements)) {
            retVal = null;
        } else if (requirements.size() == 1) {
            retVal = requirements.get(0);
        } else {
            throw new ApplicationException(
                    String.format("More than one Requirement found (siteDodaac %s, dmlssRequirementNumber %s)", siteDodaac, dmlssRequirementNumber));
        }

        return retVal;
    }

    public List<AssetSummary> getAssetsByIds(List<AssetRef> assetList) {
        return assetService.getAssetsByIds(assetList);
    }

    public List<RequirementSummary> getRequirementSummariesByRequirementRefs(String facilityId, List<RequirementRef> list) {
        List<Requirement> requirementList = microservice.getRequirementsByRequirementRefs(list);
        Facility facility = facilityService.getFacilityById(facilityId);
        List<RequirementSummary> requirementSummaries = new ArrayList<>();
        for (Requirement requirement : requirementList) {
            RequirementSummary summary = new RequirementSummary();
            summary = convertRequirementToRequirementSummary(requirement, facility);
            requirementSummaries.add(summary);
        }
        return requirementSummaries;
    }

    public List<Requirement> getRequirementsByIds(List<String> requirementIds) {
        return microservice.getRequirementsByIds(requirementIds);
    }

    public List<Requirement> getRequirementsByWorkOrderId(String workOrderId) {
        return microservice.getRequirementsByWorkOrderId(workOrderId);
    }

    public List<RequirementSummary> getRequirementsSummaryByFacilityId(String facilityId, String selectedStatus) {
        List<Requirement> requirementList = microservice.getRequirementsByFacilityId(facilityId);
        Facility roomFacility = facilityService.getFacilityById(facilityId);
        Site roomSite = installationService.getSiteById(roomFacility.siteRef.id);

        List<RequirementSummary> requirementSummaries = new ArrayList<>();
        boolean requirementStatus = false;
        if (selectedStatus.equals("ACTIVE")) {
            requirementStatus = true;
        }

        for (Requirement requirement : requirementList) {
            if (requirement.isRecordActive == requirementStatus || selectedStatus.equals("ALL")) {
                RequirementSummary summary = new RequirementSummary();
                summary.id = requirement.getId();
                summary.siteName = roomSite.name;
                summary.facilityName = requirement.facilityRef.name;
                summary.facilityNumber = requirement.facilityRef.facilityNumber;
                summary.interimFacilityNumber = requirement.interimFacilityNumber;
                summary.requirementNumber = requirement.requirementNumber;
                summary.dmlssRequirementNumber = requirement.dmlssRequirementNumber;
                summary.title = requirement.title;
                summary.requirementType = requirement.typeRef.code;
                summary.requester = requirement.requesterName;
                summary.requestDate = requirement.requestDate;
                if (requirement.priority != null) {
                    summary.requirementPriority = requirement.priority.getCode();
                }
                summary.recordStatus = requirement.isRecordActive;
                summary.managedByNodeRef = requirement.managedByNodeRef;

                requirementSummaries.add(summary);
            }
        }
        return requirementSummaries;
    }

    public Requirement updateRequirementHeader(RequirementHeader requirementHeader) {
        if (StringUtil.isEmptyOrNull(requirementHeader.title)) {
            throw new ApplicationException("Requirement Title is required");
        }
        if (requirementHeader.siteRef == null) {
            throw new ApplicationException("Installation/Site is required");
        }
        if (!requirementHeader.isPackageInd && requirementHeader.facilityRef == null && StringUtil.isEmptyOrNull(requirementHeader.interimFacilityNumber)) {
            throw new ApplicationException("Facility or Interim Facility is required");
        }

        requirementHeader.managedByNodeRef = facilityService.getManagedByNodeRef(requirementHeader.facilityRef);

        return microservice.updateRequirementHeader(requirementHeader);
    }

    public Requirement updateRequirementDescription(RequirementDescription requirementDescription) {
        return microservice.updateRequirementDescription(requirementDescription);
    }

    public Requirement updateRequirementRequest(RequirementRequest requirementRequest) {
        return microservice.updateRequirementRequest(requirementRequest);
    }

    public Requirement updateRequirementJustification(RequirementJustification requirementJustification) {
        return microservice.updateRequirementJustification(requirementJustification);
    }

    public Requirement updateRequirementClassification(RequirementClassification requirementClassification) {
        return microservice.updateRequirementClassification(requirementClassification);
    }

    public Requirement updateRequirementProgram(RequirementProgram requirementProgram) {
        return microservice.updateRequirementProgram(requirementProgram);
    }

    public Requirement updateRequirementArea(RequirementArea requirementArea) {
        return microservice.updateRequirementArea(requirementArea);
    }

    public Requirement updateRequirementAudit(RequirementAudit requirementAudit) {
        return microservice.updateRequirementAudit(requirementAudit);
    }

    public Requirement updateRequirementAdditional(RequirementAdditional requirementAdditional) {
        requirementAdditional.tagRefList = tagService.verifyAndAddTags(requirementAdditional.tagRefList, EBusinessArea.REAL_PROPERTY_REQUIREMENTS);
        return microservice.updateRequirementAdditional(requirementAdditional);
    }

    public Requirement updateRequirementAnalysis(RequirementAnalysis requirementAnalysis) {
        return microservice.updateRequirementAnalysis(requirementAnalysis);
    }

    public Requirement updateImpactNotProvided(String id, String impactNotProvided) {
        return microservice.updateImpactNotProvided(id, impactNotProvided);
    }

    public Requirement updateCurrentSituation(String id, String currentSituation) {
        return microservice.updateCurrentSituation(id, currentSituation);
    }

    public Requirement updateRequirementExplanation(String id, String requirementExplanation) {
        return microservice.updateRequirementExplanation(id, requirementExplanation);
    }

    public Requirement updateHazmatInfo(String id, String hazmatInfo) {
        return microservice.updateHazmatInfo(id, hazmatInfo);
    }

    public Requirement updateProjectExplanation(String id, String projectExplanation) {
        return microservice.updateProjectExplanation(id, projectExplanation);
    }

    public Requirement updateEconomicAnalysis(String id, String economicAnalysis) {
        return microservice.updateEconomicAnalysis(id, economicAnalysis);
    }

    public Requirement updatePhasingSummary(String id, String phasingSummary) {
        return microservice.updatePhasingSummary(id, phasingSummary);
    }

    public Requirement updateOtherProposedProjects(String id, String otherProposedProjects) {
        return microservice.updateOtherProposedProjects(id, otherProposedProjects);
    }

    public Requirement updateRequirementAssets(String id, List<AssetRef> requirementAssets) {
        return microservice.updateRequirementAssets(id, requirementAssets);
    }

    public Requirement updateRequirementSections(String id, List<SectionRef> newSectionRefList) {
        Requirement requirement = getRequirementById(id);
        List<SectionRef> existingSectionRefList = requirement.sectionRefList;

        List<SectionRef> addSectionRefs = new ArrayList<>();

        if (existingSectionRefList != null) {
            for (SectionRef sectionRef : newSectionRefList) {
                boolean needsAdded = true;

                for (SectionRef existingSectionRef : existingSectionRefList) {
                    if (sectionRef.id.equals(existingSectionRef.id)) {
                        needsAdded = false;
                        break;
                    }
                }

                if (needsAdded) {
                    addSectionRefs.add(sectionRef);
                }
            }
        } else {
            addSectionRefs = newSectionRefList;
        }


        List<SectionRef> removeSectionRefs = new ArrayList<>();

        if (existingSectionRefList != null) {
            for (SectionRef existingSectionRef : existingSectionRefList) {
                boolean needsRemoved = true;

                for (SectionRef sectionRef : newSectionRefList) {
                    if (sectionRef.id.equals(existingSectionRef.id)) {
                        needsRemoved = false;
                        break;
                    }
                }

                if (needsRemoved) {
                    removeSectionRefs.add(existingSectionRef);
                }
            }
        }

        List<AssetRef> assetRefList = requirement.assetRefList;
        if (assetRefList == null) {
            assetRefList = new ArrayList<>();
        }

        List<Section> removeSections = sectionService.getSectionsByIds(removeSectionRefs);
        for (Section removeSection : removeSections) {
            for (AssetRef assetRef : removeSection.assetRefList) {
                if (assetRefList.contains(assetRef)) {
                    assetRefList.remove(assetRef);
                }
            }
        }

        List<Section> addSections = sectionService.getSectionsByIds(addSectionRefs);
        for (Section addSection : addSections) {
            for (AssetRef assetRef : addSection.assetRefList) {
                if (!assetRefList.contains(assetRef)) {
                    assetRefList.add(assetRef);
                }
            }
        }

        microservice.updateRequirementAssets(id, assetRefList);
        return microservice.updateRequirementSections(id, newSectionRefList);
    }

    public Requirement updateRequirementRooms(String id, List<SpaceRef> requirementRooms) {
        return microservice.updateRequirementRooms(id, requirementRooms);
    }

    public Requirement updateRequirementZones(String id, List<ZoneRef> requirementZones) {
        return microservice.updateRequirementZones(id, requirementZones);
    }

    public Requirement updatePackageRequirements(String requirementId, List<RequirementRef> selectedRequirementRefs) {
        validateInputForUpdatePackage(requirementId, selectedRequirementRefs);

        Requirement currentRequirement = microservice.getRequirementById(requirementId);

        RequirementPackage requirementPackage = new RequirementPackage();
        requirementPackage.packageChildList = new ArrayList<>();

        List<String> selectedRequirementIds = new ArrayList<>();
        selectedRequirementRefs.forEach(ref -> selectedRequirementIds.add(ref.getId()));
        List<Requirement> selectedRequirements = microservice.getRequirementsByIds(selectedRequirementIds);

        for (Requirement selectedRequirement : selectedRequirements) {
            PackageChild packageChild = new PackageChild();
            packageChild.requirementRef = (RequirementRef) selectedRequirement.getRef();
            packageChild.facilityRef = selectedRequirement.facilityRef;
            requirementPackage.packageChildList.add(packageChild);
        }

        if (!ListUtil.isEmpty(currentRequirement.spaceRefList)) {
            List<String> spaceIds = currentRequirement.spaceRefList.stream().map(ref -> ref.id).collect(Collectors.toList());
            List<Space> associatedSpaces = spaceManagementService.getRoomsByIds(spaceIds);
            spaceIds.forEach(id -> {
                Space spaceToCheck = associatedSpaces.stream().filter(space -> space.getId().equals(id)).findFirst().orElse(null);
                if (spaceToCheck == null || selectedRequirements.stream().noneMatch(req -> req.facilityRef != null && req.facilityRef.id.equals(spaceToCheck.facilityRef.id))) {
                    requirementPackage.spaceIdsToRemove.add(id);
                }
            });
        }

        if (!ListUtil.isEmpty(currentRequirement.zoneRefList)) {
            List<String> zoneIds = currentRequirement.zoneRefList.stream().map(ref -> ref.id).collect(Collectors.toList());
            List<Zone> associatedZones = spaceManagementService.getZonesByIds(zoneIds);
            zoneIds.forEach(id -> {
                Zone zoneToCheck = associatedZones.stream().filter(zone -> zone.getId().equals(id)).findFirst().orElse(null);
                if (zoneToCheck == null || selectedRequirements.stream().noneMatch(req -> req.facilityRef != null && req.facilityRef.id.equals(zoneToCheck.facilityRef.id))) {
                    requirementPackage.zoneIdsToRemove.add(id);
                }
            });
        }

        if (!ListUtil.isEmpty(currentRequirement.sectionRefList)) {
            List<String> sectionIds = currentRequirement.sectionRefList.stream().map(ref -> ref.id).collect(Collectors.toList());
            List<Section> associatedSections = sectionService.getSectionsByIds(currentRequirement.sectionRefList);
            sectionIds.forEach(id -> {
                Section sectionsToCheck = associatedSections.stream().filter(section -> section.getId().equals(id)).findFirst().orElse(null);
                if (sectionsToCheck == null || selectedRequirements.stream().noneMatch(req -> req.facilityRef != null && req.facilityRef.id.equals(sectionsToCheck.facilityRef.id))) {
                    requirementPackage.sectionIdsToRemove.add(id);
                }
            });
        }

        Requirement updatedPackage = microservice.updatePackageRequirements(requirementId, requirementPackage);

        // update requirement workflows
        updateRequirementWorkflowsForPackageUpdate(currentRequirement, updatedPackage);

        return updatedPackage;
    }

    private void updateRequirementWorkflowsForPackageUpdate(Requirement oldPackage, Requirement updatedPackage) {
        List<String> oldRequirementIds = new ArrayList<>();
        List<String> assignedRequirementIds = new ArrayList<>();
        List<String> unassignedRequirementIds = new ArrayList<>();

        if (!ListUtil.isEmpty(oldPackage.packageChildList)) {
            oldPackage.packageChildList.forEach(child -> oldRequirementIds.add(child.requirementRef.id));
        }
        if (updatedPackage == null || ListUtil.isEmpty(updatedPackage.packageChildList)) {
            unassignedRequirementIds = oldRequirementIds;

        } else {
            updatedPackage.packageChildList.forEach(child -> assignedRequirementIds.add(child.requirementRef.id));
            unassignedRequirementIds = oldRequirementIds.stream().filter(child -> assignedRequirementIds.stream().noneMatch(id -> id.equals(child))).collect(Collectors.toList());
        }

        List<String> allIds = assignedRequirementIds;
        allIds.addAll(unassignedRequirementIds);
        List<Requirement> requirements = microservice.getRequirementsByIds(allIds);
        for (Requirement req : requirements) {
            if (StringUtil.isBlankOrNull(req.packageRefId) && reqWorkflowService.isInAssignedStep(req)) {
                reqWorkflowService.takeAction(req, ERequirementWorkflowActionName.UNASSIGN_FROM_PACKAGE.displayText, currentUserBT.getCurrentUser());
            } else if (!StringUtil.isBlankOrNull(req.packageRefId) && !reqWorkflowService.isInAssignedStep(req)) {
                reqWorkflowService.takeAction(req, ERequirementWorkflowActionName.ASSIGN_TO_PACKAGE.displayText, currentUserBT.getCurrentUser());
            }
        }
    }

    private void validateInputForUpdatePackage(String requirementId, List<RequirementRef> selectedRequirements) {
        // check if the selected requirements have the same site as the one in the package
        Requirement packageRequirement = getRequirementById(requirementId);
        if (packageRequirement == null)
            throw new ApplicationException("cannot find the package");

        List<Facility> facilitiesInSite = facilityService.findBySiteId(packageRequirement.siteRef.id);
        List<String> allowedFacilityIds = facilitiesInSite.stream().map(Facility::getId).collect(Collectors.toList());

        List<Requirement> requirementList = microservice.getRequirementsByRequirementRefs(selectedRequirements);

        List<String> invalidSelectedRequirements = new ArrayList<String>();
        OrganizationRef managedByNodeRef = null;
        for (Requirement req : requirementList) {
            if (managedByNodeRef == null && req.managedByNodeRef != null && !StringUtil.isBlankOrNull(req.managedByNodeRef.id)) {
                managedByNodeRef = req.managedByNodeRef;
            }

            if (req.facilityRef == null || !allowedFacilityIds.contains(req.facilityRef.id) || req.managedByNodeRef == null || isAssigned(req, packageRequirement)) {
                invalidSelectedRequirements.add(req.requirementNumber);
            }
        }

        if (!ListUtil.isEmpty(invalidSelectedRequirements)) {
            throw new ApplicationException("The following requirements are not in the same site or the same responsible organization, or already associated with package, project or work order : " + invalidSelectedRequirements.toString());
        }
    }

    private boolean isAssigned(Requirement req, Requirement packageRequirement) {
        boolean assigned = false;
        if (!StringUtil.isEmptyOrNull(req.packageRefId) && !req.packageRefId.equals(packageRequirement.getId())) {
            assigned = true;
        } else if (req.projectRef != null && !StringUtil.isEmptyOrNull(req.projectRef.id) && !req.projectRef.equals(packageRequirement.projectRef)) {
            assigned = true;
        } else if (req.workOrderRef != null && !StringUtil.isEmptyOrNull(req.workOrderRef.id) && !req.workOrderRef.equals(packageRequirement.workOrderRef)) {
            assigned = true;
        }

        return assigned;
    }

    public Requirement populatePackageChildren(String requirementId) {
        return microservice.populatePackageChildren(requirementId);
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

    public Integer getMaxRequirementAttachmentSize() {
        return microservice.getMaxRequirementAttachmentSize();
    }

    public Attachment saveRequirementAttachment(String requirementId, Attachment attachmentToSave) {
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
        return microservice.saveRequirementAttachment(requirementId, attachmentToSave);
    }

    private void makeFileIdsConsistent(FileRef fileRef, String fileId) {
        fileRef.id = fileId;
        fileRef.fileId = fileId;
    }

    public boolean removeRequirementAttachment(String requirementId, String fileId) {
        //This removes the file
        try {
            fileManagerAdminService.removeFile(fileId);
        } catch (IOException | ApplicationException e) {
            throw new ApplicationException("Was not able to upload the file");
        }

        return microservice.removeRequirementAttachment(requirementId, fileId);
    }

    public Requirement updateEstimateHeader(RequirementEstimateHeader estimateHeader) {
        return microservice.updateEstimateHeader(estimateHeader);
    }

    public Requirement updateCostEstimates(RequirementEstimateCost requirement) {
        return microservice.updateCostEstimates(requirement);
    }

    public Requirement updateOverhead(String id, List<RequirementOverhead> overheadList) {
        Set<ERequirementOverheadType> requirementTypes = new HashSet<>();
        for (RequirementOverhead overhead : overheadList) {
            if (requirementTypes.contains(overhead.overheadType)) {
                throw new ApplicationException("Duplicate overhead types cannot be selected");
            } else {
                requirementTypes.add(overhead.overheadType);
            }
        }
        return microservice.updateOverhead(id, overheadList);
    }

    public Requirement updateValidation(String id, RequirementValidation requirementValidation) {
        return microservice.updateValidation(id, requirementValidation);
    }

    public boolean deletePackage(String requirementId) {
        Requirement oldPackage = microservice.getRequirementById(requirementId);

        if (oldPackage.projectRef != null) {
            throw new ApplicationException(String.format("A requirement may not be deleted if is assigned to a project (project id: %s)",
                    oldPackage.projectRef.projectNumber)
            );
        }
        if (oldPackage.workOrderRef != null) {
            throw new ApplicationException(String.format("A requirement may not be deleted if is assigned to a work order (work order id: %s)",
                    oldPackage.workOrderRef.workOrderNumber)
            );
        }

        boolean rtn = microservice.deletePackage(requirementId);

        updateRequirementWorkflowsForPackageUpdate(oldPackage, null);

        return rtn;
    }

    public boolean deleteRequirement(String id) {
        Requirement requirement = microservice.getRequirementById(id);
        if (requirement.getWorkflowState() != null && requirement.getWorkflowState().currentStep.workflowStepDefinition.position != 0) {
            throw new ApplicationException(String.format("A requirement may not be deleted if it has moved in the workflow state (current state: %s, %d)",
                    requirement.getWorkflowState().currentStep.name,
                    requirement.getWorkflowState().currentStep.workflowStepDefinition.position)
            );
        }
        if (!StringUtil.isEmptyOrNull(requirement.packageRefId)) {
            throw new ApplicationException(String.format("A requirement may not be deleted if is assigned to a package (package id: %s)",
                    requirement.packageRefId)
            );
        }
        if (requirement.projectRef != null) {
            throw new ApplicationException(String.format("A requirement may not be deleted if is assigned to a project (project id: %s)",
                    requirement.projectRef.projectNumber)
            );
        }
        if (requirement.workOrderRef != null) {
            throw new ApplicationException(String.format("A requirement may not be deleted if is assigned to a work order (work order id: %s)",
                    requirement.workOrderRef.workOrderNumber)
            );
        }
        return microservice.deleteRequirement(requirement);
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

    public SearchResult<RequirementSummary> getRequirementSearchResults(SearchInput searchInput) throws ApplicationException {
        ESearchEngine searchEngine = microservice.getRequirementSearchEngine();
        if (searchEngine.equals(ESearchEngine.ELASTIC)) {
            throw new ApplicationException("Elastic search is not supported now");
        } else {
            if (StringUtil.isEmptyOrNull(searchInput.searchText) ||
                    searchInput.searchText.trim().length() < 3) {
                throw new ApplicationException("Search criteria must be at least 3 characters");
            }
            organizationService.setRPFuncFilterInSearch(searchInput);
            SearchResult<Requirement> searchResult = microservice.getRequirementSearchResults(searchInput);
            SearchResult<RequirementSummary> convertedResult = new SearchResult<>();
            convertedResult.aggregations = searchResult.aggregations;

            if (!ListUtil.isEmpty(searchResult.results)) {
                List<RequirementSummary> allRequirementSummaries = new ArrayList<>();

                List<Facility> facilities = null;
                if (searchResult.results.stream().anyMatch(requirement -> requirement.facilityRef != null)) {
                    facilities = facilityService.getFacilitiesByIds(searchResult.results.stream()
                            .filter(requirement -> requirement.facilityRef != null)
                            .map(requirement -> requirement.facilityRef.getId())
                            .distinct().collect(Collectors.toList()));
                }

                for (Requirement requirement : searchResult.results) {
                    Facility roomFacility = (requirement.facilityRef == null) ? null : findFacilityById(requirement.facilityRef.id, facilities);
                    allRequirementSummaries.add(convertRequirementToRequirementSummary(requirement, roomFacility));
                }

                convertedResult.results = allRequirementSummaries;
                convertedResult.total = searchResult.total;
                convertedResult.limit = searchResult.limit;
            }
            return convertedResult;
        }
    }
    
    public SearchResult<RequirementSummary> getRequirementSearchResultsByRoomId(String roomId, SearchInput searchInput) throws ApplicationException {
        ESearchEngine searchEngine = microservice.getRequirementSearchEngine();
        if (searchEngine.equals(ESearchEngine.ELASTIC)) {
            throw new ApplicationException("Elastic search is not supported now");
        } else {
            SearchResult<Requirement> searchResult = microservice.getRequirementSearchResults(searchInput);
            SearchResult<RequirementSummary> convertedResult = new SearchResult<>();
            convertedResult.aggregations = searchResult.aggregations;

            if (!ListUtil.isEmpty(searchResult.results)) {
                List<RequirementSummary> allRequirementSummaries = new ArrayList<>();

                List<Facility> facilities = null;
                if (searchResult.results.stream().anyMatch(requirement -> requirement.facilityRef != null)) {
                    facilities = facilityService.getFacilitiesByIds(searchResult.results.stream()
                            .filter(requirement -> requirement.facilityRef != null)
                            .map(requirement -> requirement.facilityRef.getId())
                            .distinct().collect(Collectors.toList()));
                }

                for (Requirement requirement : searchResult.results) {
                    if (requirement.spaceRefList != null) {
                        for (SpaceRef spaceRef : requirement.spaceRefList) {
                            if (roomId == null || roomId.equals(spaceRef.id)) {
                                Facility roomFacility = (requirement.facilityRef == null) ? null : findFacilityById(requirement.facilityRef.id, facilities);
                                allRequirementSummaries.add(convertRequirementToRequirementSummary(requirement, roomFacility));
                            }
                        }
                    }
                }

                convertedResult.results = allRequirementSummaries;
                convertedResult.total = searchResult.total;
                convertedResult.limit = searchResult.limit;
            }
            return convertedResult;
        }
    }

    private Facility findFacilityById(String facilityId, List<Facility> facilityList) {
        if (facilityId == null || facilityId.isBlank() || ListUtil.isEmpty(facilityList)) {
            return null;
        } else {
            Predicate<Facility> facilityFilter = facility -> facility.getId().equalsIgnoreCase(facilityId);
            Optional<Facility> facility = facilityList.stream().filter(facilityFilter).findAny();
            return facility.orElse(null);
        }
    }

    private RequirementSummary convertRequirementToRequirementSummary(Requirement requirement, Facility facility) {
        RequirementSummary summary = new RequirementSummary();
        summary.id = requirement.getId();
        if (Boolean.TRUE.equals(requirement.isPackageInd)) {
            if (!ListUtil.isEmpty(requirement.packageChildList)) {
                summary.facilityName = requirement.packageChildList
                        .stream().map(child -> child.facilityRef.name)
                        .distinct().sorted()
                        .collect(Collectors.joining("; "));

                summary.facilityNumber = requirement.packageChildList
                        .stream().map(child -> child.facilityRef.facilityNumber)
                        .distinct().sorted()
                        .collect(Collectors.joining("; "));
            }
        } else {
            if (requirement.facilityRef != null) {
                summary.facilityName = requirement.facilityRef.name;
                summary.facilityNumber = requirement.facilityRef.facilityNumber;
            }
        }
        if (facility != null) {
            summary.facilityRpuid = facility.facilityRpuid;
        }
        if (requirement.siteRef != null && !StringUtil.isBlankOrNull(requirement.siteRef.name)) {
            summary.siteName = requirement.siteRef.name;
        }
        summary.requirementNumber = requirement.requirementNumber;
        summary.dmlssRequirementNumber = requirement.dmlssRequirementNumber;
        summary.title = requirement.title;
        summary.interimFacilityNumber = requirement.interimFacilityNumber;
        if (requirement.typeRef != null) {
            summary.requirementType = requirement.typeRef.code;
        }
        if (requirement.requirementClass != null) {
            summary.requirementClass = requirement.requirementClass.displayText;
        }
        if (requirement.codeRef != null && !StringUtil.isEmptyOrNull(requirement.codeRef.description)) {
            summary.requirementCode = requirement.codeRef.code;
        }
        summary.requester = requirement.requesterName;
        summary.requestDate = requirement.requestDate;
        summary.isPackageInd = requirement.isPackageInd;
        summary.packageRefId = requirement.packageRefId;
        if (requirement.packageRefId != null) {
            Requirement packageRequirement = this.getRequirementById(requirement.packageRefId);
            if (packageRequirement != null) {
                summary.packageNumber = packageRequirement.requirementNumber;
            }
        }
        if (requirement.priority != null) {
            summary.requirementPriority = requirement.priority.getCode();
        }
        if (requirement.criticality != null) {
            summary.criticality = requirement.criticality.displayText;
        }
        summary.recordStatus = requirement.isRecordActive;

        summary.roomIdList = new ArrayList<>();
        if (!ListUtil.isEmpty(requirement.spaceRefList)) {
            for (SpaceRef spaceRef : requirement.spaceRefList) {
                summary.roomIdList.add(spaceRef.id);
            }
        }

        summary.estimateDesignAmt = (requirement.estimateDesignAmt == null) ? new MonetaryValue() : requirement.estimateDesignAmt;
        summary.estimateWorkAmt = (requirement.estimateWorkAmt == null) ? new MonetaryValue() : requirement.estimateWorkAmt;
        summary.designFiscalYear = requirement.designFiscalYear;
        summary.programFiscalYear = requirement.programFiscalYear;
        summary.localProjectNumber = requirement.localProjectNumber;
        summary.managedByNodeRef = requirement.managedByNodeRef;

        if (requirement.getWorkflowState() != null) {
            summary.workflowCurrentStepName = requirement.getWorkflowState().currentStep.name;
            summary.workflowPreviousActionName = requirement.getWorkflowState().currentStep.previousActionName;
        }

        return summary;
    }

    private RequirementsPackage convertRequirementToRequirementsPackage(Requirement requirement, Facility facility) {
        RequirementsPackage reqPackage = new RequirementsPackage();
        reqPackage.id = requirement.getId();
        if (facility != null) {
            if (requirement.facilityRef != null) {
                reqPackage.facilityName = requirement.facilityRef.name;
                reqPackage.facilityNumber = requirement.facilityRef.facilityNumber;
            }
            reqPackage.facilityRpuid = facility.facilityRpuid;
        }
        if (requirement.siteRef != null && !StringUtil.isBlankOrNull(requirement.siteRef.name)) {
            reqPackage.siteName = requirement.siteRef.name;
        }
        reqPackage.requirementNumber = requirement.requirementNumber;
        reqPackage.title = requirement.title;
        reqPackage.interimFacilityNumber = requirement.interimFacilityNumber;
        if (requirement.typeRef != null) {
            reqPackage.requirementType = requirement.typeRef.code;
        }
        if (requirement.requirementClass != null) {
            reqPackage.requirementClass = requirement.requirementClass.displayText;
        }
        if (requirement.codeRef != null && !StringUtil.isEmptyOrNull(requirement.codeRef.description)) {
            reqPackage.requirementCode = requirement.codeRef.code;
        }
        reqPackage.requester = requirement.requesterName;
        reqPackage.requestDate = requirement.requestDate;
        reqPackage.isPackageInd = requirement.isPackageInd;
        reqPackage.packageRefId = requirement.packageRefId;
        if (requirement.packageRefId != null) {
            Requirement packageRequirement = this.getRequirementById(requirement.packageRefId);
            if (packageRequirement != null) {
                reqPackage.packageNumber = packageRequirement.requirementNumber;
            }
        }
        if (requirement.priority != null) {
            reqPackage.requirementPriority = requirement.priority.getCode();
        }
        if (requirement.criticality != null) {
            reqPackage.criticality = requirement.criticality.displayText;
        }
        reqPackage.recordStatus = requirement.isRecordActive;

        reqPackage.roomIdList = new ArrayList<>();
        if (!ListUtil.isEmpty(requirement.spaceRefList)) {
            for (SpaceRef spaceRef : requirement.spaceRefList) {
                reqPackage.roomIdList.add(spaceRef.id);
            }
        }

        reqPackage.estimateDesignAmt = (requirement.estimateDesignAmt == null) ? new MonetaryValue() : requirement.estimateDesignAmt;
        reqPackage.estimateWorkAmt = (requirement.estimateWorkAmt == null) ? new MonetaryValue() : requirement.estimateWorkAmt;
        reqPackage.designFiscalYear = requirement.designFiscalYear;
        reqPackage.programFiscalYear = requirement.programFiscalYear;
        reqPackage.localProjectNumber = requirement.localProjectNumber;
        reqPackage.managedByNodeRef = requirement.managedByNodeRef;

        return reqPackage;
    }

    public List<RequirementPrioritization> convertRequirementsToRequirementPrioritization(List<Requirement> requirements) {
        List<RequirementPrioritization> requirementPrioritization = new ArrayList<>();
        for (Requirement requirement : requirements) {
            requirementPrioritization.add(convertRequirementToRequirementPrioritization(requirement));
        }
        return requirementPrioritization;
    }

    public RequirementPrioritization convertRequirementToRequirementPrioritization(Requirement requirement) {
        RequirementPrioritization requirementPrioritization = new RequirementPrioritization();
        requirementPrioritization.id = requirement.getId();
        requirementPrioritization.programFiscalYear = requirement.programFiscalYear;
        requirementPrioritization.requirementNumber = requirement.requirementNumber;
        requirementPrioritization.title = requirement.title;
        requirementPrioritization.estimateDesignAmt = requirement.estimateDesignAmt;
        requirementPrioritization.estimateWorkAmt = requirement.estimateWorkAmt;
        requirementPrioritization.priorityList = requirement.priorityList;
        requirementPrioritization.siteRef = requirement.siteRef;
        requirementPrioritization.facilityRef = requirement.facilityRef;

        return requirementPrioritization;
    }

    public List<Requirement> getRequirementsByEquipmentId(String equipmentId) {
        return microservice.getRequirementsByEquipmentId(equipmentId);
    }

    public List<Requirement> getRequirementsByRoomId(String roomId) {
        return microservice.getRequirementsByRoomId(roomId);
    }

    public List<AssociatedRecordsWithRoom<Requirement>> getRequirementsByRoomIds(List<String> roomIds) {
        return microservice.getRequirementsByRoomIds(roomIds);
    }

    public long getRequirementCountInSpace(String spaceId, String spaceIdentifier) {
        return microservice.getRequirementCountInSpace(spaceId, spaceIdentifier);
    }

    public List<RequirementSummary> getRequirementSummariesByEquipmentId(String equipmentId) {
        List<RequirementSummary> requirementSummaries = new ArrayList<>();
        List<Requirement> requirements = getRequirementsByEquipmentId(equipmentId);

        List<Facility> facilities = null;
        if (requirements.stream().anyMatch(requirement -> requirement.facilityRef != null)) {
            facilities = facilityService.getFacilitiesByIds(requirements.stream()
                    .filter(requirement -> requirement.facilityRef != null)
                    .map(requirement -> requirement.facilityRef.getId())
                    .distinct().collect(Collectors.toList()));
        }

        for (Requirement requirement : requirements) {
            Facility facility = (requirement.facilityRef == null) ? null : findFacilityById(requirement.facilityRef.id, facilities);
            requirementSummaries.add(convertRequirementToRequirementSummary(requirement, facility));
        }

        return requirementSummaries;
    }


    public List<RequirementSummary> getRequirementSummariesByRoomId(String roomId) {
        List<RequirementSummary> requirementSummaries = new ArrayList<>();
        List<Requirement> requirements = getRequirementsByRoomId(roomId);

        List<Facility> facilities = null;
        if (requirements.stream().anyMatch(requirement -> requirement.facilityRef != null)) {
            facilities = facilityService.getFacilitiesByIds(requirements.stream()
                    .filter(requirement -> requirement.facilityRef != null)
                    .map(requirement -> requirement.facilityRef.getId())
                    .distinct().collect(Collectors.toList()));
        }

        for (Requirement requirement : requirements) {
            Facility roomFacility = (requirement.facilityRef == null) ? null : findFacilityById(requirement.facilityRef.id, facilities);
            requirementSummaries.add(convertRequirementToRequirementSummary(requirement, roomFacility));
        }

        return requirementSummaries;
    }

    public RequirementSummary getRequirementSummaryById(String id) {
        var requirement = getRequirementById(id);
        Facility facility = (requirement.facilityRef != null) ? facilityService.getFacilityById(requirement.facilityRef.id) : null;
        return this.convertRequirementToRequirementSummary(requirement, facility);
    }

    public List<DaForm4283Form> generateDaForm4283Form(List<String> requirementIds) {
        List<logicole.common.datamodels.realpropertyproject.DaForm4283Form> reportData = new ArrayList<>();
        List<Requirement> requirements = microservice.getRequirementsByIds(requirementIds);

        List<Site> sites = new ArrayList<>();
        List<Installation> installations = new ArrayList<>();

        if (requirements.stream().anyMatch(requirement -> requirement.siteRef != null)) {
            sites = installationService.getSitesByIds(requirements.stream()
                    .filter(requirement -> requirement.siteRef != null)
                    .map(requirement -> requirement.siteRef.getId())
                    .distinct().collect(Collectors.toList()));

            installations = installationService.getInstallationsBySiteIds(requirements.stream()
                    .filter(requirement -> requirement.siteRef != null)
                    .map(requirement -> requirement.siteRef.getId())
                    .distinct().collect(Collectors.toList()));
        }

        for (Requirement requirement : requirements) {
            Installation installation = null;

            if (requirement.siteRef != null) {
                var site = sites.stream().filter(site1 -> site1.getId().equalsIgnoreCase(requirement.siteRef.getId())).findFirst().orElse(null);
                if (site != null) {
                    installation = installations.stream().filter(installation1 -> installation1.getId().equalsIgnoreCase(site.installationRef.getId())).findFirst().orElse(null);
                }
            }

            var report = daForm4283FormBuilder.buildReport(requirement, installation);
            reportData.add(report);
        }

        return reportData;
    }

    public List<DdForm1391Form> generateDdForm1391Form(List<String> requirementIds) {
        List<DdForm1391Form> reportData = new ArrayList<>();
        List<Requirement> requirements = microservice.getRequirementsByIds(requirementIds);

        List<Requirement> allChildRequirements = new ArrayList<>();
        if (requirements.stream().anyMatch(requirement -> requirement.isPackageInd)) {
            allChildRequirements = microservice.getRequirementsByIds(
                    requirements.stream()
                            .filter(requirement -> requirement.isPackageInd)
                            .map(requirement -> requirement.packageChildList)
                            .flatMap(Collection::stream)
                            .map(child -> child.requirementRef.getId())
                            .distinct().collect(Collectors.toList()));
        }

        List<Facility> facilities = facilityService.getFacilitiesByIds(
                Stream.concat(requirements.stream(), allChildRequirements.stream()).collect(Collectors.toList()).stream()
                        .filter(requirement -> requirement.facilityRef != null)
                        .map(requirement -> requirement.facilityRef.getId())
                        .distinct().collect(Collectors.toList()));

        for (Requirement requirement : requirements) {
            Facility facility = null;

            if (!Boolean.TRUE.equals(requirement.isPackageInd) && requirement.facilityRef != null) {
                facility = findFacilityById(requirement.facilityRef.getId(), facilities);
            } else if (Boolean.TRUE.equals(requirement.isPackageInd) && !ListUtil.isEmpty(requirement.packageChildList) && requirement.packageChildList.get(0).facilityRef != null) {
                facility = findFacilityById(requirement.packageChildList.get(0).facilityRef.getId(), facilities);
            }

            if (facility == null && StringUtil.isEmptyOrNull(requirement.interimFacilityNumber)) {
                throw new ApplicationException("Unable to determine requirement/package facility");
            }

            Organization serviceOrg = null;
            if (facility != null) {
                 serviceOrg = getServiceOrg(facility);
            } else if (requirement.managedByNodeRef != null && !StringUtil.isEmptyOrNull(requirement.managedByNodeRef.id)) {
                serviceOrg = organizationService.getAncestorOrgOfOrgType(requirement.managedByNodeRef.id, OrganizationConstants.SERVICE_ORG_TYPE_ID);
            }

            List<Requirement> childRequirements = new ArrayList<>();
            if (Boolean.TRUE.equals(requirement.isPackageInd) && !ListUtil.isEmpty(requirement.packageChildList)) {

                childRequirements.addAll(
                        allChildRequirements.stream()
                                .filter(requirement1 -> requirement.packageChildList.stream()
                                        .anyMatch(child -> child.requirementRef.getId().equalsIgnoreCase(requirement1.getId())))
                                .collect(Collectors.toList()));

            }

            var report = ddForm1391FormBuilder.buildReport(requirement, facility, serviceOrg, childRequirements);
            reportData.add(report);
        }

        return reportData;
    }

    public Requirement createRequirementFromAsset(String assetId) {
        RequirementAssetWrapper requirementAssetWrapper = new RequirementAssetWrapper();
        Asset asset = assetService.getAssetById(assetId);
        requirementAssetWrapper.asset = asset;

        Nomenclature nomenclature = assetClassificationService.getNomenclatureById(asset.nomenclatureRef.getId());
        if (nomenclature != null) {
            requirementAssetWrapper.nomenclature = nomenclature;
        }
        requirementAssetWrapper.managedByNodeRef = facilityService.getManagedByNodeRef(asset.locationInformation.facilityRef);
        Requirement requirementAdded = microservice.createRequirementFromAsset(requirementAssetWrapper);
        return startWorkflow(requirementAdded);
    }

    public void saveWorkOrderRef(String requirementId, WorkOrderRef workOrderRef) {
    	microservice.saveWorkOrderRef(requirementId, workOrderRef);
    }

    public Requirement updateAssociatedProject(String requirementId, RealPropertyProjectRef projectRef) {
        Requirement requirement = microservice.updateAssociatedProject(requirementId, projectRef);

        // update requirement workflow
        if (requirement.projectRef == null && reqWorkflowService.isInAssignedStep(requirement)) {
            reqWorkflowService.takeAction(requirement, ERequirementWorkflowActionName.UNASSIGN_FROM_PROJECT.displayText, currentUserBT.getCurrentUser());
        } else if (requirement.projectRef != null && reqWorkflowService.isInAprovedStep(requirement)) {
            reqWorkflowService.takeAction(requirement, ERequirementWorkflowActionName.ASSIGN_TO_PROJECT.displayText, currentUserBT.getCurrentUser());
        }

        return this.getRequirementById(requirement.getId());
    }

    public void removeAssociatedProject(List<String> requirementList) {
        microservice.removeAssociatedProject(requirementList);

        // update requirement workflow
        List<Requirement> requirements = getRequirementsByIds(requirementList);
        if (!ListUtil.isEmpty(requirements)) {
            for (Requirement requirement : requirements) {
                if (requirement.projectRef == null && reqWorkflowService.isInAssignedStep(requirement)) {
                    reqWorkflowService.takeAction(requirement, ERequirementWorkflowActionName.UNASSIGN_FROM_PROJECT.displayText, currentUserBT.getCurrentUser());
                }
            }
        }
    }

    public RealPropertyProject createProjectFromRequirement(String requirementId) {
        return projectService.createProjectFromRequirement(requirementId);
    }

    public RealPropertyProject createProjectFromPackage(String packageId) {
        return projectService.createProjectFromPackage(packageId);
    }

    public long getRequirementStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return microservice.getRequirementStatusCountByFacilityId(facilityId, isActive);
    }

    public long getActiveRequirementCountByAsset(String assetId) {
        return microservice.getActiveRequirementCountByAsset(assetId);
    }

    public WorkOrder createWorkOrderFromRequirement(String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        if (requirement == null) {
            throw new ApplicationException(
                    String.format("Requirement %s not found", requirementId));
        }
        FacilityRef facilityRef = determineFacilityRefForWorkOrder(requirement);
        validateRequirementForWorkOrder(requirement, facilityRef);
        WorkOrder workOrder = workOrderService.createWorkOrderFromRequirement(requirement, facilityRef);
        saveWorkOrderRef(requirementId, workOrder.getRef());

        //update requirement workflow step
        updateRequirementWorkflowForAssociatedWorkOrder(requirementId);
        return workOrder;
    }

    public void removeAssociatedWorkOrder(@NotNull String workOrderId) {
        List<Requirement> requirements = microservice.removeAssociatedWorkOrder(workOrderId);

        // update requirement workflow
        if (!ListUtil.isEmpty(requirements)) {
            for (Requirement r : requirements) {
                updateRequirementWorkflowForAssociatedWorkOrder(r.getId());
            }
        }
    }

    private void updateRequirementWorkflowForAssociatedWorkOrder(String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);

        // update requirement workflow
        if (requirement.workOrderRef == null && reqWorkflowService.isInAssignedStep(requirement)) {
            reqWorkflowService.takeAction(requirement, ERequirementWorkflowActionName.UNASSIGN_FROM_WORKORDER.displayText, currentUserBT.getCurrentUser());
        } else if (requirement.workOrderRef != null && reqWorkflowService.isInAprovedStep(requirement)) {
            reqWorkflowService.takeAction(requirement, ERequirementWorkflowActionName.ASSIGN_TO_WORKORDER.displayText, currentUserBT.getCurrentUser());
        }
    }

    private void validateRequirementForWorkOrder(Requirement requirement, FacilityRef facilityRef) {
        if (!requirement.isRecordActive) {
            throw new ApplicationException("Cannot create a Work Order for a Requirement that is in an inactive status");
        }

        if (facilityRef == null) {
            throw new ApplicationException(
                    "Cannot create Work Order because the Requirement or Package does not have a single associated Facility");
        }

        if (requirement.workOrderRef != null && !StringUtil.isEmptyOrNull(requirement.workOrderRef.getId())) {
            throw new ApplicationException(
                    String.format("A Work Order already exists for this Requirement (Work Order %s)", requirement.workOrderRef.getId()));
        }

        if (requirement.projectRef != null && !StringUtil.isEmptyOrNull(requirement.projectRef.getId())) {
            throw new ApplicationException(
                    String.format(
                            "Cannot create a Work Order for this Requirement because a Project has already been associated (Project %s)",
                            requirement.projectRef.getId()));
        }

        if (ListUtil.isEmpty(requirement.spaceRefList) && StringUtil.isEmptyOrNull(requirement.otherLocation)) {
            throw new ApplicationException("When creating a Work Order, either a Room or Other Location is required");
        }
    }

    private FacilityRef determineFacilityRefForWorkOrder(Requirement requirement) {
        FacilityRef retVal = null;
        if (requirement.isPackageInd == null || Boolean.FALSE.equals(requirement.isPackageInd)) {
            retVal = requirement.facilityRef;
        } else {
            List<Requirement> associatedRequirements = getAllRequirementsByPackageId(requirement.getId());
            if (!ListUtil.isEmpty(associatedRequirements)) {
                retVal = getFacilityRefFromAssociatedRequirements(associatedRequirements);
            }
        }
        return retVal;
    }

    private FacilityRef getFacilityRefFromAssociatedRequirements(List<Requirement> associatedRequirements) {
        FacilityRef retVal = null;
        List<FacilityRef> facilityRefs = new ArrayList<>();
        associatedRequirements.forEach(req -> {
            if (req.facilityRef != null &&
                    !StringUtil.isEmptyOrNull(req.facilityRef.getId()) &&
                    !facilityRefs.contains(req.facilityRef)) {
                facilityRefs.add(req.facilityRef);
            }
        });
        if (facilityRefs.size() == 1) {
            retVal = facilityRefs.get(0);
        }
        return retVal;
    }

    public List<AssetSummary> getRpeAssetsByRequirementId(@NotNull String requirementId) {
        Requirement requirement = getRequirementById(requirementId);
        List<FacilityRef> facilityList = new ArrayList<>();
        if (requirement.packageChildList != null) {
            facilityList.addAll(requirement.packageChildList.stream().map(packageChild -> packageChild.facilityRef).collect(Collectors.toList()));
        }

        if (requirement.facilityRef != null) {
            if (facilityList.stream().noneMatch(facilityRef -> facilityRef.id.equals(requirement.facilityRef.getId()))) {
                facilityList.add(requirement.facilityRef);
            }
        }
        return assetService.getRpeAssetsByFacilityIds(facilityList);
    }

    public List<RoomSummary> getRoomSummariesByRequirementId(@QueryParam("requirementId") String requirementId) {
        List<FacilityRef> facilityList = getFacilityListByRequirementId(requirementId);
        return spaceManagementService.getRoomSummaryByFacilityIds(facilityList);
    }

    public List<Zone> getZonesByRequirementId(@QueryParam("requirementId") String requirementId) {
        List<FacilityRef> facilityList = getFacilityListByRequirementId(requirementId);
        List<String> facilityIds = facilityList.stream().map(FacilityRef::getId).collect(Collectors.toList());

        return spaceManagementService.getZonesByFacilityIds(facilityIds);
    }

    private List<FacilityRef> getFacilityListByRequirementId(String requirementId) {
        Requirement requirement = this.getRequirementById(requirementId);
        if (requirement == null)
            throw new ApplicationException("Cannot find requirement or package");

        List<FacilityRef> facilityList = new ArrayList<>();

        if (requirement.isPackageInd) {
            List<Facility> facilitiesInSite = facilityService.findBySiteId(requirement.siteRef.id);
            facilityList = facilitiesInSite.stream().map(Facility::getRef).collect(Collectors.toList());
        } else {
            if (requirement.facilityRef != null && !StringUtil.isEmptyOrNull(requirement.facilityRef.id))
                facilityList.add(requirement.facilityRef);
        }

        if (ListUtil.isEmpty(facilityList))
            throw new ApplicationException("Cannot find facility information for this requirement or package");

        return facilityList;
    }

    public Section getSectionById(String sectionId) {
        return sectionService.getSectionById(sectionId);
    }

    public List<Section> getSectionsByIds(List<SectionRef> sectionRefList) {
        return sectionService.getSectionsByIds(sectionRefList);
    }

    public List<SectionSummary> getSectionSummariesByFacilityIds(List<String> facilityIds) {
        return sectionService.getSectionSummariesByFacilityIds(facilityIds, "ACTIVE");
    }

    public List<Requirement> getRequirementsBySectionId(String sectionId) {
        return getRequirementsBySectionId(sectionId, true);
    }

    public List<Requirement> getRequirementsBySectionId(String sectionId, Boolean isActive) {
        return microservice.getRequirementsBySectionId(sectionId, isActive);
    }

    public List<Journal> getRequirementJournals(String requirementId) {
        return microservice.getRequirementJournals(requirementId);
    }

    public Requirement saveRequirementJournal(String requirementId, Journal journal) {
        return microservice.saveRequirementJournal(requirementId, journal);
    }

    public Requirement deleteRequirementJournal(String requirementId, String journalId) {
        return microservice.deleteRequirementJournal(requirementId, journalId);
    }

    public BulkUpdateResult bulkUpdateRequirementsActive(List<String> ids, boolean isActive, boolean cascade) {
        BulkUpdateResult result = new BulkUpdateResult();

        cascade = true; // we always do the cascade if requirement belongs to package
        BulkUpdateResult dbResult = microservice.bulkUpdateRequirementsActive(isActive, cascade, ids);
        result.succeedItems.addAll(dbResult.succeedItems);
        result.failedItems.addAll(dbResult.failedItems);

        return result;
    }

    public Requirement updateRequirementActive(String id, boolean isActive, boolean cascade) {
        // TBD - Do server side validations here
        Requirement requirement = getRequirementById(id);
        if (!isActive) {
            if (requirement.workflowState != null) {
                if (!requirement.workflowState.currentStep.name.equals(ERequirementWorkflowStepName.CLOSED.displayText)) {
                    throw new ApplicationException(REQUIREMENT_CLOSED_MSG);
                }
                if (requirement.packageRefId != null) {
                    throw new ApplicationException(REQUIREMENT_RECORD_STATUS_MSG);
                }
            } else {
                throw new ApplicationException("Failed to find Workflow State. Add Workflow to Requirement.");
            }
        }
        cascade = true; // we always do the cascade when setting package to active or inactive
        return microservice.updateRequirementActive(id, isActive, cascade);
    }

    public long updateRequirementsActiveByFacilityIds(List<String> facilityIds) {
        return microservice.updateRequirementsActiveByFacilityIds(facilityIds);
    }

    public List<RequirementComment> addComment(String requirementId, RequirementComment comment) {
        return microservice.addComment(requirementId, comment);
    }

    public List<RequirementComment> saveComment(String requirementId, RequirementComment comment) {
        return microservice.saveComment(requirementId, comment);
    }

    public List<RequirementComment> removeComment(String requirementId, RequirementComment comment) {
        return microservice.removeComment(requirementId, comment);
    }

    public Requirement convertWorkOrderToRequirement(WorkOrder workOrder) {
        Facility facility = facilityService.getFacilityById(workOrder.facilityRef.id);
        workOrder.facilityTypeRef = facility.facilityTypeRef;
        Requirement requirement = microservice.convertWorkOrderToRequirement(workOrder);
        return startWorkflow(requirement, ERequirementWorkflowActionName.CREATE_FROM_WORKORDER.displayText);
    }
    
    public Requirement unlinkWorkOrderToRequirement(String requirementId, String workOrderId) {
    	if (StringUtil.isEmptyOrNull(requirementId)) {
            throw new ApplicationException("Requirement is not specified");
    	}
    	
    	if (StringUtil.isEmptyOrNull(workOrderId)) {
            throw new ApplicationException("work Order is not specified");
    	}
    	
    	microservice.saveWorkOrderRef(requirementId, null);
        return takeWorkflowAction(requirementId, ERequirementWorkflowActionName.UNLINK_FROM_WORKORDER.displayText);
    }

    public Requirement getRequirementFromWorkOrderId(String workOrderId) {
        return microservice.getRequirementFromWorkOrderId(workOrderId);
    }

    public RequirementDashboardInfo getRequirementDashboardStats() {
        return microservice.getRequirementDashboardStats(currentUserBT.getCurrentUser().profile.currentNodeRef.id,
                facilityService.getUserFacilityIdList("ACTIVE"));
    }

    public List<RequirementJournalActionInfo> getRequirementsByJournalActionInfo() {
        return microservice.getRequirementsByJournalActionInfo(facilityService.getUserFacilityIdList("ACTIVE"));
    }

    public List<RequirementRequestActionInfo> getRequirementsByRequestActionInfo() {
        List<RequirementRequestActionInfo> requirementRequestActionInfo = microservice.getRequirementsByRequestActionInfo(currentUserBT.getCurrentUser().profile);
        for (RequirementRequestActionInfo requirement : requirementRequestActionInfo) {
            if (requirement.workflowState.workflowStepHistories != null && requirement.workflowState.workflowStepHistories.size() > 0) {
                requirement.currentStatus = requirement.workflowState.workflowStepHistories.get(requirement.workflowState.workflowStepHistories.size() - 1).message;
            }
        }
        return requirementRequestActionInfo;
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

    public long getOpenRequirementCountByFacilityId(String facilityId) {
        return microservice.getOpenRequirementCountByFacilityId(facilityId);
    }

    public Requirement addLegacyWorkflowHistory(String requirementId,
                                                RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        return microservice.addLegacyWorkflowHistory(requirementId, legacyWorkflowHistory);
    }

    public Requirement addReplaceLegacyWorkflowHistories(String requirementId,
                                                         List<RequirementLegacyWorkflowHistory> legacyWorkflowHistories) {
        return microservice.addReplaceLegacyWorkflowHistories(requirementId, legacyWorkflowHistories);
    }

    public Requirement removeLegacyWorkflowHistory(String requirementId,
                                                   RequirementLegacyWorkflowHistory legacyWorkflowHistory) {
        return microservice.removeLegacyWorkflowHistory(requirementId, legacyWorkflowHistory);
    }

    public Requirement removeAllLegacyWorkflowHistories(String requirementId) {
        return microservice.removeAllLegacyWorkflowHistories(requirementId);
    }

    public Requirement buildWorkflowFromLegacyWorkflowHistories(String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);

        if (ListUtil.isEmpty(requirement.legacyWorkflowHistories)) {
            throw new ApplicationException(
                    String.format("Could not find any Legacy Workflow Histories for Requirement %s", requirementId));
        }

        buildWorkflowFromLegacyWorkflowHistories(requirement);
        return microservice.getRequirementById(requirement.getId());
    }

    private void buildWorkflowFromLegacyWorkflowHistories(Requirement requirement) {
        List<RequirementLegacyWorkflowHistory> histories = requirement.legacyWorkflowHistories;
    	Collections.sort(histories);

        RequirementLegacyWorkflowHistory latestHistory = histories.get(histories.size() - 1);
        String latestLegacyStatus = legacyWorkflowHistoryUtil.getHistoryStatus(latestHistory);
        ERequirementWorkflowStepName currentWorkflowStep
                = legacyWorkflowHistoryUtil.getCurrentWorkflowStateFromHistory(latestHistory);

        try {
            buildWorkflowFromLegacy(requirement, latestLegacyStatus, currentWorkflowStep);
        } catch (Exception e) { // Must be Exception; ApplicationException doesn't bubble up properly from workflow code
            // Perform one retry in case exception was due to DB replica set sync issue
            buildWorkflowFromLegacy(requirement, latestLegacyStatus, currentWorkflowStep);
        }
    }

    private void buildWorkflowFromLegacy(Requirement requirement,
                                         String latestLegacyStatus,
                                         ERequirementWorkflowStepName currentWorkflowStep) {
        switch (currentWorkflowStep) {
            case CREATION:
                startWorkflowForLegacyRequirement(requirement.getId());
                break;
            case SITE:
                startWorkflowForLegacyRequirement(requirement.getId());
                submitWorkflowForLegacyRequirement(requirement.getId());
                break;
            case APPROVED:
                startWorkflowForLegacyRequirement(requirement.getId());
                submitWorkflowForLegacyRequirement(requirement.getId());
                approveWorkflowForLegacyRequirement(requirement.getId());
                break;
            case ASSIGNED:
                startWorkflowForLegacyRequirement(requirement.getId());
                submitWorkflowForLegacyRequirement(requirement.getId());
                approveWorkflowForLegacyRequirement(requirement.getId());
                assignWorkflowForLegacyRequirement(requirement.getId(), latestLegacyStatus);
                break;
            case CLOSED:
                if (legacyWorkflowHistoryUtil.legacyRequirementWasCancelled(requirement.legacyWorkflowHistories, latestLegacyStatus) ||
                        !legacyWorkflowHistoryUtil.legacyRequirementAssocWithWorkRequestOrProjectOrPackage(requirement.legacyWorkflowHistories)) {
                    startWorkflowForLegacyRequirement(requirement.getId());
                    cancelWorkflowForLegacyRequirement(requirement.getId());
                } else {
                    startWorkflowForLegacyRequirement(requirement.getId());
                    submitWorkflowForLegacyRequirement(requirement.getId());
                    approveWorkflowForLegacyRequirement(requirement.getId());
                    assignAndCloseWorkflowForLegacyRequirement(requirement.getId());
                }
                break;
            default:
                throw new ApplicationException(String.format(
                        "Unable to build Workflow (could not map Legacy Workflow History for Requirement %s)", requirement.getId()));
        }
    }

    private void startWorkflowForLegacyRequirement(String requirementId) {
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        requirement.requirementWorkflowProcess = null;
        requirement.workflowState = null;
        startWorkflow(requirement);
    }

    private void submitWorkflowForLegacyRequirement(String requirementId) {
        // legacyWorkflowSyncSleep();  // Uncomment if needed
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        submitWorkflow(requirement.getId());
    }

    private void approveWorkflowForLegacyRequirement(String requirementId) {
        // legacyWorkflowSyncSleep();  // Uncomment if needed
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);
        approveWorkflow(requirement.getId());
    }

    private void assignWorkflowForLegacyRequirement(String requirementId, String latestLegacyStatus) {
        // legacyWorkflowSyncSleep();  // Uncomment if needed
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);

        if (latestLegacyStatus.equals(RequirementLegacyWorkflowHistoryUtil.LEGACY_STATUS_ASSIGNED_TO_WORK_REQUEST) ||
                latestLegacyStatus.equals(RequirementLegacyWorkflowHistoryUtil.LEGACY_STATUS_ASSIGNED_TO_WR)) {
            reqWorkflowService.takeAction(
                    requirement, ERequirementWorkflowActionName.ASSIGN_TO_WORKORDER.displayText, currentUserBT.getCurrentUser());
        } else if (latestLegacyStatus.equals(RequirementLegacyWorkflowHistoryUtil.LEGACY_STATUS_ASSIGNED_TO_PROJECT)) {
            reqWorkflowService.takeAction(
                    requirement, ERequirementWorkflowActionName.ASSIGN_TO_PROJECT.displayText, currentUserBT.getCurrentUser());
        } else {
            throw new ApplicationException(String.format(
                    "Unable to determine source of Legacy Requirement Assignment for Requirement %s", requirement.getId()));
        }
    }

    private void cancelWorkflowForLegacyRequirement(String requirementId) {
        // legacyWorkflowSyncSleep();  // Uncomment if needed
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);

        RequirementWorkflowActionInput actionInput = new RequirementWorkflowActionInput();
        actionInput.requirementId = requirementId;
        actionInput.action = ERequirementWorkflowActionName.CANCEL;
        actionInput.comments = "Legacy Requirement Cancelled";

        cancelWorkflow(actionInput);
    }

    private void assignAndCloseWorkflowForLegacyRequirement(String requirementId) {
        // legacyWorkflowSyncSleep();  // Uncomment if needed
        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);

        ERequirementWorkflowActionName assignAction;
        ERequirementWorkflowActionName closeAction;

        if (legacyWorkflowHistoryUtil.legacyRequirementAssociatedWithWorkRequest(requirement.legacyWorkflowHistories)) {
            assignAction = ERequirementWorkflowActionName.ASSIGN_TO_WORKORDER;
            closeAction = ERequirementWorkflowActionName.CLOSED_BY_WORKORDER;
        } else if (legacyWorkflowHistoryUtil.legacyRequirementAssociatedWithProject(requirement.legacyWorkflowHistories)) {
            assignAction = ERequirementWorkflowActionName.ASSIGN_TO_PROJECT;
            closeAction = ERequirementWorkflowActionName.CLOSED_BY_PROJECT;
        } else if (legacyWorkflowHistoryUtil.legacyRequirementAssociatedWithPackage(requirement.legacyWorkflowHistories)) {
            assignAction = ERequirementWorkflowActionName.ASSIGN_TO_PACKAGE;
            closeAction = ERequirementWorkflowActionName.CLOSED_BY_PACKAGE;
        } else {
            throw new ApplicationException(String.format(
                    "Unable to determine source of Legacy Requirement Closure for Requirement %s", requirement.getId()));
        }

        // Perform Assignment Step
        requirement = microservice.getRequirementById(requirement.getId());
        validateRequirement(requirement);
        reqWorkflowService.takeAction(requirement, assignAction.displayText, currentUserBT.getCurrentUser());

        // Re-query DB and perform Close Step
        // legacyWorkflowSyncSleep();  // Uncomment if needed
        requirement = microservice.getRequirementById(requirement.getId());
        validateRequirement(requirement);
        closeWorkflow(requirement.getId(), closeAction, false);
    }

    private void legacyWorkflowSyncSleep() {
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
        }
    }

    public List<String> getDocumentTypes() {
        return facilityService.getDocumentTypes();
    }
    
    public List<RealPropertyFundingNodeSummary> getProjectFundingNodeSummaries(String organizationNodeId, String fiscalYear) {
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
 
    public List<RealPropertyFundingNodeSummary> getExpenseFundingNodeSummaries(String projectFundingNodeId, String fiscalYear) {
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
    
    public Requirement saveRequestFunds(@NotNull String requirementId, List<RealPropertyProjectFund> requestFundList) {
    	if ( !ListUtil.isEmpty(requestFundList)) {
    		for(RealPropertyProjectFund rqFund : requestFundList ) {
    			if ( rqFund != null ) {
    				workOrderService.populateRealPropertyFunding(rqFund.funding);
    			}
    		}
    	}
    	return microservice.saveRequestFunds(requirementId, requestFundList);
    }
    
    public Requirement saveProgrammedFunds(@NotNull String requirementId, List<RealPropertyProjectFund> programmedFundList) {
    	Requirement requirement =  microservice.getRequirementById(requirementId);
    	if ( requirement ==  null ) {
    		 throw new ApplicationException(String.format(
                      "Unable to find Requirement %s", requirementId)); 
    	}
    		
    	if ( !ListUtil.isEmpty(programmedFundList)) {
    		for(RealPropertyProjectFund rqFund : programmedFundList ) {
    			if ( rqFund != null ) {
    				workOrderService.populateRealPropertyFunding(rqFund.funding);
    			}
    		}
    	}
    	
    	List<RealPropertyProjectFund> previousProgrammedFundList = requirement.programmedFundList;
    	requirement = microservice.saveProgrammedFunds(requirementId, programmedFundList);
    	processReqFinanceRequest(requirement, previousProgrammedFundList, RPRequirementBusinessEvent.ACTION_PROGRAMMED_FUND_UPDATE);
    	
    	return requirement;
    }
    
    public void processReqFinanceRequest(Requirement requirement, List<RealPropertyProjectFund> previousProgrammedFundList, String eventAction) {
    	List<RealPropertyProjectFund> currentProgrammedFundList = requirement.programmedFundList;
    	List<RPPlanFinanceRequestFundInfo> increasedFundList = new ArrayList<>();
    	List<RPPlanFinanceRequestFundInfo> decreasedFundList = new ArrayList<>();

    	List<CommonFinanceRequest>  financeRequestList = new ArrayList<>();

    	EBusinessEventType eventType = null;

		MonetaryValue deltaValue;

    	if ( !ListUtil.isEmpty(currentProgrammedFundList) ) {
    		if ( ListUtil.isEmpty(previousProgrammedFundList) ) {
                increasedFundList.addAll(currentProgrammedFundList.stream().map(fund -> new RPPlanFinanceRequestFundInfo(fund, fund.amount, true, RPRequirementBusinessEvent.ACTION_PROGRAMMED_FUND_ADD) ).collect(Collectors.toList()));
            }
    		else {
    			for( RealPropertyProjectFund fund : currentProgrammedFundList ) {
    				RealPropertyProjectFund oldFund = findSameFund(fund, previousProgrammedFundList);
                    if (fund.amount == null ){
                        fund.amount = MonetaryValue.ZERO;
                    }
    				if ( oldFund == null ) {
    					increasedFundList.add(new RPPlanFinanceRequestFundInfo(fund, fund.amount, true, RPRequirementBusinessEvent.ACTION_PROGRAMMED_FUND_ADD));

                    } else if (fund.amount.compareTo(oldFund.amount) != 0 ) {
                        if ( fund.amount.compareTo(oldFund.amount) > 0 ) {
    	    				deltaValue = fund.amount.subtract(oldFund.amount);
    	    	    		increasedFundList.add(new RPPlanFinanceRequestFundInfo(fund, deltaValue, true, RPRequirementBusinessEvent.ACTION_PROGRAMMED_FUND_UPDATE));
    	    			} else {
    	    				deltaValue = oldFund.amount.subtract(fund.amount);
    	    	    		decreasedFundList.add(new RPPlanFinanceRequestFundInfo(fund, deltaValue, false, RPRequirementBusinessEvent.ACTION_PROGRAMMED_FUND_UPDATE));
    	    			}
    				}
    			}

    			for( RealPropertyProjectFund fund : previousProgrammedFundList ) {
    				RealPropertyProjectFund currentFund = findSameFund(fund, currentProgrammedFundList);
    				if ( currentFund == null ) {
    					decreasedFundList.add(new RPPlanFinanceRequestFundInfo(fund, fund.amount, false, RPRequirementBusinessEvent.ACTION_PROGRAMMED_FUND_REMOVE));
                    }
                }
    		}
    	} else {
    		if ( !ListUtil.isEmpty(previousProgrammedFundList) ) {
    			decreasedFundList.addAll(previousProgrammedFundList.stream().map(fund -> new RPPlanFinanceRequestFundInfo(fund, fund.amount, false, RPRequirementBusinessEvent.ACTION_PROGRAMMED_FUND_REMOVE) ).collect(Collectors.toList()));
    		}
    	}

    	if ( !ListUtil.isEmpty(decreasedFundList)) {
    		eventType = EBusinessEventType.FM_RECEIVE_FUNDS_DECREASE;
			CommonFinanceRequest financeRequest = createFinanceRequest(requirement, eventType, decreasedFundList);
			if ( financeRequest != null ) {
				financeRequestList.add(financeRequest);
			}
    	}
    	
    	if ( !ListUtil.isEmpty(increasedFundList)) {
    		eventType = EBusinessEventType.FM_RECEIVE_FUNDS_INCREASE;
			CommonFinanceRequest financeRequest = createFinanceRequest(requirement, eventType, increasedFundList);
			if ( financeRequest != null ) {
				financeRequestList.add(financeRequest);
			}
    	}
 
    	for( CommonFinanceRequest financeRequest : financeRequestList ) {
    		financeProcessingService.processFinanceRequest(financeRequest);
    	}
    	
    	// record business event history
    	recordBusinessEvents(requirement, increasedFundList, decreasedFundList);
    }


    private void recordBusinessEvents(Requirement requirement, List<RPPlanFinanceRequestFundInfo> increasedFundList, List<RPPlanFinanceRequestFundInfo> decreasedFundList) {
    	EBusinessEventType eventType = null;

    	if ( requirement.facilityRef == null && requirement.isPackageInd && !ListUtil.isEmpty(requirement.packageChildList)) {
    		requirement.facilityRef = requirement.packageChildList.get(0).facilityRef;
    	}

    	if ( !ListUtil.isEmpty(decreasedFundList)) {
    		eventType = EBusinessEventType.FM_RECEIVE_FUNDS_DECREASE;
    		recordBusinessEvent(requirement, decreasedFundList,  eventType);
    	}
    	
    	if ( !ListUtil.isEmpty(increasedFundList)) {
    		eventType = EBusinessEventType.FM_RECEIVE_FUNDS_INCREASE;
        	recordBusinessEvent(requirement, increasedFundList,  eventType);
    	}
    }
    
    private void recordBusinessEvent(Requirement requirement, List<RPPlanFinanceRequestFundInfo> fundList, EBusinessEventType eventType) {
    	String requirementId = requirement.getId();
    	RequirementRef requirementRef = (RequirementRef)requirement.getRef();

    	for (RPPlanFinanceRequestFundInfo fundInfo : fundList  ) {
			RPRequirementBusinessEvent event = new RPRequirementBusinessEvent();
			event.action = fundInfo.action;
			event.requirementRef = requirementRef;
			event.realPropertyProjectFund = fundInfo.fund;
			event.transactionalAmount = fundInfo.transactionalAmount;
			
			event.rqSiteRef = requirement.siteRef;
			event.rqFacilityRef = requirement.facilityRef;
			event.rqProgramFiscalYear = requirement.programFiscalYear;
			event.rqTypeRef = requirement.typeRef;
			if (requirement.workflowState != null && requirement.workflowState.currentStep != null
					&& !StringUtil.isEmptyOrNull(requirement.workflowState.currentStep.name)) {
				event.rqWorkflowStepName = requirement.workflowState.currentStep.name;
			}
			microservice.saveFundUpdateBusinessEvent(requirementId, eventType.name(), event);
		}
    }

    private RealPropertyProjectFund findSameFund(RealPropertyProjectFund fund, List<RealPropertyProjectFund> fundList) {
    	if ( ListUtil.isEmpty( fundList) || fund == null || fund.funding == null ) {
    		return null;
    	}

    	return fundList.stream()
    			.filter(oneFund -> oneFund.funding != null
    			&& oneFund.fiscalYear.equals(fund.fiscalYear)
    			&& oneFund.contractType.equals(fund.contractType)
    			&& oneFund.funding.projectFundingNodeRef.equals(fund.funding.projectFundingNodeRef)
    			&& oneFund.funding.expenseFundingNodeRef.equals(fund.funding.expenseFundingNodeRef)
    			&& oneFund.funding.commodityCodeRef.equals(fund.funding.commodityCodeRef))
    			.findFirst().orElse(null);
    }

    private CommonFinanceRequest createFinanceRequest(Requirement requirement, EBusinessEventType eventType, List<RPPlanFinanceRequestFundInfo> fundList) {
    	if ( requirement == null || StringUtil.isEmptyOrNull(requirement.getId()) || ListUtil.isEmpty(fundList) ) {
    		return null;
    	}

    	//Building the finance request
    	CommonFinanceRequest financeRequest = new CommonFinanceRequest();
    	financeRequest.eventType = eventType;
    	financeRequest.sourceType = "N/A"; // TODO: from FinanceDecision.financeDecisionCriteria.sourceType
    	financeRequest.requestingOrg = requirement.managedByNodeRef;
    	financeRequest.financialSystem = null;
    	
    	financeRequest.requestGroups = new ArrayList<>();

    	for ( RPPlanFinanceRequestFundInfo fundInfo : fundList ) {
    		if ( fundInfo.fund.funding != null && fundInfo.fund.funding.expenseFundingNodeRef != null ) {
        		financeRequest.requestGroups.add(createRequestGroup(requirement, fundInfo.fund, fundInfo.transactionalAmount));
    		}
    	}
    	
    	return financeRequest;
    }

    private RequestGroup createRequestGroup(Requirement requirement, RealPropertyProjectFund rpFunding,  MonetaryValue amount) {
    	RequestGroup requestGroup = new RequestGroup();
    	requestGroup.fundingNodeRef = rpFunding.funding.expenseFundingNodeRef; 
    	requestGroup.currentNodeRef = requirement.managedByNodeRef;
    	requestGroup.buyerRef = null;
    	requestGroup.orderInformationRef = null;
    	requestGroup.purchaseCardRef = null;
    	requestGroup.throwExceptionOnError = true;
        requestGroup.overrideFundsAvailabilityCheck = true;
        
    	requestGroup.items = new ArrayList<>();
    	FinanceItem financeItem = new FinanceItem();
    	financeItem.quantity = 1;
    	financeItem.amount = amount;
    	financeItem.documentNumber = requirement.requirementNumber;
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
        fmFinanceItem.projectNumber = "";
        fmFinanceItem.workRequirementNumber = requirement.requirementNumber;
        fmFinanceItem.contractNumber = "";
        financeItem.fmFinanceItem = fmFinanceItem;

        requestGroup.items.add(financeItem);


    
    	return requestGroup;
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
    
    public Requirement fundsRequestedWorkflow(@NotNull String requirementId, List<RealPropertyProjectFund> requestFundList) {
    	Requirement requirement = microservice.getRequirementById(requirementId);
    	validateRequirement(requirement);
    	validateWorkflowState(requirement.workflowState);

    	if ( !ListUtil.isEmpty(requestFundList)) {
    		for(RealPropertyProjectFund rqFund : requestFundList ) {
    			if ( rqFund != null ) {
    				workOrderService.populateRealPropertyFunding(rqFund.funding);
    			}
    		}

    		if ( !ListUtil.isEmpty(requirement.requestFundList) ) {
    			requirement.requestFundList.addAll(requestFundList);
    			requestFundList = requirement.requestFundList;
    		}
    		requirement = microservice.saveRequestFunds(requirementId, requestFundList);
    	}
        
        return takeWorkflowAction(requirement, ERequirementWorkflowActionName.FUNDS_REQUESTED.displayText);
    }
    
    
    public Requirement fundsProgrammedWorkflow(@NotNull String requirementId, List<RealPropertyProjectFund> programmedFundList) {
    	Requirement requirement = microservice.getRequirementById(requirementId);
    	validateRequirement(requirement);
    	validateWorkflowState(requirement.workflowState);

    	if ( !ListUtil.isEmpty(programmedFundList)) {
    		for(RealPropertyProjectFund rqFund : programmedFundList ) {
    			if ( rqFund != null ) {
    				workOrderService.populateRealPropertyFunding(rqFund.funding);
    			}
    		}

    		if ( !ListUtil.isEmpty(requirement.programmedFundList) ) {
    			requirement.programmedFundList.addAll(programmedFundList);
    			programmedFundList = requirement.programmedFundList;
    		}
    		requirement = saveProgrammedFunds(requirementId, programmedFundList);
    	}
        
        return takeWorkflowAction(requirement, ERequirementWorkflowActionName.FUNDS_PROGRAMMED.displayText);
    }
    
    public List<String> getFiscalYearsForProgrammedFunds(@NotNull String requirementId, String contractType) {
    	Requirement requirement = microservice.getRequirementById(requirementId);
    	validateRequirement(requirement);
    	
    	List<String> fiscalYears = new ArrayList<>();
    	if(!ListUtil.isEmpty(requirement.requestFundList)) {
			fiscalYears = requirement.requestFundList.stream()
					.filter(rqFund -> !StringUtil.isEmptyOrNull(rqFund.fiscalYear)
							&& ( StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText)))
					.map(rqFund -> rqFund.fiscalYear)
					.distinct().collect(Collectors.toList());
    	}
    	
    	return fiscalYears;
    }
    
    public List<RealPropertyFundingNodeSummary> getProjectCentersForProgrammedFunds(@NotNull String requirementId, @NotNull String fiscalYear, String contractType) {
    	Requirement requirement = microservice.getRequirementById(requirementId);
    	validateRequirement(requirement);
    	
    	List<RealPropertyFundingNodeSummary> projectNodeSummaries = new ArrayList<>();
        projectNodeSummaries = requirement.requestFundList.stream()
                .filter(rqFund -> (StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText)) && fiscalYear.equals(rqFund.fiscalYear))
                .map(rqFund -> new RealPropertyFundingNodeSummary(rqFund.funding.projectFundingNodeRef))
                .distinct()
                .collect(Collectors.toList());

        if (CollectionUtils.isNotEmpty(projectNodeSummaries)) {
            List<ProcessingBalance> balances = requirement.requestFundList.stream()
                    .map(fund -> financeAdminService.getFundingNodeById(fund.funding.projectFundingNodeRef.getId()))
                    .collect(Collectors.toList());

            projectNodeSummaries.forEach(node -> balances.stream()
                    .filter(eBalance -> node.id.equals(eBalance.fundingNode.getId()))
                    .findFirst()
                    .ifPresentOrElse(
                            balance -> node.status = balance.fundingNode.status,
                            () -> node.status = EFundingStatus.ACTIVE));

        }
    	return projectNodeSummaries;
    }
    
    public List<RealPropertyFundingNodeSummary> getExpenseCentersForProgrammedFunds(@NotNull String requirementId,  @NotNull String fiscalYear, @NotNull String projectFundingNodeId, String contractType) {
    	Requirement requirement = microservice.getRequirementById(requirementId);
    	validateRequirement(requirement);
    	
		List<RealPropertyFundingNodeSummary> expenseNodeSummaries = new ArrayList<>();
		if(!ListUtil.isEmpty(requirement.requestFundList)) {
			expenseNodeSummaries = requirement.requestFundList.stream()
					.filter(rqFund -> ( StringUtil.isEmptyOrNull(contractType) || contractType.equals(rqFund.contractType.displayText))
							&& fiscalYear.equals(rqFund.fiscalYear)
							&& projectFundingNodeId.equals(rqFund.funding.projectFundingNodeRef.id))
					.map(rqFund -> new RealPropertyFundingNodeSummary(rqFund.funding.expenseFundingNodeRef)).distinct()
					.collect(Collectors.toList());

            if (CollectionUtils.isNotEmpty(expenseNodeSummaries)) {
                List<ProcessingBalance> balances = requirement.requestFundList.stream()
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
    
    public List<CommodityCodeRef> getCommodityCodesForProgrammedFunds(@NotNull String requirementId,  @NotNull String fiscalYear, @NotNull String projectFundingNodeId, @NotNull String expenseFundingNodeId, String contractType) {
    	Requirement requirement = microservice.getRequirementById(requirementId);
    	validateRequirement(requirement);
    	
		List<CommodityCodeRef> commodityCodeRefs = new ArrayList<>();
		if(!ListUtil.isEmpty(requirement.requestFundList)) {
			commodityCodeRefs = requirement.requestFundList.stream()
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
			@NotNull String requirementId,
			@NotNull String fiscalYear,
			@NotNull String projectFundingNodeId,
			@NotNull String expenseFundingNodeId,
			@NotNull String commodityCodeId,
			String contractType ) {
    	Requirement requirement = microservice.getRequirementById(requirementId);
    	validateRequirement(requirement);
    	
    	List<OrganizationCodeRef> organizationCodeRefs = new ArrayList<>();
    	if(!ListUtil.isEmpty(requirement.requestFundList)) {
    		organizationCodeRefs = requirement.requestFundList.stream()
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
    public List<RealPropertyFundingNodeSummary> getProjectFundingNodeStatuses(@NotNull String requirementId, @NotNull String fundType) {

        // TODO: This method is very inefficient in the way it gets finance data. It should be re-worked in coordination with the finance team.

        Requirement requirement = microservice.getRequirementById(requirementId);
        validateRequirement(requirement);

        List<RealPropertyProjectFund> fundList = new ArrayList<>();

        if ("requested".equals(fundType) && !ListUtil.isEmpty(requirement.requestFundList)) {
            fundList.addAll(requirement.requestFundList);
        } else if ("programmed".equals(fundType) && !ListUtil.isEmpty(requirement.programmedFundList)) {
            fundList.addAll(requirement.programmedFundList);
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

}
