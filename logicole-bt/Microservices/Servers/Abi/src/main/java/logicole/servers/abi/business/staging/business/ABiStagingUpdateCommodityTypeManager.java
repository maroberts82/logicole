package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.staging.ABiStagingUtility;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.business.staging.ApprovalManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.CommodityTypeDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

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
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

;

@ApplicationScoped
public class ABiStagingUpdateCommodityTypeManager extends BaseManager {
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
    private ABiStagingUtility abiSpreadsheetUtility;
    @Inject
    private ApprovalManager approvalManager;
    @Inject
    private CommodityTypeDao commodityTypeDao;

    public ABiManagerUploadFileBuilder updateCommodityTypeAttributes(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        logMessage(category, requestRecord.requestId, "Starting ABi Staging Update Commodity Type Attributes Request...");

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = updateCommodityTypeAttributes(category, requestRecord);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        logMessage(category, requestRecord.requestId, "ABi Staging Update Commodity Type Attributes Request is complete.");
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    protected ABiManagerUploadFileBuilder updateCommodityTypeAttributes(String category, StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        List<String> idList = abiCatalogStagingDao.getUnspscCodeRecordIds();
        int listSize = idList.size();
        logMessage(category, requestId, "Number of records with an UNSPSC Code to examine: " + listSize);

        String filename = abiFileManager.generateTempFilename("ApplyCommodityTypeAttributeInfoResults", "tsv");
        abiSpreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        long updatedRecordCount = 0;
        long notUpdatedRecordCount = 0;
        long notInCommodityTypeTable = 0;
        Integer lastUnspscClassProcessed = null;
        String lastCommodityType = null;

        HashMap<Integer, String> commodityTypeLookup = createCommodityTypeLookup();
        List<String> missingCodes = new ArrayList<>();

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeUpdateCommodityTypeAttributeHeader(writer);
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
                        abiSpreadsheetUtility.reportStatus(category, requestId, innerCount, requestRecord);
                    }
                    Integer unspscCode = record.unspscCode;
                    Integer classCode = unspscCode - (unspscCode % 100);
                    if (!commodityTypeLookup.containsKey(lastUnspscClassProcessed)) {
                        lastCommodityType = commodityTypeLookup.get(classCode);
                        if (lastCommodityType == null) {
                            writeApplyCommodityTypeAttributeMessage(writer, "MISSING UNSPSC CODE",
                                    record.enterpriseProductIdentifier,
                                    record.unspscCode,
                                    classCode,
                                    "",
                                    "");
                            notInCommodityTypeTable++;
                            if (!missingCodes.contains(classCode.toString())) {
                                missingCodes.add(classCode.toString());
                            }
                            continue;
                        }
                    }
                    String commodityType = record.commodityType;
                    if ((commodityType == null) || (!commodityType.equals(lastCommodityType))) {
                        writeApplyCommodityTypeAttributeMessage(writer, "UPDATED",
                                record.enterpriseProductIdentifier,
                                unspscCode,
                                classCode,
                                record.commodityType,
                                lastCommodityType);
                        String updatedFieldNote =
                                "commodityType: (Before: '" +
                                        record.commodityType +
                                        "', After: '" +
                                        lastCommodityType +
                                        "')";
                        record.commodityType = lastCommodityType;
                        approvalManager.prependApprovalNote(record,
                                "Record updated via Apply Commodity Type Attribute Info. Changed fields: " + updatedFieldNote);
                        abiCatalogStagingDao.update(record);
                        updatedRecordCount++;
                    } else {
                        writeApplyCommodityTypeAttributeMessage(writer, "UNCHANGED",
                                record.enterpriseProductIdentifier,
                                unspscCode,
                                classCode,
                                record.commodityType,
                                record.commodityType);
                        notUpdatedRecordCount++;
                    }
                    innerCount++;
                }
            }
            logMessage(category, requestId, "ABi Staging Update Commodity Type Attributes Summary:");
            logMessage(category, requestId, ">   Number of records updated: " + updatedRecordCount);
            logMessage(category, requestId, ">   Number of records not updated: " + notUpdatedRecordCount);
            logMessage(category, requestId, ">   UNSPSC Class Codes not found: " + notInCommodityTypeTable);

            String missingCodeList = String.join(",", missingCodes);
            logMessage(category, requestId, "Missing CommodityType UNSPSC Code Summary:");
            logMessage(category, requestId, ">   Count: " + missingCodeList.length());
            logMessage(category, requestId, ">   Missing Codes: [ " + missingCodeList + " ]");

            requestRecord.notes = "Update Attributes Complete. Updated: " + updatedRecordCount +
                    ", Not Updated: " + notUpdatedRecordCount +
                    ", Not Found: " + notInCommodityTypeTable;
            stagingRequestQueueDao.update(requestRecord);
            abiSpreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyCommodityTypeAttributeInfoResults;
        } catch (IOException ex) {
            logger.error("An error occurred while writing the apply Commodity Type Attribute Detail Spreadsheet: " + ex.getMessage());
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    private HashMap<Integer, String> createCommodityTypeLookup() {
        HashMap<Integer, String> lookup = new HashMap<>();
        List<CommodityType> records = commodityTypeDao.getAllData();
        for (CommodityType record : records) {
            if (!record.get_isDeleted()) {
                lookup.put(record.unspscCode, record.commodityType);
            }
        }
        return lookup;
    }

    protected void logMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }

    private void writeUpdateCommodityTypeAttributeHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("Date");
        sb.append("\t");
        sb.append("Result");
        sb.append("\t");
        sb.append("Enterprise Product Identifier");
        sb.append("\t");
        sb.append("UNSPSC Code:");
        sb.append("\t");
        sb.append("UNSPSC Class:");
        sb.append("\t");
        sb.append("Old Commodity Type Value");
        sb.append("\t");
        sb.append("New Commodity Type Value");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeApplyCommodityTypeAttributeMessage(BufferedWriter writer,
                                                         String result, String enterpriseProductIdentifier,
                                                         Integer unspscCode, Integer unspscClass,
                                                         String oldCommodityTypeValue,
                                                         String newCommodityTypeValue) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(result);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(enterpriseProductIdentifier));
        sb.append("\t");
        sb.append(StringUtil.replaceNullWithEmptyString(unspscCode));
        sb.append("\t");
        sb.append(StringUtil.replaceNullWithEmptyString(unspscClass));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(oldCommodityTypeValue));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(newCommodityTypeValue));
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
}
