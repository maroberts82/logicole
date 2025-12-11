package logicole.servers.workorder.business.projection;

import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.workorder.EWorkOrderAppendType;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderSummary;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class DailyWorkOrderGenerator extends WorkOrderGenerator {

    private List<DayOfWeek> selectedDaysOfWeek;
    private Integer nextDayOfWeekIndex;
    private Integer numberOfDaysSelected;

    DailyWorkOrderGenerator() {
        // No-arg constructor needed for unit testing
    }

    DailyWorkOrderGenerator(Schedule schedule,
                            EWorkOrderAppendType workOrderAppendType,
                            List<WorkOrderSummary> existingWorkOrders) {
        super(schedule, workOrderAppendType, existingWorkOrders);
        setAdditionalDates();
    }

    @Override
    protected void setAdditionalDates() {
        nextDayOfWeekIndex = 0;
        numberOfDaysSelected = 0;

        if (startLocalDate.isBefore(LocalDate.now())) {
            startLocalDate = LocalDate.now();
        }
        selectedDaysOfWeek = schedule.recurrence.selectedDaysOfWeek;
        selectedDaysOfWeek.sort((dayOfWeek1, dayOfWeek2) -> {
            int f1 = fwdDaysDiff(startLocalDate.getDayOfWeek().getValue(), dayOfWeek1.getValue());
            int f2 = fwdDaysDiff(startLocalDate.getDayOfWeek().getValue(), dayOfWeek2.getValue());
            return f1 > f2 ? f1 : -f2;
        });
        numberOfDaysSelected = selectedDaysOfWeek.size();
        startLocalDate = startLocalDate.with(TemporalAdjusters.nextOrSame(selectedDaysOfWeek.get(nextDayOfWeekIndex)));
    }

    @Override
    protected LocalDate getMaxWorkOrderDate(Schedule schedule) {
        LocalDate maxWorkOrderDate = super.getMaxWorkOrderDate(schedule);
        // Resort selectedDaysOfWeek based on max existing WorkOrder, to support correct appending
        selectedDaysOfWeek.sort((dayOfWeek1, dayOfWeek2) -> {
            int f1 = fwdDaysDiff(maxWorkOrderDate.getDayOfWeek().getValue(), dayOfWeek1.getValue());
            int f2 = fwdDaysDiff(maxWorkOrderDate.getDayOfWeek().getValue(), dayOfWeek2.getValue());
            return f1 > f2 ? f1 : -f2;
        });
        return maxWorkOrderDate;
    }

    @Override
    protected LocalDate getNextScheduledOccurrence(LocalDate lastScheduledOccurrence) {
        if (++nextDayOfWeekIndex >= numberOfDaysSelected) {
            nextDayOfWeekIndex = 0;
        }
        return lastScheduledOccurrence.with(TemporalAdjusters.next(selectedDaysOfWeek.get(nextDayOfWeekIndex)));
    }

    private static int fwdDaysDiff(int day1, int day2) {
        return day2 - day1 + ((day1 > day2) ? 7 : 0);
    }

}
