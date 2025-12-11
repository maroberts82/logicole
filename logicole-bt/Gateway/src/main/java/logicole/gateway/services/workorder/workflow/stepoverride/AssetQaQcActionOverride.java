package logicole.gateway.services.workorder.workflow.stepoverride;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowStepActionOverride;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
@Named("AssetQaQcActionOverride")
public class AssetQaQcActionOverride implements IWorkflowStepActionOverride<WorkOrder> {

    @Override
    public List<String> determineOverride(String action, WorkflowState workflowState, WorkOrder workflowItem) {
        List<String> actions = null;
        if ("Fail".equals(action)) {
            actions = Arrays.asList("Fail", "Rework");
        }
        return actions;
    }
}
