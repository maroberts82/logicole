package logicole.gateway.services.equipment.EquipmentRequestWorkflow;

import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.process.EWorkflowLevelStatus;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.datamodels.equipment.workflow.state.ELevelNameEnum;
import logicole.common.datamodels.equipment.workflow.state.EStateNameEnum;
import logicole.common.datamodels.equipment.workflow.state.Level;
import logicole.common.datamodels.equipment.workflow.state.State;
import logicole.common.datamodels.equipment.workflow.state.StateRule;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.gateway.services.equipment.EquipmentRequestService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class StateRuleValidator extends BaseManager {

    private static final String VALIDATION_ERR_MSG =
            "Action not permitted, the request may have moved in the workflow, try refreshing the request.";

    @Inject
    private EquipmentRequestService equipmentRequestService;

    private Map<String, StateRule> stateRules = new HashMap<>();

    @Override
    protected void onInitialized() {
        super.onInitialized();
        loadRules();
    }

    public void validate(
            String apiCalled, WorkflowBuilder workflowBuilder)
            throws ApplicationException {
        StateRule ruleForAction = stateRules.get(apiCalled);
        String nerState = getCurrentState(workflowBuilder.wfProcessing);

        for (State state : ruleForAction.states) {
            if (state.stateName.equals(nerState)) {
                logger.info("State: " + state.stateName);
                String nerLevel = getCurrentLevelComparedToMe(workflowBuilder.request, workflowBuilder.wfProcessing);
                checkLevelRules(nerLevel, state.levels);
                break;
            }
        }
    }

    public void validateRequest(
            String apiCalled, EquipmentRequest equipmentRequest)
            throws ApplicationException {
        StateRule ruleForAction = stateRules.get(apiCalled);
        WorkflowProcessing workflowProcessing;
        if (equipmentRequest.workflowProcessingRef == null || StringUtil.isEmptyOrNull(equipmentRequest.workflowProcessingRef.id)) {
            workflowProcessing = null;
        } else {
            workflowProcessing = equipmentRequestService.getWorkflowProcessById(equipmentRequest.workflowProcessingRef.id);
        }
        String nerState = getCurrentState(workflowProcessing);

        for (State state : ruleForAction.states) {
            if (state.stateName.equals(nerState)) {
                logger.info("State: " + state.stateName);
                String nerLevel = getCurrentLevelComparedToMe(equipmentRequest, workflowProcessing);
                checkLevelRules(nerLevel, state.levels);
                break;
            }
        }
    }

    private void loadRules() {
        stateRules = new HashMap<>();
        List<StateRule> stateRuleList = equipmentRequestService.loadStateRules();

        for (StateRule stateRule : stateRuleList) {
            stateRules.put(stateRule.apiCall, stateRule);
        }
    }

    private void checkLevelRules(String nerLevel, List<Level> levels) throws ApplicationException {
        for (Level level : levels) {
            logger.info("Level: " + level.levelName);
            logger.info("Is not allowed: " + level.rule.isAllowed);

            if (level.levelName.equals(nerLevel)) {

                if (!level.rule.isAllowed) {
                    throw new ApplicationException(VALIDATION_ERR_MSG);
                }
                break;
            }
        }
    }

    private String getCurrentState(WorkflowProcessing workflowProcessing) {
        String status = EStateNameEnum.ACTIVE.name();

        if (null == workflowProcessing) {
            status = EStateNameEnum.UNSUBMITTED.name();
        } else if (workflowProcessing.isCompleted) {
            status = EStateNameEnum.COMPLETED.name();
        } else if (workflowProcessing
                .currentStatus
                .equalsIgnoreCase(EWorkflowLevelStatus.HOLD.name())) {
            status = EStateNameEnum.HOLD.name();
        }
        return status;
    }

    private String getCurrentLevelComparedToMe(EquipmentRequest equipmentRequest,
                                               WorkflowProcessing workflowProcessing)
            throws ApplicationException {
        String level;

        if (null == workflowProcessing) {

            // All saved requests should have this...  need to check
            String nerCurrentNodeId =
                    equipmentRequest.requestInformation.submitter.nodeRef.getId();
            String myNodeId = equipmentRequestService.getCurrentUser().profile.currentNodeRef.id;
            if (nerCurrentNodeId.equals(myNodeId)) {
                level = ELevelNameEnum.AT.name();
            } else {
                throw new ApplicationException(VALIDATION_ERR_MSG);
            }

        } else {

            if (isNerAtMe(workflowProcessing)) {
                level = ELevelNameEnum.AT.name();
            } else if (isNerAboveMe(workflowProcessing)) {
                level = ELevelNameEnum.ABOVE.name();
            } else if (isNerBelowMe(workflowProcessing)) {
                level = ELevelNameEnum.BELOW.name();
            } else {
                throw new ApplicationException(VALIDATION_ERR_MSG);
            }
        }
        return level;
    }

    private boolean isNerAboveMe(WorkflowProcessing workflowProcessing) {
        boolean isAbove = false;
        int nerLevelId = workflowProcessing.currentLevelId;
        String orgTypeId = equipmentRequestService.getCurrentUser().profile.nodeTypeRef.id;

        if (nerLevelId > getLevelIdBasedOnNodeType(orgTypeId)) {
            isAbove = true;
        }
        return isAbove;
    }

    private boolean isNerAtMe(WorkflowProcessing workflowProcessing) {
        boolean isItAtMe = false;
        String myNodeId = equipmentRequestService.getCurrentUser().profile.currentNodeRef.id;
        String nerCurrentNodeId = workflowProcessing.currentNodeRef.id;

        if (myNodeId.equals(nerCurrentNodeId)) {
            isItAtMe = true;
        }
        return isItAtMe;
    }

    private boolean isNerBelowMe(WorkflowProcessing workflowProcessing) {
        boolean isBelow = false;
        int nerLevelId = workflowProcessing.currentLevelId;
        String orgTypeId = equipmentRequestService.getCurrentUser().profile.nodeTypeRef.id;

        if (nerLevelId < getLevelIdBasedOnNodeType(orgTypeId)) {
            isBelow = true;
        }
        return isBelow;
    }

    /*
    Using types here for now... this should be changed to use the org tree to find this info out, in-case the types
    change order in the future.
     */
    private int getLevelIdBasedOnNodeType(String orgTypeId) {
        int level = 0;

        if (null == orgTypeId) {
            return level;
        }

        switch (StringUtil.safeToLowercase(orgTypeId)) {
            case "58efd65744c0a5e103d6f3a4":    // Region
            case "6205281afd0be6b901ffaee8":    // Market
                level = 1;
                break;
            case "58efd64d44c0a5e103d6f397":    // Service
                level = 2;
                break;
            case "58efd61944c0a5e103d6f362":    // Agency
                level = 3;
                break;
            case "58efd83044c0a5e103d6f53f":    // Site
            default:
                break;
        }
        return level;
    }

    public Boolean reloadRules() {
        loadRules();
        logger.info("Equipment Request Workflow State Rules reloaded");
        return true;
    }
}
