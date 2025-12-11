package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.util.ListUtil;
import logicole.common.servers.business.RequestWorkflowData;
import logicole.gateway.services.workorder.workflow.util.WorkOrderLegacyWorkflowUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderQualityAssuranceFailValidator")
public class AssetWorkOrderQualityAssuranceFailValidator extends AssetWorkOrderQualityEventValidator {

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        super.validate(workflowState, workOrder);
        validateThatBusinessContactIsRequired(workOrder);
        validateThatPersonnelIsRequired(workOrder);
        validateThatEvaluationDateIsRequired(workOrder);
        validateEvaluationDate(workflowState, workOrder);
        validateEvaluationHours(workOrder);
        validateThatCommentIsRequired(workOrder);
    }

    @Override
    public void validate(WorkflowState workflowState,
                         WorkOrder workOrder,
                         RequestWorkflowData requestWorkflowData) {
        validateThatCommentIsRequired(workOrder);

        if (requestWorkflowData == null ||
                ListUtil.isEmpty(requestWorkflowData.getCustomInstructions()) ||
                !requestWorkflowData.getCustomInstructions().contains(WorkOrderLegacyWorkflowUtil.DO_NOT_CREATE_QA_EVENT)) {
            super.validate(workflowState, workOrder);
            validateThatBusinessContactIsRequired(workOrder);
            validateThatPersonnelIsRequired(workOrder);
            validateThatEvaluationDateIsRequired(workOrder);
            validateEvaluationDate(workflowState, workOrder);
            validateEvaluationHours(workOrder);
        }
    }

}
