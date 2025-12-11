package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.GenericIdUnspscMap;
import logicole.common.datamodels.abi.staging.ABiManagerUploadFileBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.EAbiFileType;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.taxonomy.UnspscLevelDetails;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.staging.ABiStagingUtility;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.business.staging.ApprovalManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.GenericIdUnspscMapDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;
import logicole.servers.abi.dao.taxonomy.ABiTaxonomyDao;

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
public class ABiStagingUpdateGenericIdUnspscMapManager extends BaseManager {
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
    private GenericIdUnspscMapDao genericIdUnspscMapDao;
    @Inject
    private ABiTaxonomyDao abiTaxonomyDao;


    private static final String COMMODITY = "commodity";

    public ABiManagerUploadFileBuilder updateGenericIdUnspscMapAttributes(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        logMessage(category, requestRecord.requestId, "Starting ABi Staging Update Generic ID UNSPSC Map Attributes Request...");

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = updateGenericIdUnspscMapAttributes(category, requestRecord);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        logMessage(category, requestRecord.requestId, "ABi Staging Update Generic ID UNSPSC Map Attributes Request is complete.");
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder updateGenericIdUnspscMapAttributes(String category, StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        List<String> idList = abiCatalogStagingDao.getGenericIdRecordIds();
        int listSize = idList.size();
        logMessage(category, requestId, "Number of records with an GenericId Code to examine: " + listSize);

        String filename = abiFileManager.generateTempFilename("ApplyGenericIdUnspscMapAttributeInfoResults", "tsv");
        abiSpreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        long updatedRecordCount = 0;
        long notUpdatedRecordCount = 0;
        long notInGenericIdUnspscMapTable = 0;

        HashMap<Integer, GenericIdUnspscMap> genericIdUnspscMapLookup = createGenericIdUnspscMapLookup();
        List<String> missingCodes = new ArrayList<>();

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeUpdateGenericIdUnspscMapAttributeHeader(writer);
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
                    Integer genericId = record.genericId;
                    if (!genericIdUnspscMapLookup.containsKey(genericId)) {
                        writeApplyGenericIdUnspscMapAttributeMessage(writer, "MISSING GenericId CODE",
                                record.enterpriseProductIdentifier,
                                genericId,
                                null,
                                null);
                        notInGenericIdUnspscMapTable++;
                        if (!missingCodes.contains(genericId.toString())) {
                            missingCodes.add(genericId.toString());
                        }
                        continue;
                    }
                    Integer unspscCode = record.unspscCode;
                    GenericIdUnspscMap mappingRecord = genericIdUnspscMapLookup.get(genericId);
                    if (mappingRecord != null && mappingRecord.unspscRef != null) {

                        UnspscLevelDetails unspscLevelDetails = abiTaxonomyDao.getTaxonomyLevelDetails(COMMODITY, mappingRecord.unspscRef.commodityId);

                        if ((unspscCode == null) || (taxonomyDataIsDifferent(record, unspscLevelDetails))) {
                            writeApplyGenericIdUnspscMapAttributeMessage(writer, "UPDATED",
                                    record.enterpriseProductIdentifier,
                                    genericId,
                                    record,
                                    mappingRecord);

                            String updatedFieldNote = buildUpdatedFields(record, unspscLevelDetails);
                            record.unspscCode = Integer.parseInt(unspscLevelDetails.levelId);
                            record.unspscSegment = unspscLevelDetails.segmentTitle;
                            record.unspscFamily = unspscLevelDetails.familyTitle;
                            record.unspscClass = unspscLevelDetails.classTitle;
                            record.unspscCommodity = unspscLevelDetails.commodityTitle;

                            approvalManager.prependApprovalNote(record,
                                    "Record updated via Apply Generic ID UNSPSC Map Attribute Info. Changed fields: " + updatedFieldNote);
                            abiCatalogStagingDao.update(record);
                            updatedRecordCount++;
                        } else {
                            writeApplyGenericIdUnspscMapAttributeMessage(writer, "UNCHANGED",
                                    record.enterpriseProductIdentifier,
                                    genericId,
                                    record,
                                    mappingRecord);
                            notUpdatedRecordCount++;
                        }
                    } else {
                        writeApplyGenericIdUnspscMapAttributeMessage(writer, "UNCHANGED",
                                record.enterpriseProductIdentifier,
                                genericId,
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
            logMessage(category, requestId, ">   Generic Id Codes not found: " + notInGenericIdUnspscMapTable);

            String missingCodeList = String.join(",", missingCodes);
            logMessage(category, requestId, "Missing Generic Id Code Summary:");
            logMessage(category, requestId, ">   Count: " + missingCodeList.length());
            logMessage(category, requestId, ">   Missing Codes: [ " + missingCodeList + " ]");

            requestRecord.notes = "Update Attributes Complete. Updated: " + updatedRecordCount +
                    ", Not Updated: " + notUpdatedRecordCount +
                    ", Not Found: " + notInGenericIdUnspscMapTable;
            stagingRequestQueueDao.update(requestRecord);
            abiSpreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyGenericIdUnspscMapAttributeInfoResults;
        } catch (IOException ex) {
            logger.error("An error occurred while writing the apply Generic Id UNSPSC Map Attribute Detail Spreadsheet: " + ex.getMessage());
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    private String buildUpdatedFields(AbiCatalogStaging record, UnspscLevelDetails mappingRecord) {
        String afterPart = "', After: '";
        StringBuilder sb = new StringBuilder(100);
        sb.append("unspscCode: (Before: ");
        sb.append(record.unspscCode);
        sb.append(afterPart);
        sb.append(mappingRecord.levelId);
        sb.append("), ");

        sb.append("unspscSegment: (Before: '");
        sb.append(record.unspscSegment);
        sb.append(afterPart);
        sb.append(mappingRecord.segmentTitle);
        sb.append("'), ");

        sb.append("unspscFamily: (Before: '");
        sb.append(record.unspscFamily);
        sb.append(afterPart);
        sb.append(mappingRecord.familyTitle);
        sb.append("'), ");

        sb.append("unspscClass: (Before: '");
        sb.append(record.unspscClass);
        sb.append(afterPart);
        sb.append(mappingRecord.classTitle);
        sb.append("'), ");

        sb.append("unspscCommodity: (Before: '");
        sb.append(record.unspscCommodity);
        sb.append(afterPart);
        sb.append(mappingRecord.commodityTitle);
        sb.append("')");

        return sb.toString();
    }

    private HashMap<Integer, GenericIdUnspscMap> createGenericIdUnspscMapLookup() {
        HashMap<Integer, GenericIdUnspscMap> lookup = new HashMap<>();
        List<GenericIdUnspscMap> records = genericIdUnspscMapDao.getAllData();
        for (GenericIdUnspscMap record : records) {
            if (!record.get_isDeleted()) {
                lookup.put(record.genericId, record);
            }
        }
        return lookup;
    }

    protected void logMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }

    private boolean taxonomyDataIsDifferent(AbiCatalogStaging record,
                                            UnspscLevelDetails mappingRecord) {
        boolean taxonomyDataIsDifferent = false;

        if ((record == null) && (mappingRecord != null)) return true;
        if ((record != null) && (mappingRecord == null)) return true;
        if (record == null)  return false;

        if (
            (!NumberUtil.safeEquals(record.unspscCode, Integer.parseInt(mappingRecord.levelId))) ||
            (!StringUtil.safeEquals(record.unspscSegment, mappingRecord.segmentTitle)) ||
            (!StringUtil.safeEquals(record.unspscFamily, mappingRecord.familyTitle)) ||
            (!StringUtil.safeEquals(record.unspscClass, mappingRecord.classTitle)) ||
            (!StringUtil.safeEquals(record.unspscCommodity, mappingRecord.commodityTitle))
        ){
                taxonomyDataIsDifferent = true;
        }

        return taxonomyDataIsDifferent;
    }

    private void writeUpdateGenericIdUnspscMapAttributeHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("Date");
        sb.append("\t");
        sb.append("Result");
        sb.append("\t");
        sb.append("Enterprise Product Identifier");
        sb.append("\t");
        sb.append("Generic Id:");
        sb.append("\t");
        sb.append("Old UNSPSC Code:");
        sb.append("\t");
        sb.append("New UNSPSC Code:");
        sb.append("\t");
        sb.append("Old UNSPSC Segment:");
        sb.append("\t");
        sb.append("New UNSPSC Segment:");
        sb.append("\t");
        sb.append("Old UNSPSC Family:");
        sb.append("\t");
        sb.append("New UNSPSC Family:");
        sb.append("\t");
        sb.append("Old UNSPSC Class:");
        sb.append("\t");
        sb.append("New UNSPSC Class:");
        sb.append("\t");
        sb.append("Old UNSPSC Commodity:");
        sb.append("\t");
        sb.append("New UNSPSC Commodity:");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeApplyGenericIdUnspscMapAttributeMessage(BufferedWriter writer,
                                                              String result, String enterpriseProductIdentifier,
                                                              Integer genericId,
                                                              AbiCatalogStaging stagingRecord,
                                                              GenericIdUnspscMap mappingRecord) throws IOException {
        UnspscLevelDetails unspscLevelDetails = null;
        if (mappingRecord != null) {
            unspscLevelDetails = abiTaxonomyDao.getTaxonomyLevelDetails(COMMODITY, mappingRecord.unspscRef.commodityId);
        }
        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(result);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(enterpriseProductIdentifier));
        sb.append("\t");
        sb.append(StringUtil.replaceNullWithEmptyString(genericId));
        sb.append("\t");
        sb.append((stagingRecord != null) ?
                StringUtil.replaceNullWithEmptyString(stagingRecord.unspscCode) :
                "");
        sb.append("\t");
        sb.append((unspscLevelDetails != null) ?
                StringUtil.replaceNullWithEmptyString(Integer.parseInt(unspscLevelDetails.levelId)) :
                "");

        sb.append("\t");
        sb.append((stagingRecord != null) ?
                StringUtil.doubleQuote(stagingRecord.unspscSegment) :
                "");
        sb.append("\t");
        sb.append((unspscLevelDetails != null) ?
                StringUtil.doubleQuote(unspscLevelDetails.segmentTitle) :
                "");

        sb.append("\t");
        sb.append((stagingRecord != null) ?
                StringUtil.doubleQuote(stagingRecord.unspscFamily) :
                "");
        sb.append("\t");
        sb.append((unspscLevelDetails != null) ?
                StringUtil.doubleQuote(unspscLevelDetails.familyTitle) :
                "");

        sb.append("\t");
        sb.append((stagingRecord != null) ?
                StringUtil.doubleQuote(stagingRecord.unspscClass) :
                "");
        sb.append("\t");
        sb.append((unspscLevelDetails != null) ?
                StringUtil.doubleQuote(unspscLevelDetails.classTitle) :
                "");

        sb.append("\t");
        sb.append((stagingRecord != null) ?
                StringUtil.doubleQuote(stagingRecord.unspscCommodity) :
                "");
        sb.append("\t");
        sb.append((unspscLevelDetails != null) ?
                StringUtil.doubleQuote(unspscLevelDetails.commodityTitle) :
                "");

        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
}
