package logicole.servers.workorder.dao;

import logicole.common.datamodels.maintenance.EMaintenanceDomain;
import logicole.common.datamodels.workorder.EWorkflowStepName;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Dependent
public class CoreWorkOrderDao extends BaseWorkOrderDao<WorkOrder> {

    private static final String COLLECTION_NAME = "WorkOrder";
    private static final boolean ALLOW_DELETE = true;
    private static final String WORK_ORDER_NUMBER = "workOrderNumber";
    private static final String WORKFLOW_STATE_CURRENT_STEP_NAME = "workflowState.currentStep.name";

    public CoreWorkOrderDao() {
        super(WorkOrder.class, COLLECTION_NAME, WorkOrderRef.class, ALLOW_DELETE);
    }

    public List<WorkOrder> getAssociateWorkOrders(String workOrderId) {
        WorkOrder workOrder = findById(workOrderId);
        List<String> associateWorkOrderNumbers = workOrder.associateWorkOrders.stream().map(associateWorkOrder -> associateWorkOrder.workOrderNumber).collect(Collectors.toList());
        Query<WorkOrder> query = getQuery();
        query.field(WORK_ORDER_NUMBER).in(associateWorkOrderNumbers);
        return query.asList();
    }

    public List<WorkOrder> getAssociateAndNonAssociateWorkOrders(String workOrderId) {
        // TODO - Might need to be updated to account for Domain and to be scoped to Facility once ME facility is populated
        WorkOrder workOrder = findById(workOrderId);
        List<String> associateWorkOrderNumbers = workOrder.associateWorkOrders.stream().map(associateWorkOrder -> associateWorkOrder.workOrderNumber).collect(Collectors.toList());
        Query<WorkOrder> query = getQuery();
        query.or(
                query.and(
                        createDomainQueryCriteria(query, EMaintenanceDomain.REAL_PROPERTY),
                        query.criteria(WORK_ORDER_NUMBER).notEqual(workOrder.workOrderNumber),
                        query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME).exists(),
                        query.criteria(WORKFLOW_STATE_CURRENT_STEP_NAME).hasNoneOf(Arrays.asList(EWorkflowStepName.SCHEDULED.displayText, EWorkflowStepName.CLOSED.displayText, "", null))
                ),
                query.field(WORK_ORDER_NUMBER).in(associateWorkOrderNumbers)
        );
        return query.asList();
    }

    public WorkOrder findByWorkOrderNumber(String workOrderNumber) {
        Query<WorkOrder> query = getQuery();
        query.field(WORK_ORDER_NUMBER).equal(workOrderNumber);
        return query.get();
    }

    public WorkOrder updateAssociateWorkOrders(WorkOrder workOrder) {
        Query<WorkOrder> query = getQuery();
        query.field("_id").equal(new ObjectId(workOrder.getId()));
        UpdateOperations<WorkOrder> updateOperations = getDatabaseOperation();
        updateOperations.set("associateWorkOrders", workOrder.associateWorkOrders);
        return findOneAndUpdate(query, updateOperations);
    }
}
