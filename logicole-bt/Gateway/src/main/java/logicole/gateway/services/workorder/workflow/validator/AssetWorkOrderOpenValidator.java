package logicole.gateway.services.workorder.workflow.validator;

import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.util.DateUtil;
import logicole.gateway.common.workflow.IWorkflowValidator;
import logicole.gateway.common.workflow.WorkflowValidationException;
import logicole.gateway.services.asset.AssetScheduleService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@ApplicationScoped
@Named("AssetWorkOrderOpenValidator")
public class AssetWorkOrderOpenValidator implements IWorkflowValidator<WorkOrder> {

    @Inject
    private DateUtil dateUtil;
    @Inject
    private AssetScheduleService assetScheduleService;

    @Override
    public void validate(WorkflowState workflowState, WorkOrder workOrder) {

        int daysSince = dateUtil.getChronoUnitBetween(workOrder.estimatedStartDate, new Date(), ChronoUnit.DAYS);
        int configDaysThreshold = assetScheduleService.getOpenWorkOrderFutureDaysThresholdConfig();

        if (daysSince >= configDaysThreshold && !dateUtil.isDateInPast(workOrder.estimatedStartDate)) {
            throw new WorkflowValidationException(String.format(
                    "Estimated Start Date not within allowed threshold of %d days", configDaysThreshold));
        }
    }
}
