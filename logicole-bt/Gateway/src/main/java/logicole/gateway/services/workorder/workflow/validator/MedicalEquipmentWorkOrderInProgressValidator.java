package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ValidationException;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.services.workorder.MedicalEquipmentWorkOrderService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("MedicalEquipmentWorkOrderInProgressValidator")
public class MedicalEquipmentWorkOrderInProgressValidator implements IWorkflowValidator<WorkOrder> {

    @Inject
    private MedicalEquipmentWorkOrderService medicalEquipmentWorkOrderService;

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (!medicalEquipmentWorkOrderService.isWorkOrderCurrentlyAssigned(workOrder)) {
            throw new ValidationException("Before putting Work Order in progress, assignment is required");
        }
    }

}
