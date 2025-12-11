package logicole.servers.workorder.business.calculation;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.CostSummary;
import logicole.common.datamodels.workorder.WorkOrder;

public class EstimatedCostCalculation implements CostCalculation<WorkOrder> {
    private WorkOrder workOrder;

    public EstimatedCostCalculation(WorkOrder workOrder) {
        this.workOrder = workOrder;
    }

    @Override
    public WorkOrder calculate() {
        updateEstimatedLaborHours();
        updateEstimatedCosts();
        return workOrder;
    }

    private void updateEstimatedLaborHours() {
        workOrder.totalEstimatedLaborHours = 0.0F;

        for (Assignment assignment : workOrder.assignments) {
            assignment.totalAssignmentEstimatedLaborHours = 0.0F;

            if (assignment.estimatedLaborCosts != null) {
                assignment.estimatedLaborCosts.stream()
                        .filter(laborCost -> laborCost.hours != null)
                        .forEach(laborCost -> assignment.totalAssignmentEstimatedLaborHours += laborCost.hours);
            }

            workOrder.totalEstimatedLaborHours += assignment.totalAssignmentEstimatedLaborHours;
        }
    }

    private void updateEstimatedCosts() {
        MonetaryValue totalEstimatedCosts = workOrder.estimatedCostSummary.total;
        workOrder.estimatedCostSummary = resetCostSummary(workOrder.estimatedCostSummary);

        for (Assignment assignment : workOrder.assignments) {
            if (assignment.estimatedCosts == null) {
                assignment.estimatedCosts = new CostSummary();
            }

            assignment.estimatedCosts.total = totalCostSummary(assignment.estimatedCosts);
            addCostSummaries(workOrder.estimatedCostSummary, assignment.estimatedCosts);
        }


        updateSummaryDateIfChangeExists(totalEstimatedCosts, workOrder.estimatedCostSummary);
    }
}
