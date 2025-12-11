package logicole.gateway.services.asset.validation;

import logicole.common.datamodels.asset.classification.Consultant;
import logicole.common.datamodels.asset.classification.ModalityRef;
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
public class ConsultantValidator {

    @Inject
    AssetClassificationService service;
    @Inject
    EquipmentRequestService equipmentRequestService;

    public void validate(@NotNull Consultant consultant, @NotNull String currentOrgId) {
        List<String> errors = new ArrayList<>();

        validateDetails(consultant, errors);
        validateUniqueName(consultant, currentOrgId, errors);

        if (!errors.isEmpty()) {
            String message = String.join("; ", errors);
            throw new ValidationException(message);
        }
    }

    private void validateDetails(@NotNull Consultant consultant, List<String> errors) {
        if (consultant.userProfileRef == null) {
            errors.add("Consultant Name is required");
        }
        if (StringUtil.isEmptyOrNull(consultant.phoneNumber)) {
            errors.add("Phone Number is required");
        }
        if (StringUtil.isEmptyOrNull(consultant.email)) {
            errors.add("Email is required");
        }
    }

    public void validateUniqueName(@NotNull Consultant consultant, @NotNull String currentOrgId, List<String> errors) {
        Consultant existingConsultant = service.getConsultantByProfileIdAndOrg(consultant.getId(), currentOrgId);
        if (existingConsultant != null && !existingConsultant.getId().equals(consultant.getId())) {
            errors.add("Consultant already exists");
        }
    }

    public void validateActiveNERs(@NotNull ModalityRef modalityRef, @NotNull String currentOrgId) {
        List<String> codes = service.getNomenclaturesByModality(modalityRef.getId()).stream().map(n -> n.nomenclatureCode).collect(Collectors.toList());
        List<WorkflowProcessing> workflowProcessings = equipmentRequestService.getNERPendingConsultantReviewsByDeviceCodes(codes, currentOrgId);
        if (!ListUtil.isEmpty(workflowProcessings)) {
            throw new ValidationException(String.format("Cannot remove %s Modality as " +
                    "this Consultant is associated to %d Equipment Requests pending Consultant Review.", modalityRef.name, workflowProcessings.size()));
        }
    }
}
