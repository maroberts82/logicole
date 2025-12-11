package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.*;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderSendForReviewValidator")
public class AssetWorkOrderSendForReviewValidator implements IWorkflowValidator<WorkOrder> {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        boolean isActualCost = false;
        for (Assignment assignment : workOrder.assignments
        ) {
            for (ActualCost actualCost : assignment.actualCosts
            ) {
                if (actualCost.costType.equals(EWorkOrderCostType.ACTUAL)) {
                    isActualCost = true;
                }
            }
        }

        boolean undeterminedInspectionPresent = false;
        for (EquipmentInspection equipment : workOrder.equipmentInspectionList) {
            if (equipment.equipmentInspectionStatus.equals(EEquipmentInspectionStatus.UNDETERMINED.displayText)) {
                undeterminedInspectionPresent = true;
                break;
            }
        }
        if (undeterminedInspectionPresent) {
            throw new WorkflowValidationException("One or more equipment record has inspection status of 'Undetermined'.");
        }
    }
}
