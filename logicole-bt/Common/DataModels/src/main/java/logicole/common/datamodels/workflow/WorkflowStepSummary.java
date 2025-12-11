package logicole.common.datamodels.workflow;

import java.util.ArrayList;
import java.util.List;

public class WorkflowStepSummary {
    public String stepName;
    public boolean isCurrentStep;
    public List<WorkflowAction> stepActions = new ArrayList<>();
    public String message;
    public String workflowActionName;
    public EWorkflowActionType workflowActionType;
}
