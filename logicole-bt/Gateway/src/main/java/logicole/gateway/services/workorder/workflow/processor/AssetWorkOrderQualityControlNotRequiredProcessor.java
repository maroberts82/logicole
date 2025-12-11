package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.Comment;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.QualityEvent;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.RequestWorkflowData;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderQualityControlNotRequiredProcessor")
public class AssetWorkOrderQualityControlNotRequiredProcessor extends AssetWorkOrderQualityEventProcessor {
    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        if (workOrder.newQualityEvent == null) {
            workOrder.newQualityEvent = new QualityEvent();
            workOrder.newComment = new Comment();
            workOrder.newComment.text = "The system determined that Quality Control is Not Required";
        }
        createQualityEvent(state, workOrder, EWorkflowActionName.QUALITY_CONTROL_NOT_REQUIRED);
        addComment(state, workOrder, action);
    }

    @Override
    public void process(WorkflowState state,
                        WorkOrder workOrder,
                        UserProfile profile,
                        String action,
                        RequestWorkflowData requestWorkflowData) {
        if (workOrder.newQualityEvent == null) {
            workOrder.newQualityEvent = new QualityEvent();
            workOrder.newComment = new Comment();
            workOrder.newComment.text = "The system determined that Quality Control is Not Required";
        }

        createQualityEvent(state, workOrder, EWorkflowActionName.QUALITY_CONTROL_NOT_REQUIRED);
        addComment(state, workOrder, action, requestWorkflowData);
    }

}
