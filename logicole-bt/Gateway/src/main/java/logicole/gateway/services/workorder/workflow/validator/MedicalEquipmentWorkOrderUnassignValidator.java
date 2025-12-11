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
@Named("MedicalEquipmentWorkOrderUnassignValidator")
public class MedicalEquipmentWorkOrderUnassignValidator implements IWorkflowValidator<WorkOrder> {

    @Inject
    private MedicalEquipmentWorkOrderService medicalEquipmentWorkOrderService;

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        if (medicalEquipmentWorkOrderService.isWorkOrderOnHold(workOrder)) {
            throw new ValidationException("Work Order is on hold. Must resume before change can be made.");
        }
    }

}
