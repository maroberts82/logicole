package logicole.gateway.services.workorder.workflow.processor;

import logicole.common.datamodels.realpropertyproject.project.RealPropertyProject;
import logicole.common.datamodels.realpropertyproject.project.RealPropertyProjectRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.servers.business.RequestWorkflowData;
import logicole.gateway.services.realpropertyproject.ProjectService;
import logicole.gateway.services.workorder.workflow.util.WorkOrderLegacyWorkflowUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;

@ApplicationScoped
@Named("AssetWorkOrderAssignToProjectProcessor")
public class AssetWorkOrderAssignToProjectProcessor extends AssetWorkOrderProcessor {
    @Inject
    private ProjectService projectService;

    @Override
    public void process(WorkflowState state, WorkOrder workOrder, UserProfile profile, String action) {
        workOrder.closeOutReason = action;
        RealPropertyProject project = projectService.assignWorkOrderToProject(workOrder.projectRef.id, workOrder);
        workOrder.projectRef = (RealPropertyProjectRef) project.getRef();
        workOrderService.updateWorkOrderProject(workOrder.getId(), workOrder.projectRef);
        workOrderService.saveLeavingReviewStepData(workOrder);
        addComment(state, workOrder, action);
    }

    @Override
    public void process(WorkflowState state,
                        WorkOrder workOrder,
                        UserProfile profile,
                        String action,
                        RequestWorkflowData requestWorkflowData) {
        if (requestWorkflowData == null ||
                !requestWorkflowData.getCustomInstructions().contains(WorkOrderLegacyWorkflowUtil.DO_NOT_CREATE_PROJECT_REF)) {
            RealPropertyProject project = projectService.assignWorkOrderToProject(workOrder.projectRef.id, workOrder);
            workOrder.projectRef = (RealPropertyProjectRef) project.getRef();
            workOrderService.updateWorkOrderProject(workOrder.getId(), workOrder.projectRef);
        }

        addComment(state, workOrder, action, requestWorkflowData);
    }

}
