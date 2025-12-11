package logicole.servers.abi.business.staging;


import logicole.common.datamodels.abi.AbiTaskHistory;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;


public class ABiTaskHistoryManagerTest {
    @Mock
    logicole.servers.abi.dao.staging.AbiTaskHistoryDao AbiTaskHistoryDao;

    @InjectMocks
    logicole.servers.abi.business.staging.AbiTaskHistoryManager AbiTaskHistoryManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void testGetTaskHistoryByCategory() {
        // Setup
        List<AbiTaskHistory> records = new ArrayList<>();
        when(AbiTaskHistoryDao.getTaskHistoryByCategory(anyString())).thenReturn(records);

        // Execute
        AbiTaskHistoryManager.getTaskHistoryByCategory("category");

        // Verify
        verify(AbiTaskHistoryDao).getTaskHistoryByCategory("category");
    }

    @Test
    public void testGetTaskHistoryByRequestId() throws Exception {
        // Setup
        List<AbiTaskHistory> result = new ArrayList<>();
        List<AbiTaskHistory> records = new ArrayList<>();
        when(AbiTaskHistoryDao.getTaskHistoryByRequestId(anyString())).thenReturn(records);

        // Execute
        AbiTaskHistoryManager.getTaskHistoryByRequestId("requestId");

        // Verify
        verify(AbiTaskHistoryDao).getTaskHistoryByRequestId("requestId");

    }

    @Test
    public void testGetTaskHistoryByRequestIdRecordCount() {
        when(AbiTaskHistoryDao.getTaskHistoryByRequestIdRecordCount(anyString())).thenReturn(100L);
        long result = AbiTaskHistoryManager.getTaskHistoryByRequestIdRecordCount("req1000");
        Assert.assertEquals(result, 100L);
        verify(AbiTaskHistoryDao).getTaskHistoryByRequestIdRecordCount(anyString());
    }
}

