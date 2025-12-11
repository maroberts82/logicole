package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.Comment;
import logicole.common.datamodels.workorder.EWorkflowActionName;
import logicole.common.datamodels.workorder.QualityEvent;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderQualityAssuranceNotPerformedProcessor")
public class AssetWorkOrderQualityAssuranceNotPerformedProcessor extends AssetWorkOrderQualityEventProcessor {
    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        if (workOrder.newQualityEvent == null) {
            workOrder.newQualityEvent = new QualityEvent();
            if(workOrder.newComment == null || StringUtil.isBlankOrNull(workOrder.newComment.text)) {
                workOrder.newComment = new Comment();
                workOrder.newComment.text = "The system determined that Quality Assurance will not be Performed";
            }
        }
        createQualityEvent(state, workOrder, EWorkflowActionName.QUALITY_ASSURANCE_NOT_PERFORMED);
        addComment(state, workOrder, action);
    }
}
