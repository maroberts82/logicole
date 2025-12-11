package logicole.servers.communications.business.electronichealthrecords;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.DateUtil;
import logicole.servers.communications.dao.EhrRequestQueueDao;
import logicole.servers.communications.dao.EhrTaskHistoryDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class EhrRequestQueueManagerTest {
    @Mock
    private ILogger logger;
    @Mock
    private EhrRequestQueueDao ehrRequestQueueDao;
    @Mock
    private EhrTaskHistoryDao ehrTaskHistoryDao;
    @Mock
    private DateUtil dateUtil;

    @InjectMocks
    private EhrRequestQueueManager mgr;

    @Test
    public void getRequestsTest() {
        List<EhrRequestQueueRecord> recList = new ArrayList<>();
        recList.add(new EhrRequestQueueRecord());
        DateRange dateRange = new DateRange();
        dateRange.startDate = new Date();
        dateRange.endDate = new Date();
        try {
            when(ehrRequestQueueDao.getRequests(dateRange)).thenReturn(recList);
            List<EhrRequestQueueRecord> list = mgr.getRequests(dateRange);

            Assert.assertTrue(!list.isEmpty());
        } catch (Exception ex) {
            Assert.fail("ERROR: " + ex.getMessage());
        }
    }

    @Test
    public void autoPurgeOldRequestsTest() {
        Date priorDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -120);
        List<String> requestIdList = new ArrayList<>();
        requestIdList.add("111");
        when(ehrRequestQueueDao.getPriorRequestIdList(priorDate)).thenReturn(requestIdList);
        when(mgr.deleteRequest("111")).thenReturn(1L);
        when(mgr.deletePriorRequests(120)).thenReturn(1L);
        String result = mgr.autoPurgeOldRequests();
        String message = "1 EHR requests older than 120 days were deleted.";

        Assert.assertTrue(result.equalsIgnoreCase(message));
    }

    @Test
    public void getPriorStagingRequestCountTest() {
        Date priorDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -10);
        when(ehrRequestQueueDao.getPriorRequestCount(priorDate)).thenReturn(5L);
        Long result = mgr.getPriorRequestCount(10);

        Assert.assertTrue(result == 5L);
    }

    @Test
    public void deleteStagingRequestTest() {
        String requestId = "111";
        when(ehrTaskHistoryDao.deleteEntriesForRequestId(requestId)).thenReturn(5);
        when(ehrRequestQueueDao.deleteRequest(requestId)).thenReturn(1L);
        Long result = mgr.deleteRequest(requestId);

        Assert.assertTrue(result == 1);
    }

    @Test
    public void deletePriorStagingRequestsTest() {
        Date priorDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -10);
        List<String> requestIdList = new ArrayList<>();
        requestIdList.add("111");
        when(ehrRequestQueueDao.getPriorRequestIdList(priorDate)).thenReturn(requestIdList);
        when(ehrRequestQueueDao.deleteRequest("111")).thenReturn(1L);
        Long result = mgr.deletePriorRequests(10);

        Assert.assertTrue(result == 1L);
    }
}
