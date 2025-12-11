package logicole.gateway.services.abi.stagingrequest;

import logicole.apis.abi.IAbiStagingMicroserviceApi;
import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.abi.staging.ABiManagerUploadFileBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.AbiCatalogStagingRecordWrapper;
import logicole.common.datamodels.abi.staging.EAbiFileType;
import logicole.common.datamodels.abi.staging.ChangedField;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.types.EnterpriseProductIdentifierTypeConstants;
import logicole.common.datamodels.abi.types.PackagingWorksheetRecordParseResult;
import logicole.common.datamodels.abi.types.PackagingWorksheetRecordType;
import logicole.common.datamodels.abi.types.PackagingWorksheetRecordValidationResult;
import logicole.common.datamodels.abi.types.EProcessInputLineStatus;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.datamodels.abi.types.StagingUploadUpdateResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.abi.AbiConfigurationService;
import logicole.gateway.services.abi.EnterpriseCatalogLookupService;
import logicole.gateway.services.product.ProductService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class PackagingWorksheetUploadUpdateProcessor extends BaseGatewayService<IAbiStagingMicroserviceApi> {

    @Inject
    private FileUtil fileUtil;
    @Inject
    private PackagingWorksheetRecordProcessor packagingWorksheetRecordProcessor;
    @Inject
    private LogAccumulator logAccumulator;
    @Inject
    private ObjectMapper objectMapper;

    @Inject
    AbiConfigurationService abiConfigurationService;

    @Inject
    EnterpriseCatalogLookupService enterpriseCatalogLookupService;

    @Inject
    ProductService productService;

    public PackagingWorksheetUploadUpdateProcessor() {
        super("PackagingWorksheetUploadUpdateProcessor");
    }

    private static final String INPUT_HEADER_TEXT =
            "id\t" +
                    "epi\t" +
                    "matchStyle\t" +
                    "siteCount\t" +
                    "mmcProductIdentifier\t" +
                    "shortItemDescription\t" +
                    "longItemDescription\t" +
                    "manufacturer\t" +
                    "ndc\t" +
                    "manufacturerCatalogNumber\t" +
                    "gtin1\t" +
                    "hibcc1\t" +
                    "gudidIdentifierType1\t" +
                    "packageUnit1\t" +
                    "packageQuantity1\t" +
                    "gtin2\t" +
                    "hibcc2\t" +
                    "gudidIdentifierType2\t" +
                    "packageUnit2\t" +
                    "packageQuantity2\t" +
                    "gtin3\t" +
                    "hibcc3\t" +
                    "gudidIdentifierType3\t" +
                    "packageUnit3\t" +
                    "packageQuantity3\t" +
                    "secondaryProductIdentifier\t" +
                    "netContentText\t" +
                    "netContentQuantity"
            ;

    private static List<String> fieldsToIgnore;

    static {
        fieldsToIgnore = new ArrayList<>();
        fieldsToIgnore.add("recordStatus");
        fieldsToIgnore.add("publishedDate");
        fieldsToIgnore.add("updatedDate");
        fieldsToIgnore.add("approvedBy");
        fieldsToIgnore.add("approvalNote");
        fieldsToIgnore.add("mergedTo");
        fieldsToIgnore.add("_metadata");

        fieldsToIgnore.add("manufacturer");
        fieldsToIgnore.add("ndc");
        fieldsToIgnore.add("manufacturerCatalogNumber");

        fieldsToIgnore.add("clinicalDescription");
        fieldsToIgnore.add("shortItemDescription");
        fieldsToIgnore.add("longItemDescription");
        fieldsToIgnore.add("fullDescription");
        fieldsToIgnore.add("age");
        fieldsToIgnore.add("color");
        fieldsToIgnore.add("diameter");
        fieldsToIgnore.add("commonModel");
        fieldsToIgnore.add("disposableReusable");
        fieldsToIgnore.add("flavor");
        fieldsToIgnore.add("fragrance");
        fieldsToIgnore.add("gender");
        fieldsToIgnore.add("hazardCode");
        fieldsToIgnore.add("hcpcsDescription");
        fieldsToIgnore.add("hcpcsStatus");
        fieldsToIgnore.add("latexCode");
        fieldsToIgnore.add("lengthWidthHeight");
        fieldsToIgnore.add("lengthWidthHeight2");
        fieldsToIgnore.add("productNoun");
        fieldsToIgnore.add("productType");
        fieldsToIgnore.add("sizeShape");
        fieldsToIgnore.add("sterileNonsterile");
        fieldsToIgnore.add("storageType");
        fieldsToIgnore.add("volume");
        fieldsToIgnore.add("weight");
        fieldsToIgnore.add("productComposition");
        fieldsToIgnore.add("trademarkBrandnames");
        fieldsToIgnore.add("productProperties");
        fieldsToIgnore.add("locations");
        fieldsToIgnore.add("miscellaneous");
    }

    public ABiManagerUploadFileBuilder processIncomingRequest(StagingRequestQueueRecord requestRecord,
                                                              String category) throws IOException, ApplicationException {
        String requestId = requestRecord.requestId;


        String filename = requestRecord.argumentList.get(0);
        logAccumulator.addMessage(category, requestId, "Starting update from GTIN Packaging Worksheet.  Using file " + filename);

        ILogAccumulatorCallback flusher = () -> {
            microservice.logMessages(logAccumulator.getAll());
            logAccumulator.clear();
        };

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder =
                processUploadFile(category, requestId, filename, flusher);
        requestRecord.status = StagingRequestStatusType.COMPLETE;
        String message = "Upload File Processing is complete. Number of records processed: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalInputRecords;
        logAccumulator.addMessage(category, requestId, message);
        requestRecord.notes = message;
        logAccumulator.addMessage(category, requestId, ">     Number of records Updated: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalRecordsUpdated);
        logAccumulator.addMessage(category, requestId, "> Number of records Not Updated: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalRecordsNotUpdated);
        logAccumulator.addMessage(category, requestId, ">    Number of records Rejected: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalRecordsRejected);

        microservice.updateStagingRequestQueue(requestRecord);
        microservice.logMessages(logAccumulator.getAll());

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder processUploadFile(String category, String requestId,
                                                          String uploadedFilename,
                                                          ILogAccumulatorCallback flusher) throws ApplicationException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        StagingUploadUpdateResult result = new StagingUploadUpdateResult();
        int numRecords = 0;

        String tempPath = abiConfigurationService.getAbiTempDirectory();
        String summaryFilename = fileUtil.generateTempFilename("ApplyPackagingWorksheetSummary", "tsv", tempPath);

        logAccumulator.addMessage(category, requestId, "Using Temp File: " + summaryFilename);
        Path summaryFilePath = Paths.get(summaryFilename);

        flusher.flush();
        try (FileReader reader = new FileReader(uploadedFilename);
             BufferedReader bufferedReader = new BufferedReader(reader);
             BufferedWriter summaryWriter = Files.newBufferedWriter(summaryFilePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeSummaryHeader(summaryWriter);
            List<String> rejectionFileLines = new ArrayList<>();

            String inputLine = null;
            int recordNumber = 1;
            int statusReportSize = 100;
            while ((inputLine = bufferedReader.readLine()) != null) {
                if ((recordNumber % statusReportSize) == 0) {
                    logAccumulator.addMessage(category, requestId, "Processing Record " + recordNumber + ".");
                    flusher.flush();
                }
                // skip first record which is a header row
                if ((recordNumber == 1) && isHeaderRow(inputLine)) {
                    rejectionFileLines.add(inputLine);
                } else {
                    EProcessInputLineStatus status = processInputLine(summaryWriter, numRecords, inputLine);
                    result.updateCountersFromStatus(status);
                    if (status == EProcessInputLineStatus.Rejected) {
                        rejectionFileLines.add(inputLine);
                    }
                    numRecords++;
                }
                recordNumber++;
            }

            logAccumulator.addMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = summaryFilename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyPackagingWorksheetProcessingSummary;

            if (rejectionFileLines.size() > 1) {
                uploadRejectedUpdatesDataFile(category, requestId, rejectionFileLines, aBiManagerUploadFileBuilder);
            }
        } catch (Exception ex) {
            throw new ApplicationException("Error reading input file '" + uploadedFilename + "'. Processing stopped on line " + numRecords + ".", ex);
        }
        result.totalInputRecords = numRecords;
        aBiManagerUploadFileBuilder.stagingUploadUpdateResult = result;
        return aBiManagerUploadFileBuilder;
    }

    private void uploadRejectedUpdatesDataFile(String category, String requestId,
                                               List<String> rejectionFileLines, ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder) throws ApplicationException, IOException {
        String baseName = "PackagingWorksheet.Rejections";
        String tempPath = abiConfigurationService.getAbiTempDirectory();
        String outputFilename = fileUtil.generateTempFilename(baseName, "tsv", tempPath);

        logAccumulator.addMessage(category, requestId, "Using Temp File: " + outputFilename);
        Path filePath = Paths.get(outputFilename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            for (String record : rejectionFileLines) {
                writer.write(record);
                writer.write("\t\r\n");
            }
        } catch (IOException ex) {
            logger.error("An error occurred while generating the Rejected GTIN Packaging Updates Data File: " + ex.getMessage());
            throw ex;
        }
        aBiManagerUploadFileBuilder.exceptionFilename = outputFilename;
    }

    private EProcessInputLineStatus processInputLine(BufferedWriter summaryWriter,
                                                     int recordNumber, String inputLine) throws ApplicationException, IOException {
        EProcessInputLineStatus status;
        List<String> validationErrors = new ArrayList<>();
        PackagingWorksheetRecordParseResult convertResult = packagingWorksheetRecordProcessor.parseInputRecord(recordNumber, inputLine);

        status = EProcessInputLineStatus.Rejected;
        if (!convertResult.validationErrors.isEmpty()) {
            validationErrors.addAll(convertResult.validationErrors);
        }
        PackagingWorksheetRecordValidationResult result = packagingWorksheetRecordProcessor.validateInputRecord(convertResult.inputRecord);
        if (!result.validationErrors.isEmpty()) {
            validationErrors.addAll(result.validationErrors);
        }
        if (validationErrors.isEmpty()) {

            AbiCatalogStaging sourceRecord = null;

            switch(convertResult.inputRecord.matchStyle){
                case PackagingWorksheetMatchStyleType.ID:
                    sourceRecord = microservice.findAbiCatalogStagingRecordById(convertResult.inputRecord.id);
                    break;
                case PackagingWorksheetMatchStyleType.EPI:
                    sourceRecord = microservice.findAbiCatalogStagingRecordByEpi(convertResult.inputRecord.epi);
                    break;
            }

            if (sourceRecord != null) {
                AbiCatalogStaging updatedRecord = new AbiCatalogStaging(sourceRecord);
                updatedRecord.setId(sourceRecord.getId());
                updatePackaging(updatedRecord, convertResult.inputRecord);
                removeDuplicateSecondaryProductIdentifiers(updatedRecord);

                AbiCatalogStagingRecordWrapper wrapper = new AbiCatalogStagingRecordWrapper(sourceRecord, updatedRecord, fieldsToIgnore);
                List<ChangedField> changedFields = microservice.updateAbiCatalogStagingRecord(wrapper);

                int numChangedFields = changedFields.size();
                if (numChangedFields > 0) {
                    writeSummaryDetail(summaryWriter, "Updated", sourceRecord.getId(), recordNumber,
                            numChangedFields, getChangedFieldsString(changedFields));
                    status = EProcessInputLineStatus.Updated;
                } else {
                    writeSummaryDetail(summaryWriter, "No Changes", sourceRecord.getId(), recordNumber,
                            0, "");
                    status = EProcessInputLineStatus.NotUpdated;
                }
            } else {
                validationErrors.add("Could not find record with ID " + convertResult.inputRecord.id +
                        ", EPI " + convertResult.inputRecord.epi +
                        ", and MMC Product Identifier " + convertResult.inputRecord.mmcProductIdentifier);
            }
        }
        if (!validationErrors.isEmpty()) {
            logRejectionSummaryMessage(summaryWriter, convertResult.inputRecord.id, recordNumber, validationErrors);
            status = EProcessInputLineStatus.Rejected;
        }
        return status;
    }

    private void updatePackaging(AbiCatalogStaging recordToUpdate, PackagingWorksheetRecordType inputRecord) {
        List<PackagingDetail> packaging = Objects.requireNonNull(recordToUpdate.packaging, "The AbiCatalogStagingRecord does not contain packaging information");
        if (Objects.nonNull(packaging)) {
            packaging.clear();
        }
        int packagingLevel = 1;
        addHibccToSecondaryProductIdentifiers(inputRecord, recordToUpdate);
        addNetContentData(inputRecord, recordToUpdate);

        Double netContentQuantity = recordToUpdate.netContentQuantity;
        String netContentText = recordToUpdate.netContentText;

        String gudidIdentifierType = inputRecord.gudidIdentifierType1;
        String gtin = inputRecord.gtin1;
        String hibcc = inputRecord.hibcc1;
        String packageUnit = inputRecord.packageUnit1;
        Integer packageQuantity = convertStringToInteger(inputRecord.packageQuantity1);

        String currentEnterpriseProductIdentifier = recordToUpdate.enterpriseProductIdentifier;
        String currentEnterpriseProductIdentifierType = recordToUpdate.enterpriseProductIdentifierType;

        String updatedEnterpriseProductIdentifier = null;
        if (!StringUtil.isEmptyOrNull(gtin)) {
            updatedEnterpriseProductIdentifier = gtin;
            recordToUpdate.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.GTIN;
            recordToUpdate.enterpriseProductIdentifier = gtin;

        } else if (!StringUtil.isEmptyOrNull(hibcc)) {
            updatedEnterpriseProductIdentifier = hibcc;
            recordToUpdate.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.HIBCC;
            recordToUpdate.enterpriseProductIdentifier = hibcc;
        }

        if (updatedEnterpriseProductIdentifier != null && updatedEnterpriseProductIdentifier.substring(0,3).equalsIgnoreCase("GHX") && updatedEnterpriseProductIdentifier.length() == 12){
            updatedEnterpriseProductIdentifier = enterpriseCatalogLookupService.getProvisionalEPI(determineManufacturer(recordToUpdate, inputRecord), determineManufacturerCatalogNumber(recordToUpdate, inputRecord));
            recordToUpdate.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.Provisional;
            recordToUpdate.enterpriseProductIdentifier = updatedEnterpriseProductIdentifier;
        } else if (StringUtil.isEmptyOrNull (currentEnterpriseProductIdentifier) || (currentEnterpriseProductIdentifier.substring(0,3).equalsIgnoreCase("GHX") && currentEnterpriseProductIdentifier.length() == 12)){
            updatedEnterpriseProductIdentifier = enterpriseCatalogLookupService.getProvisionalEPI(determineManufacturer(recordToUpdate, inputRecord), determineManufacturerCatalogNumber(recordToUpdate, inputRecord));
            recordToUpdate.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.Provisional;
            recordToUpdate.enterpriseProductIdentifier = updatedEnterpriseProductIdentifier;
        } else {
            determineManufacturer(recordToUpdate, inputRecord);
            determineManufacturerCatalogNumber(recordToUpdate, inputRecord);
        }

        if ((currentEnterpriseProductIdentifier != null) && (updatedEnterpriseProductIdentifier != null)) {
            addIdentifierToSecondaryProductIdentifiers(currentEnterpriseProductIdentifier,
                    currentEnterpriseProductIdentifierType, recordToUpdate);

            if (!currentEnterpriseProductIdentifier.equals(updatedEnterpriseProductIdentifier)) {
                productService.updateSiteCatalogRecordFromABi(currentEnterpriseProductIdentifier,
                                                              updatedEnterpriseProductIdentifier);
//                // Offer Sync
//                ABiCatalogRecordUpdate aBiCatalogRecordUpdate = new ABiCatalogRecordUpdate();
//                aBiCatalogRecordUpdate.abiCatalogRecord = objectMapper.getObject(AbiCatalogRecord.class, recordToUpdate);
//                aBiCatalogRecordUpdate.epiSet.add(currentEnterpriseProductIdentifier);
//                aBiCatalogRecordUpdate.syncProduct = true;
//                logger.info("PackagingWorSheetUploadUpdateProcessor: updatePackaging");
//                productService.syncProductFromAbi(aBiCatalogRecordUpdate);

            }
        }

        PackagingDetail packagingDetail = this.buildPackagingDetail(packagingLevel, gtin, hibcc,
                netContentQuantity, netContentText, packageUnit, packageQuantity,
                gudidIdentifierType, packaging, recordToUpdate.enterpriseProductIdentifier);
        buildNsnListForPackagingDetail(packagingDetail, recordToUpdate.mmcProductIdentifiers, packageQuantity);
        packaging.add(packagingDetail);
        packagingLevel++;

        packageUnit = inputRecord.packageUnit2;
        if (packageUnit != null) {
            gudidIdentifierType = inputRecord.gudidIdentifierType2;
            gtin = inputRecord.gtin2;
            hibcc = inputRecord.hibcc2;
            packageQuantity = convertStringToInteger(inputRecord.packageQuantity2);

            packagingDetail = this.buildPackagingDetail(packagingLevel, gtin, hibcc,
                    netContentQuantity, netContentText, packageUnit, packageQuantity,
                    gudidIdentifierType, packaging, recordToUpdate.enterpriseProductIdentifier);
            buildNsnListForPackagingDetail(packagingDetail, recordToUpdate.mmcProductIdentifiers, packageQuantity);
            packaging.add(packagingDetail);
            packagingLevel++;
        }

        packageUnit = inputRecord.packageUnit3;
        if (packageUnit != null) {
            gudidIdentifierType = inputRecord.gudidIdentifierType3;
            gtin = inputRecord.gtin3;
            hibcc = inputRecord.hibcc3;
            packageQuantity = convertStringToInteger(inputRecord.packageQuantity3);

            packagingDetail = this.buildPackagingDetail(packagingLevel, gtin, hibcc,
                    netContentQuantity, netContentText, packageUnit, packageQuantity,
                    gudidIdentifierType, packaging, recordToUpdate.enterpriseProductIdentifier);
            buildNsnListForPackagingDetail(packagingDetail, recordToUpdate.mmcProductIdentifiers, packageQuantity);
            packaging.add(packagingDetail);
        }

        if (!packaging.isEmpty()) {
            String packagingDescription = packaging.get(packaging.size() - 1).packageUnitDescription;
            if (packagingDescription != null) {
                recordToUpdate.packagingDescription = packagingDescription;
            }
        }

        cleanupSecondaryProductIdentifiers(recordToUpdate);

        recordToUpdate.packaging = packaging;

        if ((Objects.nonNull(recordToUpdate.mmcProductIdentifiers)) &&
                (recordToUpdate.packaging != null) &&
                (!recordToUpdate.packaging.isEmpty())) {
            microservice.applyNsnsToPackagingRecord(recordToUpdate);
        }
    }

    private String determineManufacturer(AbiCatalogStaging recordToUpdate, PackagingWorksheetRecordType inputRecord){
        if (!StringUtil.isEmptyOrNull(recordToUpdate.manufacturer)){
            Business business = enterpriseCatalogLookupService.getBusinessByName(recordToUpdate.manufacturer);
            if (business != null) {
                recordToUpdate.businessRef = business.getRef();
            }
            return recordToUpdate.manufacturer;
        }
        return null;
    }

    private String determineManufacturerCatalogNumber(AbiCatalogStaging recordToUpdate, PackagingWorksheetRecordType inputRecord){
        if (!StringUtil.isEmptyOrNull(recordToUpdate.manufacturerCatalogNumber)){
            return recordToUpdate.manufacturerCatalogNumber;
        } else {
            return null;
        }
    }

    private void cleanupSecondaryProductIdentifiers(AbiCatalogStaging recordToUpdate) {
        List<ProductIdentifier> spiList = recordToUpdate.secondaryProductIdentifiers;
        List<ProductIdentifier> newSpiList = new ArrayList<>();

        ProductIdentifier mainProductIdentifier = new ProductIdentifier();
        mainProductIdentifier.identifier = recordToUpdate.enterpriseProductIdentifier;
        mainProductIdentifier.identifierType = recordToUpdate.enterpriseProductIdentifierType;

        for (ProductIdentifier pid : spiList) {
            if (!listContainsProductIdentifier(newSpiList, pid, mainProductIdentifier)) {
                newSpiList.add(pid);
            }
        }
        recordToUpdate.secondaryProductIdentifiers = newSpiList;
    }


    private void addNetContentData(PackagingWorksheetRecordType inputRecord, AbiCatalogBase recordToUpdate) {
        // Add Net Content data if provided
        String netContentText = inputRecord.netContentText;
        Double netContentQuantity = convertStringToDouble(inputRecord.netContentQuantity);
        if (netContentText != null && netContentQuantity != null) {
            recordToUpdate.netContentText = netContentText;
            recordToUpdate.netContentQuantity = netContentQuantity;
        }
    }

    private void buildNsnListForPackagingDetail(PackagingDetail packagingDetail, 
                                                List<Integer> mmcProductIdentifierList, 
                                                Integer packageQuantity) {
        if ((Objects.nonNull(mmcProductIdentifierList)) &&
            (!mmcProductIdentifierList.isEmpty()) && 
            (Objects.nonNull(packageQuantity))) {
            List<MmcNsnMap> mmcNsnMapDOList = microservice.getMmcNsnList(packageQuantity, mmcProductIdentifierList);
            if (!mmcNsnMapDOList.isEmpty()) {
                List<String> nsnList = new ArrayList<>();
                mmcNsnMapDOList.forEach(mmcNsnMapDO -> nsnList.add(mmcNsnMapDO.nsn));
                packagingDetail.nsn = nsnList;
            }
        }
    }

    private void addHibccToSecondaryProductIdentifiers(PackagingWorksheetRecordType inputRecord, AbiCatalogBase recordToUpdate) {
        // Add HIBCC to secondaryProductIdentifiers if provided
        String hibcc = inputRecord.secondaryProductIdentifier;
        if (hibcc != null) {
            addIdentifierToSecondaryProductIdentifiers(hibcc, EnterpriseProductIdentifierTypeConstants.HIBCC, recordToUpdate);
        }
    }

    private void addIdentifierToSecondaryProductIdentifiers(String identifier,
                                                            String secondaryIdentifierType,
                                                            AbiCatalogBase recordToUpdate) {
        List<ProductIdentifier> secondaryProductIdentifiers = recordToUpdate.secondaryProductIdentifiers;
        if (secondaryProductIdentifiers == null) {
            secondaryProductIdentifiers = new ArrayList<>();
        }
        ProductIdentifier newProductIdentifier = new ProductIdentifier();
        newProductIdentifier.identifier = identifier;
        if ((secondaryIdentifierType.compareToIgnoreCase(EnterpriseProductIdentifierTypeConstants.GTIN) == 0) && (identifier.startsWith("GHX"))) {
            secondaryIdentifierType = EnterpriseProductIdentifierTypeConstants.Provisional;
        }
        newProductIdentifier.identifierType = secondaryIdentifierType;
        secondaryProductIdentifiers.add(newProductIdentifier);
        recordToUpdate.secondaryProductIdentifiers = secondaryProductIdentifiers;
    }

    private PackagingDetail buildPackagingDetail(int packagingLevel, String gtin, String hibcc,
                                                 Double netContentQuantity, String netContentText,
                                                 String packageUnit, Integer packageQuantity,
                                                 String gudidIdentifierType, List<PackagingDetail> packaging,
                                                 String enterpriseProductIdentifier) {

        PackagingDetail newPackaging = new PackagingDetail();
        List<String> barcodeList = new ArrayList<>();

        if (!StringUtil.isEmptyOrNull(gtin)) {
            newPackaging.gtin = gtin;
            newPackaging.enterprisePackageIdentifier = gtin;
            List<String> barcodes = this.getGtinBarcodes(gtin);
            barcodeList.addAll(barcodes);
            if (!StringUtil.isEmptyOrNull(hibcc)) {
                List<String> otherPackageIdentifiers = newPackaging.otherPackageIdentifiers;
                otherPackageIdentifiers.add(hibcc);
                newPackaging.otherPackageIdentifiers = otherPackageIdentifiers;

                barcodes = this.getGtinBarcodes(hibcc);
                barcodeList.addAll(barcodes);
            }
        } else if (!StringUtil.isEmptyOrNull(hibcc)) {
            newPackaging.enterprisePackageIdentifier = hibcc;
            List<String> barcodes = this.getGtinBarcodes(hibcc);
            barcodeList.addAll(barcodes);
        } else {
            newPackaging.enterprisePackageIdentifier = enterpriseProductIdentifier + packageUnit;
        }
        newPackaging.barcodes = barcodeList;

        newPackaging.packageUnit = packageUnit;
        newPackaging.packageQuantity = packageQuantity;
        newPackaging.gudidIdentifierType = gudidIdentifierType;
        if (packagingLevel > 1) {
            Integer nextLowerQuantity = packaging.get(packagingLevel - 2).packageQuantity;
            if (nextLowerQuantity > 0 && packageQuantity > 0) {
                newPackaging.innerPackMultiple = packageQuantity / nextLowerQuantity;
            }
        }
        return addUnitDescription(packagingLevel, netContentQuantity, netContentText, packageQuantity,
                packageUnit, newPackaging, packaging);
    }


    private List<String> getGtinBarcodes(String gtin) {
        List<String> barcodes = new ArrayList<>();
        if (gtin != null) {
            barcodes.add(gtin); // Full GTIN
            int gtinLength = gtin.length();
            if ((gtinLength > 1) && (gtin.substring(0, 2).equals("00"))) {
                barcodes.add(gtin.substring(2)); // Remove first two leading zeroes
                barcodes.add(gtin.substring(3, gtin.length() - 1)); // Remove first two leading zeroes and both check digits
            } else {
                if ((gtinLength > 0) && (gtin.substring(0, 1).equals("0"))) {
                    Long l = new Long(gtin);
                    barcodes.add(l.toString()); // Remove all leading zeroes, if any
                }
            }
        }
        return barcodes;
    }

    private void logRejectionSummaryMessage(BufferedWriter summaryWriter,
                                            String recordId, int recordNumber, List<String> messageList) throws IOException {
        String validationErrors = String.join(System.lineSeparator(), messageList);
        writeRejectionSummaryDetail(summaryWriter, recordId, recordNumber, validationErrors);
    }

    private void writeSummaryHeader(BufferedWriter summaryWriter) throws IOException {
        StringBuilder sb = new StringBuilder(200);
        sb.append("Date");
        sb.append("\t");
        sb.append("Action:");
        sb.append("\t");
        sb.append("Record ID:");
        sb.append("\t");
        sb.append("Record Number");
        sb.append("\t");
        sb.append("Changed Fields Count");
        sb.append("\t");
        sb.append("Validation Errors");
        sb.append("\t");
        sb.append("Changed Fields Info");
        sb.append("\r\n");
        String line = sb.toString();
        summaryWriter.write(line);
        summaryWriter.flush();
    }

    private void writeSummaryDetail(BufferedWriter summaryWriter, String action, String id, int recordNumber,
                                    int changedFieldsCount, String changedFieldsDetails) throws IOException {
        StringBuilder sb = new StringBuilder(200);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(action));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(id));
        sb.append("\t");
        sb.append(recordNumber);
        sb.append("\t");
        sb.append(changedFieldsCount);
        sb.append("\t");
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(changedFieldsDetails));
        sb.append("\r\n");
        String line = sb.toString();
        summaryWriter.write(line);
        summaryWriter.flush();
    }

    private void writeRejectionSummaryDetail(BufferedWriter summaryWriter, String recordId, Integer recordNumber,
                                             String validationErrors) throws IOException {
        StringBuilder sb = new StringBuilder(200);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append("Rejected");
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(recordId));
        sb.append("\t");
        sb.append(recordNumber);
        sb.append("\t");
        sb.append(0);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(validationErrors));
        sb.append("\t");
        sb.append("\r\n");
        String line = sb.toString();
        summaryWriter.write(line);
        summaryWriter.flush();
    }

    private boolean isHeaderRow(String str) {
        boolean isHeaderRow = false;
        if ((!StringUtil.isEmptyOrNull(str)) && (str.startsWith(INPUT_HEADER_TEXT))) {
            isHeaderRow = true;
        }
        return isHeaderRow;
    }

    private void removeDuplicateSecondaryProductIdentifiers(AbiCatalogStaging updatedRecord) {
        List<ProductIdentifier> spiList = updatedRecord.secondaryProductIdentifiers;
        List<ProductIdentifier> newList = new ArrayList<>();
        spiList.forEach(pi -> {
            if (!listContainsProductIdentifier(newList, pi)) {
                newList.add(pi);
            }
        });
        updatedRecord.secondaryProductIdentifiers = newList;
    }

    private boolean listContainsProductIdentifier(List<ProductIdentifier> list, ProductIdentifier pi) {
        boolean containsProdIdent = false;
        if (list != null) {
            for (ProductIdentifier listEntry : list) {
                if (listEntry.identifier.equals(pi.identifier) &&
                        listEntry.identifierType.equals(pi.identifierType)) {
                    containsProdIdent = true;
                    break;
                }
            }
        }
        return containsProdIdent;
    }

    private Integer convertStringToInteger(String str) {
        Integer intVal = null;
        if (!StringUtil.isEmptyOrNull(str)) {
            try {
                intVal = Integer.parseInt(str);
            } catch (NumberFormatException nfe) {
                intVal = null;
            }
        }
        return intVal;
    }

    private Double convertStringToDouble(String str) {
        Double dblVal = null;
        if (!StringUtil.isEmptyOrNull(str)) {
            try {
                dblVal = Double.parseDouble(str);
            } catch (NumberFormatException nfe) {
                dblVal = null;
            }
        }
        return dblVal;
    }

    private String getChangedFieldsString(List<ChangedField> changedFieldNames) {
        StringBuilder sb = new StringBuilder(100);

        if (changedFieldNames != null) {
            for (ChangedField field : changedFieldNames) {
                if (field.fieldName == null) {
                    continue;
                }
                switch (field.fieldName) {
                    case "approvalNote":
                    case "updatedDate":
                    case "recordStatus":
                    case "approvedBy":
                    case "publishedDate":
                        break;
                    default:
                        sb.append(field.fieldName);
                        sb.append(" (Before: ");
                        sb.append(field.previousValue);
                        sb.append(", After: ");
                        sb.append(field.newValue);
                        sb.append(")");
                        sb.append(", ");
                        break;
                }
            }
        }

        if (sb.length() > 0) {
            int start = sb.length() - 2;
            int end = sb.length() - 1;
            sb.delete(start, end);
        }

        String changedFieldsString = sb.toString().trim();
        if (changedFieldsString.isEmpty()) {
            changedFieldsString = null;
        }
        return changedFieldsString;
    }

    private boolean listContainsProductIdentifier(List<ProductIdentifier> list, ProductIdentifier pid,
                                                  ProductIdentifier mainProductIdentifier) {
        boolean listContainsObject = false;
        String ident = null;
        String identType = null;

        if (pid != null) {
            ident = pid.identifier;
            identType = pid.identifierType;
        }
        if ((ident != null) && (ident.equals(mainProductIdentifier.identifier)) &&
                (identType != null) && (identType.equals(mainProductIdentifier.identifierType))) {
            listContainsObject = true;
        } else {
            for (ProductIdentifier listObj : list) {
                if (productIdentifiersAreEqual(pid, listObj)) {
                    listContainsObject = true;
                    break;
                }
            }
        }
        return listContainsObject;
    }

    private boolean productIdentifiersAreEqual(ProductIdentifier pid, ProductIdentifier listObj) {
        boolean areEqual = false;
        if ((pid != null) && (listObj != null) &&
                (pid.identifierType.equals(listObj.identifierType)) &&
                (pid.identifier.equals(listObj.identifier))) {
            areEqual = true;
        }
        return areEqual;
    }

    private PackagingDetail addUnitDescription(Integer packagingLevel,
                                               Double netContentQuantity, String netContentText,
                                               Integer packageQuantity, String packageUnit,
                                               PackagingDetail newPackaging, List<PackagingDetail> packaging) {
        if (packageUnit != null) {
            PackageUnit packageUnitDo = microservice.getPackageUnitByCode(packageUnit);
            if (packageUnitDo != null) {
                String packText = packageUnitDo.packText;
                Integer innerPackMultiple = newPackaging.innerPackMultiple;
                newPackaging.packageUnitText = packText;

                String generatedPackText = packText;
                if (innerPackMultiple == null) {
                    if (packageQuantity > 1) {
                        generatedPackText += " of " + packageQuantity;
                    }
                    if ((netContentQuantity != null) && (netContentText != null) && (packagingLevel == 1)) {
                        generatedPackText += " [" + NumberUtil.getFormattedDecimal(netContentQuantity, "#.######") + netContentText + "]";
                    }
                } else {
                    generatedPackText += " of " + innerPackMultiple;
                }

                if (packagingLevel > 1) {
                    int packagingDetailCount = 0;
                    if (packaging != null) {
                        packagingDetailCount = packaging.size();
                        if (packagingDetailCount > 0) {
                            generatedPackText += " " + packaging.get(packagingDetailCount - 1).packageUnitDescription;
                        }
                    }
                }

                newPackaging.packageUnitDescription = generatedPackText;
            }
        }
        return newPackaging;
    }

}
