package logicole.gateway.services.workorder.workflow.rule;

import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.EWorkflowName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;
import logicole.gateway.common.workflow.IWorkflowVisibilityRule;
import logicole.gateway.services.workorder.MedicalEquipmentWorkOrderService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("MedicalEquipmentWorkOrderInProgressVisibilityRule")
public class MedicalEquipmentWorkOrderInProgressVisibilityRule implements IWorkflowVisibilityRule<WorkOrder> {

    @Inject
    private MedicalEquipmentWorkOrderService medicalEquipmentWorkorderService;

    @Override
    public boolean isVisible(WorkflowAction workflowAction, WorkOrder workflowItem) {
        if (!EWorkflowName.STANDARD_MEDICAL_EQUIPMENT_WORK_ORDER.displayText.equals(workflowItem.workflowState.workflowDefinitionRef.name) ||
                !EWorkflowActionName.SET_WORK_IN_PROGRESS.displayText.equals(workflowAction.name)) {
            throw new ApplicationException("Invalid use of this visibility rule");
        }
        return medicalEquipmentWorkorderService.isWorkOrderCurrentlyAssigned(workflowItem);
    }

    @Override
    public boolean isActionAllowedConsecutively() {
        return false;
    }

}


