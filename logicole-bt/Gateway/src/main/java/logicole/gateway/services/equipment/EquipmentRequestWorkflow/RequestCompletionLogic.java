package logicole.gateway.services.equipment.EquipmentRequestWorkflow;


import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.request.RequestedEquipment;
import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.equipment.workflow.definition.*;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.equipment.EquipmentRequestService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.user.UserService;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class RequestCompletionLogic {

    @Inject
    private OrganizationService organizationService;
    @Inject
    private ILogger logger;
    @Inject
    private UserService userService;
    @Inject
    private EquipmentRequestService equipmentRequestService;
    @Inject
    private WorkflowBuilderFactory workflowBuilderFactory;


    public RequestCompletionOptions getLevelRequestCompletionOptions(WorkflowLevelProcessing currentLevel,
                                                                     String nodeId,
                                                                     WorkflowBuilder wfBuilder,
                                                                     boolean currentLevelUserSubmitHigherAuthority) {
        int nextLevelId = currentLevel.levelId + 1;
        RequestCompletionOptions requestCompletionOptions = new RequestCompletionOptions();
        WorkflowProcessing wfProcessing = wfBuilder.wfProcessing;

        requestCompletionOptions = checkCompleted(requestCompletionOptions, wfProcessing);
        requestCompletionOptions = checkEndOfWorkflow(requestCompletionOptions, wfProcessing);

        WorkflowLevelDefinition nextLevelDef = getNextLevelDef(requestCompletionOptions, wfBuilder, nextLevelId);

        Organization nextReviewNode = findNextReviewNode(requestCompletionOptions, nodeId);
        requestCompletionOptions = checkForNode(requestCompletionOptions, nextReviewNode, currentLevelUserSubmitHigherAuthority);
        boolean areUsersAssigned = areUsersAssignedToNodeWithRole(requestCompletionOptions, nextReviewNode, nextLevelDef);
        if (areUsersAssigned == false){
            requestCompletionOptions.completionOptions.remove(ECompletionOptions.SUBMIT_FOR_HIGHER_APPROVAL.toString());
        }
        boolean levelHasCriteria = doesLevelHaveCriteria(requestCompletionOptions, nextLevelDef);

        requestCompletionOptions = checkHasUserAndCriteria(requestCompletionOptions, areUsersAssigned, levelHasCriteria,
                nextLevelDef, wfBuilder, currentLevelUserSubmitHigherAuthority, nextLevelId);
        requestCompletionOptions = recurseToNextLevel(requestCompletionOptions, wfBuilder,
                nextReviewNode, currentLevelUserSubmitHigherAuthority);

        requestCompletionOptions = setHigherApprovalLevel(requestCompletionOptions, nextLevelId);

        return requestCompletionOptions;
    }

    RequestCompletionOptions checkForNode(RequestCompletionOptions requestCompletionOptions, Organization nextReviewNode,
                                          boolean currentLevelUserSubmitHigherAuthority) {
        if (!requestCompletionOptions.optionsSet) {
            if (nextReviewNode == null) {
                requestCompletionOptions = new RequestCompletionOptions();
                requestCompletionOptions.completionOptions.add(ECompletionOptions.APPROVE.toString());
                if (currentLevelUserSubmitHigherAuthority) {
                    requestCompletionOptions.completionOptions.add(ECompletionOptions.SUBMIT_FOR_HIGHER_APPROVAL.toString());
                }
                requestCompletionOptions.optionsSet = true;
            }
        }
        return requestCompletionOptions;
    }

    RequestCompletionOptions setHigherApprovalLevel(RequestCompletionOptions requestCompletionOptions, int nextLevelId) {
        if (!requestCompletionOptions.optionsSet) {
            if (requestCompletionOptions.completionOptions.contains(ECompletionOptions.SUBMIT_FOR_HIGHER_APPROVAL.toString())) {
                requestCompletionOptions.higherApprovalLevel = nextLevelId;
                requestCompletionOptions.optionsSet = true;
            }
        }
        return requestCompletionOptions;
    }

    RequestCompletionOptions checkCompleted(RequestCompletionOptions requestCompletionOptions, WorkflowProcessing wfProcessing) {
        if (wfProcessing.isCompleted) {
            requestCompletionOptions = new RequestCompletionOptions();
            requestCompletionOptions.message = "Request is completed";
            requestCompletionOptions.optionsSet = true;
        }
        return requestCompletionOptions;
    }

    RequestCompletionOptions checkEndOfWorkflow(RequestCompletionOptions requestCompletionOptions, WorkflowProcessing workflowProcessing) {
        if (!requestCompletionOptions.optionsSet) {
            if (isEndOfWorkflow(workflowProcessing)) {
                requestCompletionOptions = new RequestCompletionOptions();
                requestCompletionOptions.completionOptions.add(ECompletionOptions.APPROVE.toString());
                requestCompletionOptions.message = "Request is at the end of the workflow";
                requestCompletionOptions.optionsSet = true;
            }
        }
        return requestCompletionOptions;
    }

    public boolean isEndOfWorkflow(WorkflowProcessing workflowProcessing) {
        return workflowProcessing.currentLevelId >= workflowProcessing.levels.size() - 1;
    }

    WorkflowLevelDefinition getNextLevelDef(RequestCompletionOptions requestCompletionOptions, WorkflowBuilder workflowBuilder,
                                            int nextLevelId) {
        WorkflowLevelDefinition workflowLevelDefinition = null;
        if (!requestCompletionOptions.optionsSet) {
            workflowLevelDefinition = workflowBuilderFactory.getWorkflowLevelDefinition(nextLevelId, workflowBuilder);
        }
        return workflowLevelDefinition;
    }

    RequestCompletionOptions checkHasUserAndCriteria(RequestCompletionOptions requestCompletionOptions,
                                                     boolean areUsersAssigned, boolean levelHasCriteria,
                                                     WorkflowLevelDefinition nextLevelDef,
                                                     WorkflowBuilder wfBuilder,
                                                     boolean currentLevelUserSubmitHigherAuthority,
                                                     int nextLevelId) {
        if (!requestCompletionOptions.optionsSet) {
            //Think this 'if' needs to come out for when a level doesn't have criteria
            if (areUsersAssigned) {
                boolean meetsLevelCriteria = levelMeetsCriteria(nextLevelDef, wfBuilder);
                List<String> optionsList = requestCompletionOptions.completionOptions;
                if (meetsLevelCriteria) {
                    optionsList.add(ECompletionOptions.SUBMIT_FOR_HIGHER_APPROVAL.toString());
                    requestCompletionOptions.message = "This request meets criteria that require a higher level of review and approval.";
                } else {
                    optionsList.add(ECompletionOptions.APPROVE.toString());
                    if (currentLevelUserSubmitHigherAuthority) {
                        optionsList.add(ECompletionOptions.SUBMIT_FOR_HIGHER_APPROVAL.toString());
                    }
                }
                requestCompletionOptions.higherApprovalLevel = nextLevelId;
                requestCompletionOptions.optionsSet = true;
            }else{
                requestCompletionOptions.completionOptions.remove(ECompletionOptions.SUBMIT_FOR_HIGHER_APPROVAL.toString());
            }
        }
        return requestCompletionOptions;
    }

    RequestCompletionOptions recurseToNextLevel(RequestCompletionOptions requestCompletionOptions,
                                                WorkflowBuilder wfBuilder,
                                                Organization nextReviewNode,
                                                boolean currentLevelUserSubmitHigherAuthority) {
        if (!requestCompletionOptions.optionsSet) {
            WorkflowProcessing wfProcessing = wfBuilder.wfProcessing;
            requestCompletionOptions =
                    getLevelRequestCompletionOptions(workflowBuilderFactory.getLevel(wfProcessing), nextReviewNode.getId(),
                            wfBuilder, currentLevelUserSubmitHigherAuthority);
            requestCompletionOptions.optionsSet = true;
        }
        return requestCompletionOptions;
    }

    private Organization findNextReviewNode(RequestCompletionOptions requestCompletionOptions,
                                            String childNodeId) {
        Organization nodeDetail = null;
        if (requestCompletionOptions == null || !requestCompletionOptions.optionsSet) {
            Organization nextNode = organizationService.getParentOrganization(childNodeId);
            if (null == nextNode) {
                this.logger.info("Next review node not found");
            } else {
                this.logger.info("Next review node found: " + nextNode.getId() + " | " + nextNode.getName());
                nodeDetail = nextNode;
            }
        }
        return nodeDetail;
    }

    public boolean areUsersAssignedToNodeWithRole(RequestCompletionOptions requestCompletionOptions, Organization nextReviewNode, WorkflowLevelDefinition nextLevelDef) {
        boolean areUsersAssigned = false;

        if (requestCompletionOptions == null || !requestCompletionOptions.optionsSet) {
            String roleId = nextLevelDef.ownerRoleId;
            String nodeId = nextReviewNode.getId();
            areUsersAssigned = areUsersAssignedToNodeWithRole(nodeId, roleId);
            List<UserProfile> users = userService.getUsersAtNodeWithRole(nodeId, roleId);

            if (null != users && users.size() > 0) {
                areUsersAssigned = true;
            }
        }
        return areUsersAssigned;
    }

    public boolean areUsersAssignedToNodeWithRole(String nodeId, String roleId) {
        boolean areUsersAssigned = false;
        List<UserProfile> users = userService.getUsersAtNodeWithRole(nodeId, roleId);

        if (null != users && users.size() > 0) {
            areUsersAssigned = true;
        }
        return areUsersAssigned;
    }

    boolean doesLevelHaveCriteria(RequestCompletionOptions requestCompletionOptions, WorkflowLevelDefinition nextLevelDef) {
        boolean retVal = false;

        if (!requestCompletionOptions.optionsSet) {
            LevelCriteria levelCriteria = nextLevelDef.levelCriteria;

            if (levelCriteria != null) {
                Float totalCostThreshold = levelCriteria.totalCostThreshold;
                List<CustomCriteria> customCriteria = levelCriteria.customCriteria;
                List<DeviceCriteria> deviceCriteria = levelCriteria.deviceCriteria;

                if (totalCostThreshold != null
                        || (deviceCriteria != null && !deviceCriteria.isEmpty())
                        || (customCriteria != null && !customCriteria.isEmpty())) {
                    retVal = true;
                }
            }
        }
        return retVal;
    }

    boolean levelMeetsCriteria(WorkflowLevelDefinition nextLevelDef, WorkflowBuilder wfBuilder) {
        LevelCriteria criteria = nextLevelDef.levelCriteria;
        Float costThreshold = criteria.totalCostThreshold;

        EquipmentRequest request = wfBuilder.request;

        boolean retVal = false;
        Float requestCost = request.requestInformation.equipment.unitCost;

        if (costThreshold != null && requestCost >= costThreshold) {
            retVal = true;
        } else {
            List<DeviceCriteria> deviceCriteria = criteria.deviceCriteria;
            RequestedEquipment equipment = request.requestInformation.equipment;

            if (deviceCriteria != null && deviceCriteriaMet(deviceCriteria, equipment)) {
                retVal = true;
            } else {
                if (null != criteria.customCriteria) {
                    retVal = equipmentRequestService.getCustomCriteriaMet(criteria.customCriteria, request.getId());
                }
            }
        }
        return retVal;
    }

    boolean deviceCriteriaMet(List<DeviceCriteria> deviceCriteria, RequestedEquipment equipment) {

        boolean criteriaMet = false;

        for (DeviceCriteria criteriaItem : deviceCriteria) {
            boolean existsInCriteria = checkDeviceCriteriaItem(criteriaItem, equipment);
            if (existsInCriteria) {
                criteriaMet = true;
                break;
            }
        }
        return criteriaMet;
    }

    boolean checkDeviceCriteriaItem(DeviceCriteria criteriaItem, RequestedEquipment equipment) {
        boolean deviceInList = false;
        String equipmentDeviceCode = equipment.deviceCode;

        for (DeviceSummary device : criteriaItem.deviceSummaries) {
            if (device.deviceCode.equals(equipmentDeviceCode)) {
                deviceInList = true;
                break;
            }
        }
        boolean retVal = false;

        if (deviceInList && equipment.unitCost >= criteriaItem.deviceCostThreshold) {
            retVal = true;
        }
        return retVal;
    }

    public RequestCompletionOptions getRequestCompletionOptions(WorkflowBuilder workflowBuilder) {
        RequestCompletionOptions requestCompletionOptions;

        WorkflowProcessing workflowProcessing = workflowBuilder.wfProcessing;
        WorkflowLevelProcessing workflowLevelProcessing = workflowBuilderFactory.getLevel(workflowProcessing);

        WorkflowLevelDefinition levelDef = workflowBuilderFactory.getCurrentLevelDefinition(workflowBuilder);
        boolean allowSubmitHigherLevelApproval = levelDef.rules.allowForceUp;

        requestCompletionOptions =
                getLevelRequestCompletionOptions(workflowLevelProcessing,
                        workflowBuilder.user.currentNodeRef.id, workflowBuilder, allowSubmitHigherLevelApproval);
        return requestCompletionOptions;
    }

    public Organization findPreviousReviewNode(RequestCompletionOptions requestCompletionOptions,
                                               String childNodeId) {
        Organization nodeDetail = null;
        if (null == requestCompletionOptions || !requestCompletionOptions.optionsSet) {
            Organization nextNode = organizationService.getOrganization(childNodeId);
            if (null == nextNode) {
                this.logger.info("Next review node not found");
            } else {
                this.logger.info("Next review node found: " + nextNode.getId() + " | " + nextNode.getName());
                nodeDetail = nextNode;
            }
        }
        return nodeDetail;
    }
}
