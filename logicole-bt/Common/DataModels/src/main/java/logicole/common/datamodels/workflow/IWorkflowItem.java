package logicole.common.datamodels.workflow;

public interface IWorkflowItem {

    WorkflowState getWorkflowState();

    void setWorkflowState(WorkflowState workflowState);

    String getId();

}
