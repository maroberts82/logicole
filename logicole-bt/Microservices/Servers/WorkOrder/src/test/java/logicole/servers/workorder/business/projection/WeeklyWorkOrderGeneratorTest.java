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
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;

@RunWith(MockitoJUnitRunner.class)
public class WeeklyWorkOrderGeneratorTest {

    @Mock
    private ILogger logger; // prevents Log4J warnings coming up during tests

    @Spy
    @InjectMocks
    WeeklyWorkOrderGenerator spy = new WeeklyWorkOrderGenerator();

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
    public void startToday_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.WEEKLY;
        schedule.recurrence.selectedDaysOfWeek = Collections.singletonList(LocalDate.now().getDayOfWeek());
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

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
        // The number can vary depending on what day of week schedule begins
        assertTrue(workOrders.size() >= weeksBetween);
        assertTrue(workOrders.size() <= weeksBetween + 2);
        assertTrue(workOrders.get(workOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);
    }

    @Test
    public void startYesterday_noWorkOrders() {
        LocalDate yesterdayLocalDate = LocalDate.now().minusDays(1);
        schedule.startDate = DateUtil.dateFromLocalDate(yesterdayLocalDate);
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.WEEKLY;
        schedule.recurrence.selectedDaysOfWeek = Collections.singletonList(LocalDate.now().getDayOfWeek());

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        LocalDate todayLocalDate = DateUtil.truncateToday();
        Date today = DateUtil.dateFromLocalDate(todayLocalDate);
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(todayLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        CalendarDaySpan scheduleSpan = DateUtil.calculateCalendarDaysBetweenDates(today, maxEndDate);
        int weeksBetween = (int) scheduleSpan.days / 7;
        // The number can vary depending on what day of week schedule begins
        assertTrue(workOrders.size() >= weeksBetween);
        assertTrue(workOrders.size() <= weeksBetween + 1);
        assertTrue(workOrders.get(workOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);
    }

    @Test
    public void startToday_hasSomeWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.WEEKLY;

        LocalDate scheduleStartLocalDate = DateUtil.truncateToday();
        Date scheduleDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate);

        schedule.startDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate);
        schedule.recurrence.selectedDaysOfWeek = Collections.singletonList(LocalDate.now().getDayOfWeek());

        LocalDate wo1localDate = scheduleStartLocalDate;
        Date wo1Date = DateUtil.dateFromLocalDate(wo1localDate);

        LocalDate wo2localDate = scheduleStartLocalDate.plusWeeks(1);
        Date wo2Date = DateUtil.dateFromLocalDate(wo2localDate);

        WorkOrder wo1 = buildWorkOrder("5ebb061afac3df8e90a7287e", wo1Date);
        WorkOrder wo2 = buildWorkOrder("5f60db03dc6bfd68dd01c40d", wo2Date);
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Verify 'append' only adds on to existing WO");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        System.out.println("Printing out appended WorkOrders");
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate todayLocalDate = DateUtil.truncateToday();
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(todayLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        Date minAppendWoDate = DateUtil.dateFromLocalDate(todayLocalDate.plusWeeks(2));

        assertEquals(minAppendWoDate, appendedWorkOrders.get(0).estimatedStartDate);
        assertTrue(appendedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);

        printBlank();
        System.out.println("Verify 'replace' replaces the existing present/future WOs");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        System.out.println("Printing out replaced WorkOrders");
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(schedule.startDate, replacedWorkOrders.get(0).estimatedStartDate);
        assertTrue(replacedWorkOrders.get(replacedWorkOrders.size() - 1).estimatedStartDate.compareTo(maxEndDate) <= 0);
    }

    @Test
    public void startToday_lotsOfWorkOrders_append() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.WEEKLY;
        LocalDate startLocalDate = DateUtil.truncateToday();
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);
        schedule.recurrence.selectedDaysOfWeek = Collections.singletonList(LocalDate.now().getDayOfWeek());

        // Generate already-existing WorkOrders for the Schedule
        this.existingWorkOrders = generateWorkOrdersForReplace();
        this.existingWorkOrderSummaries = this.existingWorkOrders.stream().
                map(WorkOrder::getSummary).
                collect(Collectors.toList());

        // Now all set, print the Schedule Summary
        printBlank();
        printScheduleSummary();

        // Now, with WorkOrders populated, generate again...no additional WorkOrders should be generated
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        System.out.println("Printing out appended WorkOrders");
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        // Verify correct results and behavior
        LocalDate todayLocalDate = DateUtil.truncateToday();
        Date today = DateUtil.dateFromLocalDate(todayLocalDate);
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(todayLocalDate).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        CalendarDaySpan scheduleSpan = DateUtil.calculateCalendarDaysBetweenDates(today, maxEndDate);
        int weeksBetween = (int) scheduleSpan.days / 7;

        assertEquals(0, appendedWorkOrders.size());
    }

    @Test
    public void startPast_someWorkOrders_append() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.WEEKLY;
        LocalDate startLocalDate = DateUtil.truncateToday().minusDays(40);
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);
        DayOfWeek scheduleDayOfWeek = startLocalDate.getDayOfWeek();
        schedule.recurrence.selectedDaysOfWeek = Collections.singletonList(scheduleDayOfWeek);
        schedule.endDate = DateUtil.dateFromLocalDate(startLocalDate.plusDays(90));

        // Generate already-existing WorkOrders for the Schedule
        this.existingWorkOrders = generateWorkOrdersForReplace();
        this.existingWorkOrderSummaries = this.existingWorkOrders.stream().
                map(WorkOrder::getSummary).
                collect(Collectors.toList());
        Date maxExistingWorkOrderDate = this.existingWorkOrders.get(this.existingWorkOrders.size() - 1).estimatedStartDate;

        // Now all set, print the Schedule Summary
        printBlank();
        printScheduleSummary();

        System.out.println("Now verify that 'append' adds on to the existing ones");
        schedule.endDate = null;
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        System.out.println("--");
        System.out.println("Printing out appended WorkOrders");
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        // Verify correct results and behavior
        LocalDate todayLocalDate = DateUtil.truncateToday();
        Date today = DateUtil.dateFromLocalDate(todayLocalDate);
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(DateUtil.truncateToday()).plusYears(2);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);
        CalendarDaySpan scheduleSpan = DateUtil.calculateCalendarDaysBetweenDates(maxExistingWorkOrderDate, maxEndDate);
        int weeksBetween = (int) scheduleSpan.days / 7;

        int appendedWorkOrdersSize = appendedWorkOrders.size();
        Date appendedWorkOrdersMinDate = appendedWorkOrders.get(0).estimatedStartDate;
        Date appendedWorkOrdersMaxDate = appendedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate;

        // The number can vary depending on what day of week schedule begins
        assertTrue(appendedWorkOrdersSize >= weeksBetween);
        assertTrue(appendedWorkOrdersSize <= weeksBetween + 1);

        // check dates
        assertTrue(appendedWorkOrdersMinDate.compareTo(maxExistingWorkOrderDate) > 0);
        assertTrue(appendedWorkOrdersMinDate.compareTo(today) >= 0);
        assertTrue(appendedWorkOrdersMaxDate.compareTo(maxEndDate) <= 0);

        // verify they are all the correct day of week
        for (WorkOrder wo : appendedWorkOrders) {
            LocalDate woLocalDate = DateUtil.localDateFromDate(wo.estimatedStartDate);
            assertEquals(scheduleDayOfWeek, woLocalDate.getDayOfWeek());
        }
    }

}
