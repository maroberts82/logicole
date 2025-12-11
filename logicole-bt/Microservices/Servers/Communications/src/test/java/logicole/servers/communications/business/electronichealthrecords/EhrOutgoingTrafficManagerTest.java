package logicole.servers.communications.business.electronichealthrecords;

import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.ehr.WebServiceClientLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.servers.communications.dao.WebServiceClientLogDao;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class EhrOutgoingTrafficManagerTest {
    @Mock
    private WebServiceClientLogDao webServiceClientLogDao;

    @InjectMocks
    private EhrOutgoingTrafficManager mgr;

    @Test
    public void getResponseCodeListTest() {
        List<Integer> xList = new ArrayList<>();
        xList.add(200);
        xList.add(500);
        when(webServiceClientLogDao.getResponseCodeList()).thenReturn(xList);
        List<Integer> list = mgr.getResponseCodeList();

        Assert.assertTrue(!list.isEmpty());
    }

    @Test
    public void getOutgoingTrafficRecordsTest() {
        List<WebServiceClientLogRecord> recList = new ArrayList<>();
        recList.add(new WebServiceClientLogRecord());
        DateRange dateRange = new DateRange();
        dateRange.startDate = new Date();
        dateRange.endDate = new Date();
        try {
            when(webServiceClientLogDao.getOutgoingTrafficRecords(
                    dateRange,
                null)).thenReturn(recList);
            List<WebServiceClientLogRecord> list = mgr.getOutgoingTrafficRecords(dateRange, null);

            Assert.assertTrue(!list.isEmpty());
        } catch (Exception ex) {
            Assert.fail("ERROR: " + ex.getMessage());
        }
    }
}
