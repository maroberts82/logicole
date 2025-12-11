package logicole.servers.equipment.business;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.equipment.request.EquipmentRequest;
import logicole.common.datamodels.equipment.request.EquipmentRequestType;
import logicole.common.datamodels.equipment.request.ExtraItem;
import logicole.common.datamodels.equipment.request.ReplacementItem;
import logicole.common.datamodels.equipment.request.RequestInformation;
import logicole.common.datamodels.equipment.request.RequestPrioritization;
import logicole.common.datamodels.equipment.request.RequestedEquipment;
import logicole.common.datamodels.equipment.request.SuggestedSource;
import logicole.common.datamodels.equipment.request.TrainingItem;
import logicole.common.datamodels.equipment.workflow.process.EDmlssStatus;
import logicole.common.datamodels.equipment.workflow.process.EWorkflowLevelStatus;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import org.apache.commons.lang3.BooleanUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class RequestValidator extends BaseManager {

    @Inject
    RequestPrioritizationManager requestPrioritizationManager;
    @Inject
    WorkflowProcessingManager workflowProcessingManager;

    private static final List<String> TYPE_CODES_VALIDATION = new ArrayList<>(Arrays.asList("N", "U", "A"));

    public void validate(EquipmentRequest request) throws ValidationException {
        List<String> errors = new ArrayList<>();
        RequestInformation rInfo = request.requestInformation;
        validateRequestInformation(rInfo, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }

    }

    void validateRequestInformation(RequestInformation rInfo,
                                    List<String> errors) {

        if (rInfo == null) {
            errors.add("RequestInformation is required");
            return;
        }

        if (rInfo.criticalCode == null) {
            errors.add("Request Information - Criticality Code required");
        }

        if (rInfo.customer == null) {
            errors.add("Request Information - Customer required");
        }

        if (rInfo.missionImpact == null) {
            errors.add("Request Information - Mission Impact required");
        }

        if (rInfo.submitter == null || rInfo.submitter.nodeRef == null) {
            errors.add("Request Information - Organization required");
        }

        if (rInfo.requestNumber == null) {
            errors.add("Request Information - Request Number required");
        }

        if (rInfo.requestReason == null) {
            errors.add("Request Information - Request Reason required");
        }

        if (rInfo.requestTitle == null) {
            errors.add("Request Information - Request Title required");
        }

        if (rInfo.requestType == null) {
            errors.add("Request Information - Request Type required");
        }

        RequestedEquipment equip = rInfo.equipment;
        validateEquipment(equip, errors);

        List<ExtraItem> extraItems = rInfo.extraItems;
        validateExtraItems(extraItems, errors);

        List<SuggestedSource> suggestedSources = rInfo.suggestedSources;
        validateSuggestedSources(suggestedSources, errors);

        Integer quantity = rInfo.quantityRequested;
        if (quantity == null || quantity <= 0) {
            errors.add("Request Information - Quantity requested required");
        }

        validateRequestTypeCode(rInfo, errors);
        validateDelivery(rInfo, errors);

        List<TrainingItem> trainingItems = rInfo.training;
        validateTraining(trainingItems, errors);
    }

    void validateTraining(List<TrainingItem> trainingItems, List<String> errors) {

        for (TrainingItem item : trainingItems) {
            if (item.trainees == null) {
                errors.add("Request Information - Training item trainees required");
            }
            Integer people = item.people;
            if (people == null || people == 0) {
                errors.add("Request Information - Training item people required");
            }
            if (item.people == null) {
                errors.add("Request Information - Training item people required");
            }
        }
    }

    void validateDelivery(RequestInformation rInfo, List<String> errors) {

        if (rInfo.requestedDeliveryDate != null && rInfo.requestedDeliveryDateReason == null) {
            errors.add("Request Information - delivery reason required");
        }

    }

    void validateRequestTypeCode(RequestInformation rInfo, List<String> errors) {
        EquipmentRequestType type = rInfo.requestType;
        if (type != null && type.code != null) {
            String code = type.code;
            List<ReplacementItem> replacedItems = rInfo.replacedItems;

            if (TYPE_CODES_VALIDATION.contains(code) && (replacedItems == null || replacedItems.isEmpty())) {
                errors.add("Request Information - Type code is invalid");
            }
        }

    }

    void validateSuggestedSources(List<SuggestedSource> suggestedSources, List<String> errors) {
        boolean isValid = false;

        if (suggestedSources != null && !suggestedSources.isEmpty()) {
            for (SuggestedSource ssi : suggestedSources) {
                if (ssi.sourceName == null) {
                    errors.add("Request Information - Suggested Source name required");
                }
                if (ssi.primarySource && Boolean.TRUE.compareTo(ssi.primarySource) == 0) {
                    if (isValid) {
                        isValid = false;
                        // only one selected source
                        break;
                    } else {
                        isValid = true;
                    }
                }
            }
        }

        if (!isValid) {
            errors.add("Request Information - One Suggested Source must be primary ");
        }
    }

    void validateExtraItems(List<ExtraItem> extraItems, List<String> errors) {

        for (ExtraItem item : extraItems) {
            if (item.type == null) {
                errors.add("Request Information - Extra item types are required");
                break;
            }
        }
    }

    void validateEquipment(RequestedEquipment equip, List<String> errors) {
        if (equip.manufacturer == null) {
            errors.add("Request Information - Equipment manufacturer required");
        }
        
        if (equip.nomenclature == null) {
            errors.add("Request Information - Equipment nomenclature required");
        }

        Float unitCost = equip.unitCost;
        if (unitCost == null) {
            errors.add("Request Information - Equipment Unit Cost required");
        }

        if (equip.mecRef == null && equip.characteristics == null) {
            errors.add("Request Information - Equipment Characteristics is required");
        }

        if (equip.catalogId == null && equip.description == null) {
            errors.add("Request Information - Equipment Description is required");
        }
    }

    public void validateRemovePriority(String requestPrioritizationId) throws ValidationException {
        List<String> errors = new ArrayList<>();
        RequestPrioritization persistedRequestPrioritization = requestPrioritizationManager.getRequestPrioritizationById(requestPrioritizationId);

        if (persistedRequestPrioritization == null) {
            errors.add("Request Prioritization record does not exist");
        }

        String requestId = persistedRequestPrioritization != null ? persistedRequestPrioritization.equipmentRequestId : "";
        WorkflowProcessing persistedWorkflowProcessing = workflowProcessingManager.getWorkflowProcessById(requestId);

        if (persistedWorkflowProcessing != null && !StringUtil.isEmptyOrNull(persistedWorkflowProcessing.currentStatus)
                && !persistedWorkflowProcessing.currentStatus.equals(EWorkflowLevelStatus.CANCELLED.toString())
                && !persistedWorkflowProcessing.currentStatus.equals(EWorkflowLevelStatus.REJECTED.toString())
                && (!persistedWorkflowProcessing.currentStatus.equals(EWorkflowLevelStatus.APPROVED.toString())
                        || persistedWorkflowProcessing.dmlssStatus.equals(EDmlssStatus.SENT_TO_PRIORITIZATION.toString()))) {
            errors.add("Equipment Request is in not in correct status to delete the Prioritization");
        }

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    public void validateSendOrCancelPriority(List<RequestPrioritization> prioritizations) throws ValidationException {
        List<String> errors = new ArrayList<>();

        List<String> prioritizationIds;
        if (!ListUtil.isEmpty(prioritizations)) {
            prioritizationIds = prioritizations.stream()
                    .filter(prioritization -> BooleanUtils.isTrue(prioritization.selected))
                    .map(PersistedEntity::getId).collect(Collectors.toList());

            List<RequestPrioritization> persistedRequestPrioritizations = requestPrioritizationManager.getRequestPrioritizationsByIds(prioritizationIds);

            List<String> requestIds;
            if (!ListUtil.isEmpty(persistedRequestPrioritizations)) {
                requestIds = persistedRequestPrioritizations.stream()
                        .map(persistedRequestPrioritization -> persistedRequestPrioritization.equipmentRequestId).collect(Collectors.toList());

                List<WorkflowProcessing> persistedWorkflowProcessing = workflowProcessingManager.getByRequestIds(requestIds);

                Optional<WorkflowProcessing> workflowProcessWithError = persistedWorkflowProcessing.stream()
                        .filter(wp -> wp == null
                                || !wp.currentStatus.equals(EWorkflowLevelStatus.APPROVED.toString())
                                || !wp.dmlssStatus.equals(EDmlssStatus.SENT_TO_PRIORITIZATION.toString())
                        ).findFirst();

                if (workflowProcessWithError.isPresent()) {
                    errors.add("At least 1 Equipment Request is not in correct status");
                }
            }

            if (!errors.isEmpty()) {
                String message = String.join("; ", errors);
                throw new ValidationException(message);
            }
        }
    }
}
