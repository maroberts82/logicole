package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.RequestWorkflowData;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;
import logicole.gateway.services.realpropertyproject.ProjectService;
import logicole.gateway.services.workorder.workflow.util.WorkOrderLegacyWorkflowUtil;
import org.apache.commons.lang3.StringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;

@ApplicationScoped
@Named("AssetWorkOrderAssignToProjectValidator")
public class AssetWorkOrderAssignToProjectValidator implements IWorkflowValidator<WorkOrder> {
    @Inject
    private ProjectService projectService;

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {
        validateNewComment(workOrder);
        validateFacility(workOrder);
        validateProjectInfo(workOrder);
    }

    @Override
    public void validate(WorkflowState workflowState,
                         WorkOrder workOrder,
                         RequestWorkflowData requestWorkflowData) {
        validateNewComment(workOrder);
        validateFacility(workOrder);

        if (requestWorkflowData == null ||
                !requestWorkflowData.getCustomInstructions().contains(WorkOrderLegacyWorkflowUtil.DO_NOT_CREATE_PROJECT_REF)) {
            validateProjectInfo(workOrder);
        }
    }

    private void validateNewComment(WorkOrder workOrder) {
        if (workOrder.newComment == null
                || StringUtils.isBlank(workOrder.newComment.text)) {
            throw new WorkflowValidationException("A reason is required to assign a work order to a project.");
        }
    }

    private void validateFacility(WorkOrder workOrder) {
        if (workOrder.facilityRef == null || workOrder.facilityRef.id == null) {
            throw new WorkflowValidationException("A facility is required to be able to assign the work order to a project.");
        }
    }

    private void validateProjectInfo(WorkOrder workOrder) {
        if (workOrder.projectRef == null || workOrder.projectRef.id == null) {
            throw new WorkflowValidationException("A project is required.");
        }

        List<RealPropertyProject> validProjects = projectService.getProjectsByFacilityId(workOrder.facilityRef.id);

        if (validProjects == null || validProjects.isEmpty()) {
            throw new WorkflowValidationException("There are no valid projects to assign the work order to.");
        }

        long count = validProjects.stream()
                .filter(project -> project.getId() != null && workOrder.projectRef.id.equals(project.getId())).count();

        if (count == 0) {
            throw new WorkflowValidationException("The project is not valid to be able to assign the work order to.");
        }
    }

}
