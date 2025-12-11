package logicole.servers.communications.business.electronichealthrecords;

import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.ehr.HttpEndpointLogRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.servers.communications.dao.HttpEndpointLogDao;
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
public class EhrIncomingTrafficManagerTest {
    @Mock
    private HttpEndpointLogDao httpEndpointLogDao;

    @InjectMocks
    private EhrIncomingTrafficManager mgr;

    @Test
    public void getResponseCodeListTest() {
        List<Integer> xList = new ArrayList<>();
        xList.add(200);
        xList.add(500);
        when(httpEndpointLogDao.getResponseCodeList()).thenReturn(xList);
        List<Integer> list = mgr.getResponseCodeList();

        Assert.assertTrue(!list.isEmpty());
    }

    @Test
    public void getIncomingTrafficRecordsTest() {
        List<HttpEndpointLogRecord> recList = new ArrayList<>();
        recList.add(new HttpEndpointLogRecord());
        DateRange dateRange = new DateRange();
        dateRange.startDate = new Date();
        dateRange.endDate = new Date();
        try {
            when(httpEndpointLogDao.getIncomingTrafficRecords(dateRange,
                null, "ehr/external")).thenReturn(recList);
            List<HttpEndpointLogRecord> list = mgr.getIncomingTrafficRecords(dateRange, null);

            Assert.assertTrue(!list.isEmpty());
        } catch (Exception ex) {
            Assert.fail("ERROR: " + ex.getMessage());
        }
    }

    @Test
    public void insertIncommingTrafficRecordTest() {
        HttpEndpointLogRecord logRecord = new HttpEndpointLogRecord();
        when(httpEndpointLogDao.insert(logRecord)).thenReturn(logRecord);
        mgr.insertIncommingTrafficRecord(logRecord);
    }
}
