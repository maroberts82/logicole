package logicole.servers.workorder.business.calculation;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.CostSummary;
import logicole.common.datamodels.workorder.LaborCost;
import logicole.common.general.util.ListUtil;

public class EstimatedLaborCostCalculation implements CostCalculation<Assignment> {
    private Assignment assignment;

    public EstimatedLaborCostCalculation(Assignment assignment) {
        this.assignment = assignment;
    }

    @Override
    public Assignment calculate() {
        if (assignment.estimatedCosts == null) {
            assignment.estimatedCosts = new CostSummary();
        }

        defaultCostSummaryValuesIfNull(assignment.estimatedCosts);

        if (assignment.estimatedLaborCosts != null) {
            calculateEstimatedLaborCosts();
        }

        return assignment;
    }

    private void calculateEstimatedLaborCosts() {
        if (!assignment.isEstimatedLaborCostOverride) {
        	if ( !ListUtil.isEmpty(assignment.estimatedLaborCosts)) {
        		assignment.estimatedCosts.labor = new MonetaryValue();
        	}
        	
            for (LaborCost laborCost : assignment.estimatedLaborCosts) {
                laborCost.cost = new MonetaryValue();
                if (assignment.personnel != null && assignment.personnel.laborRate != null) {
                    laborCost.cost = laborCost.cost.add(assignment.personnel.laborRate);
                    laborCost.cost = laborCost.cost.multiply(laborCost.laborRateFactorRef.factor);
                    laborCost.cost = laborCost.cost.multiply(laborCost.hours);
                    assignment.estimatedCosts.labor = assignment.estimatedCosts.labor.add(laborCost.cost);
                } else if(assignment.defaultLaborRate != null) {
                    laborCost.cost = laborCost.cost.add(assignment.defaultLaborRate);
                    laborCost.cost = laborCost.cost.multiply(laborCost.laborRateFactorRef.factor);
                    laborCost.cost = laborCost.cost.multiply(laborCost.hours);
                    assignment.estimatedCosts.labor = assignment.estimatedCosts.labor.add(laborCost.cost);
                }
            }
        }
    }
}
