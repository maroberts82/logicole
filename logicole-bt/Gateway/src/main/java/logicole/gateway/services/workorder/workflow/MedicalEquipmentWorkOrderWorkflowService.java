package logicole.gateway.services.workorder.workflow;

import logicole.apis.workorder.IMedicalEquipmentWorkOrderWorkflowMicroserviceApi;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.workflow.WorkflowDefinition;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.EWorkflowName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.BaseWorkflowService;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MedicalEquipmentWorkOrderWorkflowService extends BaseWorkflowService<WorkOrder, IMedicalEquipmentWorkOrderWorkflowMicroserviceApi> {

    public WorkflowDefinition getWorkflowByName(String name) {
        return microservice.findCurrentWorkflowByName(name);
    }

    public WorkOrder startUnassigned(WorkOrder workOrder, OrganizationRef organizationRef) {
        return startAction(workOrder, EWorkflowName.STANDARD_MEDICAL_EQUIPMENT_WORK_ORDER.displayText, organizationRef);
    }

    public WorkOrder assign(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.ASSIGN.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder unassign(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.UNASSIGN.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder setWorkInProgress(WorkOrder workOrder, CurrentUser currentUser) {
        // TODO Validate that conditions have been met (e.g. technician assigned)
        this.takeAction(workOrder, EWorkflowActionName.SET_WORK_IN_PROGRESS.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder complete(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.COMPLETE.displayText, currentUser);
        return this.close(workOrder, currentUser);
    }

    public WorkOrder close(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.CLOSE.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder hold(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.HOLD.displayText, currentUser);
        return workOrder;
    }

    public WorkOrder resume(WorkOrder workOrder, CurrentUser currentUser) {
        this.takeAction(workOrder, EWorkflowActionName.RESUME.displayText, currentUser);
        return workOrder;
    }

}
