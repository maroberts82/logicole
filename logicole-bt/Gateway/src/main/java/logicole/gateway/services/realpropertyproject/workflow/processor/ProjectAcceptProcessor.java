package logicole.gateway.services.realpropertyproject.workflow.processor;

import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.gateway.services.realpropertyproject.RequirementService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("ProjectAcceptProcessor")
public class ProjectAcceptProcessor extends ProjectProcessor {
    @Inject
    protected RequirementService requirementService;

    public void process(WorkflowState state, RealPropertyProject project, UserProfile profile, String action) {
        closeAssociatedRequirements(project);
    }
}
