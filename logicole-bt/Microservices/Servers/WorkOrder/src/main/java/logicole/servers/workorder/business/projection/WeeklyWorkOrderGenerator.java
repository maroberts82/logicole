package logicole.servers.workorder.business.projection;

import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.workorder.EWorkOrderAppendType;
import logicole.common.datamodels.workorder.WorkOrderSummary;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class WeeklyWorkOrderGenerator extends WorkOrderGenerator {

    WeeklyWorkOrderGenerator() {
        // No-arg constructor needed for unit testing
    }

    WeeklyWorkOrderGenerator(Schedule schedule,
                             EWorkOrderAppendType workOrderAppendType,
                             List<WorkOrderSummary> existingWorkOrders) {
        super(schedule, workOrderAppendType, existingWorkOrders);
        setAdditionalDates();
    }

    @Override
    protected void setAdditionalDates() {
        if (startLocalDate.isBefore(LocalDate.now())) {
            startLocalDate = LocalDate.now();
        }
        DayOfWeek selectedDayOfWeek = schedule.recurrence.selectedDaysOfWeek.get(0);
        startLocalDate = startLocalDate.with(TemporalAdjusters.nextOrSame(selectedDayOfWeek));
    }

    @Override
    protected LocalDate getNextScheduledOccurrence(LocalDate lastScheduledOccurrence) {
        return lastScheduledOccurrence.plusWeeks(schedule.recurrence.recurEvery);
    }

}
