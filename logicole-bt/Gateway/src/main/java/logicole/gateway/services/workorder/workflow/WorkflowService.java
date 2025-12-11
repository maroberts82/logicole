package logicole.gateway.services.workorder.workflow;

import logicole.apis.workorder.IWorkOrderWorkflowMicroserviceApi;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.workflow.IWorkflowItem;
import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowDefinition;
import logicole.common.datamodels.workflow.WorkflowDefinitionRef;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.datamodels.workflow.WorkflowStepDefinition;
import logicole.common.datamodels.workflow.WorkflowStepSummary;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.EWorkflowName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.util.CdiUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.RequestWorkflowData;
import logicole.gateway.common.workflow.BaseWorkflowService;
import logicole.gateway.common.workflow.IWorkflowProcessor;
import logicole.gateway.common.workflow.IWorkflowStepActionOverride;
import logicole.gateway.common.workflow.IWorkflowValidator;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class WorkflowService extends BaseWorkflowService<WorkOrder, IWorkOrderWorkflowMicroserviceApi> {

    @Inject
    private RequestData requestData;
    @Inject
    private CdiUtil cdiUtil;
    @Inject
    private ListUtil listUtil;

    public WorkOrder startScheduled(WorkOrder workOrder, OrganizationRef orgRef) {
        this.startAction(workOrder, EWorkflowName.STANDARD_WORK_ORDER.displayText, orgRef);
        return workOrder;
    }

    public WorkOrder openScheduled(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.OPEN.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder startUnscheduled(WorkOrder workOrder, OrganizationRef orgRef) {
        this.startAction(workOrder, EWorkflowName.STANDARD_WORK_ORDER.displayText, 1, orgRef);
        return workOrder;
    }

    public WorkflowDefinition getWorkflowByName(String name) {
        return microservice.findCurrentWorkflowByName(name);
    }

    public WorkOrder sendForReview(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.SEND_FOR_REVIEW.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder complete(WorkOrder workOrder,
                              CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.COMPLETE.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder cancel(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.CANCEL.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder accept(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.ACCEPT.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder assign(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.ASSIGN.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder sendForApproval(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.SEND_FOR_APPROVAL.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder approve(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.APPROVE.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder sendForFundsApproval(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.SEND_FOR_FUNDS_APPROVAL.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder fundsApproved(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.FUNDS_APPROVED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder sendForValidation(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.SEND_FOR_VALIDATION.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder validated(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.VALIDATED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder defer(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.DEFER.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder unDefer(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.UNDEFER.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder convertToRequirement(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.CONVERT_TO_REQUIREMENT.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder assignToProject(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.ASSIGN_TO_PROJECT.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder reject(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.REJECT.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setAwaitingParts(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.AWAITING_PARTS.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setPartsReceived(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.PARTS_RECEIVED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setPartsCancelled(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.PARTS_CANCELLED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder passQualityControl(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.QUALITY_CONTROL_PASS.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder failQualityControl(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.QUALITY_CONTROL_FAIL.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder markQualityControlAsNotPerformed(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.QUALITY_CONTROL_NOT_PERFORMED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder markQualityControlAsNotRequired(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.QUALITY_CONTROL_NOT_REQUIRED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder passQualityAssurance(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.QUALITY_ASSURANCE_PASS.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder failQualityAssurance(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.QUALITY_ASSURANCE_FAIL.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder markQualityAssuranceAsNotPerformed(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.QUALITY_ASSURANCE_NOT_PERFORMED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder markQualityAssuranceAsNotRequired(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.QUALITY_ASSURANCE_NOT_REQUIRED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder elevatePriority(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.ELEVATE_PRIORITY.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder downgradePriority(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.DOWNGRADE_PRIORITY.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setPreventativeMaintenanceDeferred(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.PREVENTATIVE_MAINTENANCE_DEFERRED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setUnableToLocate(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.UNABLE_TO_LOCATE.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setSendToWorkControl(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.SEND_TO_WORK_CONTROL.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setSendForScheduling(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.SEND_FOR_SCHEDULING.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setSendForServiceOrder(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.SEND_FOR_SERVICE_ORDER.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setSendForContractAgencyApproval(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.SEND_FOR_CONTRACT_AGENCY_APPROVAL.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setNoticeToProceed(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.NOTICE_TO_PROCEED.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setRework(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.REWORK.displayText, currentUser);
        return workOrder;
    }

    @Override
    public List<WorkflowStepSummary> buildWorkflowStepSummary(IWorkflowItem workflowItem) {
        List<WorkflowStepSummary> summaryList = super.buildWorkflowStepSummary(workflowItem);
        WorkOrder workOrder = (WorkOrder) workflowItem;
        if (!ListUtil.isEmpty(summaryList) && (workOrder.isScheduled || workOrder.isMaximoWO || workOrder.isSentToMaximo)) {
            // TODO maybe refactor, handle within WorkflowDef (may need separate defs for PM/Sched & Unsched WOs), ref DSE-8949
            removeActionFromCurrentStepActions(summaryList, EWorkflowActionName.CONVERT_TO_REQUIREMENT);
        }
        return summaryList;
    }

    private void removeActionFromCurrentStepActions(List<WorkflowStepSummary> summaryList, EWorkflowActionName eWorkflowActionName) {
        Optional<WorkflowStepSummary> currentStepOptional = summaryList.stream().filter(s -> (s.isCurrentStep)).findFirst();
        if (currentStepOptional.isPresent()) {
            WorkflowStepSummary currentStep = currentStepOptional.get();
            Optional<WorkflowAction> actionOptional = currentStep.stepActions.stream().
                    filter(sa -> (StringUtil.safeEquals(sa.name, eWorkflowActionName.displayText))).
                    findFirst();
            if (actionOptional.isPresent()) {
                currentStep.stepActions.remove(actionOptional.get());
            }
        }
    }

    public WorkOrder hold(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.HOLD.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder resume(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.RESUME.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder approveRequest(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.APPROVE_WORK.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder requestCancel(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.REQUEST_CANCEL.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder approveCancel(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.CANCEL_WORK.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder cancelServiceRequest(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.CANCEL_SERVICE_REQUEST.displayText, currentUser);
        return workOrder;
    }

    @Override
    public WorkOrder startAction(@NotNull IWorkflowItem objectToProcess,
                                 @NotNull String workflowName,
                                 @NotNull int startWorkflowStepPosition,
                                 @NotNull OrganizationRef orgRef) {
        WorkflowDefinition workflowDefinition = microservice.findCurrentWorkflowByName(workflowName);

        WorkflowState state = new WorkflowState();
        state.workflowDefinitionRef = workflowDefinition.getRef();
        state.currentStep = setupNewStep(null, startWorkflowStepPosition, workflowDefinition);
        state.currentPosition = startWorkflowStepPosition;
        state.modifiedMillis = new Date().getTime();
        state.organizationRef = orgRef;

        objectToProcess.setWorkflowState(state);
        return microservice.updateWorkflowState(objectToProcess.getId(), null, state);
    }

    @Override
    public WorkflowStep setupNewStep(WorkflowAction wfAction,
                                     WorkflowDefinition workflowDefinition) {
        if (!requestHasCustomDate()) {
            return super.setupNewStep(wfAction, workflowDefinition);
        } else {
            return this.setupNewStep(wfAction, 0, workflowDefinition);
        }
    }

    @Override
    public WorkflowStep setupNewStep(WorkflowAction wfAction,
                                     int nextStepPosition,
                                     WorkflowDefinition workflowDefinition) {
        if (!requestHasCustomDate()) {
            return super.setupNewStep(wfAction, nextStepPosition, workflowDefinition);
        } else {
            WorkflowStep newStep = new WorkflowStep();
            if (this.requestData.getRequestWorkflowData().customDateEqualsNextStepEntryDate()) {
                newStep.stepEntryDate = this.requestData.getRequestWorkflowData().getCustomDate();
            } else {
                newStep.stepEntryDate = new Date();
            }

            if (wfAction != null) {
                nextStepPosition = wfAction.nextStepPosition;
                newStep.previousActionName = wfAction.name;
            }

            newStep.workflowStepDefinition = workflowDefinition.steps.get(nextStepPosition);
            // Need to populate name so that startAction method works correctly, but TODO ...determine if workflowActionName and name are redundant
            newStep.name = newStep.workflowStepDefinition.name;

            return newStep;
        }
    }

    @Override
    public WorkOrder processWorkflowAction(WorkflowAction wfAction,
                                           WorkflowState workflowState,
                                           IWorkflowItem objectToProcess,
                                           String action,
                                           WorkflowDefinition workflowDefinition,
                                           CurrentUser currentUser) {
        if (!requestHasCustomDate()) {
            return super.processWorkflowAction(wfAction, workflowState, objectToProcess, action, workflowDefinition, currentUser);
        } else {
            WorkflowStep currentStepPosition = workflowState.currentStep;

            RequestWorkflowData workflowData = this.requestData.getRequestWorkflowData();
            currentStepPosition.actionDate = workflowData.getCustomDate();
            if (workflowData.customDateEqualsCurrentStepEntryDate()) {
                currentStepPosition.stepEntryDate = workflowData.getCustomDate();
            }

            currentStepPosition.workflowActionName = action;
            currentStepPosition.currentUserBtRef = currentUser.getRef();
            currentStepPosition.message = wfAction.message;
            handleWorkflowStepDuration(currentStepPosition);

            //take action
            if (!StringUtil.isEmptyOrNull(wfAction.actionProcessorCdiName)) {
                IWorkflowProcessor processor = cdiUtil.getNamedClass(wfAction.actionProcessorCdiName, IWorkflowProcessor.class);
                processor.process(workflowState, objectToProcess, currentUser.profile, action, this.requestData.getRequestWorkflowData());
            }

            //handle 'hold' or 'resume' situation if applicable
            if ((HOLD_ACTION.equalsIgnoreCase(action) || RESUME_ACTION.equalsIgnoreCase(action))
                    && !StringUtil.isEmptyOrNull(workflowDefinition.holdProcessor)) {
                IWorkflowProcessor processor = cdiUtil.getNamedClass(workflowDefinition.holdProcessor, IWorkflowProcessor.class);
                processor.process(workflowState, objectToProcess, currentUser.profile, action, this.requestData.getRequestWorkflowData());
            }

            WorkflowStep newStep = setupNewStep(wfAction, workflowDefinition);

            newStep.previousStepPosition = workflowState.currentPosition;
            workflowState.workflowStepHistories.add(currentStepPosition);
            workflowState.currentStep = newStep;
            handleStateProperties(workflowState, wfAction.addStateProperties, wfAction.removeStateProperties);

            Long previousModified = getPreviousModifiedDate(workflowState.modifiedMillis);
            workflowState.modifiedMillis = new Date().getTime();
            workflowState.currentPosition = wfAction.nextStepPosition;

            return microservice.updateWorkflowState(objectToProcess.getId(), previousModified, workflowState);
        }
    }

    @Override
    public WorkOrder takeAction(@NotNull IWorkflowItem objectToProcess,
                                @NotNull String action,
                                @NotNull CurrentUser currentUser) {
        return this.takeAction(objectToProcess, action, currentUser, false);
    }

    @Override
    public WorkOrder takeAction(@NotNull IWorkflowItem objectToProcess,
                                @NotNull String action,
                                @NotNull CurrentUser currentUser,
                                boolean isOverride) {
        if (!requestHasCustomDate()) {
            return super.takeAction(objectToProcess, action, currentUser, isOverride);
        } else {
            WorkflowState workflowState = objectToProcess.getWorkflowState();
            WorkflowDefinitionRef workflowDefinitionRef = workflowState.workflowDefinitionRef;

            WorkflowDefinition workflowDefinition = microservice.findWorkflowById(workflowDefinitionRef.id);
            WorkflowStepDefinition currentStepDefinition = workflowDefinition.steps.get(workflowState.currentPosition);
            WorkflowAction wfAction = getWorkflowAction(action, currentStepDefinition, workflowState.currentStep);

            WorkOrder updatedItem = null;

            if (!isOverride && wfAction.actionOverrideName != null) {
                IWorkflowStepActionOverride actionOverrideProcessor =
                        cdiUtil.getNamedClass(wfAction.actionOverrideName, IWorkflowStepActionOverride.class);
                List<String> overrideActions = actionOverrideProcessor.determineOverride(action, workflowState, objectToProcess);
                if (!listUtil.isNullOrEmpty(overrideActions)) {
                    for (String overrideAction : overrideActions) {
                        updatedItem = takeAction(objectToProcess, overrideAction, currentUser, true);
                        objectToProcess = (IWorkflowItem) updatedItem;
                    }
                    return updatedItem;
                }
            }

            // validate step
            if (currentStepDefinition.stepExitValidatorCdiName != null) {
                IWorkflowValidator stepValidator = cdiUtil.getNamedClass(currentStepDefinition.stepExitValidatorCdiName, IWorkflowValidator.class);
                stepValidator.validate(workflowState, objectToProcess);
            }

            //validate action
            if (wfAction.actionValidatorCdiName != null) {
                IWorkflowValidator actionValidator = cdiUtil.getNamedClass(wfAction.actionValidatorCdiName, IWorkflowValidator.class);
                actionValidator.validate(workflowState, objectToProcess, this.requestData.getRequestWorkflowData());
            }

            // process action
            updatedItem = processWorkflowAction(wfAction, workflowState, objectToProcess, action, workflowDefinition, currentUser);

            return updatedItem;
        }
    }

    private boolean requestHasCustomDate() {
        return (this.requestData.hasRequestWorkflowData() && this.requestData.getRequestWorkflowData().getCustomDate() != null);
    }

}

