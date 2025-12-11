package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.persistence.UpdateInformation;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.dataquality.DataQualityValidationsManager;
import logicole.servers.abi.business.staging.*;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class StagingUploadUpdateManager extends BaseManager {
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Inject
    private ABiStagingUtility abiSpreadsheetUtility;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private UpdateManager updateManager;
    @Inject
    private ABiFileManager abiFileManager;
    @Inject
    private DataQualityValidationsManager dataQualityValidationsManager;
    @Inject
    private AbiStagingLookupManager abiStagingLookupManager;
    @Inject
    private FieldArrayUtility fieldArrayUtility;

    private static List<String> fieldsToIgnore;

    private List<String> configurableItemList;
    private List<String> customizableItemList;
    private List<String> implantList;
    private List<String> chargeableIndicatorList;
    private List<String> ehrIndicatorList;
    private List<String> commodityTypeList;
    private List<String> productStatusList;
    private List<String> genderList;
    private List<String> sterileNonSterileList;
    private List<String> hazardCodeList;
    private List<String> latexCodeList;
    private List<String> disposableReusableList;
    private List<String> brandGenericList;
    private List<String> deaCodeList;
    private List<String> inUseIndicatorList;

    static {
        fieldsToIgnore = new ArrayList<>();
        fieldsToIgnore.add("recordStatus");
        fieldsToIgnore.add("publishedDate");
        fieldsToIgnore.add("updatedDate");
        fieldsToIgnore.add("approvedBy");
        fieldsToIgnore.add("approvalNote");
        fieldsToIgnore.add("mergedTo");
        fieldsToIgnore.add("productComposition");
        fieldsToIgnore.add("productProperties");
        fieldsToIgnore.add("locations");
        fieldsToIgnore.add("miscellaneous");
        fieldsToIgnore.add("productImages");
        fieldsToIgnore.add("trademarkBrandnames");
        fieldsToIgnore.add("otherManufacturerNames");
        fieldsToIgnore.add("secondaryProductIdentifiers");
        fieldsToIgnore.add("packaging");
        fieldsToIgnore.add("productDocumentation");
        // Don't try to update this field in ABiCatalogRecord.updateDate() - let
        // the Business Tier DAO handle updating it.
        fieldsToIgnore.add("_metadata");
    }

    public ABiManagerUploadFileBuilder processIncomingRequest(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        String requestId = requestRecord.requestId;
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String filename = requestRecord.argumentList.get(0);
        logInfoMessage(category, requestId, "Starting update from uploaded Staging Spreadsheet.  Using file " + filename);
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = processUploadFile(category, requestId, requestRecord, filename);
        requestRecord.status = StagingRequestStatusType.COMPLETE;
        String message = "Upload File Processing is complete. Number of records processed: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalInputRecords;
        logInfoMessage(category, requestId, message);
        requestRecord.notes = message;
        logInfoMessage(category, requestId, ">     Number of records Updated: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalRecordsUpdated);
        logInfoMessage(category, requestId, "> Number of records Not Updated: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalRecordsNotUpdated);
        logInfoMessage(category, requestId, ">    Number of records Rejected: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalRecordsRejected);
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder processUploadFile(String category, String requestId,
                                                          StagingRequestQueueRecord requestRecord,
                                                          String filename) throws IOException, ApplicationException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        StagingUploadUpdateResult result = new StagingUploadUpdateResult();
        int numRecords = 0;
        loadLookupTables();

        String resultsFilename = abiFileManager.generateTempFilename("ApplyUploadStagingEditsResults", "tsv");
        abiSpreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + resultsFilename);
        Path filePath = Paths.get(resultsFilename);

        try (FileReader reader = new FileReader(filename);
             BufferedReader bufferedReader = new BufferedReader(reader);
             BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeHeader(writer);
            List<String> rejectionFileLines = new ArrayList<>();

            String inputLine = null;
            int recordNumber = 1;
            int statusReportSize = 100;
            while ((inputLine = bufferedReader.readLine()) != null) {
                if ((recordNumber % statusReportSize) == 0) {
                    abiSpreadsheetUtility.reportStatus(category, requestId, recordNumber, requestRecord);
                }
                // skip first record which is a header row
                if (numRecords > 0) {
                    EProcessInputLineStatus status = processInputLine(writer, numRecords, inputLine);
                    switch (status) {
                        case Updated:
                            result.totalRecordsUpdated++;
                            break;
                        case NotUpdated:
                            result.totalRecordsNotUpdated++;
                            break;
                        case Rejected:
                            result.totalRecordsRejected++;
                            rejectionFileLines.add(inputLine);
                            break;
                    }
                } else {
                    rejectionFileLines.add(inputLine);
                }
                numRecords++;
                recordNumber++;
            }

            abiSpreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = resultsFilename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyUploadedStagingEditsResults;

            if (rejectionFileLines.size() > 1) {
                uploadRejectedUpdatesDataFile(category, requestId, rejectionFileLines, aBiManagerUploadFileBuilder);
            }
        } catch (Exception ex) {
            throw new IOException("Error reading input file '" + filename + "'. Processing stopped on line " + numRecords + ".", ex);
        }
        result.totalInputRecords = (numRecords - 1);
        aBiManagerUploadFileBuilder.stagingUploadUpdateResult = result;
        return aBiManagerUploadFileBuilder;
    }

    private void uploadRejectedUpdatesDataFile(String category, String requestId,
                                               List<String> rejectionFileLines, ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder) throws ApplicationException, IOException {
        String baseName = "UploadEditedStagingData.Rejections";
        String outputFilename = abiFileManager.generateTempFilename(baseName, "tsv");
        abiSpreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + outputFilename);
        Path filePath = Paths.get(outputFilename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            for (String record : rejectionFileLines) {
                writer.write(record);
                writer.write("\t\r\n");
            }
        } catch (IOException ex) {
            logger.error("An error occurred while generating the Rejected Updates Data File: " + ex.getMessage());
            throw ex;
        }
        aBiManagerUploadFileBuilder.exceptionFilename = outputFilename;
    }

    private EProcessInputLineStatus processInputLine(BufferedWriter writer,
                                                     int recordNumber, String inputLine) throws ApplicationException, IOException {
        EProcessInputLineStatus status;
        AbiCatalogStaging updatedRecord = convertTsvToABiCatalogStagingRecordDO(writer, recordNumber, inputLine);
        if (updatedRecord != null) {
            AbiCatalogStaging recordToUpdate = abiCatalogStagingDao.findById(updatedRecord.getId());
            if (recordToUpdate != null) {
                StagingUploadValidationResult result = validateUpdatesAreValid(updatedRecord, recordToUpdate);
                if (result.recordCanBeUpdated) {
                    UpdateInformation<AbiCatalogStaging> updateInfo =
                            abiCatalogStagingDao.updateRecord(recordToUpdate, updatedRecord, fieldsToIgnore, true);
                    int numChangedFields = updateInfo.changedFields.size();
                    if (numChangedFields > 0) {
                        writeDetail(writer, "Updated", updatedRecord.getId(), recordNumber, updatedRecord.enterpriseProductIdentifier,
                                numChangedFields, updateManager.getChangedFieldsString(updateInfo.changedFields));
                        status = EProcessInputLineStatus.Updated;
                    } else {
                        writeDetail(writer, "No Changes", updatedRecord.getId(), recordNumber, updatedRecord.enterpriseProductIdentifier,
                                0, "");
                        status = EProcessInputLineStatus.NotUpdated;
                    }
                } else {
                    logRejectionMessage(writer, updatedRecord.getId(), recordNumber, result);
                    status = EProcessInputLineStatus.Rejected;
                }
            } else {
                List<String> messageList = new ArrayList<>();
                messageList.add("Could not find record with ID " + updatedRecord.getId() +
                        " and Enterprise Product Identifier " + updatedRecord.enterpriseProductIdentifier);
                logRejectionMessage(writer, updatedRecord.getId(), updatedRecord.enterpriseProductIdentifier, recordNumber, messageList);
                status = EProcessInputLineStatus.Rejected;
            }
        } else {
            status = EProcessInputLineStatus.Rejected;
        }
        return status;
    }

    private StagingUploadValidationResult validateUpdatesAreValid(AbiCatalogStaging updatedRecord, AbiCatalogStaging recordToUpdate) {
        StagingUploadValidationResult result = new StagingUploadValidationResult();
        result.recordCanBeUpdated = true;
        result.editRecord = updatedRecord;

        validateCurrentDataWillNotBeCleared(result, updatedRecord, recordToUpdate);
        validateFieldsOnUpdatedRecord(result, updatedRecord);

        return result;
    }

    private void validateCurrentDataWillNotBeCleared(StagingUploadValidationResult result, AbiCatalogStaging updatedRecord, AbiCatalogStaging recordToUpdate) {
        if ((!StringUtil.isEmptyOrNull(recordToUpdate.commodityType)) &&
                (!dataQualityValidationsManager.commodityTypeIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Commodity Type must be specified.", recordToUpdate.commodityType));
        }

        if (!StringUtil.isEmptyOrNull(recordToUpdate.enterpriseProductIdentifier)) {
            if (!dataQualityValidationsManager.enterpriseProductIdentifierIsSpecified(updatedRecord)) {
                result.recordCanBeUpdated = false;
                result.messageList.add(createOverwriteMessage("Enterprise Product Identifier must be specified.",
                        recordToUpdate.enterpriseProductIdentifier));
            }

            if ((!recordToUpdate.enterpriseProductIdentifier.equals(updatedRecord.enterpriseProductIdentifier)) &&
                    (!dataQualityValidationsManager.enterpriseProductIdentifierIsUnique(updatedRecord))) {
                result.recordCanBeUpdated = false;
                result.messageList.add("Enterprise Product Identifier must be unique. Value '" + updatedRecord.enterpriseProductIdentifier +
                        "' already is defined.");
            }
        }

        if ((!StringUtil.isEmptyOrNull(recordToUpdate.deviceCode)) &&
                (!dataQualityValidationsManager.deviceCodeIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Device Code must be specified.", recordToUpdate.deviceCode));
        }

        if ((recordToUpdate.unspscCode != null) &&
                (!dataQualityValidationsManager.unspscCodeIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("A UNSPSC Code must be specified.", recordToUpdate.unspscCode.toString()));
        }

        if ((!StringUtil.isEmptyOrNull(recordToUpdate.packagingDescription)) &&
                (!dataQualityValidationsManager.packagingDescriptionIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Packaging Description must be specified.", recordToUpdate.packagingDescription));
        }

        if ((!StringUtil.isEmptyOrNull(recordToUpdate.productNoun)) &&
                (!dataQualityValidationsManager.productNounIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Product Noun must be specified.", recordToUpdate.productNoun));
        }

        if ((!StringUtil.isEmptyOrNull(recordToUpdate.productType)) &&
                (!dataQualityValidationsManager.productTypeIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Product Type must be specified.", recordToUpdate.productType));
        }

        if ((!StringUtil.isEmptyOrNull(recordToUpdate.manufacturer)) &&
                (!dataQualityValidationsManager.manufacturerIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Manufacturer must be specified.", recordToUpdate.manufacturer));
        }

        if ((!StringUtil.isEmptyOrNull(recordToUpdate.longItemDescription)) &&
                (!dataQualityValidationsManager.longItemDescriptionIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Long Item Description must be specified.", recordToUpdate.longItemDescription));
        }

        if ((!StringUtil.isEmptyOrNull(recordToUpdate.shortItemDescription)) &&
                (!dataQualityValidationsManager.shortItemDescriptionIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Short Item Description must be specified.", recordToUpdate.shortItemDescription));
        }

        if ((!StringUtil.isEmptyOrNull(recordToUpdate.fullDescription)) &&
                (!dataQualityValidationsManager.fullDescriptionIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Full Description must be specified.", recordToUpdate.fullDescription));
        }

        if ((!StringUtil.isEmptyOrNull(recordToUpdate.clinicalDescription)) &&
                (!dataQualityValidationsManager.clinicalDescriptionIsSpecified(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add(createOverwriteMessage("Clinical Description must be specified.", recordToUpdate.clinicalDescription));
        }
    }

    private void validateFieldsOnUpdatedRecord(StagingUploadValidationResult result, AbiCatalogStaging updatedRecord) {
        if ((!StringUtil.isEmptyOrNull(updatedRecord.enterpriseProductIdentifier)) &&
                (!dataQualityValidationsManager.enterpriseProductIdentifierTypeIsValid(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add("Invalid Enterprise Product Identifier Type '" + updatedRecord.enterpriseProductIdentifierType +
                    "'. Enterprise Product Identifier Type must be one of 'Provisional', 'NDC', 'HIBCC', 'GTIN', 'UPCNDC', or 'ICCBBA'.");
        }

        if ((!StringUtil.isEmptyOrNull(updatedRecord.ndc)) &&
                (!dataQualityValidationsManager.ndcIsValidFormat(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add("Invalid NDC Value '" + updatedRecord.ndc + "'. The NDC value must be composed of 11 digits.");
        }

        if ((updatedRecord.unspscCode != null) &&
                (!dataQualityValidationsManager.unspscCodeIsValid(updatedRecord))) {
            result.recordCanBeUpdated = false;
            result.messageList.add("The specified UNSPSC Code '" + updatedRecord.unspscCode + " is invalid.");
        }
        // check against dropdown list values

        if (!StringUtil.isEmptyOrNull(updatedRecord.configurableItem)) {
            verifyValueInList("Configurable Item", configurableItemList, updatedRecord.configurableItem, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.customizableItem)) {
            verifyValueInList("Customizable Item", customizableItemList, updatedRecord.customizableItem, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.implant)) {
            verifyValueInList("Implant", implantList, updatedRecord.implant, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.chargeableIndicator)) {
            verifyValueInList("Chargeable Indicator", chargeableIndicatorList, updatedRecord.chargeableIndicator, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.ehrIndicator)) {
            verifyValueInList("EHR Indicator", ehrIndicatorList, updatedRecord.ehrIndicator, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.commodityType)) {
            verifyValueInList("Commodity Type", commodityTypeList, updatedRecord.commodityType, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.productStatus)) {
            verifyValueInList("Product Status", productStatusList, updatedRecord.productStatus, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.gender)) {
            verifyValueInList("Gender", genderList, updatedRecord.gender, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.sterileNonsterile)) {
            verifyValueInList("Sterile/NonSterile", sterileNonSterileList, updatedRecord.sterileNonsterile, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.hazardCode)) {
            verifyValueInList("Hazard Code", hazardCodeList, updatedRecord.hazardCode, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.latexCode)) {
            verifyValueInList("Latex Code", latexCodeList, updatedRecord.latexCode, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.disposableReusable)) {
            verifyValueInList("Disposable/Reusable", disposableReusableList, updatedRecord.disposableReusable, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.brandGeneric)) {
            verifyValueInList("Brand/Generic", brandGenericList, updatedRecord.brandGeneric, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.deaCode)) {
            verifyValueInList("DEA Code", deaCodeList, updatedRecord.deaCode, result);
        }

        if (!StringUtil.isEmptyOrNull(updatedRecord.inUseIndicator)) {
            verifyValueInList("In Use Indicator", inUseIndicatorList, updatedRecord.inUseIndicator, result);
        }
    }

    private void verifyValueInList(String fieldName, List<String> valueList, String specifiedValue, StagingUploadValidationResult result) {
        if ((!StringUtil.isEmptyOrNull(specifiedValue)) &&
                (!valueList.contains(specifiedValue))) {
            final int BUFFER_CAPACITY = 256;
            StringBuilder sb = new StringBuilder(BUFFER_CAPACITY);
            sb.append("The value specified for '");
            sb.append(fieldName);
            sb.append("' ('");
            sb.append(specifiedValue);
            sb.append("') is not valid.  Acceptable values are: { ");
            sb.append(String.join(",", valueList));
            sb.append("}.");
            String message = sb.toString();
            result.recordCanBeUpdated = false;
            result.messageList.add(message);
        }
    }

    private String createOverwriteMessage(String message, String originalValue) {
        final int BUFFER_CAPACITY = 256;
        StringBuilder sb = new StringBuilder(BUFFER_CAPACITY);
        sb.append(message);
        sb.append("  Value of '");
        sb.append(originalValue);
        sb.append("' would be overwritten.");
        return sb.toString();
    }

    private void logInfoMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }

    private void logRejectionMessage(BufferedWriter writer,
                                     String recordId, int recordNumber, StagingUploadValidationResult result) throws IOException {
        if (!result.recordCanBeUpdated) {
            String entProdId = result.editRecord.enterpriseProductIdentifier;
            logRejectionMessage(writer, recordId, entProdId, recordNumber, result.messageList);
        }
    }

    private void logRejectionMessage(BufferedWriter writer,
                                     String recordId, String entProdId, int recordNumber, List<String> messageList) throws IOException {
        String validationErrors = String.join(System.lineSeparator(), messageList);
        writeRejectionDetail(writer, recordId, recordNumber, entProdId, validationErrors);
    }

    private AbiCatalogStaging convertTsvToABiCatalogStagingRecordDO(BufferedWriter writer, int recordNumber, String updateData) throws ApplicationException, IOException {
        String[] fields = updateData.split("\t");
        int fieldIndex = 0;
        List<String> validationErrors = new ArrayList<>();

        AbiCatalogStaging record = new AbiCatalogStaging();
        try {
            if (fieldArrayUtility.allFieldsAreEmptyOrNull(fields)) {
                validationErrors.add("Empty record encountered. Skipping record.");
            } else {
                String idField = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                if (!StringUtil.isEmptyOrNull(idField)) {
                    record.setId(idField);
                } else {
                    validationErrors.add("The ID field must be specified.");
                }
                record.enterpriseProductIdentifier = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.clinicalDescription = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.shortItemDescription = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.longItemDescription = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.fullDescription = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.manufacturer = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.manufacturerCatalogNumber = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                record.ndc = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setGhxProductIdentifier(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                setMmcProductIdentifier(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.commodityType = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.productStatus = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setUnspscCode(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.unspscSegment = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.unspscFamily = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.unspscClass = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.unspscCommodity = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                record.hcpcsCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.hcpcsDescription = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.hcpcsStatus = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                record.productNoun = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.productType = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.age = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.gender = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                record.sizeShape = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.color = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.flavor = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.fragrance = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                record.sterileNonsterile = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.hazardCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.latexCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                record.disposableReusable = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.productUrl = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setMmcPreferedProductIdentifier(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.diameter = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.volume = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.weight = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                record.lengthWidthHeight = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.lengthWidthHeight2 = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.brandGeneric = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.deaCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                record.dosageForm = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.drugCategory = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.drugStrength = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.drugUnit = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setGenericId(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.genericName = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.spDrugCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setUpc(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.ecriDeviceCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.ecriStandardizedProduct = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.ecriStandardizedCatalogNumber = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.ecriStandardizedManufacturer = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.ghxManufacturer = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                record.scriptproManufacturer = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.catalogSource = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.enterpriseProductIdentifierType = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.productSubstituteGroup = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.productGroup = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.ecriGuid = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.packagingDescription = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.netContentText = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setNetContentQuantity(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.inUseIndicator = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.chargeableIndicator = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.ehrIndicator = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setSiteCount(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.preferredProductIndicator = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.ghxStandardizedCatalogNumber = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.storageType = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.implant = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.deviceCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.deviceText = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.deviceClassCode = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.deviceClassText = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.commonModel = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setEquipmentCount(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.configurableItem = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.customizableItem = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setInnerQuantity(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.brandName = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.labelName = fieldArrayUtility.getStringValue(fields, fieldIndex++);
                record.metricUnit = fieldArrayUtility.getStringValue(fields, fieldIndex++);

                setMetricQuantity(record, fields, fieldIndex, validationErrors);
                fieldIndex++;

                record.packageType = fieldArrayUtility.getStringValue(fields, fieldIndex++);
            }
        } catch (Exception ex) {
            throw new ApplicationException("Error parsing field " + fieldIndex + ". ", ex);
        }

        if (!validationErrors.isEmpty()) {
            logRejectionMessage(writer, record.getId(), record.enterpriseProductIdentifier, recordNumber, validationErrors);
            record = null;
        }
        return record;
    }

    private void setMetricQuantity(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.metricQuantity = fieldArrayUtility.getDoubleValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("Metric Quantity", fields[fieldIndex]));
        }
    }

    private void setInnerQuantity(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.innerQuantity = fieldArrayUtility.getDoubleValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("Inner Quantity", fields[fieldIndex]));
        }
    }

    private void setEquipmentCount(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.equipmentCount = fieldArrayUtility.getIntegerValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("Equipment Count", fields[fieldIndex]));
        }
    }

    private void setSiteCount(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.siteCount = fieldArrayUtility.getIntegerValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("Site Count", fields[fieldIndex]));
        }
    }

    private void setNetContentQuantity(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.netContentQuantity = fieldArrayUtility.getDoubleValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("Net Content Quantity", fields[fieldIndex]));
        }
    }

    private void setUpc(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.upc = fieldArrayUtility.getIntegerValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("UPC", fields[fieldIndex]));
        }
    }

    private void setGenericId(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.genericId = fieldArrayUtility.getIntegerValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("Generic ID", fields[fieldIndex]));
        }
    }

    private void setMmcPreferedProductIdentifier(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.mmcPreferredProductIdentifier = fieldArrayUtility.getIntegerValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("MMC Preferred Product Identifier", fields[fieldIndex]));
        }
    }

    private void setUnspscCode(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.unspscCode = fieldArrayUtility.getIntegerValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("UNSPSC Code", fields[fieldIndex]));
        }
    }

    private void setMmcProductIdentifier(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.mmcProductIdentifiers.add(fieldArrayUtility.getIntegerValue(fields, fieldIndex));
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("MMC Product Identifier", fields[fieldIndex]));
        }
    }

    private void setGhxProductIdentifier(AbiCatalogStaging record, String[] fields, int fieldIndex, List<String> validationErrors) {
        try {
            record.ghxProductIdentifier = fieldArrayUtility.getIntegerValue(fields, fieldIndex);
        } catch (NumberFormatException nfe) {
            validationErrors.add(createNumericFormatErrorMessage("GHX Product Identifier", fields[fieldIndex]));
        }
    }

    private String createNumericFormatErrorMessage(String fieldName, String inputValue) {
        final int BUFFER_CAPACITY = 256;
        StringBuilder sb = new StringBuilder(BUFFER_CAPACITY);
        sb.append("Field '");
        sb.append(fieldName);
        sb.append("' must be an integer value.  Specified value '");
        sb.append(inputValue);
        sb.append("' is invalid.");
        return sb.toString();
    }


    private void loadLookupTables() {
        commodityTypeList = abiStagingLookupManager.getCommodityTypeList();
        productStatusList = abiStagingLookupManager.getProductStatusList();
        genderList = abiStagingLookupManager.getGenderList();
        sterileNonSterileList = abiStagingLookupManager.getSterileNonSterileList();
        hazardCodeList = abiStagingLookupManager.getHazardCodeList();
        latexCodeList = abiStagingLookupManager.getLatexCodeList();
        disposableReusableList = abiStagingLookupManager.getDisposableReusableList();
        brandGenericList = abiStagingLookupManager.getBrandGenericList();
        deaCodeList = abiStagingLookupManager.getDeaCodeList();
        inUseIndicatorList = new ArrayList<>();
        inUseIndicatorList.add("Y");
        inUseIndicatorList.add("N");
    }

    protected void writeHeader(BufferedWriter writer) throws IOException {
        final int BUFFER_CAPACITY = 256;
        StringBuilder sb = new StringBuilder(BUFFER_CAPACITY);
        sb.append("Date");
        sb.append("\t");
        sb.append("Action:");
        sb.append("\t");
        sb.append("Record ID:");
        sb.append("\t");
        sb.append("Record Number");
        sb.append("\t");
        sb.append("Enterprise Product Identifier");
        sb.append("\t");
        sb.append("Changed Fields Count");
        sb.append("\t");
        sb.append("Changed Fields Details");
        sb.append("\t");
        sb.append("Validation Errors");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeDetail(BufferedWriter writer, String action, String id, int recordNumber, String enterpriseProductIdentifier,
                             int changedFieldsCount, String changedFieldsDetails) throws IOException {
        final int BUFFER_CAPACITY = 256;
        StringBuilder sb = new StringBuilder(BUFFER_CAPACITY);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(action));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(id));
        sb.append("\t");
        sb.append(recordNumber);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(enterpriseProductIdentifier));
        sb.append("\t");
        sb.append(changedFieldsCount);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(changedFieldsDetails));
        sb.append("\t");
        sb.append("");
        sb.append("\t");
        sb.append("");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeRejectionDetail(BufferedWriter writer, String recordId, Integer recordNumber, String enterpriseProductIdentifier,
                                      String validationErrors) throws IOException {
        final int BUFFER_CAPACITY = 256;
        StringBuilder sb = new StringBuilder(BUFFER_CAPACITY);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append("Rejected");
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(recordId));
        sb.append("\t");
        sb.append(recordNumber);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(enterpriseProductIdentifier));
        sb.append("\t");
        sb.append(0);
        sb.append("\t");
        sb.append("");
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(validationErrors));
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
}
