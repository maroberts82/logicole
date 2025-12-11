package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.asset.businesscontact.Services;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.communications.maximo.MaximoWorkRequest;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.workorder.*;
import logicole.common.general.exception.UnauthorizedException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static java.util.Comparator.comparing;

@ApplicationScoped
public class CmmsInboundWorkOrderValidator {

    public void validateRequiredFields(MaximoWorkRequest maximoWorkRequest, List<String> errors) {
        if (maximoWorkRequest == null) {
            errors.add(CmmsConstants.ERROR_OTHER);
            throw new ValidationException("Maximo Work Request is null");
        }
        
        // validate status
        if (!CmmsConstants.VALID_ACTIONS.contains(maximoWorkRequest.workReqStat) ) {
        	   errors.add(CmmsConstants.ERROR_INVALID_STATUS);
               throw new ValidationException("No mapping found for the Status that was sent by Maximo");
        }
        
        if (maximoWorkRequest.rpuid == null) {
            errors.add(CmmsConstants.ERROR_MISSING_RPUID);
            throw new ValidationException("Maximo Work Request RPUID is null");
        }
    }

    public void validateFacilityAndSetRelatedRefs(MaximoWorkRequest maximoWorkRequest,
                                                  WorkOrder workOrder,
                                                  Facility facility,
                                                  List<String> errors) {
        if (facility == null) {
            errors.add(CmmsConstants.ERROR_INVALID_FACILITY);
            throw new ValidationException(String.format("Unable to find Facility for RPUID %s", maximoWorkRequest.rpuid));
        }
        workOrder.facilityRef = facility.getRef();

        if (facility.siteRef == null) {
            errors.add(CmmsConstants.ERROR_FACILITY_MISSING_SITE_ORG);
            throw new ValidationException("Facility has null siteRef");
        }
        workOrder.siteRef = facility.siteRef;

        if (facility.managedByNodeRef == null) {
            errors.add(CmmsConstants.ERROR_FACILITY_MISSING_SITE_ORG);
            throw new ValidationException("Facility has null managedByNodeRef");
        }
        workOrder.managedByOrganizationRef = facility.managedByNodeRef;

        if (Boolean.FALSE.equals(facility.isFacilityActive)) {
            errors.add(CmmsConstants.ERROR_INACTIVE_FACILITY);
            throw new ValidationException("Facility is inactive");
        }
    }

    public void validateAndSetAssetAndSpace(MaximoWorkRequest maximoWorkRequest, WorkOrder workOrder, Asset asset, List<String> infos) {
        boolean assetUpdated = false;
        if (asset == null) {
            infos.add(CmmsConstants.INFO_INVALID_RPE);
        } else {
            boolean assetAlreadyAdded = workOrder.assetRefs.stream().anyMatch(assetRef -> Objects.equals(assetRef.id, asset.getId()));
            if (!assetAlreadyAdded) {
                workOrder.assetRefs.add(asset.getRef());
                assetUpdated = true;
            }
        }

        if (!Objects.equals(maximoWorkRequest.workReqStat, CmmsConstants.MAX_INSERT) && (assetUpdated || (asset == null && !workOrder.assetRefs.isEmpty()))) {
            infos.add(CmmsConstants.INFO_RPE_UPDATED);
        }

        workOrder.otherLocation = maximoWorkRequest.otherWorkLoc;
        if ((workOrder.spaceRefs.isEmpty() || workOrder.spaceRefs.get(0).identifier == null) && StringUtil.isBlankOrNull(workOrder.otherLocation)) {
            if (asset == null) {
                workOrder.otherLocation = workOrder.facilityRef.facilityNumber;
            } else {
                SpaceRef assetSpaceRef = asset.locationInformation.spaceRef;
                if (assetSpaceRef != null && !StringUtil.isBlankOrNull(assetSpaceRef.id)) {
                    workOrder.spaceRefs = List.of(assetSpaceRef);
                } else {
                    workOrder.otherLocation = asset.locationInformation.otherLocation;
                }
            }
        }
    }

    public void validateWorkPerformedAsset(WorkOrder workOrder, Asset asset, List<String> infos) {
        if (asset == null) {
            infos.add(CmmsConstants.INFO_INVALID_RPE_WORK_PERFORMED);
        } else {
            if (workOrder.assetRefs.stream().noneMatch(assetRef -> Objects.equals(assetRef.getId(), asset.getId()))) {
                workOrder.assetRefs.add(asset.getRef());
            }
        }
    }

    public void validateWorkOrder(MaximoWorkRequest maximoWorkRequest,
                                  List<WorkOrder> workOrdersWithSameExternalWoId,
                                  List<String> errors) {
        String currentAction = maximoWorkRequest.workReqStat;

        if (!ListUtil.isEmpty(workOrdersWithSameExternalWoId)) {
            if (workOrdersWithSameExternalWoId.size() > 1) {
            errors.add(CmmsConstants.ERROR_MULTIPLE_WO_FOUND);
            throw new ValidationException("Multiple Work Orders found for this CMMS Work Request ID");
        } else { // workOrdersWithSameExternalWoId has exactly 1 entry
            if (CmmsConstants.MAX_INSERT.equals(currentAction)) {
                errors.add(CmmsConstants.ERROR_WO_ALREADY_EXISTS);
                throw new ValidationException("This CMMS Work Order already exists, cannot insert");
            }  else if (CmmsConstants.MAX_CAN.equals(currentAction)) {
                WorkOrder workOrder = workOrdersWithSameExternalWoId.get(0);
                if (workOrder.workflowState != null && (workOrder.workflowState.currentPosition == EWorkflowStepName.CLOSED.position)) {
                    errors.add(CmmsConstants.ERROR_WO_ALREADY_CLOSED);
                    throw new ValidationException("This CMMS Work Order is already closed; cannot cancel");
                }
            }
          }
        }
    }

    public void validateSequence(MaximoWorkRequest maximoWorkRequest, WorkOrder workOrder, List<String> errors) {
        String currentAction = maximoWorkRequest.workReqStat;
        List<MaximoEventHistory> eventHistoriesDescending = new ArrayList<>();
        String lastAction = null;

        if (!ListUtil.isEmpty(workOrder.maximoEventHistories)) {
            eventHistoriesDescending = new ArrayList<>(workOrder.maximoEventHistories);
            eventHistoriesDescending.sort(comparing(MaximoEventHistory::getDate).reversed());
            lastAction = eventHistoriesDescending.get(0).action;
        }
        validateCurrentAction(currentAction, lastAction, eventHistoriesDescending, errors, workOrder);
    }

    private void validateCurrentAction(String currentAction,
                                       String lastAction,
                                       List<MaximoEventHistory> eventHistoriesDescending,
                                       List<String> errors,
                                       WorkOrder workOrder) {
        // MAX_INSERT is not valid if any other actions have already occurred
        if (!CmmsConstants.MAX_INSERT.equals(currentAction) && StringUtil.isBlankOrNull(lastAction) &&
                !insertHasOccurred(eventHistoriesDescending)) {
            errors.add(CmmsConstants.ERROR_INSERT_OUT_OF_SEQ);
            throwOutOfSequenceException(currentAction, lastAction);
        }
        // MAX_UPDATE must follow a valid previous action
        if ( CmmsConstants.VALID_UPDATE_ACTIONS.contains(currentAction) &&
                ((StringUtil.isBlankOrNull(lastAction) ||
                        !insertHasOccurred(eventHistoriesDescending)) ||
                CmmsConstants.INVALID_ACTIONS_BEFORE_UPDATE.contains(lastAction) ||
                (workOrder.workflowState != null && (workOrder.workflowState.currentPosition == EWorkflowStepName.CLOSED.position))))
        {
            errors.add(CmmsConstants.ERROR_UPDATE_OUT_OF_SEQUENCE_OTHER);
            throwOutOfSequenceException(currentAction, lastAction);
        }

        // MAX_CANCEL must follow a valid previous action
        if (CmmsConstants.MAX_CAN.equals(currentAction) &&
                ((StringUtil.isBlankOrNull(lastAction) ||
                        !insertHasOccurred(eventHistoriesDescending)) ||
                !CmmsConstants.VALID_ACTIONS_BEFORE_MAX_CAN.contains(lastAction) ||
                (workOrder.workflowState != null && (workOrder.workflowState.currentPosition == EWorkflowStepName.CLOSED.position)))) {
            errors.add(CmmsConstants.ERROR_UPDATE_OUT_OF_SEQ_CANCEL);
            throwOutOfSequenceException(currentAction, lastAction);
        }
        // MAX_COMP must follow a valid previous action
        if (CmmsConstants.MAX_COMP.equals(currentAction) &&
                (StringUtil.isBlankOrNull(lastAction) ||
                 !insertHasOccurred(eventHistoriesDescending) ||
                 !CmmsConstants.VALID_ACTIONS_BEFORE_MAX_COMP.contains(lastAction) ||
                (workOrder.workflowState != null && workOrder.workflowState.currentPosition == EWorkflowStepName.CLOSED.position))) {
            errors.add(CmmsConstants.ERROR_UPDATE_OUT_OF_SEQ_COMP);
            throwOutOfSequenceException(currentAction, lastAction);
        }
        // MAX_CLOSE must follow valid previous action
        if (CmmsConstants.MAX_CLOSE.equals(currentAction) && (!completetHasOccurred(eventHistoriesDescending) ||
           (workOrder.workflowState != null && (workOrder.workflowState.currentPosition != EWorkflowStepName.FINAL_ACCEPTANCE.position)))) {
            errors.add(CmmsConstants.ERROR_UPDATE_OUT_OF_SEQ_CLOSE);
            throwOutOfSequenceException(currentAction, lastAction);
        }
    }
    
    private boolean completetHasOccurred(List<MaximoEventHistory> maximoEventHistories) {
        boolean retVal = false;
        if (!ListUtil.isEmpty(maximoEventHistories)) {
            for (MaximoEventHistory eventHistory : maximoEventHistories) {
                if (!StringUtil.isBlankOrNull(eventHistory.action) && eventHistory.action.equals(CmmsConstants.MAX_COMP)) {
                    retVal = true;
                    break;
                }
            }
        }
        return retVal;
    }

    private boolean insertHasOccurred(List<MaximoEventHistory> maximoEventHistories) {
        boolean retVal = false;
        if (!ListUtil.isEmpty(maximoEventHistories)) {
            for (MaximoEventHistory eventHistory : maximoEventHistories) {
                if (!StringUtil.isBlankOrNull(eventHistory.action) && eventHistory.action.equals(CmmsConstants.MAX_INSERT)) {
                    retVal = true;
                    break;
                }
            }
        }
        return retVal;
    }

    private void throwOutOfSequenceException(String currentAction, String lastAction) {
        String errorMsg = "Action out of sequence: " + currentAction;
        if (!StringUtil.isBlankOrNull(lastAction)) {
            errorMsg += " (last action was " + lastAction + ")";
        } else {
            errorMsg += " (no previous actions found for this CMMS Work Order)";
        }
        throw new ValidationException(errorMsg);
    }

    public void validateCmmsBusinessContact(CmmsBusinessContact cmmsBusinessContact, List<String> errors) {
        if (cmmsBusinessContact == null) {
            errors.add(CmmsConstants.ERROR_INVALID_BUSINESS_CONTACT);
            throw new ValidationException(
                    "Unable to find one single, valid RP Maintainer Business Contact (with primary personnel) for this Facility");
        }
    }

    public void validateCmmsDefaultSkill(SkillRef defaultSkill, List<String> errors) {
        if (defaultSkill == null) {
            errors.add(CmmsConstants.ERROR_INVALID_SHOP);
            throw new ValidationException("Unable to find default CMMS Shop/Skill (probable data error)");
        }
    }

    public void validateCmmsDefaultExpenseCenter(CmmsExpenseCenter defaultExpenseCenter, List<String> infos, List<String> errors) {
        if (defaultExpenseCenter != null) {
            infos.add(CmmsConstants.INFO_DEFAULT_EXPENSE_CENTER);
        } else {
            errors.add(CmmsConstants.ERROR_INVALID_EXPENSE_CENTER);
            throw new ValidationException("Unable to set Cmms Expense Center even after checking for default");
        }
    }

    public void validateCmmsExpenseCenterManagedByOrganization(CmmsExpenseCenter expenseCenter, String maximoSourceDodaac, List<String> errors) {
        if (expenseCenter == null || expenseCenter.managedByNodeRef == null || !expenseCenter.managedByNodeRef.nodeIdentifier.equals(maximoSourceDodaac)) {
            errors.add(CmmsConstants.ERROR_OTHER);
            throw new UnauthorizedException("Unauthorized access");
        }
    }

    private SkillRef getCorrectSkill(SkillRef specifiedSkill, SkillRef defaultSkill, CmmsBusinessContact cmmsBusinessContact,
                                     boolean skillIsForEntireWorkRequest, List<String> infos, List<String> errors) {
        SkillRef retVal = null;
        if (specifiedSkill != null && businessContactProvidesSkill(cmmsBusinessContact, specifiedSkill)) {
            retVal = specifiedSkill;
        } else if (defaultSkill != null && businessContactProvidesSkill(cmmsBusinessContact, defaultSkill)) {
            retVal = defaultSkill;
            if (skillIsForEntireWorkRequest) {
                infos.add(CmmsConstants.INFO_DEFAULT_SHOP);
            } else {
                infos.add(CmmsConstants.INFO_DEFAULT_SHOP_WORK_PERFORMED);
            }
        } else {
            errors.add(CmmsConstants.ERROR_INVALID_SHOP);
        }
        return retVal;
    }

    private boolean businessContactProvidesSkill(CmmsBusinessContact cmmsBusinessContact, SkillRef skillRef) {
        boolean retVal = false;
        if (cmmsBusinessContact != null
                && cmmsBusinessContact.businessContact != null
                && !ListUtil.isEmpty(cmmsBusinessContact.businessContact.services)
                && skillRef != null) {
            for (Services s : cmmsBusinessContact.businessContact.services) {
                if (StringUtil.safeEquals(s.skillRef.getId(), skillRef.getId())) {
                    retVal = true;
                    break;
                }
            }
        }
        return retVal;
    }

    public SkillRef getWorkRequestLeadSkill(SkillRef workRequestLeadSkill, SkillRef defaultSkill,
                                            CmmsBusinessContact cmmsBusinessContact, List<String> infos, List<String> errors) {
        SkillRef wrLeadSkill
                = getCorrectSkill(workRequestLeadSkill, defaultSkill, cmmsBusinessContact, true, infos, errors);
        if (!ListUtil.isEmpty(errors) || wrLeadSkill == null) {
            throw new ValidationException(
                    "Unable to set lead SkillRef for the WorkOrder: Could not match CMMS Work Request leadcraft to a " +
                            "LogiCole SkillRef, and unable to find default CMMS SkillRef. Probable data issue.");
        }
        return wrLeadSkill;
    }

    public SkillRef getAssignmentSkill(SkillRef specifiedAssignmentSkill, SkillRef defaultSkill,
                                       CmmsBusinessContact cmmsBusinessContact, List<String> infos, List<String> errors) {
        SkillRef assignmentSkill
                = getCorrectSkill(specifiedAssignmentSkill, defaultSkill, cmmsBusinessContact, false, infos, errors);
        if (!ListUtil.isEmpty(errors) || assignmentSkill == null) {
            throw new ValidationException(
                    "Unable to set SkillRef for the Assignment: Could not match CMMS workPerformed leadcraft to a " +
                            "LogiCole SkillRef, and unable to find a default CMMS SkillRef. Probable data issue.");
        }
        return assignmentSkill;
    }

    public void checkForOveruseOfDefaultSkill(int totalAssignmentsWithDefaultSkill, List<String> errors) {
        if (totalAssignmentsWithDefaultSkill > 1) {
            errors.add(CmmsConstants.ERROR_INVALID_SHOP_OVERUSE_OF_DEFAULT);
            throw new ValidationException(
                    "Multiple Assignments set to default CMMS skill (probably missing leadcraft within workPerformed)");
        }
    }

}
