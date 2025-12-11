package logicole.servers.workorder.business.calculation;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.workorder.ActualCost;
import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.EWorkOrderCostType;
import logicole.common.datamodels.workorder.WorkOrder;

public class ActualCostCalculation implements CostCalculation<WorkOrder> {
    private WorkOrder workOrder;

    public ActualCostCalculation(WorkOrder workOrder) {
        this.workOrder = workOrder;
    }

    @Override
    public WorkOrder calculate() {
        resetLaborHours();

        MonetaryValue totalActualCost = workOrder.actualCostSummary.total;
        MonetaryValue totalReworkCost = workOrder.reworkCostSummary.total;
        MonetaryValue totalQualityControlReworkCost = workOrder.qualityControlReworkCostSummary.total;
        MonetaryValue totalQualityAssuranceReworkCost = workOrder.qualityAssuranceReworkCostSummary.total;
        MonetaryValue totalFinalAcceptanceReworkCost = workOrder.finalAcceptanceReworkCostSummary.total;

        workOrder.actualCostSummary = resetCostSummary(workOrder.actualCostSummary);
        workOrder.reworkCostSummary = resetCostSummary(workOrder.reworkCostSummary);
        workOrder.qualityControlReworkCostSummary = resetCostSummary(workOrder.qualityControlReworkCostSummary);
        workOrder.qualityAssuranceReworkCostSummary = resetCostSummary(workOrder.qualityAssuranceReworkCostSummary);
        workOrder.finalAcceptanceReworkCostSummary = resetCostSummary(workOrder.finalAcceptanceReworkCostSummary);

        calculateAssignmentsActualCosts(workOrder);

        updateSummaryDateIfChangeExists(totalActualCost, workOrder.actualCostSummary);
        updateSummaryDateIfChangeExists(totalReworkCost, workOrder.reworkCostSummary);
        updateSummaryDateIfChangeExists(totalQualityControlReworkCost, workOrder.qualityControlReworkCostSummary);
        updateSummaryDateIfChangeExists(totalQualityAssuranceReworkCost, workOrder.qualityAssuranceReworkCostSummary);
        updateSummaryDateIfChangeExists(totalFinalAcceptanceReworkCost, workOrder.finalAcceptanceReworkCostSummary);

        return workOrder;
    }

    public WorkOrder calculateSummary() {

        MonetaryValue totalActualCost = workOrder.actualCostSummary.total;
        MonetaryValue totalReworkCost = workOrder.reworkCostSummary.total;
        MonetaryValue totalQualityControlReworkCost = workOrder.qualityControlReworkCostSummary.total;
        MonetaryValue totalQualityAssuranceReworkCost = workOrder.qualityAssuranceReworkCostSummary.total;
        MonetaryValue totalFinalAcceptanceReworkCost = workOrder.finalAcceptanceReworkCostSummary.total;

        calculateAssignmentsActualCosts(workOrder);

        return workOrder;
    }

    private void resetLaborHours() {
        workOrder.totalActualLaborHours = 0.0F;
        workOrder.totalReworkLaborHours = 0.0F;
        workOrder.totalQualityControlReworkLaborHours = 0.0F;
        workOrder.totalQualityAssuranceReworkLaborHours = 0.0F;
        workOrder.totalFinalAcceptanceReworkLaborHours = 0.0F;
    }

    private void calculateAssignmentsActualCosts(WorkOrder workOrder) {
        for (Assignment assignment : workOrder.assignments) {
            calculateAssignmentActualCosts(assignment);
            addAssignmentCostTotalsToWorkOrder(assignment);
            addAssignmentLaborHoursToWorkOrder(assignment);
        }
    }

    private void addAssignmentCostTotalsToWorkOrder(Assignment assignment) {
        addCostSummaries(workOrder.actualCostSummary, assignment.actualCostSummary);
        addCostSummaries(workOrder.reworkCostSummary, assignment.reworkCosts);
        addCostSummaries(workOrder.qualityControlReworkCostSummary, assignment.qualityControlReworkCosts);
        addCostSummaries(workOrder.qualityAssuranceReworkCostSummary, assignment.qualityAssuranceReworkCosts);
        addCostSummaries(workOrder.finalAcceptanceReworkCostSummary, assignment.finalAcceptanceReworkCosts);
    }

    private void addAssignmentLaborHoursToWorkOrder(Assignment assignment) {
        workOrder.totalActualLaborHours += assignment.totalAssignmentActualLaborHours;
        workOrder.totalReworkLaborHours += assignment.totalAssignmentReworkLaborHours;
        workOrder.totalQualityControlReworkLaborHours += assignment.totalAssignmentQualityControlReworkLaborHours;
        workOrder.totalQualityAssuranceReworkLaborHours += assignment.totalAssignmentQualityAssuranceReworkLaborHours;
        workOrder.totalFinalAcceptanceReworkLaborHours += assignment.totalAssignmentFinalAcceptanceReworkLaborHours;
    }

    private void calculateAssignmentActualCosts(Assignment assignment) {
        // Assignment Factory Call?

        resetAssignmentLaborHours(assignment);

        MonetaryValue totalActualCost = assignment.actualCostSummary.total;
        MonetaryValue totalReworkCosts = assignment.reworkCosts.total;
        MonetaryValue totalQualityControlReworkCosts = assignment.qualityControlReworkCosts == null ? MonetaryValue.ZERO: assignment.qualityControlReworkCosts.total;
        MonetaryValue totalQualityAssuranceReworkCosts = assignment.qualityAssuranceReworkCosts == null ? MonetaryValue.ZERO: assignment.qualityAssuranceReworkCosts.total;
        MonetaryValue totalFinalAcceptanceReworkCosts = assignment.finalAcceptanceReworkCosts == null ? MonetaryValue.ZERO: assignment.finalAcceptanceReworkCosts.total;

        assignment.actualCostSummary = resetCostSummary(assignment.actualCostSummary);
        assignment.reworkCosts = resetCostSummary(assignment.reworkCosts);
        assignment.qualityControlReworkCosts = resetCostSummary(assignment.qualityControlReworkCosts);
        assignment.qualityAssuranceReworkCosts = resetCostSummary(assignment.qualityAssuranceReworkCosts);
        assignment.finalAcceptanceReworkCosts = resetCostSummary(assignment.finalAcceptanceReworkCosts);

        if (assignment.actualCosts != null) {
            calculateActualCosts(assignment);
        }

        sumAssignmentReworkLaborAndCosts(assignment);

        updateSummaryDateIfChangeExists(totalActualCost, assignment.actualCostSummary);
        updateSummaryDateIfChangeExists(totalReworkCosts, assignment.reworkCosts);
        updateSummaryDateIfChangeExists(totalQualityControlReworkCosts, assignment.qualityControlReworkCosts);
        updateSummaryDateIfChangeExists(totalQualityAssuranceReworkCosts, assignment.qualityAssuranceReworkCosts);
        updateSummaryDateIfChangeExists(totalFinalAcceptanceReworkCosts, assignment.finalAcceptanceReworkCosts);
    }

    private void resetAssignmentLaborHours(Assignment assignment) {
        assignment.totalAssignmentActualLaborHours = 0.0F;
        assignment.totalAssignmentReworkLaborHours = 0.0F;
        assignment.totalAssignmentQualityControlReworkLaborHours = 0.0F;
        assignment.totalAssignmentQualityAssuranceReworkLaborHours = 0.0F;
        assignment.totalAssignmentFinalAcceptanceReworkLaborHours = 0.0F;
    }

    private void sumAssignmentReworkLaborAndCosts(Assignment assignment) {
        assignment.totalAssignmentReworkLaborHours += assignment.totalAssignmentQualityControlReworkLaborHours;
        assignment.totalAssignmentReworkLaborHours += assignment.totalAssignmentQualityAssuranceReworkLaborHours;
        assignment.totalAssignmentReworkLaborHours += assignment.totalAssignmentFinalAcceptanceReworkLaborHours;

        addCostSummaries(assignment.reworkCosts, assignment.qualityControlReworkCosts);
        addCostSummaries(assignment.reworkCosts, assignment.qualityAssuranceReworkCosts);
        addCostSummaries(assignment.reworkCosts, assignment.finalAcceptanceReworkCosts);
    }

    private void calculateActualCosts(Assignment assignment) {
        for (ActualCost actualCost : assignment.actualCosts) {
            actualCost.costSummary = createEmptyCostSummaryIfNull(actualCost.costSummary);
            actualCost.costSummary.total = totalCostSummary(actualCost.costSummary);

            if (isActualCostOfType(actualCost, EWorkOrderCostType.QUALITY_CONTROL_REWORK)) {
                addActualCostToAssignmentQualityControlCosts(actualCost, assignment);
            } else if (isActualCostOfType(actualCost, EWorkOrderCostType.QUALITY_ASSURANCE_REWORK)) {
                addActualCostToAssignmentQualityAssuranceCosts(actualCost, assignment);
            } else if (isActualCostOfType(actualCost, EWorkOrderCostType.FINAL_ACCEPTANCE_REWORK)) {
                addActualCostToAssignmentFinalAcceptanceCosts(actualCost, assignment);
            } else {
                addActualCostToAssignmentActualCosts(actualCost, assignment);
            }
        }
    }

    private boolean isActualCostOfType(ActualCost actualCost, EWorkOrderCostType costType) {
        return actualCost.costType != null && costType.equals(actualCost.costType);
    }

    private void addActualCostToAssignmentQualityControlCosts(ActualCost actualCost, Assignment assignment) {
        addCostSummaries(assignment.qualityControlReworkCosts, actualCost.costSummary);

        if (actualCost.laborHours != null) {
            assignment.totalAssignmentQualityControlReworkLaborHours += actualCost.laborHours;
        }
    }

    private void addActualCostToAssignmentQualityAssuranceCosts(ActualCost actualCost, Assignment assignment) {
        addCostSummaries(assignment.qualityAssuranceReworkCosts, actualCost.costSummary);

        if (actualCost.laborHours != null) {
            assignment.totalAssignmentQualityAssuranceReworkLaborHours += actualCost.laborHours;
        }
    }

    private void addActualCostToAssignmentFinalAcceptanceCosts(ActualCost actualCost, Assignment assignment) {
        addCostSummaries(assignment.finalAcceptanceReworkCosts, actualCost.costSummary);

        if (actualCost.laborHours != null) {
            assignment.totalAssignmentFinalAcceptanceReworkLaborHours += actualCost.laborHours;
        }
    }

    private void addActualCostToAssignmentActualCosts(ActualCost actualCost, Assignment assignment) {
        addCostSummaries(assignment.actualCostSummary, actualCost.costSummary);

        if (actualCost.laborHours != null) {
            assignment.totalAssignmentActualLaborHours += actualCost.laborHours;
        }
    }
}
