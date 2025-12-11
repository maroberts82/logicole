package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.UnspscCriticalItemCategoryMap;
import logicole.common.datamodels.abi.collection.CollectionValidationResult;
import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.EnterpriseProductIdentifierTypeConstants;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.datamodels.abi.types.StagingRequestType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.EnterpriseCatalogLookupDataManager;
import logicole.servers.abi.business.referencedata.ABiCollectionManager;
import logicole.servers.abi.business.referencedata.BusinessManager;
import logicole.servers.abi.business.staging.business.ABiStagingRequestQueueManager;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;
import logicole.servers.abi.dao.staging.UnspscCriticalItemCategoryMapDao;
import org.bson.Document;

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
public class DataUploadUpdateManager extends BaseManager {
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private AbiTaskHistoryManager aBiTaskHistoryManager;
    @Inject
    private ABiCollectionManager abiCollectionManager;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private ABiFileManager abiFileManager;
    @Inject
    private ABiStagingUtility abiSpreadsheetUtility;
    @Inject
    private UnspscCriticalItemCategoryMapDao unspscCriticalItemCategoryMapDao;

    @Inject
    private EnterpriseCatalogLookupDataManager enterpriseCatalogLookupDataManager;
    @Inject
    private BusinessManager businessManager;


    public ABiManagerUploadFileBuilder processDataUploadFile(StagingRequestQueueRecord requestRecord) throws ApplicationException {
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);

        String collectionName = null;
        switch (requestRecord.requestType) {
            case StagingRequestType.PROCESS_HCPCS_IMPLANT_UPLOAD:
                collectionName = "hcpcsImplant";
                break;
            case StagingRequestType.PROCESS_COMMODITY_TYPE_UPLOAD:
                collectionName = "commodityType";
                break;
            case StagingRequestType.PROCESS_GENERIC_ID_UNSPSC_MAP_UPLOAD:
                collectionName = "genericIdUnspscMap";
                break;
            case StagingRequestType.PROCESS_MMC_NSN_MAP_UPLOAD:
                collectionName = "mmcNsnMap";
                break;
            case StagingRequestType.PROCESS_ITEM_RESEARCH_UPLOAD:
                collectionName = "abiCatalogStaging";
                break;
            default:
                throw new IllegalArgumentException("Specified request type of " + requestRecord.requestType +
                        " is not valid.");
        }
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = processUploadFile(category, requestRecord, collectionName, requestRecord.argumentList.get(0));

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        requestRecord.notes = "Upload File Processing is complete.";
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder processUploadFile(String category, StagingRequestQueueRecord requestRecord, String databaseCollectionName, String filenameToProcess) throws ApplicationException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        abiSpreadsheetUtility.logMessage(category, requestId, "Opening data file for processing.");
        String filename = abiFileManager.generateTempFilename("UploadData." + databaseCollectionName, "tsv");
        abiSpreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);
        Path filePath = Paths.get(filename);

        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeHeader(writer);
            List<String> lines = Files.readAllLines(Paths.get(filenameToProcess));
            int recordNumber = 1;
            int statusReportSize = 100;

            int numUpdated = 0;
            int numSkipped = 0;

            for (String line : lines) {
                if ((recordNumber % statusReportSize) == 0) {
                    abiSpreadsheetUtility.reportStatus(category, requestId, recordNumber, requestRecord);
                }
                line = line.replace("[", "").replace("]", "").trim(); // This removes the {} around arrays, I think this is wrong, maybe it's better to check for regex of only first and last occurrence
                 if (!line.isEmpty()) {
                    boolean hasTrailingComma = ((line.charAt(line.length() - 1)) == ',');
                    if (hasTrailingComma) {
                        line = line.substring(0, line.length() - 1);
                    }
                    if (!line.isEmpty()) {
                        Document doc = Document.parse(line);
                        String recordToUpdateJson = doc.toJson();
                        CollectionValidationResult validationResult = abiCollectionManager.validateBeforeUpsert(databaseCollectionName, recordToUpdateJson);
                        if (validationResult.isValid()) {
                            long count = abiCollectionManager.upsertCollectionRecord(databaseCollectionName, recordToUpdateJson);
                            if (count > 0) {
                                writeDetail(writer, "Upsert Successful.", recordToUpdateJson);
                                numUpdated++;
                            } else {
                                writeDetail(writer, "Upsert failed/No changes.", recordToUpdateJson);
                                numSkipped++;
                            }
                        } else {
                            String errors = String.join("; ", validationResult.validationMessages);
                            writeDetail(writer, "Validation Failure: " + errors, recordToUpdateJson);
                            numSkipped++;
                        }
                    }
                }
                recordNumber++;
            }
            abiSpreadsheetUtility.logMessage(category, requestId, "Completed processing data file.");
            abiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "Total Records Updated: " + numUpdated);
            abiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "Total Records Skipped: " + numSkipped);

            abiSpreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.UploadCollectionDataResults;
        } catch (Exception e) {
            // Catch all exceptions so we can log what happened
            logErrorMessage(category, requestId, "Could not process uploaded data file.", e);
        }
        return aBiManagerUploadFileBuilder;
    }

    public ABiManagerItemResearchUploadFileBuilder processItemResearchUpload (StagingRequestQueueRecord requestRecord) throws ApplicationException {
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);

        String collectionName = "abiCatalogStaging";
        ABiManagerItemResearchUploadFileBuilder aBiManagerItemResearchUploadFileBuilder = processItemResearchUploadFile(category, requestRecord, collectionName, requestRecord.argumentList.get(0));

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        requestRecord.notes = "Upload File Processing is complete.";
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerItemResearchUploadFileBuilder;
    }

    private ABiManagerItemResearchUploadFileBuilder processItemResearchUploadFile(String category, StagingRequestQueueRecord requestRecord, String databaseCollectionName, String filenameToProcess) throws ApplicationException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        ABiManagerUploadFileBuilder aBiManagerUploadFailuresFileBuilder = new ABiManagerUploadFileBuilder();
        ABiManagerItemResearchUploadFileBuilder aBiManagerItemResearchUploadFileBuilder = new ABiManagerItemResearchUploadFileBuilder(aBiManagerUploadFileBuilder, aBiManagerUploadFailuresFileBuilder);

        String requestId = requestRecord.requestId;
        abiSpreadsheetUtility.logMessage(category, requestId, "Opening data file for processing.");
        String filename = abiFileManager.generateTempFilename("UploadData." + databaseCollectionName, "tsv");
        String filenameFailures = abiFileManager.generateTempFilename("UploadFailures." + databaseCollectionName, "tsv");
        abiSpreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);
        Path filePath = Paths.get(filename);
        Path filePathFailures = Paths.get(filenameFailures);


        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)  ) {
            writeItemResearchHeader(writer);

            BufferedWriter writerFailures = Files.newBufferedWriter(filePathFailures, StandardCharsets.UTF_8, StandardOpenOption.CREATE);
            writeItemResearchTsvHeader(writerFailures);

            List<String> lines = Files.readAllLines(Paths.get(filenameToProcess));
            int recordNumber = 1;
            int statusReportSize = 100;

            int numUpdated = 0;
            int numSkipped = 0;

            for (String line : lines) {
                if ((recordNumber % statusReportSize) == 0) {
                    abiSpreadsheetUtility.reportStatus(category, requestId, recordNumber, requestRecord);
                }
                 line = line.replaceAll("^\\[", "").replaceAll("]$", "").trim();
                if (!line.isEmpty()) {
                    boolean hasTrailingComma = ((line.charAt(line.length() - 1)) == ',');
                    if (hasTrailingComma) {
                        line = line.substring(0, line.length() - 1);
                    }
                    if (!line.isEmpty()) {
                        Document doc = Document.parse(line);
                        String recordToUpdateJson = doc.toJson();
                        CollectionValidationResult validationResult = abiCollectionManager.validateBeforeUpsert(databaseCollectionName, recordToUpdateJson, false);
                        if (validationResult.isValid()) {

                            AbiCatalogStaging itemResearch = abiCollectionManager.convert(recordToUpdateJson, AbiCatalogStaging.class);

                            //handle update business
                            Business business = businessManager.checkManufacturerName(itemResearch.manufacturer);
                            if (business != null){
                                itemResearch.businessRef = business.getRef();
                                itemResearch.manufacturer = business.businessName;
                            }

                            //add criticalItemCategory from unspsc code to Detail
                            if (itemResearch.unspscCode != null) {
                                UnspscCriticalItemCategoryMap unspscCriticalItemCategoryMap = unspscCriticalItemCategoryMapDao.findByUnspscCode(itemResearch.unspscCode);
                                if (unspscCriticalItemCategoryMap != null && unspscCriticalItemCategoryMap.criticalItemCategoryRef != null) {
                                    itemResearch.criticalItemCategoryRef = unspscCriticalItemCategoryMap.criticalItemCategoryRef;
                                }
                            }

                            if (StringUtil.isEmptyOrNull(itemResearch.enterpriseProductIdentifier) ) {
                                    itemResearch.enterpriseProductIdentifier = enterpriseCatalogLookupDataManager.getProvisionalEPI(itemResearch.manufacturer, itemResearch.manufacturerCatalogNumber);
                                    itemResearch.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.Provisional;
                            }

                            ABiCatalogStagingItemResearchRecordSummary record = new ABiCatalogStagingItemResearchRecordSummary(itemResearch);
                            aBiManagerItemResearchUploadFileBuilder.add(record);

                            long count = abiCollectionManager.upsertCollectionRecord(databaseCollectionName, recordToUpdateJson);
                            if (count > 0) {
                                writeItemResearchDetail(writer, "Upsert Successful.", itemResearch);
                                numUpdated++;
                            } else {
                                writeItemResearchDetail(writer, "Upsert failed/No changes.", itemResearch);
                                writeItemResearchTsvDetail(writerFailures, itemResearch);
                                numSkipped++;
                            }
                        } else {
                            numSkipped++;
                            AbiCatalogStaging itemResearch = abiCollectionManager.convert(recordToUpdateJson, AbiCatalogStaging.class);
                            String errors = String.join("; ", validationResult.validationMessages);
                            // maybe a try catch here for very invalid itemResearch records, but let's see how it does without
                                writeItemResearchDetail(writer, "Validation Failure: " + errors, itemResearch);
                                writeItemResearchTsvDetail(writerFailures, itemResearch);
                        }
                    }
                }
                recordNumber++;
            }


            abiSpreadsheetUtility.logMessage(category, requestId, "Completed processing data file.");
            abiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "Total Records Updated: " + numUpdated);
            abiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "Total Records Skipped: " + numSkipped);

            abiSpreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");

            aBiManagerItemResearchUploadFileBuilder.aBiManagerUploadFileBuilder.category = category;
            aBiManagerItemResearchUploadFileBuilder.aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerItemResearchUploadFileBuilder.aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerItemResearchUploadFileBuilder.aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyItemResearch;

            aBiManagerItemResearchUploadFileBuilder.aBiManagerUploadFailuresFileBuilder.category = category;
            aBiManagerItemResearchUploadFileBuilder.aBiManagerUploadFailuresFileBuilder.requestId = requestId;
            aBiManagerItemResearchUploadFileBuilder.aBiManagerUploadFailuresFileBuilder.fileName = filenameFailures;
            aBiManagerItemResearchUploadFileBuilder.aBiManagerUploadFailuresFileBuilder.abiFileType = EAbiFileType.ApplyItemResearchFailures;

        } catch (Exception e) {
            // Catch all exceptions so we can log what happened
            logErrorMessage(category, requestId, "Could not process uploaded data file.", e);
        }
        return aBiManagerItemResearchUploadFileBuilder;
    }

    private void logErrorMessage(String category, String requestId, String message, Exception ex) {
        aBiTaskHistoryManager.error(category, requestId, message, ex);
    }

    protected void writeHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("Date");
        sb.append("\t");
        sb.append("Result");
        sb.append("\t");
        sb.append("JSON Data");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeDetail(BufferedWriter writer, String result, String jsonData) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(result));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(jsonData));
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
    protected void writeItemResearchHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("Date");
        sb.append("\t");
        sb.append("Result");
        sb.append("\t");
        sb.append("ENTERPRISEPRODUCTIDENTIFIER");
        sb.append("\t");
        sb.append("MANUFACTURER");
        sb.append("\t");
        sb.append("LONGITEMDESCRIPTION");
        sb.append("\t");
        sb.append("UNSPSCCODE");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
    protected void writeItemResearchTsvHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("ENTERPRISEPRODUCTIDENTIFIER").append("\t");
        sb.append("ENTERPRISEPRODUCTIDENTIFIERTYPE").append("\t");
        sb.append("MANUFACTURERNAME").append("\t");
        sb.append("MANUFACTURERCATALOGNUMBER").append("\t");
        sb.append("LONGITEMDESCRIPTION").append("\t");
        sb.append("CLINICALDESCRIPTION").append("\t");
        sb.append("SHORTITEMDESCRIPTION").append("\t");
        sb.append("UNSPSCCODE").append("\t");
        sb.append("UNSPSCSEGMENT").append("\t");
        sb.append("UNSPSCFAMILY").append("\t");
        sb.append("UNSPSCCLASS").append("\t");
        sb.append("UNSPSCCOMMODITY").append("\t");
        sb.append("NOUN").append("\t");
        sb.append("TYPE").append("\t");
        sb.append("TRADEMARK").append("\t");
        sb.append("COMPOSITION").append("\t");
        sb.append("AGE").append("\t");
        sb.append("GENDER").append("\t");
        sb.append("SIZE").append("\t");
        sb.append("LENGTHWIDTHHEIGHT1").append("\t");
        sb.append("LENGTHWIDTHHEIGHT2").append("\t");
        sb.append("DIAMETER").append("\t");
        sb.append("VOLUME").append("\t");
        sb.append("WEIGHT").append("\t");
        sb.append("LOCATION").append("\t");
        sb.append("PROPERTIES").append("\t");
        sb.append("STERILE").append("\t");
        sb.append("LATEX").append("\t");
        sb.append("DISPOSABLE").append("\t");
        sb.append("COLOR").append("\t");
        sb.append("FLAVOR").append("\t");
        sb.append("FRAGRANCE").append("\t");
        sb.append("HAZARDOUS").append("\t");
        sb.append("MISCELLANEOUS").append("\t");
        sb.append("HCPCS CODE").append("\t");
        sb.append("HCPCS DESCRIPTION").append("\t");
        sb.append("HCPCS STATUS").append("\t");
        sb.append("PRODUCTGROUP").append("\t");
        sb.append("MMCPRODUCTIDENTIFIER");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeItemResearchDetail(BufferedWriter writer, String result, AbiCatalogStaging itemResearch) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(result));
        sb.append("\t");
        if (itemResearch != null) {
            sb.append(itemResearch.enterpriseProductIdentifier);
            sb.append("\t");
            sb.append(itemResearch.enterpriseProductIdentifierType);
            sb.append("\t");
            sb.append(itemResearch.manufacturer);
            sb.append("\t");
            sb.append(itemResearch.longItemDescription);
            sb.append("\t");
            sb.append(itemResearch.unspscCode);
        } else {
            sb.append("\t");
            sb.append("\t");
            sb.append("\t");
            sb.append("\t");
        }
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
    private void writeItemResearchTsvDetail(BufferedWriter writer, AbiCatalogStaging itemResearch) throws IOException {
        if (Objects.isNull(itemResearch)) {
            writer.write("\r\n");
            writer.flush();
            return;
        }
        StringBuilder sb = new StringBuilder(100);
        appendString(sb, itemResearch.enterpriseProductIdentifier);
        appendString(sb, itemResearch.enterpriseProductIdentifierType);
        appendString(sb, itemResearch.manufacturer);
        appendString(sb, itemResearch.manufacturerCatalogNumber);
        appendString(sb, itemResearch.longItemDescription);
        appendString(sb, itemResearch.clinicalDescription);
        appendString(sb, itemResearch.shortItemDescription);
        appendInteger(sb, itemResearch.unspscCode);
        appendString(sb, itemResearch.unspscSegment);
        appendString(sb, itemResearch.unspscFamily);
        appendString(sb, itemResearch.unspscClass);
        appendString(sb, itemResearch.unspscCommodity);
        appendString(sb, itemResearch.productNoun);
        appendString(sb, itemResearch.productType);
        appendString(sb, convertStringListToString(itemResearch.trademarkBrandnames));
        appendString(sb, convertStringListToString(itemResearch.productComposition));
        appendString(sb, itemResearch.age);
        appendString(sb, itemResearch.gender);
        appendString(sb, itemResearch.sizeShape);
        appendString(sb, itemResearch.lengthWidthHeight);
        appendString(sb, itemResearch.lengthWidthHeight2);
        appendString(sb, itemResearch.diameter);
        appendString(sb, itemResearch.volume);
        appendString(sb, itemResearch.weight);
        appendString(sb, convertStringListToString(itemResearch.locations));
        appendString(sb, convertStringListToString(itemResearch.productProperties));
        appendString(sb, itemResearch.sterileNonsterile);
        appendString(sb, itemResearch.latexCode);
        appendString(sb, itemResearch.disposableReusable);
        appendString(sb, itemResearch.color);
        appendString(sb, itemResearch.flavor);
        appendString(sb, itemResearch.fragrance);
        appendString(sb, itemResearch.hazardCode);
        appendString(sb, convertStringListToString(itemResearch.miscellaneous));
        appendString(sb, itemResearch.hcpcsCode);
        appendString(sb, itemResearch.hcpcsDescription);
        appendString(sb, itemResearch.hcpcsStatus);
        appendString(sb, itemResearch.productGroup);
        appendString(sb, convertIntegerListToString(itemResearch.mmcProductIdentifiers));
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
    private static void appendString(StringBuilder builder, String s){
        if (s != null){
            builder.append(s).append("\t");
        } else{
            builder.append("\t");
        }
    }
    private static void appendInteger(StringBuilder builder, Integer i){
        if (i != null){
            builder.append(i).append("\t");
        } else{
            builder.append("\t");
        }
    }

    private String convertStringListToString(List<String> string){
       return String.join("; ", string);
    }

    private String convertIntegerListToString(List<Integer> intList) {
        if ((Objects.isNull(intList)) || (intList.isEmpty())) {
            return "";
        } else {
            StringBuilder sb = new StringBuilder();
            for (Integer intValue : intList) {
                sb.append(intValue);
                sb.append(";");
            }
            sb.deleteCharAt(sb.length() - 1);
            return sb.toString();
        }
    }
}
