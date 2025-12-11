package logicole.gateway.services.realpropertyproject.workflow.processor;

import logicole.common.datamodels.realpropertyproject.RequirementRef;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.workflow.ERequirementWorkflowActionName;
import logicole.common.general.util.ListUtil;
import logicole.gateway.common.workflow.IWorkflowProcessor;
import logicole.gateway.services.realpropertyproject.RequirementService;

import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

public abstract class ProjectProcessor implements IWorkflowProcessor<RealPropertyProject> {

    @Inject
    protected RequirementService requirementService;

    public void closeAssociatedRequirements(RealPropertyProject project) {
        if (project != null && !ListUtil.isEmpty(project.requirementRefList)) {
            List<String> requirementIds = project.requirementRefList.stream().map(RequirementRef::getId).collect(Collectors.toList());
            for (String requirementId : requirementIds) {
                requirementService.closeWorkflow(requirementId, ERequirementWorkflowActionName.CLOSED_BY_PROJECT);
            }
        }
    }

}
