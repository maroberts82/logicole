package logicole.servers.workorder.business.projection;

import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.general.recurrence.ERecurrenceType;
import logicole.common.datamodels.workorder.EWorkOrderAppendType;
import logicole.common.datamodels.workorder.WorkOrderSummary;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;

import java.time.LocalDate;
import java.time.Month;
import java.util.List;


public abstract class MonthlyishWorkOrderGenerator extends WorkOrderGenerator {

    protected int scheduleDayOfMonth;

    MonthlyishWorkOrderGenerator() {
        // No-arg constructor needed for unit testing
    }

    MonthlyishWorkOrderGenerator(Schedule schedule,
                                 EWorkOrderAppendType workOrderAppendType,
                                 List<WorkOrderSummary> existingWorkOrders) {
        super(schedule, workOrderAppendType, existingWorkOrders);
        setAdditionalDates();
    }

    @Override
    protected void setAdditionalDates() {
        scheduleDayOfMonth = DateUtil.localDateFromDate(schedule.startDate).getDayOfMonth();

        if (schedule.startDate.before(todayDate)) {
            startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
            while (startLocalDate.isBefore(todayLocalDate)) {
                startLocalDate = getNextScheduledOccurrence(startLocalDate);
            }
        }

    //   if (EWorkOrderAppendType.APPEND_TO_EXISTING_FUTURE_WORK_ORDERS.equals(workOrderAppendType)) {
    //      ensureDayOfMonthIsInSync();
    //   }
    }

    @Override
    protected LocalDate getNextScheduledOccurrence(LocalDate lastScheduledOccurrence) {
        LocalDate retVal = null;
        LocalDate nextDate;

        if (schedule.recurrence.recurrenceType.equals(ERecurrenceType.ANNUALLY)) {
            nextDate = lastScheduledOccurrence.plusYears(schedule.recurrence.recurEvery);
        } else {
            nextDate = lastScheduledOccurrence.plusMonths(schedule.recurrence.recurEvery);
        }

        if (nextDate.getDayOfMonth() == scheduleDayOfMonth) { // 99 percent of the time
            retVal = nextDate;
        } else if (nextDate.getDayOfMonth() == 30 && scheduleDayOfMonth == 31) {
            retVal = getLastDay30thOr31st(nextDate);
        } else if (nextDate.getDayOfMonth() == 28 || nextDate.getDayOfMonth() == 29) {
            if (nextDate.getMonth().equals(Month.FEBRUARY) &&
                    DateUtil.isLeapYear(nextDate.getYear()) &&
                    nextDate.getDayOfMonth() == 28 &&
                    scheduleDayOfMonth == 29) {
                retVal = LocalDate.of(nextDate.getYear(), nextDate.getMonthValue(), scheduleDayOfMonth);
            } else if (nextDate.getMonth().equals(Month.FEBRUARY)) {
                retVal = nextDate;
            } else if (scheduleDayOfMonth == 29 || scheduleDayOfMonth == 30) {
                retVal = LocalDate.of(nextDate.getYear(), nextDate.getMonthValue(), scheduleDayOfMonth);
            } else if (scheduleDayOfMonth == 31) {
                retVal = getLastDay30thOr31st(nextDate);
            }
        }

        if (retVal == null) { // should never happen, but just in case...
            throw new ApplicationException("Unable to determine next scheduled occurrence");
        }
        return retVal;
    }

    private LocalDate getLastDay30thOr31st(LocalDate nextDate) {
        if (nextDate.getMonth().equals(Month.FEBRUARY)) {
            throw new ApplicationException("Cannot call this method with February date");
        }
        return LocalDate.of(nextDate.getYear(), nextDate.getMonthValue(), DateUtil.getLastDayOfMonth(nextDate));
    }

    private void ensureDayOfMonthIsInSync() {
        if (!ListUtil.isEmpty(this.existingWorkOrderSummaries)) {
            LocalDate scheduleStartLocalDate = DateUtil.localDateFromDate(schedule.startDate);
            Month scheduleStartMonth = scheduleStartLocalDate.getMonth();

            LocalDate maxWorkOrderLocalDate = getMaxWorkOrderDate(schedule);
            Month maxWorkOrderMonth = maxWorkOrderLocalDate.getMonth();
            int maxWorkOrderDayOfMonth = maxWorkOrderLocalDate.getDayOfMonth();

            String errorText = String.format(
                    "Cannot append Work Orders...Work Order day of month %d does not match Schedule day of month %d",
                    maxWorkOrderDayOfMonth, scheduleDayOfMonth);

            if (maxWorkOrderDayOfMonth != scheduleDayOfMonth && maxWorkOrderDayOfMonth < 28) {
                throw new ApplicationException(errorText);
            }

            if (maxWorkOrderDayOfMonth != scheduleDayOfMonth &&
                    ((maxWorkOrderDayOfMonth == 28 || maxWorkOrderDayOfMonth == 29) &&
                            (!scheduleStartMonth.equals(Month.FEBRUARY) && !maxWorkOrderMonth.equals(Month.FEBRUARY)))) {
                throw new ApplicationException(errorText);
            }
        }
    }

}
