package logicole.servers.abi.business.delta;

import logicole.common.datamodels.abi.delta.*;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.DateUtil;
import logicole.servers.abi.dao.delta.ABiDeltaRecordDao;
import logicole.servers.abi.dao.delta.ABiDeltaStagingRecordDao;
import logicole.servers.abi.dao.delta.DeltaRequestQueueDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.AbiTaskHistoryDao;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DeltaRequestQueueManagerTest {

    @Mock
    private ABiDeltaRecordDao abiDeltaRecordDao;
    @Mock
    private AbiTaskHistoryDao abiTaskHistoryDao;
    @Mock
    private DeltaRequestQueueDao deltaRequestQueueDao;
    @Mock
    private DateUtil dateUtil;
    @Mock
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Mock
    private ABiDeltaStagingRecordDao abiDeltaStagingRecordDao;
    @Mock
    private DeltaRequestTaskHistoryManager deltaRequestTaskHistoryManager;
    @Mock
    private JmsClient jmsClient;

    @InjectMocks
    private DeltaRequestQueueManager mgr;


    @Test
    public void testAutoMoveDeltaToStagingNoRecords() {

        List<String> deltaIdList = new ArrayList<>();
        when(abiDeltaStagingRecordDao.getIdList()).thenReturn(deltaIdList);

        DeltaRequestResponse result = mgr.autoMoveDeltaToStaging();

        Assert.assertNotNull(result);
        verify(abiDeltaStagingRecordDao).getIdList();
    }


    @Test
    public void testDeleteDeltaRequest() {
        String deltaRequestId = "ABC";
        Integer status = new Integer(1);
        when(deltaRequestQueueDao.deleteDeltaRequest(deltaRequestId)).thenReturn(status);

        Integer result = mgr.deleteDeltaRequest(deltaRequestId);

        Assert.assertNotNull(result);
        verify(deltaRequestQueueDao).deleteDeltaRequest(deltaRequestId);
        verify(abiTaskHistoryDao).deleteEntriesForRequestId(deltaRequestId);
    }

    @Test
    public void getDeltaRequestStatusListTest() {
        List<DeltaRequestStatus> list = mgr.getDeltaRequestStatusList();
        verify(deltaRequestQueueDao).getDeltaRequestIdList();
    }

    @Test
    public void getDeltaRequestStatus() {
        String deltaRequestId = "123";
        List<DeltaRequestQueueRecord> queueRecords = new ArrayList<>();
        DeltaRequestQueueRecord record = new DeltaRequestQueueRecord();
        record.status = "COMPLETE_ALREADY_EXISTS";
        when(deltaRequestQueueDao.getQueueRecordsForRequestId(deltaRequestId)).thenReturn(queueRecords);
        mgr.getDeltaRequestStatus(deltaRequestId);
    }

    @Test
    public void getPriorDeltaRequestCountTest() {
        Date date = mock(Date.class);
        Long result = mgr.getPriorDeltaRequestCount(10);
    }

    @Test
    public void deletePriorDeltaRequestsTest() {
        Date date = mock(Date.class);
        Long result = mgr.deletePriorDeltaRequests(10);
    }

    @Test
    public void deleteDeltaRequest() {
        String deltaRequestId = "123";
        Integer i = mgr.deleteDeltaRequest(deltaRequestId);
    }

    @Test
    public void runProcessImportedDeltaRecord() {
        DeltaQueueBuilder deltaQueueBuilder = mock(DeltaQueueBuilder.class);
        DeltaRequestQueueRecord requestRecord = new DeltaRequestQueueRecord();
        requestRecord.deltaRecordId = "123";
        requestRecord.requestId = "123";
        deltaQueueBuilder.requestRecord = requestRecord;
        mgr.runProcessImportedDeltaRecord(deltaQueueBuilder);

    }

    @Test
    public void processMoveToStagingDeltaRequest() {
        DeltaQueueBuilder deltaQueueBuilder = mock(DeltaQueueBuilder.class);
        DeltaRequestQueueRecord requestRecord = new DeltaRequestQueueRecord();
        DeltaRequest deltaRequest = mock(DeltaRequest.class);
        requestRecord.deltaRecordId = "123";
        requestRecord.requestId = "123";
        deltaRequest.requestId = "123";
        deltaQueueBuilder.requestRecord = requestRecord;
        deltaQueueBuilder.deltaRequest = deltaRequest;
        mgr.processMoveToStagingDeltaRequest(deltaQueueBuilder);
    }

    @Test
    public void testQueueRecordAlreadyExists() {
        String requestId = ObjectId.get().toString();
        String deltaRecordId = ObjectId.get().toString();
        boolean result = mgr.queueRecordAlreadyExists(requestId, deltaRecordId);
    }

    @Test
    public void testCreateQueueRecord() {
        DeltaRequestQueueRecord requestRecord = mock(DeltaRequestQueueRecord.class);
        DeltaRequestQueueRecord result = mgr.createQueueRecord(requestRecord);
    }

    @Test
    public void testGetDeltaStagingRecord() {
        String deltaRecordId = ObjectId.get().toString();
        DeltaStagingRecord result = mgr.getDeltaStagingRecord(deltaRecordId);
    }

    @Test
    public void testSendRequest() {
        DeltaRequest request = mock(DeltaRequest.class);
        mgr.sendRequest(request);
    }
}
