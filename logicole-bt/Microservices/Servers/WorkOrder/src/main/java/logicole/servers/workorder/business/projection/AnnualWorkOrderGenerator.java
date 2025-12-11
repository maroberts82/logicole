package logicole.servers.workorder.business.projection;

import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.workorder.EWorkOrderAppendType;
import logicole.common.datamodels.workorder.WorkOrderSummary;

import java.util.List;

public class AnnualWorkOrderGenerator extends MonthlyishWorkOrderGenerator {

    AnnualWorkOrderGenerator() {
        // No-arg constructor needed for unit testing
    }

    AnnualWorkOrderGenerator(Schedule schedule,
                             EWorkOrderAppendType workOrderAppendType,
                             List<WorkOrderSummary> existingWorkOrders) {
        super(schedule, workOrderAppendType, existingWorkOrders);
    }

}
