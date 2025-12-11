package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.EhrTaskHistoryRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.dao.EhrTaskHistoryDao;
import org.apache.commons.io.FileUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class EhrTaskHistoryManager extends BaseManager {
    @Inject
    private EhrTaskHistoryDao ehrTaskHistoryDao;
    @Inject
    private EhrFileManager ehrFileManager;

    public List<EhrTaskHistoryRecord> searchTaskHistory(DateRange dateRange,
                                                        String category,
                                                        int startIndex,
                                                        int maxRowsToReturn) {
        return ehrTaskHistoryDao.searchTaskHistory(dateRange, category, startIndex, maxRowsToReturn);
    }

    public List<EhrTaskHistoryRecord> getTaskHistoryByRequestId(String requestId,
                                                                int startIndex,
                                                                int maxRowsToReturn) {
        return ehrTaskHistoryDao.getTaskHistoryByRequestId(requestId, startIndex, maxRowsToReturn);
    }

    public List<String> getTaskHistoryCategories() {

        return ehrTaskHistoryDao.getTaskHistoryCategories();
    }

    public Long getSearchTaskHistoryRecordCount(DateRange dateRange,
                                                String category) {
        return ehrTaskHistoryDao.getSearchTaskHistoryRecordCount(dateRange, category);
    }

    public Long getTaskHistoryByRequestIdRecordCount(String requestId) {

        return ehrTaskHistoryDao.getTaskHistoryByRequestIdRecordCount(requestId);
    }

    public byte[] getTaskHistoryFileBytes(String requestId) throws IOException, ApplicationException {
        String filename = ehrFileManager.generateTempFilename("ehrTaskHistory", "tsv");
        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeTaskHistoryHeader(writer);
            long numRecords = ehrTaskHistoryDao.getTaskHistoryByRequestIdRecordCount(requestId);
            int startIndex = 0;
            int maxRowsToReturn = 1000;
            while (startIndex < numRecords) {
                List<EhrTaskHistoryRecord> recordList = ehrTaskHistoryDao.getTaskHistoryByRequestId(requestId, startIndex, maxRowsToReturn);
                writeTaskHistoryRecords(writer, recordList);
                startIndex += maxRowsToReturn;
            }
            byte[] bytes = FileUtils.readFileToByteArray(new File(filename));
            Files.deleteIfExists(filePath);
            return bytes;
        } catch (IOException ex) {
            logger.error("An error occurred while generating the GHX Ongoing Data Export Spreadsheet: " + ex.getMessage());
            throw ex;
        }
    }

    public void info(String category, String requestId, String message, String sendingPkiDn) {
        EhrTaskHistoryRecord historyEvent = new EhrTaskHistoryRecord();
        historyEvent.category = category;
        historyEvent.requestId = requestId;
        historyEvent.logLevel = "Information";
        historyEvent.message = message;
        historyEvent.entryDate = new Date();

        if (StringUtil.isBlankOrNull(sendingPkiDn)) {
            historyEvent.userPkiDn = getCurrentUser().pkiDn;
        } else {
            historyEvent.userPkiDn = sendingPkiDn;
        }

        ehrTaskHistoryDao.insert(historyEvent);
    }

    public void warn(String category, String requestId, String message, String sendingPkiDn) {
        EhrTaskHistoryRecord historyEvent = new EhrTaskHistoryRecord();
        historyEvent.category = category;
        historyEvent.requestId = requestId;
        historyEvent.logLevel = "Warning";
        historyEvent.message = message;
        historyEvent.entryDate = new Date();

        if (StringUtil.isBlankOrNull(sendingPkiDn)) {
            historyEvent.userPkiDn = getCurrentUser().pkiDn;
        } else {
            historyEvent.userPkiDn = sendingPkiDn;
        }

        ehrTaskHistoryDao.insert(historyEvent);
    }

    public void error(String category, String requestId, String message, String sendingPkiDn) {

        error(category, requestId, message, null, sendingPkiDn);
    }

    public void error(String category, String requestId, String message, Exception exception, String sendingPkiDn) {
        String exceptionText = StringUtil.getExceptionText(exception, true);

        EhrTaskHistoryRecord historyEvent = new EhrTaskHistoryRecord();
        historyEvent.category = category;
        historyEvent.requestId = requestId;
        historyEvent.logLevel = "Error";
        historyEvent.message = message;
        historyEvent.entryDate = new Date();

        if (StringUtil.isBlankOrNull(sendingPkiDn)) {
            historyEvent.userPkiDn = getCurrentUser().pkiDn;
        } else {
            historyEvent.userPkiDn = sendingPkiDn;
        }

        historyEvent.exceptionText = exceptionText;

        ehrTaskHistoryDao.insert(historyEvent);
    }

    protected void writeTaskHistoryHeader(BufferedWriter writer) throws IOException {
        StringBuffer sb = new StringBuffer();

        sb.append("entryDate");
        sb.append("\t");
        sb.append("requestId");
        sb.append("\t");
        sb.append("logLevel");
        sb.append("\t");
        sb.append("message");
        sb.append("\t");
        sb.append("exceptionText");
        sb.append("\t");
        sb.append("userPkiDn");
        sb.append("\r\n");
        String line = sb.toString();
        writeLine(writer, line);
    }

    protected void writeTaskHistoryRecords(BufferedWriter writer, List<EhrTaskHistoryRecord> recordList) throws IOException {
        for (EhrTaskHistoryRecord record : recordList) {
            StringBuffer sb = new StringBuffer();

            sb.append(StringUtil.doubleQuote(DateUtil.getTsvDateTimeString(record.entryDate)));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.requestId));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.logLevel));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.message));
            sb.append("\t");
            String[] exceptionTextList = null;
            String exceptionText = record.exceptionText;
            if (exceptionText != null) {
                exceptionTextList = StringUtil.convertCrlfToLf(exceptionText).split("\n");
            }
            if (exceptionTextList != null) {
                sb.append(exceptionTextList[0]);
            } else {
                sb.append("");
            }
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.userPkiDn));
            sb.append("\r\n");

            String line = sb.toString();
            writeLine(writer, line);
            writeRemainingExceptionLines(writer, exceptionTextList);
        }
    }

    protected void writeRemainingExceptionLines(BufferedWriter writer, String[] exceptionTextList) throws IOException {
        if ((exceptionTextList != null) && (exceptionTextList.length > 1)) {
            for (int i = 1; i < exceptionTextList.length; i++) {
                StringBuilder sb = new StringBuilder(100);
                sb.append("\t");
                sb.append("\t");
                sb.append("\t");
                sb.append("\t");
                sb.append(StringUtil.replaceTabWithSpaces(exceptionTextList[i]));
                sb.append("\t");
                sb.append("\r\n");
                String line = sb.toString();
                writeLine(writer, line);
            }
        }
    }

    protected void writeLine(BufferedWriter writer, String line) throws IOException {
        writer.write(line);
        writer.flush();
    }
}
