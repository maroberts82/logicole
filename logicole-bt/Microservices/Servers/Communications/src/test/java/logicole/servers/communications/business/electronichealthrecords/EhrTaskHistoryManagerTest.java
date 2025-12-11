package logicole.servers.communications.business.electronichealthrecords;

import static org.mockito.Mockito.when;

import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.communications.ehr.EhrTaskHistoryRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.IntrospectionUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.servers.communications.dao.EhrTaskHistoryDao;
import org.apache.commons.io.FileUtils;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class EhrTaskHistoryManagerTest {
    @Mock
    private ILogger logger;
    @Mock
    protected CurrentUserBT currentUserBt;
    @Mock
    private ConfigurationManager configurationManager;
    @Mock
    private IntrospectionUtil introspectionUtil;
    @Mock
    private EhrTaskHistoryDao ehrTaskHistoryDao;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private EhrFileManager ehrFileManager;
    @Mock
    private DateUtil dateUtil;

    @InjectMocks
    private EhrTaskHistoryManager mgr;

    @Test
    public void getTaskHistoryByCategoryTest() {
        List<EhrTaskHistoryRecord> recordList = new ArrayList<>();
        recordList.add(new EhrTaskHistoryRecord());
        DateRange dateRange = new DateRange();
        dateRange.startDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -10);
        dateRange.endDate = new Date();
        when(ehrTaskHistoryDao.searchTaskHistory(dateRange, "A", 1, 100))
            .thenReturn(recordList);
        List<EhrTaskHistoryRecord> list = mgr.searchTaskHistory(dateRange, "A", 1, 100);

        Assert.assertTrue(!list.isEmpty());
    }

    @Test
    public void getTaskHistoryByRequestIdTest() {
        List<EhrTaskHistoryRecord> recordList = new ArrayList<>();
        recordList.add(new EhrTaskHistoryRecord());
        when(ehrTaskHistoryDao.getTaskHistoryByRequestId("B", 1, 100))
            .thenReturn(recordList);
        List<EhrTaskHistoryRecord> list = mgr.getTaskHistoryByRequestId("B", 1, 100);

        Assert.assertTrue(!list.isEmpty());
    }

    @Test
    public void getTaskHistoryCategoriesTest() {
        List<String> categoryList = new ArrayList<>();
        categoryList.add("A");

        when(ehrTaskHistoryDao.getTaskHistoryCategories()).thenReturn(categoryList);
        List<String> list = mgr.getTaskHistoryCategories();

        Assert.assertTrue(!list.isEmpty());
    }

    @Test
    public void getTaskHistoryByCategoryRecordCountTest() {
        DateRange dateRange = new DateRange();
        dateRange.startDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -10);
        dateRange.endDate = new Date();

        when(ehrTaskHistoryDao.getSearchTaskHistoryRecordCount(dateRange, "A"))
            .thenReturn(1L);
        Long count = mgr.getSearchTaskHistoryRecordCount(dateRange, "A");

        Assert.assertTrue(count == 1L);
    }

    @Test
    public void getTaskHistoryByRequestIdRecordCountTest() {
        when(ehrTaskHistoryDao.getTaskHistoryByRequestIdRecordCount("REQ-001")).thenReturn(1L);
        Long count = mgr.getTaskHistoryByRequestIdRecordCount("REQ-001");

        Assert.assertTrue(count == 1);
    }

    @Test(expected =  NullPointerException.class)
    public void getTaskHistoryFileBytesTest() throws IOException, ApplicationException {
        String requestId = "REQ-001";
        byte[] buffer = mgr.getTaskHistoryFileBytes(requestId);
    }

    @Test
    public void infoTest() {
        mgr.info("A", "REQ-001", "test message", "xxxx");
    }

    @Test
    public void warnTest() {
        mgr.warn("A", "REQ-001", "test message", "xxxx");
    }

    @Test
    public void errorTest1() {
        mgr.error("A", "REQ-001", "test message", "xxxx");
    }

    @Test
    public void errorTest2() {
        ApplicationException ex = new ApplicationException("error message");
        mgr.error("A", "REQ-001", "test message", ex, "xxxx");
    }
}
