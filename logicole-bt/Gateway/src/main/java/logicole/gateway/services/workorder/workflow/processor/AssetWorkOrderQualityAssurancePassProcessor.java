package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.RequestWorkflowData;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderQualityAssurancePassProcessor")
public class AssetWorkOrderQualityAssurancePassProcessor extends AssetWorkOrderQualityEventProcessor {

    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        createQualityEvent(state, workOrder, EWorkflowActionName.QUALITY_ASSURANCE_PASS);
        addComment(state, workOrder, action);
    }

    @Override
    public void process(WorkflowState state,
                        WorkOrder workOrder,
                        UserProfile profile,
                        String action,
                        RequestWorkflowData requestWorkflowData) {
        createQualityEvent(state, workOrder, EWorkflowActionName.QUALITY_ASSURANCE_PASS);
        addComment(state, workOrder, action, requestWorkflowData);
    }

}
