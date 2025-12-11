package logicole.servers.communications.business.maximo;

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

import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaximoIncomingTrafficManagerTest {
    @Mock
    private HttpEndpointLogDao httpEndpointLogDao;

    @InjectMocks
    private MaximoIncomingTrafficManager mgr;

    @Test
    public void getIncomingTrafficRecordsTest() {
        List<HttpEndpointLogRecord> recList = new ArrayList<>();
        recList.add(new HttpEndpointLogRecord());
        DateRange dateRange = new DateRange();
        dateRange.startDate = new Date();
        dateRange.endDate = new Date();
        try {
            when(httpEndpointLogDao.getIncomingTrafficRecords(dateRange,
                null, "maximo/external")).thenReturn(recList);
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
        mgr.insertIncomingTrafficRecord(logRecord);
    }
}
