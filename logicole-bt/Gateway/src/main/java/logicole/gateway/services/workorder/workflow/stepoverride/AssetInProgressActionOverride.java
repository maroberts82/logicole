package logicole.gateway.services.workorder.workflow.stepoverride;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.gateway.common.workflow.IWorkflowStepActionOverride;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;
import java.util.Arrays;
import java.util.List;

@ApplicationScoped
@Named("AssetInProgressActionOverride")
public class AssetInProgressActionOverride implements IWorkflowStepActionOverride<WorkOrder> {

    @Override
    public List<String> determineOverride(String action, WorkflowState workflowState, WorkOrder workflowItem) {
        List<String> actions = null;
        if (workflowItem.isDeferred) {
            actions = Arrays.asList("Open", "Preventative Maintenance Deferred");
        }
        return actions;
    }
}
