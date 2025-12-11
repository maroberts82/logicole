package logicole.gateway.services.realpropertyproject.workflow.validator;

import logicole.common.datamodels.realpropertyproject.lookupdata.project.ProjectTypeRef;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.general.util.ListUtil;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Named;

@ApplicationScoped
@Named("ProjectAcceptValidator")
public class ProjectAcceptValidator implements IWorkflowValidator<RealPropertyProject> {
    @Override
    public void validate(WorkflowState workflowState, RealPropertyProject project) {
        if (!ListUtil.isEmpty(project.projectClassification.rpirTypeRefList)) {
            for (ProjectTypeRef type : project.projectClassification.rpirTypeRefList) {
                if ("Capital Improvement".equals(type.type)) {
                    if (project.capitalImprovement == null ||
                            project.capitalImprovement.capitalImproveReasonRef == null ||
                            project.capitalImprovement.capitalImproveReasonRef.code == null ||
                            project.capitalImprovement.placedInServiceDate == null ||
                            project.capitalImprovement.estimatedUsefulQuantity == 0 ||
                            project.capitalImprovement.recordedCost == null) {
                        throw new WorkflowValidationException("Capital Improvement data must be entered prior to Accept");
                    }
                    break;
                }
            }
        }
    }
}
