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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class MonthlyWorkOrderGeneratorTest {

    @Mock
    private ILogger logger; // prevents Log4J warnings coming up during tests

    @Spy
    @InjectMocks
    MonthlyWorkOrderGenerator spy = new MonthlyWorkOrderGenerator();

    private Schedule schedule;
    private static final int MONTHS_IN_YEAR = 12;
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
    public void monthly_future_midMonth_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2038 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-15-2040 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(33, workOrders.size());
    }

    @Test
    public void monthly_startWayInPast_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        LocalDate startDateLocal = DateUtil.truncateToday().minusYears(20);
        schedule.startDate = DateUtil.dateFromLocalDate(startDateLocal);
        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(DateUtil.truncateToday().plusYears(2));
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);

        printScheduleSummary();

        // Set up expected dates
        LocalDate expectedWorkOrderLocalDate = DateUtil.truncateToday();
        Date expectedWorkOrderDate = DateUtil.dateFromLocalDate(expectedWorkOrderLocalDate);
        List<Date> expectedDates = new ArrayList<>();
        expectedDates.add(expectedWorkOrderDate);

        while (expectedWorkOrderDate.compareTo(maxEndDate) <= 0) {
            expectedWorkOrderLocalDate = expectedWorkOrderLocalDate.plusMonths(1);
            expectedWorkOrderDate = DateUtil.dateFromLocalDate(expectedWorkOrderLocalDate);
            if (expectedWorkOrderDate.before(maxEndDate) || expectedWorkOrderDate.equals(maxEndDate)) {
                expectedDates.add(expectedWorkOrderDate);
            }
        }

        // Run actual tests
        System.out.println("Verify 'append' only creates them in the future");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(expectedDates.size(), appendedWorkOrders.size());
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(expectedDates.get(i), appendedWorkOrders.get(i).estimatedStartDate);
        }

        printBlank();
        System.out.println("Verify 'replace' only creates them in the future (creates same as 'append')");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(expectedDates.size(), replacedWorkOrders.size());
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(expectedDates.get(i), replacedWorkOrders.get(i).estimatedStartDate);
        }
    }

    @Test
    public void monthly_future_Dec29_noWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-29-2027 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDates = new ArrayList<>();
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-29-2027 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-29-2028 00:00:00.000"));
        // Note leap year, Feb 29, 2024
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAR-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("APR-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAY-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUN-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUL-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("AUG-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("OCT-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("NOV-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-29-2028 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-29-2029 00:00:00.000"));
        // Note non-leap year, Feb 28, 2025
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAR-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("APR-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAY-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUN-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUL-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("AUG-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("OCT-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("NOV-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-29-2029 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-29-2030 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAR-29-2030 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("APR-29-2030 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAY-29-2030 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUN-29-2030 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUL-29-2030 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("AUG-29-2030 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-29-2030 00:00:00.000"));

        assertEquals(34, workOrders.size());
        for (int i = 0; i < workOrders.size(); i++) {
            assertEquals(workOrders.get(i).estimatedStartDate, expectedDates.get(i));
        }
    }

    @Test
    public void monthly_future_Jan30_noWorkOrders() throws ParseException {

        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-30-2038 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-29-2040 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-30-2039 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(2 * MONTHS_IN_YEAR, workOrders.size());
    }

    @Test
    public void monthly_future_Jan30leapYear_hasEndDate() throws ParseException {

        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-30-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-29-2030 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-30-2029 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(2 * MONTHS_IN_YEAR, workOrders.size());
    }

    @Test
    public void monthly_future_Jan31_noWorkOrders() throws ParseException {

        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2038 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-30-2040 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-31-2039 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(2 * MONTHS_IN_YEAR, workOrders.size());
    }

    @Test
    public void monthly_future_wayBeyond2FY_noWorkOrders() throws ParseException {

        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2038 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-30-2060 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2040 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(33, workOrders.size());
    }

    @Test
    public void monthly_future_Jan31leapYear_noWorkOrders() throws ParseException {

        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2028 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2030 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(33, workOrders.size());
    }

    @Test
    public void monthly_future_Feb28_noWorkOrders() throws ParseException {

        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2031 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-27-2033 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-28-2033 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(2 * MONTHS_IN_YEAR, workOrders.size());
    }

    @Test
    public void monthly_future_Feb29leapYear_hasWorkOrders() throws ParseException {

        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(2 * MONTHS_IN_YEAR + 1, workOrders.size());
    }

    @Test
    public void monthly_Feb29_wayBeyond2FY_noWorkOrders() throws ParseException {
        // In reality, schedules will not go out this long, but need to verify functionality
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2037 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-29-2030 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(32, workOrders.size());
    }

    @Test
    public void twoMonths_future_Jan31_hasEndDate() throws ParseException {
        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2031 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-30-2033 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("NOV-30-2032 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(12, workOrders.size());
    }

    @Test
    public void twoMonths_future_Jan31() throws ParseException {

        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2031 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2033 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(17, workOrders.size());
    }

    @Test
    public void twoMonths_future_Feb29leapYear() throws ParseException {

        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(13, workOrders.size());
    }

    @Test
    public void fourMonths_future_midMonth_hasEndDate() throws ParseException {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-14-2030 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("OCT-15-2029 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(8, workOrders.size());
    }

    @Test
    public void fourMonths_future_Feb28_hasEndDate() throws ParseException {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-27-2030 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("NOV-28-2029 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(8, workOrders.size());
    }

    @Test
    public void fourMonths_future_Feb29leapYear_hasEndDate() throws ParseException {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(9, workOrders.size());
    }

    @Test
    public void fourMonths_future_Jan31_hasEndDate() throws ParseException {
        schedule.recurrence.recurEvery = 4;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2038 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-30-2040 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2039 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(6, workOrders.size());
    }

    @Test
    public void fourMonths_future_Jan31() throws ParseException {
        schedule.recurrence.recurEvery = 4;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2038 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2040 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(9, workOrders.size());
    }

    @Test
    public void fourMonths_future_Feb29leapYear() throws ParseException {
        schedule.recurrence.recurEvery = 4;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUN-29-2030 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(8, workOrders.size());
    }

    @Test
    public void sixMonths_future_Jan31_hasEndDate() throws ParseException {
        schedule.recurrence.recurEvery = 6;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-30-2030 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUL-31-2029 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(4, workOrders.size());
    }

    @Test
    public void sixMonths_future_Jan31() throws ParseException {
        schedule.recurrence.recurEvery = 6;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2028 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUL-31-2030 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(6, workOrders.size());
    }

    @Test
    public void sixMonths_future_Feb29LeapYear_hasEndDate() throws ParseException {
        schedule.recurrence.recurEvery = 6;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 23:59:59.999");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2030 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(5, workOrders.size());
    }

    @Test
    public void sixMonths_future_Feb29LeapYear() throws ParseException {
        schedule.recurrence.recurEvery = 6;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> workOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = workOrders.get(workOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("AUG-29-2030 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(6, workOrders.size());
    }

    @Test
    public void monthly_future_noWorkOrders_append() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-15-2038 00:00:00.000");

        printScheduleSummary();

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        WorkOrder lastWorkOrder = appendedWorkOrders.get(appendedWorkOrders.size() - 1);

        Date expectedFinalScheduledDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-15-2040 00:00:00.000");
        assertEquals(lastWorkOrder.estimatedStartDate, expectedFinalScheduledDate);
        assertEquals(33, appendedWorkOrders.size());
    }

    @Test
    public void monthly_future_hasWorkOrders_append() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2034 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUN-30-2035 00:00:00.000");

        WorkOrder wo1 = buildWorkOrder("5eb5ba82831ad27e1e3d85af", EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2034 00:00:00.000"));
        WorkOrder wo2 = buildWorkOrder("5eb5bad70be014c6c65fcb40", EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2034 00:00:00.000"));
        WorkOrder wo3 = buildWorkOrder("5eb5bb37deddda2ca00d8cad", EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAR-31-2034 00:00:00.000"));
        buildExistingWorkOrderList(wo1, wo2, wo3);

        printScheduleSummary();

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDates = new ArrayList<>();
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("APR-30-2034 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAY-31-2034 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUN-30-2034 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUL-31-2034 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("AUG-31-2034 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2034 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("OCT-31-2034 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("NOV-30-2034 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("DEC-31-2034 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2035 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-28-2035 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAR-31-2035 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("APR-30-2035 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAY-31-2035 00:00:00.000"));
        expectedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JUN-30-2035 00:00:00.000"));

        assertEquals(15, appendedWorkOrders.size());
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(appendedWorkOrders.get(i).estimatedStartDate, expectedDates.get(i));
        }
    }

    @Test
    public void monthly_startToday_hasEndDate_hasWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        LocalDate startLocalDate = DateUtil.truncateToday();
        LocalDate endLocalDate = startLocalDate.plusYears(1).minusDays(1); // 1 year duration
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);
        schedule.endDate = DateUtil.dateFromLocalDate(endLocalDate);

        Date wo1startDate = schedule.startDate;
        Date wo2startDate = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(1));
        Date wo3startDate = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(2));

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", wo1startDate);
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", wo2startDate);
        WorkOrder wo3 = buildWorkOrder("5eb5bff9c4df7dd1d1ae422f", wo3startDate);
        buildExistingWorkOrderList(wo1, wo2, wo3);

        printScheduleSummary();

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDates = new ArrayList<>();
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(3)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(4)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(5)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(6)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(7)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(8)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(9)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(10)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(11)));

        assertEquals(9, appendedWorkOrders.size());
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(appendedWorkOrders.get(i).estimatedStartDate, expectedDates.get(i));
        }
    }

    @Test
    public void monthly_startToday_hasWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        LocalDate startLocalDate = DateUtil.truncateToday();
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        Date wo1startDate = schedule.startDate;
        Date wo2startDate = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(1));
        Date wo3startDate = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(2));

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", wo1startDate);
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", wo2startDate);
        WorkOrder wo3 = buildWorkOrder("5eb5bff9c4df7dd1d1ae422f", wo3startDate);
        buildExistingWorkOrderList(wo1, wo2, wo3);

        printScheduleSummary();

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedFirstAppendedDate = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(3));
        Date expectedMaxPossibleLastAppendedDate = DateUtil.dateFromLocalDate(
                DateUtil.getLastDayOfFiscalYear(DateUtil.truncateToday()).plusYears(2));
        Date expectedMinPossibleLastAppendedDate = DateUtil.dateFromLocalDate(
                DateUtil.getLastDayOfFiscalYear(DateUtil.truncateToday()).plusYears(2).minusDays(30));

        Date firstWorkOrderDate = appendedWorkOrders.get(0).estimatedStartDate;
        Date lastWorkOrderDate = appendedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate;

        assertEquals(firstWorkOrderDate, expectedFirstAppendedDate);
        assertTrue(lastWorkOrderDate.after(expectedMinPossibleLastAppendedDate) || lastWorkOrderDate.equals(expectedMinPossibleLastAppendedDate));
        assertTrue(lastWorkOrderDate.before(expectedMaxPossibleLastAppendedDate) || lastWorkOrderDate.equals(expectedMaxPossibleLastAppendedDate));
    }

    @Test
    public void monthly_startToday_noWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        LocalDate startLocalDate = DateUtil.truncateToday();
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        printScheduleSummary();

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        System.out.println("Printing out appendedWorkOrders");
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        // Verify correct results and behavior
        assertTrue(appendedWorkOrders.size() >= 24);
        assertTrue(appendedWorkOrders.size() <= 36);

        verify(spy, times(1)).generate();
        verify(spy, times(1)).generateForAppend();
        verify(spy, times(1)).generateForReplace();
    }

    @Test
    public void monthly_startTodayFullyPopulated_Append() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        LocalDate startLocalDate = DateUtil.truncateToday();
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        // Generate already-existing WorkOrders for the Schedule
        this.existingWorkOrders = generateWorkOrdersForAppend();
        this.existingWorkOrderSummaries = this.existingWorkOrders.stream().
                map(WorkOrder::getSummary).
                collect(Collectors.toList());

        // Now all set, print the Schedule Summary
        printBlank();
        printScheduleSummary();

        // Now, with WorkOrders populated, generate again...no additional WorkOrders should be generated
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        System.out.println("Printing out appendedWorkOrders");
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        // Verify correct results and behavior
        assertEquals(0, appendedWorkOrders.size());

        verify(spy, times(2)).generate();
        verify(spy, times(2)).generateForAppend();
        verify(spy, times(1)).generateForReplace();
    }

    @Test
    public void twoMonths_startToday_hasEndDate() {
        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());
        schedule.endDate = DateUtil.dateFromLocalDate(DateUtil.localDateFromDate(schedule.startDate).plusMonths(18));

        printScheduleSummary();

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(10, appendedWorkOrders.size());
    }

    @Test
    public void twoMonths_startToday() {
        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = DateUtil.dateFromLocalDate(DateUtil.truncateToday());

        printScheduleSummary();

        LocalDate todayLocalDate = DateUtil.truncateToday();
        Date today = DateUtil.dateFromLocalDate(todayLocalDate);
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForReplace();

        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertTrue(appendedWorkOrders.size() >= 13);
        assertTrue(appendedWorkOrders.size() <= 18);
        assertEquals(appendedWorkOrders.get(0).estimatedStartDate, today);
    }

    @Test
    public void twoMonths_startToday_hasWorkOrders() {
        schedule.recurrence.recurEvery = 2;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate scheduleStartLocalDate = DateUtil.truncateToday();
        Date scheduleStartDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate);

        LocalDate wo1localDate = scheduleStartLocalDate;
        Date wo1date = DateUtil.dateFromLocalDate(wo1localDate);

        LocalDate wo2localDate = wo1localDate.plusMonths(2);
        Date wo2date = DateUtil.dateFromLocalDate(wo2localDate);

        LocalDate wo3localDate = wo1localDate.plusMonths(4);
        Date wo3date = DateUtil.dateFromLocalDate(wo3localDate);

        LocalDate wo4localDate = wo1localDate.plusMonths(6);
        Date wo4date = DateUtil.dateFromLocalDate(wo4localDate);

        schedule.startDate = scheduleStartDate;

        LocalDate startLocalDate = DateUtil.truncateToday();
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", wo1date);
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", wo2date);
        WorkOrder wo3 = buildWorkOrder("5eb5bff9c4df7dd1d1ae422f", wo3date);
        WorkOrder wo4 = buildWorkOrder("5eb5d0e5059ae2173248ed14", wo4date);
        buildExistingWorkOrderList(wo1, wo2, wo3, wo4);

        printScheduleSummary();

        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        Date expectedFirstAppendedDate = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(8));
        Date expectedMaxPossibleLastAppendedDate = DateUtil.dateFromLocalDate(
                DateUtil.getLastDayOfFiscalYear(DateUtil.truncateToday()).plusYears(2));
        Date expectedMinPossibleLastAppendedDate = DateUtil.dateFromLocalDate(
                DateUtil.getLastDayOfFiscalYear(DateUtil.truncateToday()).plusYears(2).minusMonths(2));

        Date firstWorkOrderDate = appendedWorkOrders.get(0).estimatedStartDate;
        Date lastWorkOrderDate = appendedWorkOrders.get(appendedWorkOrders.size() - 1).estimatedStartDate;

        assertEquals(firstWorkOrderDate, expectedFirstAppendedDate);
        assertTrue(lastWorkOrderDate.after(expectedMinPossibleLastAppendedDate) || lastWorkOrderDate.equals(expectedMinPossibleLastAppendedDate));
        assertTrue(lastWorkOrderDate.before(expectedMaxPossibleLastAppendedDate) || lastWorkOrderDate.equals(expectedMaxPossibleLastAppendedDate));
    }

    @Test
    public void fourMonths_future_hasEndDate_hasWorkOrders() throws ParseException {
        schedule.recurrence.recurEvery = 4;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;
        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2038 00:00:00.000");
        schedule.endDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-30-2040 23:59:59.999");

        LocalDate startLocalDate = DateUtil.localDateFromDate(schedule.startDate);

        Date wo1Date = schedule.startDate;
        Date wo2Date = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(4));

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", wo1Date);
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", wo2Date);
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Verify that 'append' generates new ones after the latest one");
        List<WorkOrder> workOrdersAppended = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : workOrdersAppended) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedAppendDates = new ArrayList<>();
        expectedAppendDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2038 00:00:00.000"));
        expectedAppendDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2039 00:00:00.000"));
        expectedAppendDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAY-31-2039 00:00:00.000"));
        expectedAppendDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2039 00:00:00.000"));

        assertEquals(4, workOrdersAppended.size());
        for (int i = 0; i < workOrdersAppended.size() - 1; i++) {
            assertEquals(workOrdersAppended.get(i).estimatedStartDate, expectedAppendDates.get(i));
        }

        System.out.println("Verify that 'replace' generates new ones to replace them all");
        List<WorkOrder> workOrdersReplaced = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : workOrdersReplaced) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedReplacedDates = new ArrayList<>();
        expectedReplacedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2038 00:00:00.000"));
        expectedReplacedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAY-31-2038 00:00:00.000"));
        expectedReplacedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2038 00:00:00.000"));
        expectedReplacedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("JAN-31-2039 00:00:00.000"));
        expectedReplacedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("MAY-31-2039 00:00:00.000"));
        expectedReplacedDates.add(EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("SEP-30-2039 00:00:00.000"));

        assertEquals(6, workOrdersReplaced.size());
        for (int i = 0; i < workOrdersReplaced.size() - 1; i++) {
            assertEquals(workOrdersReplaced.get(i).estimatedStartDate, expectedReplacedDates.get(i));
        }
    }

    @Test
    public void monthly_startedWayInPast_endInPast_hasWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate startLocalDate = DateUtil.truncateToday().minusYears(50);
        // Dial back from end of month because "expectedDates" array created for test purposes does not handle it well
        // NOTE---other tests handle 'end of month' type logic
        if (startLocalDate.getDayOfMonth() > 28) {
            for (int i = 0; i < 4; i++) {
                startLocalDate = startLocalDate.minusDays(1);
            }
        }
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);
        LocalDate endLocalDate = DateUtil.truncateToday().minusYears(48);
        schedule.endDate = DateUtil.dateFromLocalDate(endLocalDate);

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", DateUtil.dateFromLocalDate(startLocalDate));
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", DateUtil.dateFromLocalDate(startLocalDate.plusMonths(1)));
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Verify 'append' creates no WorkOrders (since entire Schedule is in the past)");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(0, appendedWorkOrders.size());

        printBlank();
        System.out.println("Verify 'replace' also creates no WorkOrders");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(0, replacedWorkOrders.size());
    }

    @Test
    public void monthly_startedWayInPast_hasWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate todayLocalDate = DateUtil.truncateToday();
        LocalDate startLocalDate = todayLocalDate.minusYears(10).plusDays(15);
        // Dial back from end of month because "expectedDates" array created for test purposes does not handle it well
        // NOTE---other tests handle 'end of month' type logic
        if (startLocalDate.getDayOfMonth() > 28) {
            for (int i = 0; i < 4; i++) {
                startLocalDate = startLocalDate.minusDays(1);
            }
        }
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", DateUtil.dateFromLocalDate(startLocalDate));
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", DateUtil.dateFromLocalDate(startLocalDate.plusMonths(1)));
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(DateUtil.truncateToday().plusYears(2));
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);

        List<Date> expectedDates = new ArrayList<>();
        LocalDate woLocalDate = startLocalDate.plusYears(10);
        Date woDate = DateUtil.dateFromLocalDate(woLocalDate);

        expectedDates.add(woDate);
        while (woDate.compareTo(maxEndDate) <= 0) {
            woLocalDate = woLocalDate.plusMonths(1);
            woDate = DateUtil.dateFromLocalDate(woLocalDate);
            if (woDate.compareTo(maxEndDate) <= 0) {
                expectedDates.add(woDate);
            }
        }

        System.out.println("Verify 'append' only creates from present to future");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(expectedDates.size(), appendedWorkOrders.size());
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(appendedWorkOrders.get(i).estimatedStartDate, expectedDates.get(i));
        }

        printBlank();
        System.out.println("Verify 'replace' only creates from present to future (same as append)");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }
        assertEquals(expectedDates.size(), replacedWorkOrders.size());
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(replacedWorkOrders.get(i).estimatedStartDate, expectedDates.get(i));
        }
    }

    @Test
    public void monthly_startInPast_extendsIntoFuture_hasWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate startLocalDate = DateUtil.truncateToday().minusDays(70);
        // Dial back from end of month because "expectedDates" array created for test purposes does not handle it well
        // NOTE---other tests handle 'end of month' type logic
        if (startLocalDate.getDayOfMonth() > 28) {
            for (int i = 0; i < 4; i++) {
                startLocalDate = startLocalDate.minusDays(1);
            }
        }
        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);

        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(DateUtil.truncateToday().plusYears(2));
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);

        Date wo1date = DateUtil.dateFromLocalDate(startLocalDate);
        Date wo2date = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(1));
        Date wo3date = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(2));
        Date wo4date = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(3));
        Date wo5date = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(4));

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", wo1date);
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", wo2date);
        WorkOrder wo3 = buildWorkOrder("5f5fe9763b4a70a6f4f32811", wo3date);
        WorkOrder wo4 = buildWorkOrder("5f5fe7879f8bff1836e1b4b4", wo4date);
        WorkOrder wo5 = buildWorkOrder("5f5fea241e03f0844558d98f", wo5date);

        buildExistingWorkOrderList(wo1, wo2, wo3, wo4, wo5);

        printScheduleSummary();

        List<Date> expectedDatesForAppend = new ArrayList<>();
        LocalDate woLocalDate = startLocalDate.plusMonths(4);
        Date woDate = DateUtil.dateFromLocalDate(woLocalDate);

        while (woDate.compareTo(maxEndDate) <= 0) {
            woLocalDate = woLocalDate.plusMonths(1);
            woDate = DateUtil.dateFromLocalDate(woLocalDate);
            if (woDate.compareTo(maxEndDate) <= 0) {
                expectedDatesForAppend.add(woDate);
            }
        }

        System.out.println("Verify 'append' only creates from present to future");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(expectedDatesForAppend.size(), appendedWorkOrders.size());
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(appendedWorkOrders.get(i).estimatedStartDate, expectedDatesForAppend.get(i));
        }

        printBlank();
        System.out.println("Verify 'replace' only replaces existing new ones, and creates into future");

        List<Date> expectedDatesForReplace = new ArrayList<>();
        LocalDate woLocalReplaceDate = startLocalDate.plusMonths(2);
        Date woReplaceDate = DateUtil.dateFromLocalDate(woLocalReplaceDate);

        while (woReplaceDate.compareTo(maxEndDate) <= 0) {
            woLocalReplaceDate = woLocalReplaceDate.plusMonths(1);
            woReplaceDate = DateUtil.dateFromLocalDate(woLocalReplaceDate);
            if (woReplaceDate.compareTo(maxEndDate) <= 0) {
                expectedDatesForReplace.add(woReplaceDate);
            }
        }

        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(expectedDatesForReplace.size(), replacedWorkOrders.size());
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(replacedWorkOrders.get(i).estimatedStartDate, expectedDatesForReplace.get(i));
        }
    }

    @Test
    public void monthly_startInPast_hasEndDate_hasWorkOrders() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate startLocalDate = DateUtil.truncateToday().minusDays(170);
        // Dial back from end of month because "expectedDates" array created for test purposes does not handle it well
        // NOTE---other tests handle 'end of month' type logic
        if (startLocalDate.getDayOfMonth() > 28) {
            for (int i = 0; i < 4; i++) {
                startLocalDate = startLocalDate.minusDays(1);
            }
        }

        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);
        schedule.endDate = DateUtil.dateFromLocalDate(startLocalDate.plusYears(1));

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", DateUtil.dateFromLocalDate(startLocalDate));
        WorkOrder wo2 = buildWorkOrder("5eb5bf9818f4df89b1624495", DateUtil.dateFromLocalDate(startLocalDate.plusMonths(1)));
        WorkOrder wo3 = buildWorkOrder("5eb5ba82831ad27e1e3d85af", DateUtil.dateFromLocalDate(startLocalDate.plusMonths(3)));
        buildExistingWorkOrderList(wo1, wo2, wo3);

        printScheduleSummary();

        List<Date> expectedDates = new ArrayList<>();
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(6)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(7)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(8)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(9)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(10)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(11)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(12)));

        System.out.println("Verify 'append' only creates from present to future");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(7, appendedWorkOrders.size());
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(appendedWorkOrders.get(i).estimatedStartDate, expectedDates.get(i));
        }

        printBlank();
        System.out.println("Verify 'replace' only creates from present to future (same as append)");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(7, replacedWorkOrders.size());
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(replacedWorkOrders.get(i).estimatedStartDate, expectedDates.get(i));
        }
    }

    @Test
    public void fourMonths_startsinPast_extendsToFuture_hasWorkOrders() {
        schedule.recurrence.recurEvery = 4;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate startLocalDate = DateUtil.truncateToday().minusDays(150);
        // Dial back from end of month because "expectedDates" array created for test purposes does not handle it well
        // NOTE---other tests handle 'end of month' type logic
        if (startLocalDate.getDayOfMonth() > 28) {
            for (int i = 0; i < 4; i++) {
                startLocalDate = startLocalDate.minusDays(1);
            }
        }

        LocalDate endLocalDate = startLocalDate.plusYears(2);

        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);
        schedule.endDate = DateUtil.dateFromLocalDate(endLocalDate);

        Date wo1date = DateUtil.dateFromLocalDate(startLocalDate);
        Date wo2date = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(4));
        Date wo3date = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(8));
        Date wo4date = DateUtil.dateFromLocalDate(startLocalDate.plusMonths(12));

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", wo1date);
        WorkOrder wo2 = buildWorkOrder("5f5fe7452a1094eb54438fbb", wo2date);
        WorkOrder wo3 = buildWorkOrder("5f5fe7879f8bff1836e1b4b4", wo3date);
        WorkOrder wo4 = buildWorkOrder("5f5fe89adea27f1452e5a6d5", wo4date);
        buildExistingWorkOrderList(wo1, wo2, wo3, wo4);

        printScheduleSummary();

        System.out.println("Verify 'append' does not replace existing future WorkOrders, just creates new ones");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDatesForAppend = new ArrayList<>();
        expectedDatesForAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(16)));
        expectedDatesForAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(20)));
        expectedDatesForAppend.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(24)));

        assertEquals(3, appendedWorkOrders.size());
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(appendedWorkOrders.get(i).estimatedStartDate, expectedDatesForAppend.get(i));
        }

        printBlank();
        System.out.println("Verify 'replace' does replace existing future WorkOrders and create new ones");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForReplace();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        List<Date> expectedDatesForReplace = new ArrayList<>();
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(8)));
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(12)));
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(16)));
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(20)));
        expectedDatesForReplace.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(24)));

        assertEquals(5, replacedWorkOrders.size());
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(replacedWorkOrders.get(i).estimatedStartDate, expectedDatesForReplace.get(i));
        }
    }

    @Test
    public void threeMonths_startsInPast_extendsIntoFuture() {
        schedule.recurrence.recurEvery = 3;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate startLocalDate = DateUtil.truncateToday().minusDays(100);
        // Dial back from end of month because "expectedDates" array created for test purposes does not handle it well
        // NOTE---other tests handle 'end of month' type logic
        if (startLocalDate.getDayOfMonth() > 28) {
            for (int i = 0; i < 4; i++) {
                startLocalDate = startLocalDate.minusDays(1);
            }
        }

        LocalDate endLocalDate = startLocalDate.plusYears(2);

        schedule.startDate = DateUtil.dateFromLocalDate(startLocalDate);
        schedule.endDate = DateUtil.dateFromLocalDate(endLocalDate);

        printScheduleSummary();

        System.out.println("Verify 'append' only generates into the future");
        List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : appendedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        // Need to verify it does not create additional WOs in the past, only the present/future
        List<Date> expectedDates = new ArrayList<>();
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(6)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(9)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(12)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(15)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(18)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(21)));
        expectedDates.add(DateUtil.dateFromLocalDate(startLocalDate.plusMonths(24)));

        assertEquals(7, appendedWorkOrders.size());
        for (int i = 0; i < appendedWorkOrders.size(); i++) {
            assertEquals(appendedWorkOrders.get(i).estimatedStartDate, expectedDates.get(i));
        }

        printBlank();
        System.out.println("Verify 'replace' only generates into the future (same as append)");
        List<WorkOrder> replacedWorkOrders = generateWorkOrdersForAppend();
        for (WorkOrder workOrder : replacedWorkOrders) {
            System.out.println(workOrder.estimatedStartDate);
        }

        assertEquals(7, replacedWorkOrders.size());
        for (int i = 0; i < replacedWorkOrders.size(); i++) {
            assertEquals(replacedWorkOrders.get(i).estimatedStartDate, expectedDates.get(i));
        }
    }

    @Test
    public void monthly_startsInPast_workOrderDatesDontMatch() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate scheduleStartLocalDate = DateUtil.truncateToday().minusMonths(3);
        Date scheduleStartDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate);

        LocalDate wo1localDate = scheduleStartLocalDate.plusDays(10);
        Date wo1date = DateUtil.dateFromLocalDate(wo1localDate);

        LocalDate wo2localDate = wo1localDate.plusMonths(1);
        Date wo2date = DateUtil.dateFromLocalDate(wo2localDate);

        schedule.startDate = scheduleStartDate;

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", wo1date);
        WorkOrder wo2 = buildWorkOrder("5f5fe7452a1094eb54438fbb", wo2date);

        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Day of month does not agree....append should throw ApplicationException");
        printBlank();

        boolean exceptionThrown = false;
        try {
            List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        } catch (ApplicationException e) {
            exceptionThrown = true;
            System.out.println("Exception thrown: " + e.getMessage());
        }

        assertTrue(exceptionThrown);
    }

    @Test
    public void monthly_startsToday_woDatesDontMatch() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate scheduleStartLocalDate = DateUtil.truncateToday();
        Date scheduleStartDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate);

        LocalDate wo1localDate = scheduleStartLocalDate.plusDays(1);
        Date wo1date = DateUtil.dateFromLocalDate(wo1localDate);

        LocalDate wo2localDate = wo1localDate.plusMonths(1);
        Date wo2date = DateUtil.dateFromLocalDate(wo2localDate);

        schedule.startDate = scheduleStartDate;

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", wo1date);
        WorkOrder wo2 = buildWorkOrder("5f5fe7452a1094eb54438fbb", wo2date);

        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Day of month does not agree....append should throw ApplicationException");
        printBlank();

        boolean exceptionThrown = false;
        try {
            List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        } catch (ApplicationException e) {
            exceptionThrown = true;
            System.out.println("Exception thrown: " + e.getMessage());
        }

        assertTrue(exceptionThrown);
    }

    @Test
    public void monthly_startsFuture_woDatesDontMatch() {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate scheduleStartLocalDate = DateUtil.truncateToday().plusMonths(1);
        Date scheduleStartDate = DateUtil.dateFromLocalDate(scheduleStartLocalDate);

        LocalDate wo1localDate = scheduleStartLocalDate.plusDays(1);
        Date wo1date = DateUtil.dateFromLocalDate(wo1localDate);

        LocalDate wo2localDate = wo1localDate.plusMonths(1);
        Date wo2date = DateUtil.dateFromLocalDate(wo2localDate);

        schedule.startDate = scheduleStartDate;

        WorkOrder wo1 = buildWorkOrder("5eb5bf7ee1753e0b5ce77b2d", wo1date);
        WorkOrder wo2 = buildWorkOrder("5f5fe7452a1094eb54438fbb", wo2date);
        buildExistingWorkOrderList(wo1, wo2);

        printScheduleSummary();

        System.out.println("Day of month does not agree....append should throw ApplicationException");
        printBlank();

        boolean exceptionThrown = false;
        try {
            List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        } catch (ApplicationException e) {
            exceptionThrown = true;
            System.out.println("Exception thrown: " + e.getMessage());
        }

        assertTrue(exceptionThrown);
    }

    @Test
    public void monthly_future_woDatesDontMatch_Eom1() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        LocalDate currentLocalDate = DateUtil.truncateToday();
        Date currentDate = DateUtil.dateFromLocalDate(currentLocalDate);

        int workOrderYear = currentLocalDate.getYear();
        if (currentLocalDate.getMonthValue() > 10) {
            workOrderYear++;
        }

        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse(
                "OCT-31-" + workOrderYear + " 00:00:00.000");
        LocalDate scheduleStartLocalDate = DateUtil.localDateFromDate(schedule.startDate);


        WorkOrder wo = buildWorkOrder("5f60d43645b7258ea51823b9", DateUtil.dateFromLocalDate(scheduleStartLocalDate.plusMonths(4)));
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        System.out.println(
                "Day of month does not match but this is due to Feburary being the month, so exception should NOT be thrown");
        printBlank();

        boolean exceptionThrown = false;
        try {
            List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        } catch (ApplicationException e) {
            exceptionThrown = true;
            System.out.println("Exception thrown: " + e.getMessage());
        }
        assertFalse(exceptionThrown);
    }

    @Test
    public void monthly_future_woDatesDontMatch_Eom2() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-2028 00:00:00.000");
        LocalDate scheduleStartLocalDate = DateUtil.localDateFromDate(schedule.startDate);

        WorkOrder wo = buildWorkOrder("5f60d43645b7258ea51823b9", DateUtil.dateFromLocalDate(scheduleStartLocalDate.plusMonths(12)));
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
            System.out.println("Exception thrown: " + e.getMessage());
        }
        assertFalse(exceptionThrown);
    }

    @Test
    public void monthly_past_woDatesDontMatch_Eom() throws ParseException {
        schedule.recurrence.recurEvery = 1;
        schedule.recurrence.recurrenceType = ERecurrenceType.MONTHLY;

        schedule.startDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse("FEB-29-1968 00:00:00.000");
        LocalDate scheduleStartLocalDate = DateUtil.localDateFromDate(schedule.startDate);

        LocalDate currentLocalDate = DateUtil.truncateToday();
        int workOrderYear = currentLocalDate.getYear();
        if (currentLocalDate.getMonthValue() > 2) {
            workOrderYear++;
        }
        int woDayOfMonth = 28;
        if (DateUtil.isLeapYear(workOrderYear)) {
            woDayOfMonth = 29;
        }

        Date workOrderDate = EDateTimeFormat.STRING_FORMAT_WITH_MILLISECONDS.parse(
                "FEB-" + woDayOfMonth + "-" + workOrderYear + " 00:00:00.000");

        WorkOrder wo = buildWorkOrder("5f60d43645b7258ea51823b9", workOrderDate);
        buildExistingWorkOrderList(wo);

        printScheduleSummary();

        System.out.println(
                "Day of month might not agree but this is due to Feburary being the month, so exception should NOT be thrown");
        printBlank();

        boolean exceptionThrown = false;
        try {
            List<WorkOrder> appendedWorkOrders = generateWorkOrdersForAppend();
        } catch (ApplicationException e) {
            exceptionThrown = true;
            System.out.println("Exception thrown: " + e.getMessage());
        }
        assertFalse(exceptionThrown);
    }

}
