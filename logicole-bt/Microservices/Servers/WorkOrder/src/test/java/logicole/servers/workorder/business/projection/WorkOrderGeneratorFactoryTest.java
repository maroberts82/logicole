package logicole.servers.workorder.business.projection;

import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.general.recurrence.Recurrence;
import logicole.common.datamodels.general.recurrence.ERecurrenceType;
import logicole.common.datamodels.workorder.EWorkOrderAppendType;
import logicole.common.datamodels.workorder.WorkOrderSummary;
import logicole.common.general.util.DateUtil;
import org.junit.Before;
import org.junit.Test;

import java.text.ParseException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

import static org.junit.Assert.assertTrue;

public class WorkOrderGeneratorFactoryTest {

    private Schedule schedule;
    private List<WorkOrderSummary> workOrderSummaries;

    @Before
    public void setupBaseSchedule() {
        schedule = new Schedule();
        schedule.recurrence = new Recurrence();
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());
        workOrderSummaries = new ArrayList<>();
    }

    @Test
    public void annualWorkOrderGeneratorStartingToday() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof AnnualWorkOrderGenerator);
    }

    @Test
    public void annualWorkOrderGeneratorStartingYesterday() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        LocalDate todayLocalDate = DateUtil.truncateToday();
        LocalDate yesterdayLocalDate = todayLocalDate.minusDays(1);
        Date yesterdayDate = DateUtil.dateFromLocalDate(yesterdayLocalDate);
        schedule.startDate = yesterdayDate;

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof AnnualWorkOrderGenerator);
    }

    @Test
    public void annualWorkOrderGeneratorStartingTomorrow() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        LocalDate tomorrowLocalDate = DateUtil.localDateFromDate(new Date()).plusDays(1);
        schedule.startDate = DateUtil.dateFromLocalDate(tomorrowLocalDate);

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof AnnualWorkOrderGenerator);
    }

    @Test
    public void annualWorkOrderGeneratorStartingIn3Years() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        LocalDate threeYearsFromToday = DateUtil.localDateFromDate(new Date()).plusYears(3);
        schedule.startDate = DateUtil.dateFromLocalDate(threeYearsFromToday);

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof AnnualWorkOrderGenerator);
    }

    @Test
    public void annualWorkOrderGeneratorWith3YearRecurrenceStartingToday() {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = new Date();
        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof AnnualWorkOrderGenerator);
    }

    @Test
    public void annualWorkOrderGeneratorWith3YearRecurrenceStartingYesterday() {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        LocalDate todayLocalDate = DateUtil.truncateToday();
        LocalDate yesterdayLocalDate = todayLocalDate.minusDays(1);
        Date yesterdayDate = DateUtil.dateFromLocalDate(yesterdayLocalDate);
        schedule.startDate = yesterdayDate;

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof AnnualWorkOrderGenerator);
    }

    @Test
    public void annualWorkOrderGeneratorWith3YearRecurrenceStartingIn3Years() {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        LocalDate threeYearsFromTodayLocalDate = DateUtil.localDateFromDate(new Date()).plusYears(3);
        schedule.startDate = DateUtil.dateFromLocalDate(threeYearsFromTodayLocalDate);

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof AnnualWorkOrderGenerator);
    }

    @Test
    public void monthlyWorkOrderGeneratorNoEndDate() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = new Date();

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof MonthlyWorkOrderGenerator);
    }

    @Test
    public void monthlyWorkOrderGeneratorStartDateYesterday() {
        LocalDate yesterdayLocalDate = DateUtil.localDateFromDate(new Date()).minusDays(1);
        schedule.startDate = DateUtil.dateFromLocalDate(yesterdayLocalDate);
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.endDate = DateUtil.dateFromLocalDate(DateUtil.localDateFromDate(schedule.startDate).plusMonths(18));

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof MonthlyWorkOrderGenerator);
    }

    @Test
    public void monthlyWorkOrderGeneratorBiMonthlyFrequency() {
        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = new Date();

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof MonthlyWorkOrderGenerator);
    }

    @Test
    public void monthlyWorkOrderGeneratorBiMonthlyFrequencyWithEndDate() {
        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.endDate = DateUtil.dateFromLocalDate(DateUtil.localDateFromDate(schedule.startDate).plusMonths(18));

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof MonthlyWorkOrderGenerator);
    }

    @Test
    public void weeklyWorkOrderGeneratorNoEndDate() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.WEEKLY;
        schedule.recurrence.selectedDaysOfWeek = Collections.singletonList(LocalDate.now().getDayOfWeek());

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof WeeklyWorkOrderGenerator);
    }

    @Test
    public void weeklyWorkOrderGeneratorStartDateYesterday() {
        LocalDate yesterdayLocalDate = LocalDate.now().minusDays(1);
        schedule.startDate = DateUtil.dateFromLocalDate(yesterdayLocalDate);
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.WEEKLY;
        schedule.recurrence.selectedDaysOfWeek = Collections.singletonList(LocalDate.now().getDayOfWeek());

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof WeeklyWorkOrderGenerator);
    }

    @Test
    public void dailyWorkOrderGenerator() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;
        schedule.recurrence.selectedDaysOfWeek = Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);
        schedule.startDate = new Date();

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof DailyWorkOrderGenerator);
    }

    @Test
    public void dailyWorkOrderGeneratorStartDateOfYesterday() {
        LocalDate yesterdayLocalDate = LocalDate.now().minusDays(1);
        schedule.startDate = DateUtil.dateFromLocalDate(yesterdayLocalDate);
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;
        schedule.recurrence.selectedDaysOfWeek = Arrays.asList(DayOfWeek.TUESDAY, DayOfWeek.FRIDAY);
        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof DailyWorkOrderGenerator);
    }

    @Test
    public void dailyWorkOrderGeneratorStartDateIn1Year() {
        LocalDate currentLocalDate = LocalDate.now();
        schedule.startDate = DateUtil.dateFromLocalDate(currentLocalDate.plusYears(1));
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;
        schedule.recurrence.selectedDaysOfWeek = Arrays.asList(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

        WorkOrderGenerator generator = WorkOrderGeneratorFactory.getInstance(schedule, EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS, workOrderSummaries);
        assertTrue(generator instanceof DailyWorkOrderGenerator);
    }

}