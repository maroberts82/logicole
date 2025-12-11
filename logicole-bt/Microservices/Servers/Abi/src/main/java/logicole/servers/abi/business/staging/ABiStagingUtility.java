package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.staging.ProcessingMessage;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ABiStagingUtility extends BaseManager {
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;

    public static final String NEWLINE_WITH_TWO_TABS = "\r\t\t";

    public String getXForTrue(boolean flag) {
        return (flag) ? "X" : "";
    }


    public void logMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }

    public void logMessages(List<ProcessingMessage> messages) {
        for (ProcessingMessage msg: messages) {
            abiTaskHistoryManager.info(msg.category, msg.requestId, msg.message);
        }
    }

    public void logError(String category, String requestId, String message, Exception ex) {
        abiTaskHistoryManager.error(category, requestId, message, ex);
    }

    public void reportStatus(String category, String requestId, int recordNumber, StagingRequestQueueRecord requestRecord) {
        String message = "Processing Record " + recordNumber + ".";
        logMessage(category, requestId, message);
        requestRecord.notes = message;
        stagingRequestQueueDao.update(requestRecord);
    }

    public String unquote(String field) {
        if (field.startsWith("\"")) {
            field = field.substring(1);
        }
        if (field.endsWith("\"")) {
            field = field.substring(0, field.length() - 1);
        }
        return field;
    }

    public String buildTabbedValueLine(String[] dataArray) {
        StringBuilder sb = new StringBuilder(100);

        for (String value : dataArray) {
            sb.append(value);
            sb.append("\t");
        }

        sb.delete(sb.length() - 1, sb.length());
        sb.append("\r\n");
        return sb.toString();
    }

    
    public List<String> buildStringListFromIntegerList(List<Integer> intList) {
        List<String> stringList = new ArrayList<>();
        if ((Objects.nonNull(intList)) && (!intList.isEmpty())) {
            for (Integer intValue : intList) {
                stringList.add(intValue.toString());
            }
        } else {
            stringList.add("");
        }
        return stringList;
    }

}
