package logicole.common.datamodels.workflow;

import logicole.common.datamodels.user.RoleRef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorkflowStepDefinition {
    public String name;
    public int position;
    public boolean isEndOfWorkflow;
    public List<WorkflowAction> workflowActions = new ArrayList<>();
    public String stepExitValidatorCdiName;
    public boolean allowHold;
    public Map<String, String> attributes = new HashMap<>();
    public List<RoleRef> roles = new ArrayList<>();
}
