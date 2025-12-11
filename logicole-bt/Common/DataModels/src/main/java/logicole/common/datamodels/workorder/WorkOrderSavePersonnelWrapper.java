package logicole.common.datamodels.workorder;

public class WorkOrderSavePersonnelWrapper {
    public WorkOrder workOrder;
    public EWorkflowActionNeeded workflowActionNeeded;

    public enum EWorkflowActionNeeded {
        ASSIGN,
        UNASSIGN,
        NO_ACTION_NEEDED
    }

}
