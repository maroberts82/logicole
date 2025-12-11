package logicole.servers.workorder.business.projection;

import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.workorder.EWorkOrderAppendType;
import logicole.common.datamodels.workorder.WorkOrderSummary;

import java.util.List;

public class WorkOrderGeneratorFactory {

    private WorkOrderGeneratorFactory() {
        // private constructor to prevent instantiation
    }

    public static WorkOrderGenerator getInstance(Schedule schedule,
                                                 EWorkOrderAppendType workOrderAppendType,
                                                 List<WorkOrderSummary> existingWorkOrders) {
        WorkOrderGenerator workOrderGenerator;
        switch (schedule.recurrence.recurrenceType) {
            case ANNUALLY:
                workOrderGenerator = new AnnualWorkOrderGenerator(schedule, workOrderAppendType, existingWorkOrders);
                break;
            case MONTHLY:
                workOrderGenerator = new MonthlyWorkOrderGenerator(schedule, workOrderAppendType, existingWorkOrders);
                break;
            case WEEKLY:
                workOrderGenerator = new WeeklyWorkOrderGenerator(schedule, workOrderAppendType, existingWorkOrders);
                break;
            case DAILY:
                workOrderGenerator = new DailyWorkOrderGenerator(schedule, workOrderAppendType, existingWorkOrders);
                break;
            default:
                throw new IllegalArgumentException(String.format("Unknown recurrenceType: %s", schedule.recurrence.recurrenceType));
        }
        return workOrderGenerator;
    }

}
