package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.staging.ProcessingMessage;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.business.SearchHelper;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.BusinessEventHistoryDao;
import logicole.common.servers.persistence.ConfigurationDao;
import logicole.common.servers.rest.MicroserviceRequestUtil;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class ABiStagingUtilityTest {
    @Mock
    protected ILogger logger;
    @Mock
    protected JSONUtil jsonUtil;
    @Mock
    protected RequestData requestData;
    @Mock
    protected BusinessEventHistoryDao businessEventHistoryDao;
    @Mock
    protected ConfigurationDao configurationDao;
    @Mock
    private MicroserviceRequestUtil microserviceRequestUtil;
    @Mock
    private SearchHelper searchHelper;


    @Mock
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Mock
    private StagingRequestQueueDao stagingRequestQueueDao;

    @InjectMocks
    private ABiStagingUtility mgr;

    @Test
    public void testGetXForTrue() {
        String result = mgr.getXForTrue(true);
        Assert.assertEquals("X", result);

        result = mgr.getXForTrue(false);
        Assert.assertEquals("", result);
    }

    @Test
    public void testLogMessage() {
        String category = "test";
        String requestId = ObjectId.get().toString();
        String message = "test";
        mgr.logMessage(category, requestId, message);
    }

    @Test
    public void testLogMessages() {
        List<ProcessingMessage> messages = new ArrayList<>();
        messages.add(mock(ProcessingMessage.class));
        mgr.logMessages(messages);
    }

    @Test
    public void testLogError() {
        String category = "test";
        String requestId = ObjectId.get().toString();
        String message = "test";
        Exception ex = new Exception("error message here");
        mgr.logError(category, requestId, message, ex);

    }

    @Test
    public void testReportStatus() {
        String category = "foo";
        String requestId = ObjectId.get().toString();
        int recordNumber = 1;
        StagingRequestQueueRecord requestRecord = mock(StagingRequestQueueRecord.class);
        mgr.reportStatus(category, requestId, recordNumber, requestRecord);
    }

    @Test
    public void testUnquote() {
        String field = "\"foo\"";
        String result = mgr.unquote(field);
        Assert.assertEquals(result, "foo");

        field = "foo";
        result = mgr.unquote(field);
        Assert.assertEquals(result, "foo");
    }

    @Test
    public void testBuildTabbedValueLine() {
        String[] dataArray = new String[] {
                "Spanky", "McFardle", "was", "here"
        };
        String result = mgr.buildTabbedValueLine(dataArray);
        Assert.assertEquals(result, "Spanky\tMcFardle\twas\there\r\n");
    }

    @Test
    public void testBuildStringListFromIntegerList() {
        List<Integer> intList = new ArrayList();
        intList.add(1);
        intList.add(2);
        List<String> result = mgr.buildStringListFromIntegerList(intList);
    }
}
