package logicole.servers.abi.business;

import logicole.common.datamodels.abi.AbiTempData;
import logicole.common.datamodels.abi.AbiTempDataRecord;
import logicole.common.datamodels.abi.staging.EAbiFileType;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.dao.staging.AbiTempDataDao;
import logicole.servers.abi.dao.staging.AbiTempDataRecordDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;
import org.apache.commons.io.FilenameUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;

@ApplicationScoped
public class TempDataManager  extends BaseManager {

    @Inject
    private AbiTempDataDao abiTempDataDao;
    @Inject
    private AbiTempDataRecordDao abiTempDataRecordDao;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Inject
    private ABiConfigurationManager abiConfigurationManager;
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
   // @Inject
   /// private TempWriteLineNumberCache tempWriteLineNumberCache;

    private static HashMap<String, Integer> lineNumberLookup = new HashMap<>();

    public AbiTempData createTempDataEntry(String requestId, String category, String title) {
        AbiTempData tempData = abiTempDataDao.create(requestId, category, title);
        lineNumberLookup.put(tempData.tempDataId, 0);
        return tempData;
    }

    public AbiTempData getAbiTempData(String tempDataId) {
        List<AbiTempData> records = abiTempDataDao.findByTempDataId(tempDataId);
        AbiTempData result = null;
        if (!ListUtil.isEmpty(records)) {
            result = records.get(0);
        }
        return result;
    }

    public String generateDataTitle(String prefix, String extension) {
        if (StringUtil.isEmptyOrNull(extension)) {
            extension = "txt";
        }
        if (extension.startsWith(".")) {
            extension = extension.substring(1);
        }

        String dateString = EDateTimeFormat.DATE_TIME_PATTERN_DDMMMYYY_WITH_MILLISECONDS.format(Calendar.getInstance().getTime());
        String title = prefix + "." + dateString + "." + extension;
        return title;
    }

    public AbiTempDataRecord tempDataWrite(String tempDataId, String lineType, String message) {

        Integer tempLineNumber = lineNumberLookup.get(tempDataId);
        Integer lineNumber = 1;
        if (tempLineNumber != null){
           lineNumber = tempLineNumber;
        } else {
            tempLineNumber = lineNumber;
        }

        lineNumber++;
        lineNumberLookup.put(tempDataId, lineNumber);

        return abiTempDataRecordDao.createNewRecord(tempDataId, tempLineNumber, lineType, message);
    }

    public List<AbiTempDataRecord> getRecordsByTempDataId(AbiTempData tempData) {
        List<AbiTempDataRecord> lines = new ArrayList<AbiTempDataRecord>();
        lines.addAll(abiTempDataRecordDao.getHeaderByTempDataId(tempData.tempDataId));
        lines.addAll(abiTempDataRecordDao.getRecordsByTempDataId(tempData.tempDataId));
        lines.addAll(abiTempDataRecordDao.getFooterByTempDataId(tempData.tempDataId));

        return lines;
    }

    public List<String> getDataByTempDataId(String tempDataId) {
        List<String> results = new ArrayList<>();


        List<AbiTempDataRecord> lines = abiTempDataRecordDao.getHeaderByTempDataId(tempDataId);
        for (AbiTempDataRecord record : lines) {
            results.add(record.dataRecord);
        }
        lines = abiTempDataRecordDao.getRecordsByTempDataId(tempDataId);
        for (AbiTempDataRecord record : lines) {
            results.add(record.dataRecord);
        }
        lines = abiTempDataRecordDao.getFooterByTempDataId(tempDataId);
        for (AbiTempDataRecord record : lines) {
            results.add(record.dataRecord);
        }
        return results;
    }

    public void deleteTempData(AbiTempData tempData) {
        deleteTempData(tempData.tempDataId);
    }

    public void deleteTempData(String tempDataId) {
        abiTempDataRecordDao.deleteRecordsByTempDataId(tempDataId);
        abiTempDataDao.deleteByTempDataId(tempDataId);

        Integer tempLineNumber = lineNumberLookup.get(tempDataId);
        if (tempLineNumber != null) {
            lineNumberLookup.remove(tempDataId);
        }
    }

    public void generateAndUploadSpreadsheet(AbiTempData tempData, String[] requestIds, EAbiFileType abiFileType) throws IOException {

        String tempDirName = abiConfigurationManager.getAbiTempDirectory();

        String filename = tempDirName + "\\" + tempData.title;
        filename = FilenameUtils.normalize(filename);
        abiTaskHistoryManager.info(tempData.category, tempData.requestId, "Writing spreadsheet to file: " + filename);
        Path filePath = Paths.get(filename);
        List<AbiTempDataRecord> lines = getRecordsByTempDataId(tempData);

        abiTaskHistoryManager.logInfoMessageToIdList(tempData.category, requestIds, "Writing " + lines.size() + " lines to file.");

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE)) {
            int lineNumber = 0;
            for (AbiTempDataRecord line : lines) {
                if ((lineNumber % 25) == 0) {
                    abiTaskHistoryManager.logInfoMessageToIdList(tempData.category, requestIds, "Writing line number " + (lineNumber + 1) + " to file.");
                }
                lineNumber++;
                writer.write(line.dataRecord);
                writer.flush();
            }
            deleteTempData(tempData);
            abiTaskHistoryManager.logInfoMessageToIdList(tempData.category, requestIds, "Spreadsheet generation is complete.");
            abiTaskHistoryManager.logInfoMessageToIdList(tempData.category, requestIds, "Creating upload request.");
            abiStagingManager.createUploadAbiFileRequest(tempData.requestId, tempData.category,
                    abiFileType, filename);
            abiTaskHistoryManager.logInfoMessageToIdList(tempData.category, requestIds, "Upload request has been submitted.");
        } catch (IOException ex) {
            logger.error("An error occurred while generating the worksheet: " + ex.getMessage());
            StagingRequestQueueRecord requestRecord = stagingRequestQueueDao.findByStagingRequestId(tempData.requestId);
            requestRecord.status = StagingRequestStatusType.ERROR;
            requestRecord.notes = "Error writing temp file " + filePath.toString() + ".";
            stagingRequestQueueDao.update(requestRecord);
            throw ex;
        }
    }
}
