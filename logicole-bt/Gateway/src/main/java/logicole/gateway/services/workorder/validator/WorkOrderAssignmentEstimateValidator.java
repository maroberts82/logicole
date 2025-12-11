package logicole.gateway.services.workorder.validator;

import logicole.common.datamodels.workorder.Assignment;
import logicole.common.datamodels.workorder.LaborCost;
import logicole.common.general.exception.ApplicationException;

import javax.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class WorkOrderAssignmentEstimateValidator {

    public void validate(Assignment assignment) {
        if (assignment.estimatedCosts == null) {
            throw new ApplicationException("Estimated Costs are required");
        }

        if (assignment.estimatedLaborCosts != null && !assignment.estimatedLaborCosts.isEmpty()) {
            validateEstimatedLaborCosts(assignment.estimatedLaborCosts);

        }
    }

    private void validateEstimatedLaborCosts(List<LaborCost> laborCosts) {
        for (LaborCost laborCost : laborCosts) {
            if (laborCost.hours == null) {
                throw new ApplicationException("Labor Hours are required");
            }

            if (laborCost.laborRateFactorRef == null) {
                throw new ApplicationException("Labor Rate Factor is required");
            }
        }
    }
}
