package logicole.servers.catalog.business;

import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.servers.catalog.dao.CatalogChangeHistoryDao;
import logicole.servers.catalog.dao.CatalogDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)public class CatalogChangeHistoryManagerTest {
    @Mock
    private CatalogChangeHistoryDao changeHistoryDao;
    @Mock
    private CatalogDao catalogDao;
    @InjectMocks
    private CatalogChangeHistoryManager catalogChangeHistoryManager;

    @Test
    public void testGetRecordCount() {
        Long result = catalogChangeHistoryManager.getRecordCount("00001");
    }

    @Test
    public void testGetHistoryRecords() {
        List<ChangeHistory> results = catalogChangeHistoryManager.getHistoryRecords("00001", 0L, 10L);
    }

    @Test
    public void testGetAllHistoryRecords() {
        List<ChangeHistory> results = catalogChangeHistoryManager.getAllHistoryRecords("00001");
    }

    @Test
    public void testAddHistory() {
        ChangeHistory newHistoryRecord = mock(ChangeHistory.class);
        ChangeHistory result = catalogChangeHistoryManager.addHistory(newHistoryRecord);
    }
}
