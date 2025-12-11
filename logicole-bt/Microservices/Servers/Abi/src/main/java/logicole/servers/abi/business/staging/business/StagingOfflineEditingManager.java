package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.staging.ABiManagerUploadFileBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.EAbiFileType;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.staging.ABiStagingUtility;
import logicole.servers.abi.business.staging.AbiStagingManager;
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
import java.util.List;

@ApplicationScoped
public class StagingOfflineEditingManager extends BaseManager {
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private ABiFileManager abiFileManager;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private ABiStagingUtility spreadsheetUtility;

    public ABiManagerUploadFileBuilder buildStagingEditingSpreadsheet(StagingRequestQueueRecord requestRecord, String mode, String matchOption, String filterData)
            throws ApplicationException, IOException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        spreadsheetUtility.logMessage(category, requestRecord.requestId, "Starting Build Staging Editing Spreadsheet generation...");
        spreadsheetUtility.logMessage(category, requestRecord.requestId, "Validating Search Parameters: Mode='" + mode +
                "', Match Option='" + matchOption +
                "', Search Criteria: '" + filterData +
                "'.");
        if (!abiStagingManager.isModeValid(mode)) {
            spreadsheetUtility.logError(category, requestRecord.requestId, "Invalid search mode was specified.", null);
            throw new ValidationException("Invalid search mode '" + mode + "' was specified.");
        }
        if (!abiStagingManager.isMatchOptionValid(matchOption)) {
            spreadsheetUtility.logError(category, requestRecord.requestId, "Invalid match option was specified.", null);
            throw new ValidationException("Invalid match option '" + matchOption + "' was specified.");
        }

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = createSpreadsheet(category, requestRecord, mode, matchOption, filterData);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        requestRecord.notes = "Staging Editing Spreadsheet generation is complete.";
        spreadsheetUtility.logMessage(category, requestRecord.requestId, "Staging Editing Spreadsheet generation is complete.");
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder createSpreadsheet(String category, StagingRequestQueueRecord requestRecord, String mode, String matchOption, String filterData)
            throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        String filename = abiFileManager.generateTempFilename("EditableStagingData", "tsv");
        spreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeHeader(writer);
            List<String> idList = abiCatalogStagingDao.getStagingRecordIds(mode, matchOption, filterData);
            int listSize = idList.size();
            spreadsheetUtility.logMessage(category, requestRecord.requestId, "Number of Staging Records found: " + listSize);


            int chunkSize = 1000;
            int statusReportSize = 100;
            for (int i = 0; i < listSize; i += chunkSize) {
                int startIndex = i;
                int endIndex = startIndex + chunkSize;
                if (endIndex > listSize) {
                    endIndex = listSize;
                }
                List<String> subList = idList.subList(startIndex, endIndex);
                spreadsheetUtility.logMessage(category, requestId, "Writing records " + startIndex + " to " + endIndex + "." +
                        " Status is reported every " + statusReportSize + " records.");
                List<AbiCatalogStaging> records = abiCatalogStagingDao.findByIds(subList);
                int innerCount = startIndex;
                for (AbiCatalogStaging record : records) {
                    if ((innerCount % statusReportSize) == 0) {
                        String message = "Writing Record " + innerCount + ".";
                        spreadsheetUtility.logMessage(category, requestId, message);
                        requestRecord.notes = message;
                        stagingRequestQueueDao.update(requestRecord);
                    }
                    writeDetailRecord(writer, record);
                    innerCount++;
                }
            }
            spreadsheetUtility.logMessage(category, requestId, "Staging Editing Spreadsheet generation is complete. Sending file to File Manager.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.EditableStagingData;
            spreadsheetUtility.logMessage(category, requestId, "File is ready for download.");
        } catch (IOException ex) {
            logger.error("An error occurred while generating the Staging Editing Spreadsheet: " + ex.getMessage());
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    protected void writeHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("Object ID");
        sb.append("\t");
        sb.append("enterpriseProductIdentifier");
        sb.append("\t");
        sb.append("clinicalDescription");
        sb.append("\t");
        sb.append("shortItemDescription");
        sb.append("\t");
        sb.append("longItemDescription");
        sb.append("\t");
        sb.append("fullDescription");
        sb.append("\t");
        sb.append("manufacturer");
        sb.append("\t");
        sb.append("manufacturerCatalogNumber");
        sb.append("\t");
        sb.append("ndc");
        sb.append("\t");
        sb.append("ghxProductIdentifier");
        sb.append("\t");
        sb.append("mmcProductIdentifier");
        sb.append("\t");
        sb.append("commodityType");
        sb.append("\t");
        sb.append("productStatus");
        sb.append("\t");
        sb.append("unspscCode");
        sb.append("\t");
        sb.append("unspscSegment");
        sb.append("\t");
        sb.append("unspscFamily");
        sb.append("\t");
        sb.append("unspscClass");
        sb.append("\t");
        sb.append("unspscCommodity");
        sb.append("\t");
        sb.append("hcpcsCode");
        sb.append("\t");
        sb.append("hcpcsDescription");
        sb.append("\t");
        sb.append("hcpcsStatus");
        sb.append("\t");
        sb.append("productNoun");
        sb.append("\t");
        sb.append("productType");
        sb.append("\t");
        sb.append("age");
        sb.append("\t");
        sb.append("gender");
        sb.append("\t");
        sb.append("sizeShape");
        sb.append("\t");
        sb.append("color");
        sb.append("\t");
        sb.append("flavor");
        sb.append("\t");
        sb.append("fragrance");
        sb.append("\t");
        sb.append("sterileNonsterile");
        sb.append("\t");
        sb.append("hazardCode");
        sb.append("\t");
        sb.append("latexCode");
        sb.append("\t");
        sb.append("disposableReusable");
        sb.append("\t");
        sb.append("productUrl");
        sb.append("\t");
        sb.append("mmcPreferredProductIdentifier");
        sb.append("\t");
        sb.append("diameter");
        sb.append("\t");
        sb.append("volume");
        sb.append("\t");
        sb.append("weight");
        sb.append("\t");
        sb.append("lengthWidthHeight");
        sb.append("\t");
        sb.append("lengthWidthHeight2");
        sb.append("\t");
        sb.append("brandGeneric");
        sb.append("\t");
        sb.append("deaCode");
        sb.append("\t");
        sb.append("dosageForm");
        sb.append("\t");
        sb.append("drugCategory");
        sb.append("\t");
        sb.append("drugStrength");
        sb.append("\t");
        sb.append("drugUnit");
        sb.append("\t");
        sb.append("genericId");
        sb.append("\t");
        sb.append("genericName");
        sb.append("\t");
        sb.append("spDrugCode");
        sb.append("\t");
        sb.append("upc");
        sb.append("\t");
        sb.append("ecriDeviceCode");
        sb.append("\t");
        sb.append("ecriStandardizedProduct");
        sb.append("\t");
        sb.append("ecriStandardizedCatalogNumber");
        sb.append("\t");
        sb.append("ecriStandardizedManufacturer");
        sb.append("\t");
        sb.append("ghxManufacturer");
        sb.append("\t");
        sb.append("scriptproManufacturer");
        sb.append("\t");
        sb.append("catalogSource");
        sb.append("\t");
        sb.append("enterpriseProductIdentifierType");
        sb.append("\t");
        sb.append("productSubstituteGroup");
        sb.append("\t");
        sb.append("productGroup");
        sb.append("\t");
        sb.append("ecriGuid");
        sb.append("\t");
        sb.append("packagingDescription");
        sb.append("\t");
        sb.append("netContentText");
        sb.append("\t");
        sb.append("netContentQuantity");
        sb.append("\t");
        sb.append("inUseIndicator");
        sb.append("\t");
        sb.append("chargeableIndicator");
        sb.append("\t");
        sb.append("ehrIndicator");
        sb.append("\t");
        sb.append("siteCount");
        sb.append("\t");
        sb.append("preferredProductIndicator");
        sb.append("\t");
        sb.append("ghxStandardizedCatalogNumber");
        sb.append("\t");
        sb.append("storageType");
        sb.append("\t");
        sb.append("implant");
        sb.append("\t");
        sb.append("deviceCode");
        sb.append("\t");
        sb.append("deviceText");
        sb.append("\t");
        sb.append("deviceClassCode");
        sb.append("\t");
        sb.append("deviceClassText");
        sb.append("\t");
        sb.append("commonModel");
        sb.append("\t");
        sb.append("equipmentCount");
        sb.append("\t");
        sb.append("configurableItem");
        sb.append("\t");
        sb.append("customizableItem");
        sb.append("\t");
        sb.append("innerQuantity");
        sb.append("\t");
        sb.append("brandName");
        sb.append("\t");
        sb.append("labelName");
        sb.append("\t");
        sb.append("metricUnit");
        sb.append("\t");
        sb.append("metricQuantity");
        sb.append("\t");
        sb.append("packageType");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();

    }

    private void writeDetailRecord(BufferedWriter writer, AbiCatalogStaging record) throws IOException {
        List<String> mmcIdStringList = spreadsheetUtility.buildStringListFromIntegerList(record.mmcProductIdentifiers);
        for (String mmcId : mmcIdStringList) {
            StringBuilder sb = new StringBuilder(100);
            sb.append(StringUtil.doubleQuote(record.getId()));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.enterpriseProductIdentifier));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.clinicalDescription));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.shortItemDescription));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.longItemDescription));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.fullDescription));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.manufacturer));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.manufacturerCatalogNumber));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ndc));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.ghxProductIdentifier));
            sb.append("\t");
            sb.append(mmcId);
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.commodityType));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.productStatus));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.unspscCode));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.unspscSegment));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.unspscFamily));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.unspscClass));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.unspscCommodity));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.hcpcsCode));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.hcpcsDescription));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.hcpcsStatus));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.productNoun));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.productType));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.age));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.gender));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.sizeShape));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.color));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.flavor));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.fragrance));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.sterileNonsterile));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.hazardCode));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.latexCode));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.disposableReusable));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.productUrl));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.mmcPreferredProductIdentifier));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.diameter));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.volume));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.weight));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.lengthWidthHeight));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.lengthWidthHeight2));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.brandGeneric));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.deaCode));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.dosageForm));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.drugCategory));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.drugStrength));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.drugUnit));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.genericId));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.genericName));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.spDrugCode));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.upc));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ecriDeviceCode));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ecriStandardizedProduct));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ecriStandardizedCatalogNumber));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ecriStandardizedManufacturer));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ghxManufacturer));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.scriptproManufacturer));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.catalogSource));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.enterpriseProductIdentifierType));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.productSubstituteGroup));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.productGroup));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ecriGuid));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.packagingDescription));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.netContentText));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.netContentQuantity));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.inUseIndicator));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.chargeableIndicator));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ehrIndicator));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.siteCount));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.preferredProductIndicator));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ghxStandardizedCatalogNumber));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.storageType));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.implant));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.deviceCode));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.deviceText));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.deviceClassCode));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.deviceClassText));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.commonModel));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.equipmentCount));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.configurableItem));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.customizableItem));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.innerQuantity));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.brandName));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.labelName));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.metricUnit));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.metricQuantity));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.packageType));
            sb.append("\r\n");
            String line = sb.toString();
            writer.write(line);
            writer.flush();
        }
    }
}
