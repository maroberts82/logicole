package logicole.common.datamodels.workflow;

import logicole.common.datamodels.user.RoleRef;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WorkflowAction {
    public String name;
    public List<RoleRef> roles = new ArrayList<>();
    public String actionValidatorCdiName;
    public String actionProcessorCdiName;
    public String actionVisibilityCdiName;
    public String apiEndpointName;
    public int nextStepPosition;
    public String icon;
    public EWorkflowActionType type;
    public String element;
    public String message;
    public boolean isVisible = true;
    public String actionOverrideName;
    public List<String> addStateProperties = new ArrayList<>();
    public List<String> removeStateProperties = new ArrayList<>();
    public Map<String, String> attributes = new HashMap<>();
    public boolean isDefault;
}
