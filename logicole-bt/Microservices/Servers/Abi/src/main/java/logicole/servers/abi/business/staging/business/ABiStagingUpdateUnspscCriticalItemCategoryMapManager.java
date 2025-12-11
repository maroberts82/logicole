package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.UnspscCriticalItemCategoryMap;
import logicole.common.datamodels.abi.staging.ABiManagerUploadFileBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.EAbiFileType;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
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
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;
import logicole.servers.abi.dao.staging.UnspscCriticalItemCategoryMapDao;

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
public class ABiStagingUpdateUnspscCriticalItemCategoryMapManager extends BaseManager {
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
    private UnspscCriticalItemCategoryMapDao unspscCriticalItemCategoryMapDao;


    public ABiManagerUploadFileBuilder updateUnspscCriticalItemCategoryMapAttributes(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        logMessage(category, requestRecord.requestId, "Starting ABi Staging Update UNSPSC Critical Item Category Map Attributes Request...");

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = updateUnspscCriticalItemCategoryMapAttributes(category, requestRecord);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        logMessage(category, requestRecord.requestId, "ABi Staging Update UNSPSC Critical Item Category Map Attributes Request is complete.");
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder updateUnspscCriticalItemCategoryMapAttributes(String category, StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        List<String> idList = abiCatalogStagingDao.getUnspscCodeRecordIds();
        int listSize = idList.size();
        logMessage(category, requestId, "Number of records with an Unspsc Code to examine: " + listSize);

        String filename = abiFileManager.generateTempFilename("ApplyUnspscCriticalItemCategoryMapAttributeInfoResults", "tsv");
        abiSpreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        long updatedRecordCount = 0;
        long notUpdatedRecordCount = 0;
        long notInUnspscIdCriticalItemCategoryMapTable = 0;

        HashMap<Integer, UnspscCriticalItemCategoryMap> unspscCriticalItemCategoryMapLookup = createUnspscCriticalItemCategoryMapLookup();
        List<String> missingCodes = new ArrayList<>();

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeUpdateUnspscCriticalItemCategoryMapAttributeHeader(writer);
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
                    if (!unspscCriticalItemCategoryMapLookup.containsKey(unspscCode)) {
                        writeApplyUnspscCriticalItemCategoryMapAttributeMessage(writer, "MISSING Unspsc CODE",
                                record.enterpriseProductIdentifier,
                                unspscCode,
                                null,
                                null);
                        notInUnspscIdCriticalItemCategoryMapTable++;
                        if (!missingCodes.contains(unspscCode.toString())) {
                            missingCodes.add(unspscCode.toString());
                        }
                        continue;
                    }
                    String criticalItemCategoryId =  (record.criticalItemCategoryRef == null) ? null: record.criticalItemCategoryRef.id;
                    UnspscCriticalItemCategoryMap mappingRecord = unspscCriticalItemCategoryMapLookup.get(unspscCode);
                    if ((criticalItemCategoryId == null) || (taxonomyDataIsDifferent(record, mappingRecord))) {
                        writeApplyUnspscCriticalItemCategoryMapAttributeMessage(writer, "UPDATED",
                                record.enterpriseProductIdentifier,
                                unspscCode,
                                record,
                                mappingRecord);
                        String updatedFieldNote = buildUpdatedFields(record, mappingRecord);
                        record.criticalItemCategoryRef.id = mappingRecord.criticalItemCategoryRef.id;
                        record.criticalItemCategoryRef.name = mappingRecord.criticalItemCategoryRef.name;

                        approvalManager.prependApprovalNote(record,
                                "Record updated via Apply Generic ID UNSPSC Map Attribute Info. Changed fields: " + updatedFieldNote);
                        abiCatalogStagingDao.update(record);
                        updatedRecordCount++;
                    } else {
                        writeApplyUnspscCriticalItemCategoryMapAttributeMessage(writer, "UNCHANGED",
                                record.enterpriseProductIdentifier,
                                unspscCode,
                                record,
                                mappingRecord);
                        notUpdatedRecordCount++;
                    }
                    innerCount++;
                }
            }
            logMessage(category, requestId, "ABi Staging Update Generic Id UNSPSC Map Attributes Summary:");
            logMessage(category, requestId, ">   Number of records updated: " + updatedRecordCount);
            logMessage(category, requestId, ">   Number of records not updated: " + notUpdatedRecordCount);
            logMessage(category, requestId, ">   Unspsc Codes not found: " + notInUnspscIdCriticalItemCategoryMapTable);

            String missingCodeList = String.join(",", missingCodes);
            logMessage(category, requestId, "Missing Unspsc Code Summary:");
            logMessage(category, requestId, ">   Count: " + missingCodeList.length());
            logMessage(category, requestId, ">   Missing Codes: [ " + missingCodeList + " ]");

            requestRecord.notes = "Update Attributes Complete. Updated: " + updatedRecordCount +
                    ", Not Updated: " + notUpdatedRecordCount +
                    ", Not Found: " + notInUnspscIdCriticalItemCategoryMapTable;
            stagingRequestQueueDao.update(requestRecord);
            abiSpreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyUnspscCriticalItemCategoryMapAttributeInfoResults;
        } catch (IOException ex) {
            logger.error("An error occurred while writing the apply UNSPSC Critical Item Category Map Attribute Detail Spreadsheet: " + ex.getMessage());
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    private String buildUpdatedFields(AbiCatalogStaging record, UnspscCriticalItemCategoryMap mappingRecord) {
        String afterPart = "', After: '";
        StringBuilder sb = new StringBuilder(100);
        sb.append("criticalItemCategoryRef.id: (Before: ");
        sb.append(record.criticalItemCategoryRef.id);
        sb.append(afterPart);
        sb.append(mappingRecord.criticalItemCategoryRef.id);
        sb.append("), ");

        sb.append("criticalItemCategoryRef.name: (Before: '");
        sb.append(record.criticalItemCategoryRef.name);
        sb.append(afterPart);
        sb.append(mappingRecord.criticalItemCategoryRef.name);
        sb.append("'), ");

        return sb.toString();
    }

    private HashMap<Integer, UnspscCriticalItemCategoryMap> createUnspscCriticalItemCategoryMapLookup() {
        HashMap<Integer, UnspscCriticalItemCategoryMap> lookup = new HashMap<>();
        List<UnspscCriticalItemCategoryMap> records = unspscCriticalItemCategoryMapDao.getAllData();
        for (UnspscCriticalItemCategoryMap record : records) {
            if (!record.get_isDeleted()) {
                lookup.put(record.unspscCode, record);
            }
        }
        return lookup;
    }

    protected void logMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }

    private boolean taxonomyDataIsDifferent(AbiCatalogStaging record,
                                            UnspscCriticalItemCategoryMap mappingRecord) {
        boolean taxonomyDataIsDifferent = false;

        if ((record == null) && (mappingRecord != null)) return true;
        if ((record != null) && (mappingRecord == null)) return true;
        if (record == null)  return false;

        if (
            (!StringUtil.safeEquals(record.criticalItemCategoryRef.id, mappingRecord.criticalItemCategoryRef.id)) ||
            (!StringUtil.safeEquals(record.criticalItemCategoryRef.name, mappingRecord.criticalItemCategoryRef.name))
        ){
                taxonomyDataIsDifferent = true;
        }

        return taxonomyDataIsDifferent;
    }

    private void writeUpdateUnspscCriticalItemCategoryMapAttributeHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("Date");
        sb.append("\t");
        sb.append("Result");
        sb.append("\t");
        sb.append("Enterprise Product Identifier");
        sb.append("\t");
        sb.append("UNSPSC Code:");
        sb.append("\t");
        sb.append("Old Critical Item Category Id:");
        sb.append("\t");
        sb.append("New Critical Item Category Id:");
        sb.append("\t");
        sb.append("Old Critical Item Category Name:");
        sb.append("\t");
        sb.append("New Critical Item Category Name:");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeApplyUnspscCriticalItemCategoryMapAttributeMessage(BufferedWriter writer,
                                                              String result, String enterpriseProductIdentifier,
                                                              Integer unspscCode,
                                                              AbiCatalogStaging stagingRecord,
                                                              UnspscCriticalItemCategoryMap mappingRecord) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(result);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(enterpriseProductIdentifier));
        sb.append("\t");
        sb.append(StringUtil.replaceNullWithEmptyString(unspscCode));
        sb.append("\t");
        sb.append((stagingRecord != null) ? //get rid of unspsc and replace with criticalItemCategoryRef
                StringUtil.doubleQuote(stagingRecord.criticalItemCategoryRef.id) :
                "");
        sb.append("\t");
        sb.append((mappingRecord != null) ?
                StringUtil.doubleQuote(mappingRecord.criticalItemCategoryRef.id) :
                "");

        sb.append("\t");
        sb.append((stagingRecord != null) ?
                StringUtil.doubleQuote(stagingRecord.criticalItemCategoryRef.name) :
                "");
        sb.append("\t");
        sb.append((mappingRecord != null) ?
                StringUtil.doubleQuote(mappingRecord.criticalItemCategoryRef.name) :
                "");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
}
