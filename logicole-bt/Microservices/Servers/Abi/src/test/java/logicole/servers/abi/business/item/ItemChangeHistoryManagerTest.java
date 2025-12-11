package logicole.servers.abi.business.item;

import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.servers.abi.business.item.ItemChangeHistoryManager;
import logicole.servers.abi.dao.item.ItemChangeHistoryDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class ItemChangeHistoryManagerTest {
    @Mock
    private ItemChangeHistoryDao changeHistoryDao;
    @InjectMocks
    private ItemChangeHistoryManager itemChangeHistoryManager;

    @Test
    public void testGetRecordCount() {
        Long result = itemChangeHistoryManager.getRecordCount("00001");
    }

    @Test
    public void testGetHistoryRecords() {
        List<ChangeHistory> results = itemChangeHistoryManager.getHistoryRecords("00001", 0L, 10L);
    }

    @Test
    public void testGetAllHistoryRecords() {
        List<ChangeHistory> results = itemChangeHistoryManager.getAllHistoryRecords("00001");
    }

    @Test
    public void testAddHistory() {
        ChangeHistory newHistoryRecord = mock(ChangeHistory.class);
        ChangeHistory result = itemChangeHistoryManager.addHistory(newHistoryRecord);
    }
}
