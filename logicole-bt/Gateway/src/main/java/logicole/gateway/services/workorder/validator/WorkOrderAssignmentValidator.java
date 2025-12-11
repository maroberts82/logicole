package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.businesscontact.Services;
import logicole.common.datamodels.asset.businesscontact.Skill;
import logicole.common.datamodels.workorder.ActualCost;
import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.CostSummary;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.DateUtil;
import logicole.gateway.services.asset.AssetMaintenanceProcedureService;
import logicole.gateway.services.asset.BusinessContactService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class WorkOrderAssignmentValidator {
    @Inject
    private BusinessContactService businessContactService;
    @Inject
    private AssetMaintenanceProcedureService assetMaintenanceProcedureService;

    public void validate(@NotNull Assignment assignment, BusinessContact businessContact) {
        List<Skill> skills = assetMaintenanceProcedureService.getAllSkills();

        Date assignedDate = assignment.assignedDate;
        Date requiredCompletionDate = assignment.requiredCompletionDate;

        if (assignedDate == null) {
            throw new ValidationException("Assigned Date is required");
        }

		if (requiredCompletionDate != null) {
			String assignedDateStr = DateUtil.getFriendlyDateString(assignedDate);
			String requiredCompletionDateStr = DateUtil.getFriendlyDateString(requiredCompletionDate);
			// only compare date part not including time part
			if (requiredCompletionDateStr.compareTo(assignedDateStr) < 0) {
				throw new ValidationException("Required Completion Date cannot be before Assigned Date");
			}
		}

        if (assignment.reason == null) {
            throw new ValidationException("Reason is required");
        }

        if (assignment.businessContactRef == null || businessContact == null) {
            throw new ValidationException("Business Name is required");
        }

    }

    public BusinessContact validateAndReturnBusinessContact(Assignment assignment) {
        if (assignment.businessContactRef == null || assignment.businessContactRef.id == null) {
            throw new ValidationException("Business Contact is required");
        }

        BusinessContact businessContact = businessContactService.getBusinessContactById(assignment.businessContactRef.id);

        if (businessContact == null) {
            throw new ValidationException("Business Contact is required");
        }

        return businessContact;
    }

    public void validateActualCost(@NotNull Assignment assignment, @NotNull ActualCost actualCost) {
        Date servicePerformedDate = actualCost.servicePerformedDate;

        boolean hasCosts = hasCostsAssigned(actualCost);
        if (hasCosts && servicePerformedDate == null) {
            throw new ValidationException("Service Performed Date is required when costs are applied");
        }

        if (servicePerformedDate != null && servicePerformedDate.before(assignment.assignedDate)) {
            throw new ValidationException("Service Performed Date cannot be before Assignment Assigned Date");
        }
    }

    private boolean hasCostsAssigned(ActualCost actualCost) {
        CostSummary costSummary = actualCost.costSummary;
        return costSummary != null && (isValueEntered(costSummary.parts) || isValueEntered(costSummary.labor) || isValueEntered(costSummary.material));
    }

    private boolean isValueEntered(MonetaryValue monetaryValue) {
        return monetaryValue != null && monetaryValue.getDoubleVal() > 0.0D;
    }

    private void validateShop(Assignment assignment, List<Skill> skills) {
        boolean isShopValid = skills != null && !skills.isEmpty()
                && skills.stream().anyMatch(skill -> skill.getId() != null
                && skill.getId().equals(assignment.skillRef.id));

        if (!isShopValid) {
            throw new ValidationException("The shop is not a valid shop.");
        }
    }
    
}
