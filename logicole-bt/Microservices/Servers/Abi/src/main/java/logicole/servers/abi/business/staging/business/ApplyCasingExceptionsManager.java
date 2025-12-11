package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.staging.ABiStagingUtility;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.dao.ConfigurationDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class ApplyCasingExceptionsManager extends BaseManager {
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private ABiFileManager abiFileManager;
    @Inject
    private ABiStagingUtility spreadsheetUtility;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private PostProcessManager postProcessManager;
    @Inject
    private ConfigurationDao abiConfigurationDao;
    @Inject
    private JSONUtil jsonUtil;

    public ABiManagerUploadFileBuilder applyCasingExceptions (StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        logMessage(category, requestRecord.requestId, "Starting Promote Approval Candidates Request...");

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = applyCasingExceptions(category, requestRecord);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        logMessage(category, requestRecord.requestId, "Promote Approval Candidates Request is complete.");
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }
    private ABiManagerUploadFileBuilder applyCasingExceptions(String category, StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;

        List<String> idList = getEnabledDataSourceRecordIds();
        int listSize = idList.size();
        logMessage(category, requestId, "Number of records to examine:" + listSize);

        String filename = abiFileManager.generateTempFilename("ApplyCasingExceptionsResults.", "tsv");
        spreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        long updatedRecordCount = 0;
        long notUpdatedRecordCount = 0;

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeApplyCasingExceptionsHeader(writer);
            int chunkSize = 1000;
            int statusReportSize = 100;
            for (int i = 0; i < listSize; i += chunkSize) {
                int startIndex = i;
                int endIndex = startIndex + chunkSize;
                if (endIndex > listSize) {
                    endIndex = listSize;
                }

                requestRecord.notes = "Processing Record " + (startIndex + 1);
                stagingRequestQueueDao.update(requestRecord);
                List<String> subList = idList.subList(startIndex, endIndex);
                List<AbiCatalogStaging> records = abiCatalogStagingDao.findByIds(subList);

                int innerCount = startIndex;
                for (AbiCatalogStaging record : records) {
                    if ((innerCount % statusReportSize) == 0) {
                        spreadsheetUtility.reportStatus(category, requestId, innerCount, requestRecord);
                    }

                    AbiCatalogStaging recordToUpdate = objectMapper.getObject(AbiCatalogStaging.class, record);
                    boolean recordWasUpdated = applyCasingExceptionsToRecord(recordToUpdate);
                    if (recordWasUpdated) {
                        writeUpdatedRecordInfo(writer, recordToUpdate);
                        updatedRecordCount++;
                    } else {
                        writeSkippedRecordInfo(writer, recordToUpdate);
                        notUpdatedRecordCount++;
                    }
                    requestRecord.notes = "Staging Records Updated: " + updatedRecordCount + ", Skipped: " + notUpdatedRecordCount;
                    stagingRequestQueueDao.update(requestRecord);
                    innerCount++;
                }
            }
            logMessage(category, requestId, "Apply Casing Exceptions Summary:");
            logMessage(category, requestId, ">   Number of records updated: " + updatedRecordCount);
            logMessage(category, requestId, ">   Number of records skipped: " + notUpdatedRecordCount);

            requestRecord.notes = "Apply Casing Exceptions Request Complete. Updated: " + updatedRecordCount +
                    ", Skipped: " + notUpdatedRecordCount;
            stagingRequestQueueDao.update(requestRecord);
            spreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyCasingExceptionsResults;
        } catch (IOException ex) {
            logger.error("An error occurred while writing the Apply Casing Exceptions Detail Spreadsheet: " + ex.getMessage());
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    protected List<String> getEnabledDataSourceRecordIds() {
        List<String> applyCasingSources = StringUtil.convertCsvToList(abiConfigurationDao.getValue("applyCasingRules"), StringUtil.EIncludeEmpty.No);
        return abiCatalogStagingDao.getIdsForSources(applyCasingSources);
    }

    protected void writeApplyCasingExceptionsHeader(BufferedWriter writer) throws IOException {
        String[] headerFields = new String[]{
                "Date",
                "Result",
                "StagingRecordId",
                "Enterprise Product Identifier",
                "Short Item Description"
        };
        writer.write(String.join("\t", headerFields) + "\r\n");
        writer.flush();
    }

    protected boolean applyCasingExceptionsToRecord(AbiCatalogStaging recordToUpdate) {
        boolean updated = true;
        try {
            String beforeString = jsonUtil.serialize(recordToUpdate);
            // does this cover all fields that need title cased?
            AbiCatalogStaging afterUpdate = (AbiCatalogStaging) postProcessManager.applyFormatting(recordToUpdate);
            String afterString = jsonUtil.serialize(afterUpdate);
            if (!Objects.equals(beforeString, afterString)) {
                abiCatalogStagingDao.findOneAndReplace(afterUpdate);
            } else {
                updated = false;
            }
        } catch (IOException ex) {
            logger.error("ERROR serializing AbiCatalogStagingRecord: " + ex.getClass().getName() + " -> " + ex.getMessage());
            updated = false;
        }
        return updated;
    }

    protected void writeUpdatedRecordInfo(BufferedWriter writer, AbiCatalogStaging recordToUpdate) throws IOException {
        writeDetailRecord(writer, "UPDATED", recordToUpdate);
    }

    protected void writeSkippedRecordInfo(BufferedWriter writer, AbiCatalogStaging recordToUpdate) throws IOException {
        writeDetailRecord(writer, "SKIPPED", recordToUpdate);
    }

    private void writeDetailRecord(BufferedWriter writer, String result, AbiCatalogStaging record) throws IOException {
        String id = record.getId();
        String entProdId = record.enterpriseProductIdentifier;
        String shortItemDescription = record.shortItemDescription;

        Integer siteCount = record.siteCount;

        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(result);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(id));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(entProdId));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(shortItemDescription));
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    protected void logMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }
}
