package logicole.servers.communications.business.electronichealthrecords;

import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.ehr.DmlssEhrPurchaseOrderStatus;
import logicole.common.datamodels.communications.ehr.EhrPurchaseOrderStatusHistory;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.dao.EhrPurchaseOrderStatusHistoryDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class DmlssElectronicHealthRecordsManagerTest {
    @Mock
    private EhrPurchaseOrderStatusHistoryDao ehrPurchaseOrderStatusHistoryDao;
    @Mock
    private EhrRequestQueueManager ehrRequestQueueManager;
    @Mock
    private JSONUtil jsonUtil;

    @InjectMocks
    private DmlssElectronicHealthRecordsManager mgr;

    @Test
    public void processPurchaseOrderAcknowledgementTest() {
        DmlssEhrPurchaseOrderStatus status = mock(DmlssEhrPurchaseOrderStatus.class);
        EhrPurchaseOrderStatusHistory statRec = mock(EhrPurchaseOrderStatusHistory.class);
        when(ehrPurchaseOrderStatusHistoryDao.insert(any())).thenReturn(statRec);
        mgr.processPurchaseOrderAcknowledgement(status);
    }

    @Test
    public void processPurchaseOrderChangeTest() {
        DmlssEhrPurchaseOrderStatus status = mock(DmlssEhrPurchaseOrderStatus.class);
        EhrPurchaseOrderStatusHistory statRec = mock(EhrPurchaseOrderStatusHistory.class);
        when(ehrPurchaseOrderStatusHistoryDao.insert(any())).thenReturn(statRec);
        mgr.processPurchaseOrderChange(status);
    }

    @Test
    public void processShippingNoticeTest() {
        DmlssEhrPurchaseOrderStatus status = mock(DmlssEhrPurchaseOrderStatus.class);
        EhrPurchaseOrderStatusHistory statRec = mock(EhrPurchaseOrderStatusHistory.class);
        when(ehrPurchaseOrderStatusHistoryDao.insert(any())).thenReturn(statRec);
        mgr.processShippingNotice(status);
    }
}
