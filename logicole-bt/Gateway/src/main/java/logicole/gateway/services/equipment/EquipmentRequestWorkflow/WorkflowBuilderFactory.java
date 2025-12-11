package logicole.gateway.services.equipment.EquipmentRequestWorkflow;

import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowDefinition;
import logicole.common.datamodels.equipment.workflow.definition.WorkflowLevelDefinition;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.organization.*;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.equipment.EquipmentRequestService;
import logicole.gateway.services.organization.*;
import logicole.gateway.services.user.UserService;

import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;

@ApplicationScoped
public class WorkflowBuilderFactory {

    @Inject
    private UserService userService;
    @Inject
    private ILogger logger;
    @Inject
    private EquipmentRequestService equipmentRequestService;
    @Inject
    private OrganizationService organizationService;
    @Inject
    private ProviderService providerService;

    private static final String NER_SECTION_MANAGE = "Manage";

    public WorkflowBuilder buildLogic(@NotNull EquipmentRequest request) {
        UserProfile currentUser = userService.getUserProfile();
        if (null == currentUser) {
            logger.error("Unable to get current user");
            return null;
        }

        WorkflowDefinition workflowDefinition = getWorkflowDefinitionByNodeId(currentUser.currentNodeRef.id);

        if (null == workflowDefinition) {
            logger.error("Unable to obtain workflow definition");
            return null;
        }
        return new WorkflowBuilder(request, null, workflowDefinition, currentUser, null, null);
    }

    public WorkflowDefinition getWorkflowDefinitionByNodeId(String nodeId) {
        return providerService.getProviderData(nodeId, EProviderType.EQUIPMENT_REQUEST_WORKFLOW_DEFINITION.toString());
    }

    public WorkflowBuilder rebuildLogic(@NotNull String requestId) {
        EquipmentRequest request = equipmentRequestService.getEquipmentRequest(requestId);
        return rebuildLogic(request);
    }

    public WorkflowBuilder rebuildLogic(@NotNull EquipmentRequest request) {
        UserProfile currentUser = equipmentRequestService.getCurrentUser().profile;
        WorkflowProcessing workflowProcessing = equipmentRequestService.getWorkflowProcessById(request.workflowProcessingRef.id);

        if (null == workflowProcessing) {
            logger.warn("Request has not been submitted for processing.");
            return null;
        }

        WorkflowLevelProcessing firstLevelWorkflowLevelProcessing = workflowProcessing.levels.get(0);
        if (null == firstLevelWorkflowLevelProcessing) {
            logger.error("Unable to obtain workflow definition from initial workflow org");
            return null;
        }

        WorkflowDefinition workflowDefinition = getWorkflowDefinitionByNodeId(firstLevelWorkflowLevelProcessing.nodeRef.id);

        if (null == workflowDefinition) {
            logger.error("Unable to obtain workflow definition");
            return null;
        }
        return new WorkflowBuilder(request, workflowProcessing, workflowDefinition, currentUser, null, null);
    }

    public WorkflowLevelDefinition getCurrentLevelDefinition(WorkflowBuilder workflowBuilder) {
        WorkflowProcessing wfProcessing = workflowBuilder.wfProcessing;
        WorkflowLevelProcessing wfLevelProcessing = getLevel(wfProcessing);
        Integer currentLevelId = wfLevelProcessing.levelId;
        return getWorkflowLevelDefinition(currentLevelId, workflowBuilder);
    }

    public WorkflowLevelDefinition getWorkflowLevelDefinition(int newLevelId, WorkflowBuilder workflowBuilder) {
        WorkflowLevelDefinition levelDefinition = new WorkflowLevelDefinition();
        for (WorkflowLevelDefinition workflowLevelDefinition : workflowBuilder.wfDefinition.levelDefinitions) {
            if (workflowLevelDefinition.levelId.equals(newLevelId)) {
                levelDefinition = workflowLevelDefinition;
                break;
            }
        }
        return levelDefinition;
    }

    public WorkflowLevelProcessing getLevel(WorkflowProcessing workflowProcessing) {
        WorkflowLevelProcessing levelFound = null;
        for (WorkflowLevelProcessing level : workflowProcessing.levels) {
            if (level.levelId.equals(workflowProcessing.currentLevelId)) {
                levelFound = level;
                break;
            }
        }
        return levelFound;
    }

    public void forceUpCurrentLevel(WorkflowBuilder workflowBuilder) {
        WorkflowLevelProcessing workflowLevelProcessing = getLevel(workflowBuilder.wfProcessing);
        if (!EWorkflowLevelStatus.SKIPPED.toString().equals(workflowLevelProcessing.status)) {
            workflowLevelProcessing.status = EWorkflowLevelStatus.FORCEDUP.toString();
            addHistory(workflowLevelProcessing.levelName, NER_SECTION_MANAGE, "Approved, pushed to next level for further review", workflowBuilder.wfProcessing);
            //add updated level status back to workflow builder
            for (WorkflowLevelProcessing level : workflowBuilder.wfProcessing.levels) {
                if (level.levelId.equals(workflowLevelProcessing.levelId)) {
                    level.status = workflowLevelProcessing.status;
                }

            }
        }
    }

    public void addHistory(String levelName, String appSection, String action, WorkflowProcessing workflowProcessing) {
        WorkflowHistory historyItem = createHistory(appSection, action, levelName);
        workflowProcessing.history.add(historyItem);
    }

    WorkflowHistory createHistory(String appSection, String action, String levelName) {
        WorkflowHistory historyItem = new WorkflowHistory();
        historyItem.id = Long.toString(new Date().getTime());
        historyItem.action = action;
        historyItem.section = appSection;
        historyItem.level = levelName;
        historyItem.user = equipmentRequestService.getCurrentUser().profile.getFullName();
        historyItem.when = new Date();
        return historyItem;
    }

    public void moveToNextLevel(Organization nextNodeDetail, WorkflowBuilder workflowBuilder) {
        workflowBuilder.wfProcessing.currentLevelId = workflowBuilder.wfProcessing.currentLevelId + 1;
        WorkflowLevelProcessing nextLevel = getLevel(workflowBuilder.wfProcessing);
        nextLevel.status = EWorkflowLevelStatus.ACTIVE.toString();
        setWfLevelNodeTypeRef(nextLevel, nextNodeDetail.nodeTypeRef.id, nextNodeDetail.nodeTypeRef.name);
        OrganizationRef nodeRef = nextNodeDetail.getRef();
        nextLevel.nodeRef = nodeRef;

        workflowBuilder.wfProcessing.currentLevelId = nextLevel.levelId;
        workflowBuilder.wfProcessing.currentNodeRef = nodeRef;
        addHistory(workflowBuilder.wfProcessing.currentNodeRef.name, NER_SECTION_MANAGE, "Moving to the next level", workflowBuilder.wfProcessing);

        WorkflowLevelDefinition nextWfLevelDefinition = getWorkflowLevelDefinition(nextLevel.levelId, workflowBuilder);
        workflowBuilder.wfProcessing.currentOwnerRole = nextWfLevelDefinition.ownerRoleId;
    }

    private void setWfLevelNodeTypeRef(WorkflowLevelProcessing workflowLevelProcessing, String id, String name) {
        OrganizationTypeRef organizationTypeRef = new OrganizationTypeRef();
        organizationTypeRef.id = id;
        organizationTypeRef.name = name;
        workflowLevelProcessing.nodeTypeRef = organizationTypeRef;
    }

    public void skipToLevel(WorkflowBuilder wfBuilder, Integer destinationLevel) {
        //force up the current level and skip any intermediate levels
        WorkflowProcessing wfProcessing = wfBuilder.wfProcessing;

        while (wfProcessing.currentLevelId < destinationLevel) {
            skipCurrentLevel(wfBuilder);
            WorkflowLevelProcessing levelProcessing = getLevel(wfProcessing);
            OrganizationRef currentNodeRef = levelProcessing.nodeRef;
            Organization nexLevelNode = equipmentRequestService.getNextLevelNode(currentNodeRef.id);
            moveToNextLevel(nexLevelNode, wfBuilder);
        }
    }

    private void skipCurrentLevel(WorkflowBuilder workflowBuilder) {
        WorkflowLevelProcessing currentLevel = getLevel(workflowBuilder.wfProcessing);
        currentLevel.status = EWorkflowLevelStatus.SKIPPED.toString();
    }

    public Map<String, UserProfile> getProfileHashViaNodeAndRole(String nodeId, String roleId) {
        HashMap<String, UserProfile> profileHashMap = new HashMap<>();
        List<UserProfile> profiles = userService.getUsersAtNodeWithRole(nodeId, roleId);
        for (UserProfile userProfile : profiles) {
            if (!StringUtil.isBlankOrNull(userProfile.email)) {
                profileHashMap.put(userProfile.email, userProfile);
            }
        }
        return profileHashMap;
    }

    public void updateCurrentLevel(int newLevelId, EWorkflowLevelStatus newStatus, String historicalMsg, WorkflowBuilder workflowBuilder) {
        workflowBuilder.wfProcessing.currentLevelId = newLevelId;
        workflowBuilder.wfProcessing.currentStatus = newStatus.toString();

        WorkflowLevelDefinition wfLevelDef = getWorkflowLevelDefinition(newLevelId, workflowBuilder);
        workflowBuilder.wfProcessing.currentOwnerRole = wfLevelDef.ownerRoleId;

        WorkflowLevelProcessing wfLevel = getLevel(workflowBuilder.wfProcessing);
        wfLevel.status = newStatus.toString();
        workflowBuilder.wfProcessing.currentNodeRef = wfLevel.nodeRef;

        addHistory(wfLevel.levelName, NER_SECTION_MANAGE, historicalMsg, workflowBuilder.wfProcessing);

        if (EWorkflowLevelStatus.APPROVED.toString().equals(newStatus.toString()) ||
                EWorkflowLevelStatus.REJECTED.toString().equals(newStatus.toString()) ||
                EWorkflowLevelStatus.CANCELLED.toString().equals(newStatus.toString())) {
            workflowBuilder.wfProcessing.isCompleted = true;
        }
    }
}
