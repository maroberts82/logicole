package logicole.servers.workorder;

import logicole.common.crossservice.workflow.BaseWorkflowMicroservice;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class WorkOrderWorkflowMicroservice extends BaseWorkflowMicroservice<WorkOrder> {

    public WorkOrderWorkflowMicroservice() {
        super("Work Order Workflow");
    }

    @PostConstruct
    public void postConstruct() {
        this.setDatabaseInfo("workOrder", "WorkOrder", WorkOrder.class);
    }

}
