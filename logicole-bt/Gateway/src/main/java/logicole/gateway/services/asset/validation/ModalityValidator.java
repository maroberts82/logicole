package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.classification.Consultant;
import logicole.common.datamodels.asset.classification.Modality;
import logicole.common.datamodels.equipment.workflow.process.WorkflowProcessing;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.services.asset.AssetClassificationService;
import logicole.gateway.services.equipment.EquipmentRequestService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class ModalityValidator {

    @Inject
    AssetClassificationService service;
    @Inject
    EquipmentRequestService equipmentRequestService;

    public void validate(@NotNull Modality modality, @NotNull String currentOrgId) {
        List<String> errors = new ArrayList<>();

        validateDetails(modality, errors);
        validateUniqueName(modality, currentOrgId, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    public void validateActiveNERs(@NotNull String modalityId, @NotNull String currentOrgId) {
        List<String> codes = service.getNomenclaturesByModality(modalityId).stream().map(n -> n.nomenclatureCode).collect(Collectors.toList());
        List<WorkflowProcessing> workflowProcessings = equipmentRequestService.getNERPendingConsultantReviewsByDeviceCodes(codes, currentOrgId);
        if (!ListUtil.isEmpty(workflowProcessings)) {
            throw new ValidationException(String.format("Cannot set this Modality to Inactive as " +
                    "it is associated to %d Equipment Requests pending Consultant Review.", workflowProcessings.size()));
        }
    }

    public void validateConsultantsInActiveNERs(@NotNull String modalityId, @NotNull List<Consultant> consultantsBeingRemoved,
                                                @NotNull String currentOrgId) {
        List<String> codes = service.getNomenclaturesByModality(modalityId).stream().map(n -> n.nomenclatureCode).collect(Collectors.toList());

        Consultant consultantRemovedWithActiveRequests = new Consultant();
        List<WorkflowProcessing> workflowProcessings = new ArrayList<>();
        for (Consultant consultant : consultantsBeingRemoved) {
            workflowProcessings = equipmentRequestService.getNERPendingConsultantReviewsByDeviceCodesAndConsultantId(codes, consultant.userProfileRef.getId(), currentOrgId);

            if (!ListUtil.isEmpty(workflowProcessings)) {
                consultantRemovedWithActiveRequests = consultant;
                break;
            }
        }

        if (!StringUtil.isEmptyOrNull(consultantRemovedWithActiveRequests.getId())) {
            throw new ValidationException(String.format("Cannot remove Consultant %s " +
                    "as they are associated to %d Equipment Requests pending Consultant Review.", consultantRemovedWithActiveRequests.userProfileRef.fullName, workflowProcessings.size()));
        }
    }

    private void validateDetails(@NotNull Modality modality, List<String> errors) {
        if (StringUtil.isEmptyOrNull(modality.name)) {
            errors.add("Modality Name is required");
        }
    }

    public void validateUniqueName(@NotNull Modality modality, @NotNull String currentOrgId, List<String> errors) {
        Modality existingModality = service.getModalityByNameAndOrg(modality.name, currentOrgId);
        if (existingModality != null && !existingModality.getId().equals(modality.getId())) {
            errors.add("Modality Name already exists");
        }
    }
}
