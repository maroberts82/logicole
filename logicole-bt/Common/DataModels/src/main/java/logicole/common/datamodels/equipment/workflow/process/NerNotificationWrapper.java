package logicole.common.datamodels.equipment.workflow.process;

import logicole.common.datamodels.equipment.workflow.WorkflowBuilder;
import logicole.common.datamodels.user.UserProfile;

import java.util.Map;

public class NerNotificationWrapper {
    public Map<String, UserProfile> profileHash;
    public WorkflowBuilder workflowBuilder;
}
