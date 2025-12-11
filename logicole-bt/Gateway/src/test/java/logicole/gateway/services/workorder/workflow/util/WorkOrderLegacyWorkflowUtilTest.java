package logicole.gateway.services.workorder.workflow.util;

import logicole.common.datamodels.workorder.LegacyWorkRequestStatusHistory;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.util.EDateTimeFormat;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static junit.framework.TestCase.assertEquals;
import static junit.framework.TestCase.assertNotNull;
import static org.jgroups.util.Util.assertTrue;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.doCallRealMethod;

@RunWith(MockitoJUnitRunner.class)
public class WorkOrderLegacyWorkflowUtilTest {

    @Spy
    @InjectMocks
    private WorkOrderLegacyWorkflowUtil spy;

    private WorkOrder workOrder;

    @Before
    public void setup() {
        workOrder = new WorkOrder();
        workOrder.setId("60f194cedd3d943f6968543c");
    }

    private LegacyWorkRequestStatusHistory generateStatusHistory(Date userChangedDate,
                                                                 String legacyStatus,
                                                                 Integer statusHistorySerial,
                                                                 boolean isCurrentStatus) {
        LegacyWorkRequestStatusHistory history = new LegacyWorkRequestStatusHistory();

        if (userChangedDate != null) {
            history.userChangedDateUTC = userChangedDate;
            history.userChangedDate = userChangedDate.toString();
            history.systemChangedDateUTC = userChangedDate;
            history.systemChangedDate = userChangedDate.toString();
        }

        history.statusName = legacyStatus;
        history.statusHistorySerial = statusHistorySerial;
        history.isCurrentStatus = isCurrentStatus;
        return history;
    }

    @Test
    public void workRequestWasCancelled_test1() throws ParseException {
        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_CANCELLED,
                2,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_COR_ACCEPTANCE,
                3,
                false);

        LegacyWorkRequestStatusHistory history4 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_CLOSED,
                4,
                false);

        List<LegacyWorkRequestStatusHistory> historiesList1 = Arrays.asList(history1, history2, history3, history4);
        List<LegacyWorkRequestStatusHistory> historiesList2 = Arrays.asList(history1, history2, history4);
        List<LegacyWorkRequestStatusHistory> historiesList3 = Arrays.asList(history1, history4);

        assertTrue(spy.workRequestWasCancelled(historiesList1, 4));
        assertTrue(spy.workRequestWasCancelled(historiesList2, 4));
        assertFalse(spy.workRequestWasCancelled(historiesList3, 4));
        assertFalse(spy.workRequestWasCancelled(historiesList1, 1));
    }

    @Test
    public void workRequestWasCancelled_test2() throws ParseException {
        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_CANCELLED,
                2,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_REWORK,
                3,
                false);

        LegacyWorkRequestStatusHistory history4 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_CLOSED,
                4,
                false);

        List<LegacyWorkRequestStatusHistory> historiesList1 = Arrays.asList(history1, history2, history3, history4);

        assertTrue(spy.workRequestWasCancelled(historiesList1, 2));

        assertFalse(spy.workRequestWasCancelled(historiesList1, 1));
        assertFalse(spy.workRequestWasCancelled(historiesList1, 3));
        assertFalse(spy.workRequestWasCancelled(historiesList1, 4));
    }

    @Test
    public void summarizeHistories_closedWR_goodLegacyHistory_test() throws ParseException {
        workOrder.dmlssWorkRequestState = WorkOrderLegacyWorkflowUtil.LEGACY_WR_STATE_CLOSED;

        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                2,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-3-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                3,
                false);

        LegacyWorkRequestStatusHistory history4 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                4,
                false);

        LegacyWorkRequestStatusHistory history5 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-05-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QA,
                5,
                false);

        LegacyWorkRequestStatusHistory history6 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-6-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QA_FAILED,
                6,
                false);

        LegacyWorkRequestStatusHistory history7 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-7-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_REWORK,
                7,
                false);

        LegacyWorkRequestStatusHistory history8 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-8-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                8,
                false);

        LegacyWorkRequestStatusHistory history9 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-9-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                9,
                false);

        LegacyWorkRequestStatusHistory history10 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-10-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                10,
                false);

        LegacyWorkRequestStatusHistory history11 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-11-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QA,
                11,
                false);

        LegacyWorkRequestStatusHistory history12 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-12-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QA_PASSED,
                12,
                false);

        LegacyWorkRequestStatusHistory history13 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-13-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_COR_ACCEPTANCE,
                13,
                false);

        LegacyWorkRequestStatusHistory history14 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-14-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_CLOSED,
                14,
                false);

        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(
                history1, history2, history3, history4, history5, history6, history7, history8,
                history9, history10, history11, history12, history13, history14);

        doCallRealMethod().when(spy).validateAndSummarizeHistories(workOrder);

        boolean exceptionThrown = false;
        WorkOrderLegacyWorkflowUtil.HistorySummary historySummary = null;
        try {
            historySummary = spy.validateAndSummarizeHistories(workOrder);
        } catch (Exception e) {
            exceptionThrown = true;
        }

        assertFalse(exceptionThrown);
        assertFalse(historySummary.isDummyWorkflowNeeded());
        assertEquals(14, historySummary.getValidatedHistories().size());
        assertEquals(history14.statusName, historySummary.getLastValidStatus());
        assertEquals(history14.statusHistorySerial, historySummary.getLastValidSerial());
    }

    @Test
    public void summarizeHistories_closedWR_badHistories_test() throws ParseException {
        workOrder.dmlssWorkRequestState = WorkOrderLegacyWorkflowUtil.LEGACY_WR_STATE_CLOSED;

        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                2,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                3,
                false);

        LegacyWorkRequestStatusHistory history4 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                4,
                false);

        LegacyWorkRequestStatusHistory history5 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-05-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QA,
                5,
                false);

        LegacyWorkRequestStatusHistory history6 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-6-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QA_FAILED,
                6,
                false);

        LegacyWorkRequestStatusHistory history7 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-7-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_REWORK,
                7,
                false);

        LegacyWorkRequestStatusHistory history8 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-8-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                8,
                false);

        LegacyWorkRequestStatusHistory history9 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-9-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                9,
                false);

        LegacyWorkRequestStatusHistory history10 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-10-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                10,
                false);

        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(
                history1, history2, history3, history4, history5, history6, history7, history8,
                history9, history10);

        doCallRealMethod().when(spy).validateAndSummarizeHistories(workOrder);

        WorkOrderLegacyWorkflowUtil.HistorySummary historySummary = null;
        boolean exceptionThrown = false;
        try {
            historySummary = spy.validateAndSummarizeHistories(workOrder);
        } catch (Exception e) {
            exceptionThrown = true;
        }
        assertFalse(exceptionThrown);
        assertNotNull(historySummary);
        assertNotNull(historySummary.getWorkOrderId());
        assertTrue(historySummary.isDummyWorkflowNeeded());
        assertEquals(history10.statusName, historySummary.getLastValidStatus());
        assertEquals(history10.statusHistorySerial, historySummary.getLastValidSerial());
    }

    @Test
    public void summarizeHistories_zeroValidHistories_test1() throws ParseException {
        workOrder.dmlssWorkRequestState = WorkOrderLegacyWorkflowUtil.LEGACY_WR_STATE_CLOSED;

        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                "OATMEAL",
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                "GRITS",
                2,
                true);

        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(
                history1, history2);

        doCallRealMethod().when(spy).validateAndSummarizeHistories(workOrder);

        WorkOrderLegacyWorkflowUtil.HistorySummary historySummary = spy.validateAndSummarizeHistories(workOrder);
        assertNotNull(historySummary);
        assertNotNull(historySummary.getWorkOrderId());
        assertTrue(historySummary.isDummyWorkflowNeeded());
        assertNull(historySummary.getLastValidStatus());
        assertNull(historySummary.getLastValidSerial());
        assertTrue(historySummary.isDummyWorkflowNeeded());
        assertTrue(historySummary.isClosed());
    }

    @Test
    public void summarizeHistories_zeroValidHistories_test2() throws ParseException {
        workOrder.dmlssWorkRequestState = WorkOrderLegacyWorkflowUtil.LEGACY_WR_STATE_OPEN;

        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                "OATMEAL",
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                "GRITS",
                2,
                true);

        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(
                history1, history2);

        doCallRealMethod().when(spy).validateAndSummarizeHistories(workOrder);

        WorkOrderLegacyWorkflowUtil.HistorySummary historySummary = spy.validateAndSummarizeHistories(workOrder);
        assertNotNull(historySummary);
        assertNotNull(historySummary.getWorkOrderId());
        assertTrue(historySummary.isDummyWorkflowNeeded());
        assertNull(historySummary.getLastValidStatus());
        assertNull(historySummary.getLastValidSerial());
        assertTrue(historySummary.isDummyWorkflowNeeded());
        assertFalse(historySummary.isClosed());
    }

    @Test
    public void summarizeHistories_openWR_overallGoodButWithSiteManaged_test() throws ParseException {
        workOrder.dmlssWorkRequestState = WorkOrderLegacyWorkflowUtil.LEGACY_WR_STATE_OPEN;

        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                2,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                3,
                false);

        LegacyWorkRequestStatusHistory history4 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                4,
                false);

        LegacyWorkRequestStatusHistory history5 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                "SITE_MANAGED_STATUS",
                5,
                false);

        LegacyWorkRequestStatusHistory history6 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-05-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QA,
                6,
                false);

        LegacyWorkRequestStatusHistory history7 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-6-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QA_FAILED,
                7,
                false);

        LegacyWorkRequestStatusHistory history8 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-7-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_REWORK,
                8,
                false);

        LegacyWorkRequestStatusHistory history9 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-8-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                9,
                false);

        LegacyWorkRequestStatusHistory history10 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-9-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                10,
                false);

        LegacyWorkRequestStatusHistory history11 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-10-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                11,
                false);

        LegacyWorkRequestStatusHistory history12 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-11-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QA,
                12,
                false);

        LegacyWorkRequestStatusHistory history13 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-12-2019 00:00:00"),
                "SITE MANAGED AGAIN (GET WITH THE PROGRAM DUDE)",
                13,
                false);

        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(
                history1, history2, history3, history4, history5, history6, history7, history8,
                history9, history10, history11, history12, history13);

        doCallRealMethod().when(spy).validateAndSummarizeHistories(workOrder);

        WorkOrderLegacyWorkflowUtil.HistorySummary historySummary = null;
        boolean exceptionThrown = false;
        try {
            historySummary = spy.validateAndSummarizeHistories(workOrder);
        } catch (Exception e) {
            exceptionThrown = true;
        }

        assertFalse(exceptionThrown);
        assertFalse(historySummary.isDummyWorkflowNeeded());
        assertEquals(11, historySummary.getValidatedHistories().size());
        assertEquals(history12.statusName, historySummary.getLastValidStatus());
        assertEquals(history12.statusHistorySerial, historySummary.getLastValidSerial());
    }

    @Test
    public void summarizeHistories_openWR_startsWithBadStatus_test() throws ParseException {
        workOrder.dmlssWorkRequestState = WorkOrderLegacyWorkflowUtil.LEGACY_WR_STATE_OPEN;

        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                "EAT YOUR DAMN OATMEAL",
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                2,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                3,
                false);

        LegacyWorkRequestStatusHistory history4 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                4,
                false);

        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(
                history1, history2, history3, history4);

        doCallRealMethod().when(spy).validateAndSummarizeHistories(workOrder);

        WorkOrderLegacyWorkflowUtil.HistorySummary historySummary = null;
        boolean exceptionThrown = false;
        try {
            historySummary = spy.validateAndSummarizeHistories(workOrder);
        } catch (Exception e) {
            exceptionThrown = true;
        }

        assertFalse(exceptionThrown);
        assertFalse(historySummary.isDummyWorkflowNeeded());
        assertEquals(3, historySummary.getValidatedHistories().size());
        assertEquals(history4.statusName, historySummary.getLastValidStatus());
        assertEquals(history4.statusHistorySerial, historySummary.getLastValidSerial());
    }

    @Test
    public void summarizeHistories_openWR_historiesOutOfOrder_test() throws ParseException {
        workOrder.dmlssWorkRequestState = WorkOrderLegacyWorkflowUtil.LEGACY_WR_STATE_OPEN;

        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                2,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-03-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                3,
                false);

        LegacyWorkRequestStatusHistory history4_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                4,
                false);

        LegacyWorkRequestStatusHistory history5_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-05-2019 00:00:00"),
                "SITE_MANAGED_STATUS",
                5,
                false);

        LegacyWorkRequestStatusHistory history6 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-06-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                6,
                false);

        LegacyWorkRequestStatusHistory history7_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-07-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                7,
                false);

        LegacyWorkRequestStatusHistory history8_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-08-2019 00:00:00"),
                "SITE MANAGED AGAIN (WHAT HAVE YOU BEEN SMOKING?)",
                8,
                false);

        LegacyWorkRequestStatusHistory history9_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-09-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QA_PASSED,
                9,
                false);

        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(
                history1, history2, history3, history4_bad, history5_bad, history6, history7_bad, history8_bad, history9_bad);

        doCallRealMethod().when(spy).validateAndSummarizeHistories(workOrder);

        WorkOrderLegacyWorkflowUtil.HistorySummary historySummary = null;
        boolean exceptionThrown = false;
        try {
            historySummary = spy.validateAndSummarizeHistories(workOrder);
        } catch (Exception e) {
            exceptionThrown = true;
        }

        assertFalse(exceptionThrown);
        assertFalse(historySummary.isDummyWorkflowNeeded());
        assertEquals(4, historySummary.getValidatedHistories().size());
        assertEquals(history6.statusName, historySummary.getLastValidStatus());
        assertEquals(history6.statusHistorySerial, historySummary.getLastValidSerial());
    }

    @Test
    public void sortLegacyWorkflowHistories_test() throws ParseException {
        LegacyWorkRequestStatusHistory history0 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-13-2019 00:00:00"),
                "Should be in position 3 after sorting",
                100,
                false);

        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                "Should be in position 0 after sorting",
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-05-2019 00:00:00"),
                "Should be in position 2 after sorting",
                33,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-31-2019 00:00:00"),
                "Should be in position 1 after sorting",
                2,
                false);

        LegacyWorkRequestStatusHistory history4 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                "Should be in position 5 after sorting",
                5,
                true);

        LegacyWorkRequestStatusHistory history5 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                "Should be in position 4 after sorting",
                9999,
                false);

        List<LegacyWorkRequestStatusHistory> histories
                = Arrays.asList(history0, history1, history2, history3, history4, history5);

        doCallRealMethod().when(spy).sortLegacyWorkflowHistories(histories);

        spy.sortLegacyWorkflowHistories(histories);

        LegacyWorkRequestStatusHistory history0sorted = histories.get(0);
        LegacyWorkRequestStatusHistory history1sorted = histories.get(1);
        LegacyWorkRequestStatusHistory history2sorted = histories.get(2);
        LegacyWorkRequestStatusHistory history3sorted = histories.get(3);
        LegacyWorkRequestStatusHistory history4sorted = histories.get(4);
        LegacyWorkRequestStatusHistory history5sorted = histories.get(5);

        assertEquals(history0sorted.statusName, "Should be in position 0 after sorting");
        assertEquals(history1sorted.statusName, "Should be in position 1 after sorting");
        assertEquals(history2sorted.statusName, "Should be in position 2 after sorting");
        assertEquals(history3sorted.statusName, "Should be in position 3 after sorting");
        assertEquals(history4sorted.statusName, "Should be in position 4 after sorting");
        assertEquals(history5sorted.statusName, "Should be in position 5 after sorting");
    }

    @Test
    public void previousStatusEquals_test() throws ParseException {
        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                2,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                3,
                false);

        LegacyWorkRequestStatusHistory history4 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                4,
                false);

        LegacyWorkRequestStatusHistory history5 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                "SITE_MANAGED_STATUS",
                5,
                false);

        List<LegacyWorkRequestStatusHistory> histories
                = Arrays.asList(history1, history2, history3, history4, history5);

        assertFalse(spy.previousStatusEquals(WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN, histories, 1));

        assertTrue(spy.previousStatusEquals(WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN, histories, 2));
        assertTrue(spy.previousStatusEquals(WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED, histories, 3));
        assertTrue(spy.previousStatusEquals(WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC, histories, 4));
        assertTrue(spy.previousStatusEquals(WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED, histories, 5));

        assertFalse(spy.previousStatusEquals("SITE_MANAGED_STATUS", histories, 6));
    }

    @Test
    public void validateLegacyHistoryFound_test() throws ParseException {
        // Initially, create a couple status histories to work with
        LegacyWorkRequestStatusHistory historyCentrallyManaged = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                1,
                false);

        LegacyWorkRequestStatusHistory historySiteManaged = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                "SITE MANAGED",
                1,
                false);

        // First, try with no legacy status histories array
        assertFalse(spy.workOrderContainsAtLeastOneValidStatus(workOrder));

        // Second, try with empty legacy status histories array
        workOrder.legacyWorkRequestStatusHistory = new ArrayList<>();
        assertFalse(spy.workOrderContainsAtLeastOneValidStatus(workOrder));

        // Third, try with only local statuses
        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(historySiteManaged);
        assertFalse(spy.workOrderContainsAtLeastOneValidStatus(workOrder));

        // Fourth, only valid centrally-managed statuses (should not throw exception)
        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(historyCentrallyManaged);
        assertTrue(spy.workOrderContainsAtLeastOneValidStatus(workOrder));

        // Fifth, try with both centrally-managed and site-managed (should not throw exception)
        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(historySiteManaged, historyCentrallyManaged);
        assertTrue(spy.workOrderContainsAtLeastOneValidStatus(workOrder));
    }

    @Test
    public void legacyQcAndQcHaveOccurred_test() throws ParseException {
        // Initially, create status histories to work with
        LegacyWorkRequestStatusHistory historyOpen = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                0,
                false);

        LegacyWorkRequestStatusHistory historyCompleted = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                1,
                false);

        LegacyWorkRequestStatusHistory historyQcFailed = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_FAILED,
                2,
                false);

        LegacyWorkRequestStatusHistory historyQcPassed = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-03-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                3,
                false);

        LegacyWorkRequestStatusHistory historyQaPassed = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QA_PASSED,
                4,
                false);

        LegacyWorkRequestStatusHistory historyAwatingCorAcceptance = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_COR_ACCEPTANCE,
                5,
                false);

        LegacyWorkRequestStatusHistory historyRework = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-06-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_REWORK,
                6,
                false);

        LegacyWorkRequestStatusHistory historyOpenAfterRework = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-07-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                7,
                false);

        LegacyWorkRequestStatusHistory historyCompletedAfterRework = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-07-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                8,
                false);

        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(
                historyOpen, historyCompleted,
                historyQcFailed, historyQcPassed,
                historyQaPassed,
                historyAwatingCorAcceptance,
                historyRework, historyOpenAfterRework, historyCompletedAfterRework);


        // Check if QC has occurred at each step of the way
        assertFalse(spy.legacyQualityControlHasOccurred(workOrder.legacyWorkRequestStatusHistory, 0));
        assertFalse(spy.legacyQualityControlHasOccurred(workOrder.legacyWorkRequestStatusHistory, 1));

        assertTrue(spy.legacyQualityControlHasOccurred(workOrder.legacyWorkRequestStatusHistory, 2));
        assertTrue(spy.legacyQualityControlHasOccurred(workOrder.legacyWorkRequestStatusHistory, 3));
        assertTrue(spy.legacyQualityControlHasOccurred(workOrder.legacyWorkRequestStatusHistory, 4));
        assertTrue(spy.legacyQualityControlHasOccurred(workOrder.legacyWorkRequestStatusHistory, 5));

        assertFalse(spy.legacyQualityControlHasOccurred(workOrder.legacyWorkRequestStatusHistory, 6));
        assertFalse(spy.legacyQualityControlHasOccurred(workOrder.legacyWorkRequestStatusHistory, 7));
        assertFalse(spy.legacyQualityControlHasOccurred(workOrder.legacyWorkRequestStatusHistory, 8));

        // Check if QA has occurred at each step of the way
        assertFalse(spy.legacyQualityAssuranceHasOccurred(workOrder.legacyWorkRequestStatusHistory, 0));
        assertFalse(spy.legacyQualityAssuranceHasOccurred(workOrder.legacyWorkRequestStatusHistory, 1));
        assertFalse(spy.legacyQualityAssuranceHasOccurred(workOrder.legacyWorkRequestStatusHistory, 2));
        assertFalse(spy.legacyQualityAssuranceHasOccurred(workOrder.legacyWorkRequestStatusHistory, 3));

        assertTrue(spy.legacyQualityAssuranceHasOccurred(workOrder.legacyWorkRequestStatusHistory, 4));
        assertTrue(spy.legacyQualityAssuranceHasOccurred(workOrder.legacyWorkRequestStatusHistory, 5));

        assertFalse(spy.legacyQualityAssuranceHasOccurred(workOrder.legacyWorkRequestStatusHistory, 6));
        assertFalse(spy.legacyQualityAssuranceHasOccurred(workOrder.legacyWorkRequestStatusHistory, 7));
        assertFalse(spy.legacyQualityAssuranceHasOccurred(workOrder.legacyWorkRequestStatusHistory, 8));
    }

    @Test
    public void summarizeHistories_closedWR_overallGoodHistoriesWithSomeBad_test() throws ParseException {
        // Includes out-of-orders statuses in-between (should get skipped from final list)
        workOrder.dmlssWorkRequestState = WorkOrderLegacyWorkflowUtil.LEGACY_WR_STATE_CLOSED;

        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                1,
                false);

        LegacyWorkRequestStatusHistory history2_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QA,
                2,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                3,
                false);

        LegacyWorkRequestStatusHistory history4_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-04-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                4,
                false);

        LegacyWorkRequestStatusHistory history5_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-05-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                5,
                false);

        LegacyWorkRequestStatusHistory history6_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-06-2019 00:00:00"),
                "BOGUS_SITE_MANAGED_VALUE",
                6,
                false);

        LegacyWorkRequestStatusHistory history7 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-7-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                7,
                false);

        LegacyWorkRequestStatusHistory history8 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-08-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                8,
                false);

        LegacyWorkRequestStatusHistory history9 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-9-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QA,
                9,
                false);

        LegacyWorkRequestStatusHistory history10 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-10-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QA_FAILED,
                10,
                false);

        LegacyWorkRequestStatusHistory history11 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-11-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_REWORK,
                11,
                false);

        LegacyWorkRequestStatusHistory history12 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-12-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                12,
                false);

        LegacyWorkRequestStatusHistory history13 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-13-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                13,
                false);

        LegacyWorkRequestStatusHistory history14 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-14-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QC_PASSED,
                14,
                false);

        LegacyWorkRequestStatusHistory history15 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-15-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QA,
                15,
                false);

        LegacyWorkRequestStatusHistory history16 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-16-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_QA_PASSED,
                16,
                false);

        LegacyWorkRequestStatusHistory history17 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-17-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_COR_ACCEPTANCE,
                17,
                false);

        LegacyWorkRequestStatusHistory history18_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-18-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                18,
                false);

        LegacyWorkRequestStatusHistory history19_bad = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-19-2019 00:00:00"),
                "SITE_MANAGED_OATMEAL_COOKIES_BAKING_STEP",
                19,
                false);

        LegacyWorkRequestStatusHistory history20_noDate = generateStatusHistory(
                null,
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_CLOSED,
                20,
                false);

        LegacyWorkRequestStatusHistory history21 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-21-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_CLOSED,
                21,
                false);

        LegacyWorkRequestStatusHistory history22_bad = generateStatusHistory(
                null,
                "SITE_MANAGED_OATMEAL_COOKIES_EATING_STEP",
                22,
                false);

        workOrder.legacyWorkRequestStatusHistory = Arrays.asList(
                history1, history2_bad, history3, history4_bad, history5_bad, history6_bad, history7, history8,
                history9, history10, history11, history12, history13, history14, history15, history16,
                history17, history18_bad, history19_bad, history20_noDate, history21, history22_bad);

        doCallRealMethod().when(spy).validateAndSummarizeHistories(workOrder);

        WorkOrderLegacyWorkflowUtil.HistorySummary historySummary = null;
        boolean exceptionThrown = false;
        try {
            historySummary = spy.validateAndSummarizeHistories(workOrder);
        } catch (Exception e) {
            exceptionThrown = true;
        }

        assertFalse(exceptionThrown);
        assertNotNull(historySummary);
        assertNotNull(historySummary.getWorkOrderId());
        assertFalse(historySummary.isDummyWorkflowNeeded());
        assertEquals(history21.statusName, historySummary.getLastValidStatus());
        assertEquals(history21.statusHistorySerial, historySummary.getLastValidSerial());

        List<LegacyWorkRequestStatusHistory> validatedHistories = historySummary.getValidatedHistories();
        assertEquals(14, validatedHistories.size());
    }

    @Test
    public void validateUseOfStatusCsSubmitted_test() {
        // Empty statuses
        boolean exceptionThrownForEmptyStatuses = false;
        try {
            spy.validateUseOfStatusCsSubmitted(workOrder);
        } catch (Exception e) {
            exceptionThrownForEmptyStatuses = true;
        }
        assertFalse(exceptionThrownForEmptyStatuses);

        // Statuses populated but don't contain CSS
        boolean exceptionThrownForStatusNotContainingCss = false;
        LegacyWorkRequestStatusHistory historyOpen = generateStatusHistory(new Date(),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                99,
                false);
        workOrder.legacyWorkRequestStatusHistory.add(historyOpen);
        try {
            spy.validateUseOfStatusCsSubmitted(workOrder);
        } catch (Exception e) {
            exceptionThrownForEmptyStatuses = true;
        }
        assertFalse(exceptionThrownForEmptyStatuses);

        // statuses populated and contain CSS for normal WorkOrder (BAD)
        boolean exceptionThrownForWronglyContainingCss = false;
        LegacyWorkRequestStatusHistory historyCss = generateStatusHistory(new Date(),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_CS_REQUESTED,
                100,
                false);
        workOrder.legacyWorkRequestStatusHistory.add(historyCss);
        try {
            spy.validateUseOfStatusCsSubmitted(workOrder);
        } catch (Exception e) {
            exceptionThrownForWronglyContainingCss = true;
        }
        assertTrue(exceptionThrownForWronglyContainingCss);

        // statuses populated and contains CSS for Service Request (GOOD)
        boolean exceptionThrownForGoodUseOfCss = false;
        workOrder.isServiceRequest = true;
        try {
            spy.validateUseOfStatusCsSubmitted(workOrder);
        } catch (Exception e) {
            exceptionThrownForGoodUseOfCss = true;
        }
        assertFalse(exceptionThrownForGoodUseOfCss);
    }

    @Test
    public void getPreviousStatusHistory_test() throws ParseException {
        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                1,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QA,
                2,
                false);

        LegacyWorkRequestStatusHistory history3_siteManaged = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                "EATING MY OATMEAL",
                3,
                false);

        LegacyWorkRequestStatusHistory history4_noDate = generateStatusHistory(
                null,
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                4,
                false);

        LegacyWorkRequestStatusHistory history5 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-05-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_QC,
                5,
                false);

        List<LegacyWorkRequestStatusHistory> histories = Arrays.asList(
                history1, history2, history3_siteManaged, history4_noDate, history5);

        //doCallRealMethod().when(spy).getPreviousStatusHistory(workOrder, anyInt());

        LegacyWorkRequestStatusHistory prevHistory = spy.getPreviousStatusHistory(histories, history5.statusHistorySerial);
        assertEquals(history2, prevHistory);
    }

    @Test
    public void getPreviousStatusHistory_test2() throws ParseException {
        LegacyWorkRequestStatusHistory history1 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-01-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_OPEN,
                29547,
                false);

        LegacyWorkRequestStatusHistory history2 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                30097,
                false);

        LegacyWorkRequestStatusHistory history3 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-02-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_COR_ACCEPTANCE,
                30098,
                false);

        LegacyWorkRequestStatusHistory history4 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-03-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_REWORK,
                31259,
                false);

        LegacyWorkRequestStatusHistory history5 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-05-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_COMPLETED,
                31924,
                false);

        LegacyWorkRequestStatusHistory history6 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-06-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_AWAITING_COR_ACCEPTANCE,
                31925,
                false);

        LegacyWorkRequestStatusHistory history7 = generateStatusHistory(
                EDateTimeFormat.STRING_FORMAT.parse("JAN-07-2019 00:00:00"),
                WorkOrderLegacyWorkflowUtil.LEGACY_STATUS_CLOSED,
                35250,
                false);

        List<LegacyWorkRequestStatusHistory> histories = Arrays.asList(
                history1, history2, history3, history4, history5, history6, history7);

        //doCallRealMethod().when(spy).getPreviousStatusHistory(workOrder, anyInt());

        LegacyWorkRequestStatusHistory prevHistory = spy.getPreviousStatusHistory(histories, history4.statusHistorySerial);
        assertEquals(history3, prevHistory);
    }

}
