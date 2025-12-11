package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.AbiTaskHistory;
import logicole.common.datamodels.abi.ExceptionInformation;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.dao.staging.AbiTaskHistoryDao;
import org.apache.commons.io.FileUtils;

import javax.annotation.PostConstruct;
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
import java.util.List;

@ApplicationScoped
public class AbiTaskHistoryManager extends BaseManager {

    @Inject
    private AbiTaskHistoryDao abiTaskHistoryDao;
    @Inject
    private ABiFileManager aBiFileManager;

    public List<AbiTaskHistory> getTaskHistoryByCategory(String category) {
        return abiTaskHistoryDao.getTaskHistoryByCategory(category);
    }
    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  abiTaskHistoryDao;
    }

    public void error(String category, String requestId, String message) {
        error(category, requestId, message, null);
    }

    public void error(String category, String requestId, ExceptionInformation exceptionInfo) {
        AbiTaskHistory historyEvent = new AbiTaskHistory(category, requestId, "Error",
                exceptionInfo.message, getCurrentUser().pkiDn,
                exceptionInfo.exceptionText);
        abiTaskHistoryDao.insert(historyEvent);
    }

    public void logErrorMessageToIdList(String category, String[] requestIds, ExceptionInformation exceptionInfo) {
        for (String requestId : requestIds) {
            if (requestId != null) {
                error(category, requestId, exceptionInfo);
            }
        }
    }

    public void error(String category, String requestId, String message, Exception exception) {
        String exceptionText = exception.getMessage();

        AbiTaskHistory historyEvent = new AbiTaskHistory(category, requestId, "Error", message, getCurrentUser().pkiDn, exceptionText);
        abiTaskHistoryDao.insert(historyEvent);
    }

    public void logErrorMessageToIdList(String category, String[] requestIds, String message, Exception exception) {
        for (String requestId : requestIds) {
            if (requestId != null) {
                error(category, requestId, message, exception);
            }
        }
    }

    public void info(String category, String requestId, String message) {
        AbiTaskHistory historyEvent = new AbiTaskHistory(category, requestId, "Information", message,getCurrentUser().pkiDn);
        abiTaskHistoryDao.insert(historyEvent);
    }

    public void logInfoMessageToIdList(String category, String[] requestIds, String message) {
        for (String requestId : requestIds) {
            if (requestId != null) {
                info(category, requestId, message);
            }
        }
    }

    public long getTaskHistoryByRequestIdRecordCount(String requestId) {
        return abiTaskHistoryDao.getTaskHistoryByRequestIdRecordCount(requestId);
    }

    public List<AbiTaskHistory> getTaskHistoryByRequestId(String requestId) {
        return abiTaskHistoryDao.getTaskHistoryByRequestId(requestId);
    }
    
    public byte[] getTaskHistoryFileBytes(String requestId) throws IOException, ApplicationException {
        String filename = aBiFileManager.generateTempFilename("abiTaskHistory", "tsv");
        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeTaskHistoryHeader(writer);
            long numRecords = abiTaskHistoryDao.getTaskHistoryByRequestIdRecordCount(requestId);
            int startIndex = 0;
            int maxRowsToReturn = 1000;
            while (startIndex < numRecords) {
                List<AbiTaskHistory> recordList = abiTaskHistoryDao.getTaskHistoryByRequestId(requestId);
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

    private void writeTaskHistoryHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);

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

    private void writeLine(BufferedWriter writer, String line) throws IOException {
        writer.write(line);
        writer.flush();
    }

    private void writeTaskHistoryRecords(BufferedWriter writer, List<AbiTaskHistory> recordList) throws IOException {
        for (AbiTaskHistory record : recordList) {
            StringBuilder sb = new StringBuilder(100);

            sb.append(StringUtil.doubleQuote(DateUtil.formatDateForTsv(record.entryDate)));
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

    private void writeRemainingExceptionLines(BufferedWriter writer, String[] exceptionTextList) throws IOException {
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
}
