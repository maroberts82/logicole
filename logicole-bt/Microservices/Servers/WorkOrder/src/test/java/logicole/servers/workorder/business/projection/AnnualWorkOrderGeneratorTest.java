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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static junit.framework.TestCase.assertTrue;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doCallRealMethod;

@RunWith(MockitoJUnitRunner.class)
public class AnnualWorkOrderGeneratorTest {

    @Mock
    private ILogger logger; // prevents Log4J warnings coming up during tests

    @Spy
    @InjectMocks
    AnnualWorkOrderGenerator spy = new AnnualWorkOrderGenerator();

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
    public void annual_startOneWeekAgo_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        LocalDate todayLocalDate = DateUtil.truncateToday();
        LocalDate sevenDaysAgoLocalDate = todayLocalDate.minusDays(7);
        Date sevenDaysAgoDate = DateUtil.dateFromLocalDate(sevenDaysAgoLocalDate);
        schedule.startDate = sevenDaysAgoDate;

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        printBlank();

        Date expectedWorkOrderDate1 = DateUtil.dateFromLocalDate(sevenDaysAgoLocalDate.plusYears(1));
        Date expectedWorkOrderDate2 = DateUtil.dateFromLocalDate(sevenDaysAgoLocalDate.plusYears(2));

        assertTrue(workOrders.size() >= 2);
        assertTrue(workOrders.size() <= 3);

        assertEquals(workOrders.get(0).estimatedStartDate, expectedWorkOrderDate1);
        assertEquals(workOrders.get(1).estimatedStartDate, expectedWorkOrderDate2);
    }

    @Test
    public void annual_startToday_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        assertTrue(workOrders.size() >= 2);
        assertTrue(workOrders.size() <= 3);

        WorkOrder workOrder = workOrders.get(0);
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        LocalDate scheduledLocalDate = DateUtil.localDateFromDate(workOrder.estimatedStartDate);
        assertEquals(startLocalDate, scheduledLocalDate);
    }

    @Test
    public void annual_startTomorrow_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        LocalDate tomorrowLocalDate = DateUtil.truncateToday().plusDays(1);
        schedule.startDate = DateUtil.dateFromLocalDate(tomorrowLocalDate);

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(3, workOrders.size());
        WorkOrder workOrder = workOrders.get(0);
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        LocalDate scheduledLocalDate = DateUtil.localDateFromDate(workOrder.estimatedStartDate);
        assertEquals(startLocalDate, scheduledLocalDate);
    }

    @Test
    public void annual_startInThreeYears_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        LocalDate threeYearsFromToday = DateUtil.truncateToday().plusYears(3);
        schedule.startDate = DateUtil.dateFromLocalDate(threeYearsFromToday);

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(3, workOrders.size());
        WorkOrder workOrder = workOrders.get(0);
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        LocalDate scheduledLocalDate = DateUtil.localDateFromDate(workOrder.estimatedStartDate);
        assertEquals(startLocalDate, scheduledLocalDate);
    }

    @Test
    public void annual_startPast_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        LocalDate startLocalDate = DateUtil.truncateToday().minusDays(400);
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);
        this.existingWorkOrders = new ArrayList<>();

        printScheduleSummary();

        System.out.println("Verify 'append' does not create WOs in the past...only in present/future");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDatesFromAppend = new ArrayList<>();
        expectedDatesFromAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(2)));
        expectedDatesFromAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(3)));
        expectedDatesFromAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(4)));

        // Size can vary between 2 and 3 depending on time of year the test runs
        assertTrue(appendedWorkOrders.size() >= 2 && appendedWorkOrders.size() <= 3);
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(appendedWorkOrders.get(i).estimatedStartDate, expectedDatesFromAppend.get(i));
        }

        printBlank();
        System.out.println("Verify 'replace' does not create WOs in the past...only in present/future");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDatesFromReplace = new ArrayList<>();
        expectedDatesFromReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(2)));
        expectedDatesFromReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(3)));
        expectedDatesFromReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(4)));

        // Size can vary between 2 and 3 depending on time of year the test runs
        assertTrue(replacedWorkOrders.size() >= 2 && replacedWorkOrders.size() <= 3);
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(replacedWorkOrders.get(i).estimatedStartDate, expectedDatesFromReplace.get(i));
        }
    }

    @Test
    public void annual_startWayInPast_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        LocalDate todayLocalDate = DateUtil.truncateToday();
        Date todayDate = DateUtil.dateFromLocalDate(todayLocalDate);
        Date oneYearFromNow = DateUtil.dateFromLocalDate(todayLocalDate.plusYears(1));
        Date twoYearsFromNow = DateUtil.dateFromLocalDate(todayLocalDate.plusYears(2));

        LocalDate longAgoLocalDate = todayLocalDate.minusYears(100);
        Date longAgoDate = DateUtil.dateFromLocalDate(longAgoLocalDate);
        schedule.startDate = longAgoDate;

        printScheduleSummary();

        System.out.println("Verify that 'replace' only generates future WorkOrders");
        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(3, workOrders.size());
        assertEquals(todayDate, workOrders.get(0).estimatedStartDate);
        assertEquals(oneYearFromNow, workOrders.get(1).estimatedStartDate);
        assertEquals(twoYearsFromNow, workOrders.get(2).estimatedStartDate);
    }

    @Test
    public void annual_startFuture_lastDayOfFY_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2040 00:00:00.000");
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedWorkOrderDate1 = schedule.startDate;
        Date expectedWorkOrderDate2 = DateUtil.dateFromLocalDate(startLocalDate.plusYears(1));
        Date expectedWorkOrderDate3 = DateUtil.dateFromLocalDate(startLocalDate.plusYears(2));

        assertEquals(3, workOrders.size());
        assertEquals(expectedWorkOrderDate1, workOrders.get(0).estimatedStartDate);
        assertEquals(expectedWorkOrderDate2, workOrders.get(1).estimatedStartDate);
        assertEquals(expectedWorkOrderDate3, workOrders.get(2).estimatedStartDate);
    }

    @Test
    public void annual_startFuture_firstDayOfFY_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("OCT-01-2040 00:00:00.000");
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedWorkOrderDate1 = schedule.startDate;
        Date expectedWorkOrderDate2 = DateUtil.dateFromLocalDate(startLocalDate.plusYears(1));
        Date expectedWorkOrderDate3 = DateUtil.dateFromLocalDate(startLocalDate.plusYears(2));

        assertEquals(3, workOrders.size());
        assertEquals(expectedWorkOrderDate1, workOrders.get(0).estimatedStartDate);
        assertEquals(expectedWorkOrderDate2, workOrders.get(1).estimatedStartDate);
        assertEquals(expectedWorkOrderDate3, workOrders.get(2).estimatedStartDate);
    }

    @Test
    public void annual_startToday_startDateAndEndDateEqual_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());
        schedule.endDate = schedule.startDate;

        printScheduleSummary();

        System.out.println("Verify 'append' only creates 1");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(1, appendedWorkOrders.size());
        assertEquals(schedule.startDate, appendedWorkOrders.get(0).estimatedStartDate);

        printBlank();
        System.out.println("Verify 'replace' only creates 1");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(1, replacedWorkOrders.size());
        assertEquals(schedule.startDate, replacedWorkOrders.get(0).estimatedStartDate);
    }

    @Test
    public void annual_startToday_plentyOfWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        LocalDate startLocalDate = DateUtil.truncateToday();
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        Date workOrderDate1 = schedule.startDate;
        Date workOrderDate2 = DateUtil.dateFromLocalDate(startLocalDate.plusYears(1));
        Date workOrderDate3 = DateUtil.dateFromLocalDate(startLocalDate.plusYears(2));

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", workOrderDate1);
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", workOrderDate2);
        WorkOrder wo3 = buildWorkOrder("5f5fd222f45c3c6f3ea3d1f7", workOrderDate3);
        buildExistingWorkOrderList(wo1, wo2, wo3);

        printScheduleSummary();

        System.out.println("Verify 'append' does not create any WorkOrders");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(0, appendedWorkOrders.size());

        printBlank();
        System.out.println("Verify 'replace' only replaces existing WorkOrders");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(3, replacedWorkOrders.size());
        assertEquals(workOrderDate1, replacedWorkOrders.get(0).estimatedStartDate);
        assertEquals(workOrderDate2, replacedWorkOrders.get(1).estimatedStartDate);
        assertEquals(workOrderDate3, replacedWorkOrders.get(2).estimatedStartDate);
    }

    @Test
    public void annual_startFuture_startAndEndDateEqual_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2050 00:00:00.000");
        schedule.endDate = schedule.startDate;

        printScheduleSummary();

        System.out.println("Verify 'append' only creates 1");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(1, appendedWorkOrders.size());
        assertEquals(appendedWorkOrders.get(0).estimatedStartDate, schedule.startDate);
        assertEquals(appendedWorkOrders.get(0).estimatedStartDate, schedule.endDate);

        printBlank();
        System.out.println("Verify 'replace' only creates 1");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(1, replacedWorkOrders.size());
        assertEquals(schedule.startDate, replacedWorkOrders.get(0).estimatedStartDate);
    }

    @Test
    public void annual_startFutureMidMonth_hasEndDate_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2035 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2037 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedDate0 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2035 00:00:00.000");
        Date expectedDate1 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2036 00:00:00.000");
        Date expectedDate2 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2037 00:00:00.000");

        assertEquals(3, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedDate0);
        assertEquals(workOrders.get(1).estimatedStartDate, expectedDate1);
        assertEquals(workOrders.get(2).estimatedStartDate, expectedDate2);
    }

    @Test
    public void annual_startFutureMidMonth_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2035 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedDate0 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2035 00:00:00.000");
        Date expectedDate1 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2036 00:00:00.000");
        Date expectedDate2 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2037 00:00:00.000");

        assertEquals(3, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedDate0);
        assertEquals(workOrders.get(1).estimatedStartDate, expectedDate1);
        assertEquals(workOrders.get(2).estimatedStartDate, expectedDate2);
    }

    @Test
    public void annual_startFuture_Jan31_endDateBeyond2FY_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2035 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-30-2040 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedDate0 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2035 00:00:00.000");
        Date expectedDate1 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2036 00:00:00.000");
        Date expectedDate2 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2037 00:00:00.000");

        assertEquals(3, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedDate0);
        assertEquals(workOrders.get(1).estimatedStartDate, expectedDate1);
        assertEquals(workOrders.get(2).estimatedStartDate, expectedDate2);
    }

    @Test
    public void annual_startFuture_Feb28_endDateBeyond2FY_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-27-2040 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedDate0 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2028 00:00:00.000");
        Date expectedDate1 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2029 00:00:00.000");
        Date expectedDate2 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 00:00:00.000");

        assertEquals(3, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedDate0);
        assertEquals(workOrders.get(1).estimatedStartDate, expectedDate1);
        assertEquals(workOrders.get(2).estimatedStartDate, expectedDate2);
    }

    @Test
    public void annual_startFuture_Feb29_hasEndDate_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedDate0 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        Date expectedDate1 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2029 00:00:00.000");
        Date expectedDate2 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 00:00:00.000");

        assertEquals(3, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedDate0);
        assertEquals(workOrders.get(1).estimatedStartDate, expectedDate1);
        assertEquals(workOrders.get(2).estimatedStartDate, expectedDate2);
    }

    @Test
    public void annual_startFuture_Feb29_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2032 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedDate0 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2032 00:00:00.000");
        Date expectedDate1 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2033 00:00:00.000");
        Date expectedDate2 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2034 00:00:00.000");

        assertEquals(3, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedDate0);
        assertEquals(workOrders.get(1).estimatedStartDate, expectedDate1);
        assertEquals(workOrders.get(2).estimatedStartDate, expectedDate2);
    }

    @Test
    public void twoYears_startFuture_Jan31_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2037 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedDate0 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2037 00:00:00.000");
        Date expectedDate1 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2039 00:00:00.000");

        assertEquals(2, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedDate0);
        assertEquals(workOrders.get(1).estimatedStartDate, expectedDate1);
    }

    @Test
    public void twoYears_startFuture_Feb29_goesBeyond2FY_noWorkOrders() throws ParseException {

        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2024 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2038 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedDate0 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2024 00:00:00.000");
        Date expectedDate1 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2026 00:00:00.000");

        assertEquals(2, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedDate0);
        assertEquals(workOrders.get(1).estimatedStartDate, expectedDate1);
    }

    @Test
    public void threeYears_startFuture_Dec31_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-31-2034 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-30-2050 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedDate0 = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-31-2034 00:00:00.000");

        assertEquals(1, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedDate0);
    }

    @Test
    public void threeYears_startYesterday_noWorkOrders() {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        LocalDate todayLocalDate = DateUtil.truncateToday();
        Date todayDate = DateUtil.dateFromLocalDate(todayLocalDate);
        LocalDate yesterdayLocalDate = todayLocalDate.minusDays(1);
        Date yesterdayDate = DateUtil.dateFromLocalDate(yesterdayLocalDate);
        schedule.startDate = yesterdayDate;

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedWorkOrderDate = DateUtil.dateFromLocalDate(yesterdayLocalDate.plusYears(3));
        assertEquals(1, workOrders.size());
        assertEquals(expectedWorkOrderDate, workOrders.get(0).estimatedStartDate);
    }

    @Test
    public void threeYears_startToday_noWorkOrders() {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(1, workOrders.size());
        WorkOrder workOrder = workOrders.get(0);
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        LocalDate scheduledLocalDate = DateUtil.localDateFromDate(workOrder.estimatedStartDate);
        assertEquals(startLocalDate, scheduledLocalDate);
    }

    @Test
    public void threeYears_startInThreeYears_noWorkOrders() {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        LocalDate threeYearsFromTodayLocalDate = DateUtil.truncateToday().plusYears(3);
        schedule.startDate = DateUtil.dateFromLocalDate(threeYearsFromTodayLocalDate);

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(1, workOrders.size());
        WorkOrder workOrder = workOrders.get(0);
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        LocalDate scheduledLocalDate = DateUtil.localDateFromDate(workOrder.estimatedStartDate);
        assertEquals(startLocalDate, scheduledLocalDate);
    }

    @Test
    public void threeYears_startFuture_Dec31() throws ParseException {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-31-2034 00:00:00.000");

        printScheduleSummary();

        Date expectedWorkOrderDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-31-2034 00:00:00.000");

        System.out.println("Verify 'append' only creates one");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(1, appendedWorkOrders.size());
        assertEquals(appendedWorkOrders.get(0).estimatedStartDate, expectedWorkOrderDate);

        printBlank();
        System.out.println("Verify 'replace' only creates one");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(1, replacedWorkOrders.size());
        assertEquals(replacedWorkOrders.get(0).estimatedStartDate, expectedWorkOrderDate);
    }

    @Test
    public void fourYears_startFuture_Feb29_Beyond2FY_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 4;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2042 23:59:59.999");

        printScheduleSummary();

        System.out.println("Verify 'append' option creates one");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedWorkOrderDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        assertEquals(1, appendedWorkOrders.size());
        assertEquals(appendedWorkOrders.get(0).estimatedStartDate, expectedWorkOrderDate);


        printBlank();
        System.out.println("Verify 'replace' option creates one");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(1, replacedWorkOrders.size());
        assertEquals(replacedWorkOrders.get(0).estimatedStartDate, expectedWorkOrderDate);
    }

    @Test
    public void sevenYears_startFuture_midMonth_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 7;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2040 00:00:00.000");

        printScheduleSummary();

        System.out.println("Verify 'append' only creates one");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        Date expectedWorkOrderDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2040 00:00:00.000");
        assertEquals(1, appendedWorkOrders.size());
        assertEquals(appendedWorkOrders.get(0).estimatedStartDate, expectedWorkOrderDate);

        printBlank();
        System.out.println("Verify 'replace' only creates one");
        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(1, workOrders.size());
        assertEquals(workOrders.get(0).estimatedStartDate, expectedWorkOrderDate);
    }

    @Test
    public void sevenYears_startPast_noWorkOrders() {
        schedule.recurrence.recurEvery = 7;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        LocalDate todayLocalDate = DateUtil.truncateToday();
        Date todayDate = DateUtil.dateFromLocalDate(todayLocalDate);
        LocalDate scheduleStartLocalDate = todayLocalDate.minusYears(7).plusDays(2);
        Date scheduleStartDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate);
        schedule.startDate = scheduleStartDate;

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedWorkOrderDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate.plusYears(7));
        assertEquals(1, workOrders.size());
        assertEquals(expectedWorkOrderDate, workOrders.get(0).estimatedStartDate);
    }

    @Test
    public void annual_startToday_hasWorkOrders_append() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        WorkOrder wo1 = buildWorkOrder("5ebaff732ff884d749ed3d87", schedule.startDate);
        buildExistingWorkOrderList(wo1);

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        // Depends on what time of year it is called
        assertTrue(workOrders.size() >= 1);
        assertTrue(workOrders.size() <= 2);
    }

    @Test
    public void annual_startToday_hasWorkOrders() {
        Date today = DateUtil.dateFromLocalDate(DateUtil.truncateToday());
        Date oneYearFromToday = DateUtil.dateFromLocalDate(DateUtil.truncateToday().plusYears(1));

        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = today;
        schedule.endDate = oneYearFromToday;

        WorkOrder wo1 = buildWorkOrder("5ebaff732ff884d749ed3d87", today);
        WorkOrder wo2 = buildWorkOrder("5ee3e17f6b0adf382466fe5d", oneYearFromToday);
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Verify 'append' does not create any additional WorkOrders");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertNotNull(appendedWorkOrders);
        assertEquals(0, appendedWorkOrders.size());

        printBlank();
        System.out.println("Verify 'replace' replaces the existing ones");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertNotNull(replacedWorkOrders);
        assertEquals(2, replacedWorkOrders.size());
        assertEquals(today, replacedWorkOrders.get(0).estimatedStartDate);
        assertEquals(oneYearFromToday, replacedWorkOrders.get(1).estimatedStartDate);
    }

    @Test
    public void twoYears_startToday_hasWorkOrders() {
        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        WorkOrder wo1 = buildWorkOrder("5ebaff732ff884d749ed3d87", schedule.startDate);
        WorkOrder wo2 = buildWorkOrder("5ebb0349c2af1854ebe68649", DateUtil.dateFromLocalDate(DateUtil.truncateToday().plusYears(2)));
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Verify 'append' does not create any additional WorkOrders");
        List<WorkOrder> workOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(0, workOrders.size());

        printBlank();
        System.out.println("Verify 'replace' does create two to replace the ones being overwritten");
        List<WorkOrder> workOrdersForReplace = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrdersForReplace) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedWorkOrderReplaceDate1 = DateUtil.dateFromLocalDate(DateUtil.truncateToday());
        Date expectedWorkOrderReplaceDate2 = DateUtil.dateFromLocalDate(DateUtil.truncateToday().plusYears(2));

        assertEquals(2, workOrdersForReplace.size());
        assertEquals(expectedWorkOrderReplaceDate1, workOrdersForReplace.get(0).estimatedStartDate);
        assertEquals(expectedWorkOrderReplaceDate2, workOrdersForReplace.get(1).estimatedStartDate);
    }

    @Test
    public void threeYears_startToday_hasWorkOrders() {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        WorkOrder wo = buildWorkOrder("5ebaff732ff884d749ed3d87", schedule.startDate);
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        System.out.println("Verify 'append' creates an additional one in the future");
        List<WorkOrder> workOrdersForAppend = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : workOrdersForAppend) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate expectedWorkOrderAppendLocalDate = DateUtil.localDateFromDate(schedule.startDate).plusYears(3);
        Date expectedWorkOrderForAppendDate = DateUtil.dateFromLocalDate(expectedWorkOrderAppendLocalDate);
        assertEquals(1, workOrdersForAppend.size());
        assertEquals(workOrdersForAppend.get(0).estimatedStartDate, expectedWorkOrderForAppendDate);

        printBlank();
        System.out.println("Verify 'replace' replaces just the one for today");
        List<WorkOrder> workOrdersForReplace = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrdersForReplace) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedWorkOrderReplaceDate = schedule.startDate;
        assertEquals(1, workOrdersForReplace.size());
        assertEquals(workOrdersForReplace.get(0).estimatedStartDate, expectedWorkOrderReplaceDate);
    }

    @Test
    public void threeYears_startLastWeek_hasWorkOrders() {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday().minusDays(7));

        WorkOrder wo = buildWorkOrder("5ebaff732ff884d749ed3d87", schedule.startDate);
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        System.out.println("Verify 'append' creates an additional one in the future");
        List<WorkOrder> workOrdersForAppend = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : workOrdersForAppend) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate expectedWorkOrderAppendLocalDate = DateUtil.localDateFromDate(schedule.startDate).plusYears(3);
        Date expectedWorkOrderForAppendDate = DateUtil.dateFromLocalDate(expectedWorkOrderAppendLocalDate);
        assertEquals(1, workOrdersForAppend.size());
        assertEquals(workOrdersForAppend.get(0).estimatedStartDate, expectedWorkOrderForAppendDate);

        printBlank();
        System.out.println("Verify 'replace' also creates one into the future (same as append, since schedule started in past)");
        List<WorkOrder> workOrdersForReplace = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrdersForReplace) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedWorkOrderReplaceDate = expectedWorkOrderForAppendDate;
        assertEquals(1, workOrdersForReplace.size());
        assertEquals(expectedWorkOrderReplaceDate, workOrdersForReplace.get(0).estimatedStartDate);
    }

    @Test
    public void threeYears_startFuture_hasWorkOrders() throws ParseException {
        // For append, verify one gets created beyond 2 FY because it is a > 2 year schedule
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("OCT-01-2034 00:00:00.000");
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);

        WorkOrder wo = buildWorkOrder("5ebaff732ff884d749ed3d87", schedule.startDate);
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        System.out.println("Verify 'append' creates an additional one in the future");
        List<WorkOrder> workOrdersForAppend = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : workOrdersForAppend) {
            System.out.println(workOrder.estimatedStartDate);
        }
        Date expectedWorkOrderDateForAppend = DateUtil.dateFromLocalDate(startLocalDate.plusYears(3));
        assertEquals(1, workOrdersForAppend.size());
        assertEquals(expectedWorkOrderDateForAppend, workOrdersForAppend.get(0).estimatedStartDate);

        printBlank();
        System.out.println("Verify 'replace' just replaces the existing one");
        List<WorkOrder> workOrdersForReplace = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrdersForReplace) {
            System.out.println(workOrder.estimatedStartDate);
        }
        Date expectedWorkOrderDateForReplace = schedule.startDate;
        assertEquals(1, workOrdersForReplace.size());
        assertEquals(expectedWorkOrderDateForReplace, workOrdersForReplace.get(0).estimatedStartDate);
    }

    @Test
    public void fourYears_startToday_someWorkOrders() {
        // Verify one gets created beyond 2 FY because it is a > 2 year schedule
        schedule.recurrence.recurEvery = 4;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        WorkOrder wo = buildWorkOrder("5ebaff732ff884d749ed3d87", schedule.startDate);
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        System.out.println("Run 'append' operation and verify it creates new one");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        LocalDate expectedWorkOrderAppendLocalDate = DateUtil.localDateFromDate(schedule.startDate).plusYears(4);
        Date expectedWorkOrderAppendDate = DateUtil.dateFromLocalDate(expectedWorkOrderAppendLocalDate);
        assertEquals(1, appendedWorkOrders.size());
        assertEquals(expectedWorkOrderAppendDate, appendedWorkOrders.get(0).estimatedStartDate);

        printBlank();
        System.out.println("Run 'replace' operation and verify it just replaces the original one");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        Date expectedWorkOrderReplaceDate = schedule.startDate;
        assertEquals(1, replacedWorkOrders.size());
        assertEquals(expectedWorkOrderReplaceDate, replacedWorkOrders.get(0).estimatedStartDate);
    }

    @Test
    public void fourYears_startFuture_someWorkOrders() throws ParseException {
        // Verify one gets created beyond 2 FY because it is a > 2 year schedule
        schedule.recurrence.recurEvery = 4;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2036 00:00:00.000");

        WorkOrder wo = buildWorkOrder("5ebaff732ff884d749ed3d87", schedule.startDate);
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        System.out.println("Run 'append' operation and verify");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedAppendedDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2040 00:00:00.000");
        assertEquals(1, appendedWorkOrders.size());
        assertEquals(appendedWorkOrders.get(0).estimatedStartDate, expectedAppendedDate);

        printBlank();
        System.out.println("Run 'replace' operation and verify (should replace the initial one that was already there)");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedReplacedDate = schedule.startDate;
        assertEquals(1, replacedWorkOrders.size());
        assertEquals(replacedWorkOrders.get(0).estimatedStartDate, expectedReplacedDate);
    }

    @Test
    public void tenYears_startingToday_hasSomeWorkOrders() {
        // Verify one gets created beyond 2 FY because it is a > 2 year schedule
        schedule.recurrence.recurEvery = 10;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        WorkOrder wo = buildWorkOrder("5ebaff732ff884d749ed3d87", schedule.startDate);
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        LocalDate expectedWorkOrderLocalDate = DateUtil.localDateFromDate(schedule.startDate).plusYears(10);
        Date expectedWorkOrderDate = DateUtil.dateFromLocalDate(expectedWorkOrderLocalDate);

        System.out.println("Verify 'append' creates one in the future");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(1, appendedWorkOrders.size());
        assertEquals(expectedWorkOrderDate, appendedWorkOrders.get(0).estimatedStartDate);

        printBlank();
        System.out.println("Verify 'replace' creates one in the future");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(1, replacedWorkOrders.size());
        assertEquals(replacedWorkOrders.get(0).estimatedStartDate, replacedWorkOrders.get(0).estimatedStartDate);
    }

    @Test
    public void annual_startPast_hasWorkOrdersInPast() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        LocalDate startLocalDate = DateUtil.truncateToday().minusDays(400);
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        WorkOrder wo = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", DateUtil.dateFromLocalDate(startLocalDate));
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        System.out.println("Verify 'append' does not create WOs in the past...only in present/future");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDatesForAppend = new ArrayList<>();
        expectedDatesForAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(2)));
        expectedDatesForAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(3)));
        expectedDatesForAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(4)));

        // Size can vary between 2 and 3 depending on time of year the test runs
        assertTrue(appendedWorkOrders.size() >= 2 && appendedWorkOrders.size() <= 3);
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(expectedDatesForAppend.get(i), appendedWorkOrders.get(i).estimatedStartDate);
        }

        printBlank();
        System.out.println("Verify 'replace' does not create WOs in the past...only in present/future");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDatesForReplace = new ArrayList<>();
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(2)));
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(3)));
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(4)));

        // Size can vary between 2 and 3 depending on time of year the test runs
        assertTrue(replacedWorkOrders.size() >= 2 && replacedWorkOrders.size() <= 3);
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(expectedDatesForReplace.get(i), replacedWorkOrders.get(i).estimatedStartDate);
        }
    }

    @Test
    public void annual_startPast_hasWorkOrdersInFuture() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        LocalDate startLocalDate = DateUtil.truncateToday().minusDays(90);
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", DateUtil.dateFromLocalDate(startLocalDate));
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", DateUtil.dateFromLocalDate(startLocalDate.plusYears(1)));
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Verify 'append' only adds on to existing WorkOrders");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDatesForAppend = new ArrayList<>();
        expectedDatesForAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(2)));
        expectedDatesForAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(3)));

        // Size can vary between 1 and 2 depending on time of year the test runs
        assertTrue(appendedWorkOrders.size() >= 1 && appendedWorkOrders.size() <= 2);
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(expectedDatesForAppend.get(i), appendedWorkOrders.get(i).estimatedStartDate);
        }

        printBlank();
        System.out.println("Verify 'replace' does not create WOs in the past...only in present/future");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDatesForReplace = new ArrayList<>();
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(1)));
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(2)));
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusYears(3)));

        // Size can vary between 2 and 3 depending on time of year the test runs
        assertTrue(replacedWorkOrders.size() >= 2 && replacedWorkOrders.size() <= 3);
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(expectedDatesForReplace.get(i), replacedWorkOrders.get(i).estimatedStartDate);
        }
    }

    @Test
    public void annual_startWayInThePast_noWorkOrders() throws ParseException {
        final String startDateString = "JAN-1-1970 00:00:00.000";
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse(startDateString);
        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        this.existingWorkOrders = new ArrayList<>();

        printScheduleSummary();

        // Set expected dates....first catch expections up to present date
        LocalDate workOrderLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        while (workOrderLocalDate.isBefore(DateUtil.truncateToday())) {
            workOrderLocalDate = workOrderLocalDate.plusYears(1);
        }
        List<Date> expectedWorkOrderDates = new ArrayList<>();
        expectedWorkOrderDates.add(DateUtil.dateFromLocalDate(workOrderLocalDate));

        // Then, add additional dates up to end of 2 FY
        LocalDate maxWorkOrderLocalDate = DateUtil.getLastDayOfFiscalYear(DateUtil.truncateToday().plusYears(2));
        while (workOrderLocalDate.isBefore(maxWorkOrderLocalDate)) {
            workOrderLocalDate = workOrderLocalDate.plusYears(1);
            if (workOrderLocalDate.isBefore(maxWorkOrderLocalDate)) {
                expectedWorkOrderDates.add(DateUtil.dateFromLocalDate(workOrderLocalDate));
            }
        }
        System.out.println(
                String.format("Max possible end date based on 2 FY from today: %s", maxWorkOrderLocalDate));
        printBlank();
        System.out.println("Expecting the following Work Order dates to be generated for both 'append' and 'replace'");
        expectedWorkOrderDates.forEach(woDate -> {
            System.out.println(woDate);
        });

        printBlank();
        System.out.println("Run 'append' operation and verify");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(expectedWorkOrderDates.size(), appendedWorkOrders.size());
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(expectedWorkOrderDates.get(i), appendedWorkOrders.get(i).estimatedStartDate);
        }

        printBlank();
        System.out.println("Run 'replace' operation and verify");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(expectedWorkOrderDates.size(), replacedWorkOrders.size());
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(expectedWorkOrderDates.get(i), appendedWorkOrders.get(i).estimatedStartDate);
        }
    }

    @Test
    public void annual_startsToday_woDatesDontMatch() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.ANNUALLY;

        LocalDate startLocalDate = DateUtil.truncateToday();
        LocalDate workOrderStartLocalDate = startLocalDate.plusDays(1);

        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", DateUtil.dateFromLocalDate(workOrderStartLocalDate));
        WorkOrder wo2 = buildWorkOrder("5f5fe7452a1094eb54438fbb", DateUtil.dateFromLocalDate(workOrderStartLocalDate.plusYears(1)));
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Day of month does not agree....append should throw ApplicationException");
        printBlank();

        boolean exceptionThrown = false;
        try {
            generateWorkOrdersForAppend();
        } catch (ApplicationException e) {
            exceptionThrown = true;
            System.out.println("Exception thrown: " + e.getMessage());
        }

        assertTrue(exceptionThrown);
    }

    @Test
    public void twoYears_future_feb_leapYear_woDatesDontMatch_Eom() throws ParseException {
        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2044 00:00:00.000");
        LocalDate scheduleStartLocalDate = DateUtil.localDateFromDate(schedule.startDate);

        WorkOrder wo = buildWorkOrder("5f60d43645b7258ea51823b9", DateUtil.dateFromLocalDate(scheduleStartLocalDate.plusYears(2)));
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        System.out.println(
                "Day of month does not agree but this is due to Feburary being the month, so exception should NOT be thrown");
        printBlank();

        boolean exceptionThrown = false;
        try {
            List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        } catch (ApplicationException e) {
            exceptionThrown = true;
            System.out.println(e.getMessage());
        }
        assertFalse(exceptionThrown);
    }

}
