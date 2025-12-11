package logicole.servers.workorder.business.projection;

import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.general.recurrence.Recurrence;
import logicole.common.datamodels.general.recurrence.ERecurrenceType;
import logicole.common.datamodels.workorder.EWorkOrderAppendType;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderSummary;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.CalendarDaySpan;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.text.ParseException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;

@RunWith(MockitoJUnitRunner.class)
public class DailyWorkOrderGeneratorTest {

    @Mock
    private ILogger logger; // prevents Log4J warnings coming up during tests

    @Spy
    @InjectMocks
    DailyWorkOrderGenerator spy = new DailyWorkOrderGenerator();

    private Schedule schedule;
    private List<WorkOrder> existingWorkOrders;
    private List<WorkOrderSummary> existingWorkOrderSummaries;

    @Before
    public void instantiateSchedule() {
        schedule = new Schedule();
        schedule.recurrence = new Recurrence();
        schedule.scheduleIdentifier = "VLUAVSKH3JBQKN";
        schedule.setId("5fa2c6d80ed95a5996e8de8a");
    }

    private WorkOrder buildWorkOrder(String id, Date estimatedStartDate) {
        WorkOrder workOrder = new WorkOrder();
        workOrder.setId(id);
        workOrder.estimatedStartDate = estimatedStartDate;
        workOrder.scheduleRef = new ScheduleRef();
        workOrder.scheduleRef.id = this.schedule.getId();
        workOrder.scheduleRef.scheduleIdentifier = this.schedule.scheduleIdentifier;
        return workOrder;
    }

    private void buildExistingWorkOrderList(WorkOrder... workOrders) {
        Date maxExistingWorkOrderDate;
        try {
            maxExistingWorkOrderDate =
                    EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-01-1500 00:00:00.000");
            this.existingWorkOrders = new ArrayList<>();
            for (WorkOrder wo : workOrders) {
                this.existingWorkOrders.add(wo);
                if (wo.estimatedStartDate.after(maxExistingWorkOrderDate)) {
                    maxExistingWorkOrderDate = wo.estimatedStartDate;
                }
            }
            LocalDate maxExistingWorkOrderLocalDate = DateUtil.localDateFromDate(maxExistingWorkOrderDate);
            if (!ListUtil.isEmpty(this.existingWorkOrders)) {
                this.existingWorkOrderSummaries = this.existingWorkOrders.stream().
                        map(WorkOrder::getSummary).
                        collect(Collectors.toList());
            }
        } catch (ParseException e) {
            throw new ApplicationException("Could not parse maxExistingWorkOrderDate from String!");
        }
    }

    private List<WorkOrder> generateWorkOrdersForReplace() {
        spy.setScheduleAndDates(schedule);
        spy.setWorkOrderAppendType(EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS);
        spy.setAdditionalDates();

        if (!ListUtil.isEmpty(this.existingWorkOrders)) {
            spy.setExistingWorkOrderSummaries(this.existingWorkOrderSummaries);
        }

        return spy.generate();
    }

    private List<WorkOrder> generateWorkOrdersForAppend() {
        spy.setScheduleAndDates(schedule);
        spy.setWorkOrderAppendType(EWorkOrderAppendType.APPEND_TO_EXISTING_FUTURE_WORK_ORDERS);
        spy.setAdditionalDates();

        if (!ListUtil.isEmpty(this.existingWorkOrders)) {
            spy.setExistingWorkOrderSummaries(this.existingWorkOrderSummaries);
        }

        doCallRealMethod().when(spy).getMaxWorkOrderDate(any(Schedule.class));
        return spy.generate();
    }

    private void printScheduleSummary() {
        System.out.println(String.format("Schedule start date is %s", schedule.startDate));
        System.out.println("--");
        System.out.println("List existing WorkOrders that are already associated with this Schedule:");
        if (!ListUtil.isEmpty(this.existingWorkOrders)) {
            for (WorkOrder workOrder : this.existingWorkOrders) {
                System.out.println(workOrder.estimatedStartDate);
            }
        } else {
            System.out.println("...no WorkOrders found");
        }
        printBlank();
    }

    private void printBlank() {
        System.out.println("--");
    }

    @Test
    public void threePerWeek_startToday_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;

        schedule.recurrence.selectedDaysOfWeek = new ArrayList<>();
        schedule.recurrence.selectedDaysOfWeek.add(DayOfWeek.MONDAY);
        schedule.recurrence.selectedDaysOfWeek.add(DayOfWeek.WEDNESDAY);
        schedule.recurrence.selectedDaysOfWeek.add(DayOfWeek.FRIDAY);

        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        printScheduleSummary();

        System.out.println("Verify Mon-Wed-Fri WO generation works correctly");
        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(startLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);

        int mondayWorkOrders = 0;
        int wednesdayWorkOrders = 0;
        int fridayWorkOrders = 0;

        for (WorkOrder wo : workOrders) {
            DayOfWeek woDayOfWeek = DateUtil.localDateFromDate(wo.estimatedStartDate).getDayOfWeek();
            if (DayOfWeek.MONDAY.equals(woDayOfWeek)) {
                mondayWorkOrders++;
            } else if (DayOfWeek.WEDNESDAY.equals(woDayOfWeek)) {
                wednesdayWorkOrders++;
            } else if (DayOfWeek.FRIDAY.equals(woDayOfWeek)) {
                fridayWorkOrders++;
            } else {
                fail("All Work Orders must have day of week of Monday, Wednesday, or Friday");
            }
        }
        System.out.println("Number of Monday WorkOrders...... " + mondayWorkOrders);
        System.out.println("Number of Wednesday WorkOrders... " + wednesdayWorkOrders);
        System.out.println("Number of Friday WorkOrders...... " + fridayWorkOrders);

        assertTrue(mondayWorkOrders - wednesdayWorkOrders >= -1);
        assertTrue(mondayWorkOrders - wednesdayWorkOrders <= 1);

        assertTrue(mondayWorkOrders - fridayWorkOrders >= -1);
        assertTrue(mondayWorkOrders - fridayWorkOrders <= 1);

        assertTrue(wednesdayWorkOrders - fridayWorkOrders >= -1);
        assertTrue(wednesdayWorkOrders - fridayWorkOrders <= 1);

        Date firstWoDate = workOrders.get(0).estimatedStartDate;
        Date lastWoDate = workOrders.get(workOrders.size() - 1).estimatedStartDate;

        assertTrue(firstWoDate.compareTo(schedule.startDate) >= 0);
        assertTrue(lastWoDate.compareTo(maxEndDate) <= 0);
    }

    @Test
    public void threePerWeek_startToday_hasWorkOrders() {
        System.out.println("Start by creating a Schedule with some WorkOrders already in place");
        printBlank();

        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;

        schedule.recurrence.selectedDaysOfWeek = new ArrayList<>();
        schedule.recurrence.selectedDaysOfWeek.add(DayOfWeek.MONDAY);
        schedule.recurrence.selectedDaysOfWeek.add(DayOfWeek.WEDNESDAY);
        schedule.recurrence.selectedDaysOfWeek.add(DayOfWeek.FRIDAY);
        LocalDate todayLocalDate = DateUtil.truncateToday();
        schedule.startDate = DateUtil.dateFromLocalDate(todayLocalDate);
        schedule.endDate = DateUtil.dateFromLocalDate(todayLocalDate.plusMonths(6));

        // Generate already-existing WorkOrders for the Schedule
        this.existingWorkOrders = generateWorkOrdersForReplace();
        this.existingWorkOrderSummaries = this.existingWorkOrders.stream().
                map(WorkOrder::getSummary).
                collect(Collectors.toList());
        Date maxExistingWorkOrderDate = this.existingWorkOrders.get(this.existingWorkOrders.size() - 1).estimatedStartDate;
        LocalDate maxExistingWorkOrderLocalDate = DateUtil.localDateFromDate(maxExistingWorkOrderDate);

        // Now all set, print the Schedule Summary
        printBlank();
        printScheduleSummary();

        // Set schedule endDate to null for our generation activities
        schedule.endDate = null;

        // Set up dates for comparisons
        Date firstInitialWorkOrderDate = this.existingWorkOrders.get(0).estimatedStartDate;
        Date lastInitialWorkOrderDate = this.existingWorkOrders.get(this.existingWorkOrders.size() - 1).estimatedStartDate;
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(startLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);

        System.out.println("First, verify 'append' does not replace existing ones");

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertTrue(appendedWorkOrders.get(0).estimatedStartDate.compareTo(lastInitialWorkOrderDate) >= 0);
        assertTrue(appendedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);

        printBlank();
        System.out.println("Next, verify 'replace' does replace existing ones");
        schedule.endDate = null;
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertTrue(replacedWorkOrders.get(0).estimatedStartDate.equals(firstInitialWorkOrderDate));
        assertTrue(replacedWorkOrders.size() > appendedWorkOrders.size());
        assertTrue(replacedWorkOrders.get(replacedWorkOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);
        int replacedWorkOrdersExpectedSize = this.existingWorkOrders.size() + appendedWorkOrders.size();
        assertEquals(replacedWorkOrdersExpectedSize, replacedWorkOrders.size());
    }

    @Test
    public void twoPerWeek_startYesterday_noWorkOrders() {
        LocalDate yesterdayLocalDate = LocalDate.now().minusDays(1);
        schedule.startDate = DateUtil.dateFromLocalDate(yesterdayLocalDate);
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;
        schedule.recurrence.selectedDaysOfWeek = Arrays.asList(DayOfWeek.TUESDAY, DayOfWeek.FRIDAY);

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate todayLocalDate = DateUtil.truncateToday();
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(todayLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        CalendarDaySpan scheduleSpan = DateUtil.calculateCalendarDaysBetweenDates(schedule.startDate, maxEndDate);
        int weeksBetween = (int) scheduleSpan.days / 7;
        int expectedWorkOrders = weeksBetween * 2;
        // The number can vary depending on what day of week schedule begins
        assertTrue(workOrders.size() >= expectedWorkOrders - 2);
        assertTrue(workOrders.size() <= expectedWorkOrders + 2);
        Date today = DateUtil.dateFromLocalDate(DateUtil.truncateToday());
        assertTrue(workOrders.get(0).estimatedStartDate.compareTo(today) >= 0);
        assertTrue(workOrders.get(workOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);
    }

    @Test
    public void twoPerWeek_startInPast_hasWorkOrders() {
        System.out.println("Set up Schedule with some initial WorkOrders");
        printBlank();
        LocalDate scheduleStartLocalDate = LocalDate.now().minusDays(17);
        schedule.startDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate);
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;
        schedule.recurrence.selectedDaysOfWeek = Arrays.asList(DayOfWeek.TUESDAY, DayOfWeek.FRIDAY);
        schedule.endDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate.plusWeeks(5));

        // Generate already-existing WorkOrders for the Schedule
        this.existingWorkOrders = generateWorkOrdersForReplace();
        this.existingWorkOrderSummaries = this.existingWorkOrders.stream().
                map(WorkOrder::getSummary).
                collect(Collectors.toList());
        Date maxExistingWorkOrderDate = this.existingWorkOrders.get(this.existingWorkOrders.size() - 1).estimatedStartDate;
        LocalDate maxExistingWorkOrderLocalDate = DateUtil.localDateFromDate(maxExistingWorkOrderDate);

        // Now all set, print the Schedule Summary
        printBlank();
        printScheduleSummary();

        System.out.println("Now verify that 'append' correctly adds on to the existing ones, going forward");

        schedule.endDate = null;

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate todayLocalDate = DateUtil.truncateToday();
        Date todayDate = DateUtil.dateFromLocalDate(todayLocalDate);
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(todayLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        Date maxInitWorkOrderDate = this.existingWorkOrders.get(this.existingWorkOrders.size() - 1).estimatedStartDate;

        Date appendedWorkOrdersFirstDate = appendedWorkOrders.get(0).estimatedStartDate;
        Date appendedWorkOrdersLastDate = appendedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate;
        int appendedWorkOrdersSize = appendedWorkOrders.size();

        assertTrue(appendedWorkOrdersFirstDate.compareTo(maxInitWorkOrderDate) > 0);
        assertTrue(appendedWorkOrdersLastDate.compareTo(maxEndDate) <= 0);

        printBlank();
        System.out.println("Now verify that 'replace' correctly replaces existing ones that are from today forward, and adds new ones");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date replacedWorkOrdersFirstDate = replacedWorkOrders.get(0).estimatedStartDate;
        Date replacedWorkOrdersLastDate = replacedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate;
        int replacedWorkOrdersSize = replacedWorkOrders.size();

        assertTrue(replacedWorkOrdersFirstDate.compareTo(todayDate) >= 0);
        assertTrue(replacedWorkOrdersLastDate.compareTo(maxEndDate) <= 0);
        assertTrue(replacedWorkOrdersSize > appendedWorkOrdersSize);
        // verify it properly overlaps/replaces the initial ones that were generated
        for (int i = 0; i < this.existingWorkOrders.size(); i++) {
            assertEquals(replacedWorkOrders.get(i).estimatedStartDate, this.existingWorkOrders.get(i).estimatedStartDate);
        }
    }

    @Test
    public void fiveDaysPerWeek_startFuture_noWorkOrders() {
        LocalDate currentLocalDate = LocalDate.now();
        schedule.startDate = DateUtil.dateFromLocalDate(currentLocalDate.plusYears(1));
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;
        schedule.recurrence.selectedDaysOfWeek = Arrays.asList(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(startLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        CalendarDaySpan scheduleSpan = DateUtil.calculateCalendarDaysBetweenDates(schedule.startDate, maxEndDate);
        int weeksBetween = (int) scheduleSpan.days / 7;
        int expectedWorkOrders = weeksBetween * 5;
        // The number can vary depending on what day of week schedule begins
        assertTrue(workOrders.size() >= expectedWorkOrders - 5);
        assertTrue(workOrders.size() <= expectedWorkOrders + 5);
        assertTrue(workOrders.get(workOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);
    }

    @Test
    public void threeDaysPerWeek_startToday_endDateWayInFuture_noWorkOrders() {
        // Default max endDate (end of current FY + 2 years) will apply
        int years = 5;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());
        schedule.endDate = DateUtil.dateFromLocalDate(DateUtil.localDateFromDate(schedule.startDate).plusYears(years));
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;
        schedule.recurrence.selectedDaysOfWeek = Arrays.asList(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(startLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        CalendarDaySpan scheduleSpan = DateUtil.calculateCalendarDaysBetweenDates(schedule.startDate, maxEndDate);
        int weeksBetween = (int) scheduleSpan.days / 7;
        int expectedWorkOrders = weeksBetween * 3;
        // The number can vary depending on what day of week schedule begins
        assertTrue(workOrders.size() >= expectedWorkOrders - 5);
        assertTrue(workOrders.size() <= expectedWorkOrders + 5);
        assertTrue(workOrders.get(workOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);
    }

    @Test
    public void fiveDaysPerWeek_startWayInPast_someWorkOrders() throws ParseException {
        LocalDate currentLocalDate = LocalDate.now();
        Date currentDate = DateUtil.dateFromLocalDate(currentLocalDate);
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAR-01-1968 00:00:00.000");
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;
        schedule.recurrence.selectedDaysOfWeek = Arrays.asList(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);


        Date wo1date = schedule.startDate;
        Date wo2date = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAR-04-1968 00:00:00.000");

        WorkOrder wo1 = buildWorkOrder("5f610aac821a51c3cf753b2c", wo1date);
        WorkOrder wo2 = buildWorkOrder("5f610c91b953b5255197a206", wo2date);
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Verify that 'append' only generates new ones starting today");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(currentLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        CalendarDaySpan scheduleSpan = DateUtil.calculateCalendarDaysBetweenDates(currentDate, maxEndDate);
        int weeksBetween = (int) scheduleSpan.days / 7;
        int expectedWorkOrders = weeksBetween * 5;
        // The number can vary depending on what day of week schedule begins
        assertTrue(appendedWorkOrders.size() >= expectedWorkOrders - 5);
        assertTrue(appendedWorkOrders.size() <= expectedWorkOrders + 5);
        assertTrue(appendedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);

        // Compare max dates etc.
        Date appendedWorkOrdersFirstDate = appendedWorkOrders.get(0).estimatedStartDate;
        Date appendedWorkOrdersLastDate = appendedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate;
        int appendedWorkOrdersSize = appendedWorkOrders.size();

        assertTrue(appendedWorkOrdersFirstDate.compareTo(currentDate) >= 0);
        assertTrue(appendedWorkOrdersLastDate.compareTo(maxEndDate) <= 0);

        System.out.println("Verify that 'replace' only generates new ones starting today (will be same as append in this case)");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        // The number can vary depending on what day of week schedule begins
        assertTrue(replacedWorkOrders.size() >= expectedWorkOrders - 5);
        assertTrue(replacedWorkOrders.size() <= expectedWorkOrders + 5);
        assertTrue(replacedWorkOrders.get(replacedWorkOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);

        // Compare max dates etc.
        Date replacedWorkOrdersFirstDate = replacedWorkOrders.get(0).estimatedStartDate;
        Date replacedWorkOrdersLastDate = replacedWorkOrders.get(replacedWorkOrders.size() - 1).estimatedStartDate;
        int replacedWorkOrdersSize = replacedWorkOrders.size();

        assertTrue(replacedWorkOrdersFirstDate.compareTo(currentDate) >= 0);
        assertTrue(replacedWorkOrdersLastDate.compareTo(maxEndDate) <= 0);
        assertEquals(appendedWorkOrdersSize, replacedWorkOrdersSize);

        for (int i = 0; i < replacedWorkOrdersSize; i++) {
            assertEquals(replacedWorkOrders.get(i).estimatedStartDate, appendedWorkOrders.get(i).estimatedStartDate);
        }
    }

    @Test
    public void sevenDaysPerWeek_startToday_someWorkOrders_append() {
        System.out.println("First, create a 7-day Schedule that has some Work Orders");
        printBlank();

        LocalDate currentLocalDate = LocalDate.now();
        Date currentDate = DateUtil.dateFromLocalDate(currentLocalDate);
        schedule.startDate = currentDate;
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.DAILY;
        schedule.recurrence.selectedDaysOfWeek = Arrays.asList(
                DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY);
        schedule.endDate = DateUtil.dateFromLocalDate(currentLocalDate.plusMonths(1));

        // Generate already-existing WorkOrders for the Schedule
        this.existingWorkOrders = generateWorkOrdersForReplace();
        this.existingWorkOrderSummaries = this.existingWorkOrders.stream().
                map(WorkOrder::getSummary).
                collect(Collectors.toList());
        Date maxExistingWorkOrderDate = this.existingWorkOrders.get(this.existingWorkOrders.size() - 1).estimatedStartDate;
        LocalDate maxExistingWorkOrderLocalDate = DateUtil.localDateFromDate(maxExistingWorkOrderDate);

        // Now all set, print the Schedule Summary
        printBlank();
        printScheduleSummary();

        Date initLastWorkOrderDate = this.existingWorkOrders.get(this.existingWorkOrders.size() - 1).estimatedStartDate;

        System.out.println("Verify that 'append' only generates new ones after latest existing one");
        schedule.endDate = null;

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(currentLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        CalendarDaySpan scheduleSpan = DateUtil.calculateCalendarDaysBetweenDates(initLastWorkOrderDate, maxEndDate);
        int expectedWorkOrdersSize = (int) scheduleSpan.days;

        // Compare max dates etc.
        Date appendedWorkOrdersFirstDate = appendedWorkOrders.get(0).estimatedStartDate;
        Date appendedWorkOrdersLastDate = appendedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate;
        int appendedWorkOrdersSize = appendedWorkOrders.size();

        // The number can vary depending on what day of week schedule begins
        assertTrue(appendedWorkOrdersFirstDate.compareTo(currentDate) >= 0);
        assertTrue(appendedWorkOrdersFirstDate.compareTo(initLastWorkOrderDate) >= 0);
        assertTrue(appendedWorkOrdersLastDate.compareTo(maxEndDate) <= 0);
        assertTrue(appendedWorkOrdersSize >= (expectedWorkOrdersSize - 6));
        assertTrue(appendedWorkOrdersSize <= (expectedWorkOrdersSize + 6));

        // Check each date to verify all 7 days covered
        Date expectedDate = appendedWorkOrdersFirstDate;
        LocalDate expectedLocalDate = DateUtil.localDateFromDate(expectedDate);

        for (int i = 0; i < appendedWorkOrdersSize; i++) {
            assertEquals(expectedDate, appendedWorkOrders.get(i).estimatedStartDate);
            expectedLocalDate = expectedLocalDate.plusDays(1);
            expectedDate = DateUtil.dateFromLocalDate(expectedLocalDate);
        }
    }

}
