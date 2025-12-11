package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.staging.ABiStagingUtility;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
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

@ApplicationScoped
public class PromoteApprovalCandidatesManager extends BaseManager {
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

    public ABiManagerUploadFileBuilder promoteApprovalCandidates(StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        logMessage(category, requestRecord.requestId, "Starting Promote Approval Candidates Request...");

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = promoteApprovalCandidates(category, requestRecord);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        logMessage(category, requestRecord.requestId, "Promote Approval Candidates Request is complete.");
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder promoteApprovalCandidates(String category, StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;

        String catalogSource = requestRecord.argumentList.get(0);
        List<String> idList = abiCatalogStagingDao.getPendingApprovalCandidateRecordIds(catalogSource);
        int listSize = idList.size();
        logMessage(category, requestId, "Number of Incomplete/Unverified InUse records (Site Count greater than 0, " +
                "Catalog Source='" + catalogSource + "'): " + listSize);

        String filename = abiFileManager.generateTempFilename("PromoteApprovalCandidatesResults." + catalogSource, "tsv");
        spreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        long updatedRecordCount = 0;
        long notUpdatedRecordCount = 0;

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writePromoteApprovalCandidatesHeader(writer);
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

                    AbiCatalogStaging recordToApprove = objectMapper.getObject(AbiCatalogStaging.class, record);
                    ApprovalRequestResult result = abiStagingManager.requestApprovalForRecord(recordToApprove);
                    if (result.recordHasValidationErrors) {
                        writeSkippedRecordInfo(writer, recordToApprove, result.messageList);
                        notUpdatedRecordCount++;
                    } else {
                        writePromotedRecordInfo(writer, result);
                        updatedRecordCount++;
                    }
                    requestRecord.notes = "Staging Records Promoted: " + updatedRecordCount + ", Skipped: " + notUpdatedRecordCount;
                    stagingRequestQueueDao.update(requestRecord);
                    innerCount++;
                }
            }
            logMessage(category, requestId, "Promote Approval Candidates Summary:");
            logMessage(category, requestId, ">   Number of records approved: " + updatedRecordCount);
            logMessage(category, requestId, ">   Number of records not approved: " + notUpdatedRecordCount);

            requestRecord.notes = "Promote Approval Candidates Complete. Promoted: " + updatedRecordCount +
                    ", Not Promoted: " + notUpdatedRecordCount;
            stagingRequestQueueDao.update(requestRecord);
            spreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.PromoteApprovalCandidatesResults;
        } catch (IOException ex) {
            logger.error("An error occurred while writing the Promote Approval Candidates Detail Spreadsheet: " + ex.getMessage());
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    private void writeSkippedRecordInfo(BufferedWriter writer, AbiCatalogStaging recordToApprove,
                                        List<String> messageList) throws IOException {
        writeDetailRecord(writer, "NOT PROMOTED", recordToApprove, messageList);
    }

    private void writePromotedRecordInfo(BufferedWriter writer, ApprovalRequestResult result) throws IOException {
        writeDetailRecord(writer, "PROMOTED", result.recordRequestingApproval, null);
    }

    private void writePromoteApprovalCandidatesHeader(BufferedWriter writer) throws IOException {
        String[] headerFields = new String[]{
                "Date",
                "Result",
                "StagingRecordId",
                "Enterprise Product Identifier",
                "Site Count",
                "Validation Messages",
        };
        writer.write(String.join("\t", headerFields) + "\r\n");
        writer.flush();
    }

    private void writeDetailRecord(BufferedWriter writer, String result, AbiCatalogStaging record,
                                   List<String> messageList) throws IOException {
        String id = record.getId();
        String entProdId = record.enterpriseProductIdentifier;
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
        sb.append(StringUtil.replaceNullWithEmptyString(siteCount));
        sb.append("\t");
        if ((messageList != null) && (!messageList.isEmpty())) {
            sb.append(StringUtil.doubleQuote(String.join("\n", messageList)));
        }
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    protected void logMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }
}