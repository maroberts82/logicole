package logicole.servers.communications.business.electronichealthrecords;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.ehr.EhrTestStatusRecord;
import logicole.common.datamodels.ehr.product.PurchaseOrderStatus;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.dao.EhrTestStatusRecordDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class ElectronicHealthRecordsTestManagerTest {
    @Mock
    private EhrTestStatusRecordDao ehrTestStatusRecordDao;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private ILogger logger;

    @InjectMocks
    private ElectronicHealthRecordsTestManager mgr;

    @Test
    public void testProcessPurchaseOrderAcknowledgementTest() {
        EhrTestStatusRecord statRec = new EhrTestStatusRecord();
        PurchaseOrderStatus status = mock(PurchaseOrderStatus.class);
        when(ehrTestStatusRecordDao.insert(any())).thenReturn(statRec);
        mgr.processPurchaseOrderAcknowledgementTest(status);
    }

    @Test
    public void testProcessPurchaseOrderChangeTest() {
        EhrTestStatusRecord statRec = new EhrTestStatusRecord();
        PurchaseOrderStatus status = mock(PurchaseOrderStatus.class);
        when(ehrTestStatusRecordDao.insert(any())).thenReturn(statRec);
        mgr.processPurchaseOrderChangeTest(status);
    }

    @Test
    public void processShippingNoticeTest() {
        EhrTestStatusRecord statRec = new EhrTestStatusRecord();
        PurchaseOrderStatus status = mock(PurchaseOrderStatus.class);
        when(ehrTestStatusRecordDao.insert(any())).thenReturn(statRec);
        mgr.processShippingNoticeTest(status);
    }

    @Test
    public void getTestStatusRecordsByDateRangeTest() {
        List<EhrTestStatusRecord> recList = new ArrayList<>();
        recList.add(new EhrTestStatusRecord());
        Date startDate = new Date();
        Date endDate = new Date();
        when(ehrTestStatusRecordDao.getTestStatusRecords(startDate, endDate)).thenReturn(recList);
        mgr.getTestStatusRecordsByDateRange(startDate, endDate);
    }

    @Test
    public void getTestStatusRecordsByDodaacTest() {
        List<EhrTestStatusRecord> recList = new ArrayList<>();
        recList.add(new EhrTestStatusRecord());
        Date startDate = new Date();
        Date endDate = new Date();
        String dodaac = "W33DME";
        when(ehrTestStatusRecordDao.getTestStatusRecords(startDate, endDate, dodaac)).thenReturn(recList);
        mgr.getTestStatusRecordsByDodaac(startDate, endDate, dodaac);
    }

    @Test
    public void getTestStatusRecordsByCustomerTest() {
        List<EhrTestStatusRecord> recList = new ArrayList<>();
        recList.add(new EhrTestStatusRecord());
        Date startDate = new Date();
        Date endDate = new Date();
        String dodaac = "W33DME";
        String customerId = "YMEBHL";
        when(ehrTestStatusRecordDao.getTestStatusRecords(startDate, endDate, dodaac, customerId)).thenReturn(recList);
        mgr.getTestStatusRecordsByCustomer(startDate, endDate, dodaac, customerId);
    }
}
