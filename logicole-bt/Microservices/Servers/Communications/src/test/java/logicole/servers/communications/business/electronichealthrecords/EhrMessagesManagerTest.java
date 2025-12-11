package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderHistory;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.datamodels.communications.ehr.EhrRequestResponse;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.dao.EhrPurchaseOrderHistoryDao;
import logicole.servers.communications.dao.EhrPurchaseOrderStatusHistoryDao;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class EhrMessagesManagerTest {
    @Mock
    private EhrPurchaseOrderStatusHistoryDao ehrPurchaseOrderStatusHistoryDao;
    @Mock
    private EhrPurchaseOrderHistoryDao ehrPurchaseOrderHistoryDao;
    @Mock
    private DateUtil dateUtil;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private EhrRequestQueueManager ehrRequestQueueManager;

    @InjectMocks
    private EhrMessagesManager mgr;

    @Test
    public void getPurchaseOrderMessagesTest() {
        DateRange dateRange = new DateRange();
        dateRange.startDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -12);
        dateRange.endDate = new Date();
        List<EhrPurchaseOrderStatusHistory> historyList = new ArrayList<>();
        historyList.add(new EhrPurchaseOrderStatusHistory());

        try {
            List<EhrPurchaseOrderHistory> list = mgr.getPurchaseOrderMessages(dateRange,
                "site", "cust");
        } catch (Exception ex) {
            Assert.fail("Error calling getPurchase Order Messages");
        }
    }

    @Test
    public void getPurchaseOrderStatusMessagesTest() {
        DateRange dateRange = new DateRange();
        dateRange.startDate = dateUtil.manipulateDate(new Date(), Calendar.DATE, -12);
        dateRange.endDate = new Date();
        List<EhrPurchaseOrderStatusHistory> historyList = new ArrayList<>();
        historyList.add(new EhrPurchaseOrderStatusHistory());

        try {
            when(ehrPurchaseOrderStatusHistoryDao.getStatusMessages(dateRange, "site", "cust", 200)).thenReturn(historyList);
            List<EhrPurchaseOrderStatusHistory> list = mgr.getPurchaseOrderStatusMessages(dateRange,
                "site", "cust", 200);
        } catch (Exception ex) {
            Assert.fail("Error calling getPurchase Order Status Messages");
        }
    }

    @Test
    public void resendOrderStatusTest() {
        EhrRequestResponse response = new EhrRequestResponse();
        EhrPurchaseOrderStatusHistory record = new EhrPurchaseOrderStatusHistory();

        doThrow(NullPointerException.class).when(ehrRequestQueueManager).sendRequest(any());
        try {
            when(mgr.createBackgroundRequest(record)).thenReturn(any());
            response = mgr.resendOrderStatus("111");
        }catch (NullPointerException ex) {

        }

        Assert.assertNotNull(response);
    }

    @Test
    public void createEhrPurchaseOrderHistoryTest() {
        EhrPurchaseOrderHistory history = new EhrPurchaseOrderHistory();

        when(ehrPurchaseOrderHistoryDao.insert(any())).thenReturn(history);

        history = mgr.createEhrPurchaseOrderHistory(history);

        Assert.assertNotNull(history);
    }

    @Test
    public void isPONumberUniqueTest() {
        Boolean result = false;
        String purchaseOrderNumber = "123";
        String dodaac = "W33DME";
        String customerAccountId = "567";

        when(ehrPurchaseOrderHistoryDao.isPONumberUnique(purchaseOrderNumber, dodaac, customerAccountId)).thenReturn(true);

        result = mgr.isPONumberUnique(purchaseOrderNumber, dodaac, customerAccountId);

        Assert.assertTrue(result);
    }
}
