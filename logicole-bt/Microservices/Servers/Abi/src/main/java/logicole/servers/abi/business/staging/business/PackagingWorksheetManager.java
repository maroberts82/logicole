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
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PackagingWorksheetManager extends BaseManager {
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
    private ABiStagingUtility abiSpreadsheetUtility;

    private static final String ID = "ID";

    public ABiManagerUploadFileBuilder buildPackagingWorksheet(StagingRequestQueueRecord requestRecord, String mode, String matchOption, String filterData) throws ApplicationException, IOException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        abiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "Starting GTIN Packaging Worksheet generation...");
        abiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "Validating Search Parameters: Mode='" + mode +
                "', Match Option='" + matchOption +
                "', Search Criteria: '" + filterData +
                "'.");
        if (!abiStagingManager.isModeValid(mode)) {
            abiSpreadsheetUtility.logError(category, requestRecord.requestId, "Invalid search mode was specified.", null);
            throw new ValidationException("Invalid search mode '" + mode + "' was specified.");
        }
        if (!abiStagingManager.isMatchOptionValid(matchOption)) {
            abiSpreadsheetUtility.logError(category, requestRecord.requestId, "Invalid match option was specified.", null);
            throw new ValidationException("Invalid match option '" + matchOption + "' was specified.");
        }

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = createSpreadsheet(category, requestRecord, mode, matchOption, filterData);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        requestRecord.notes = "GTIN Packaging Worksheet generation is complete.";
        abiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "GTIN Packaging Worksheet generation is complete.");
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder createSpreadsheet(String category, StagingRequestQueueRecord requestRecord, String mode, String matchOption, String filterData)
            throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        String filename = abiFileManager.generateTempFilename("PackagingWorksheet", "tsv");
        abiSpreadsheetUtility.logMessage(category, requestId, "Packaging Worksheet File: " + filename);

        List<String> recordsMissingPackaging = new ArrayList<>();

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeHeader(writer);
            List<String> idList = abiCatalogStagingDao.getProvisionalInUseStagingRecordIds(mode, matchOption, filterData);
            int listSize = idList.size();
            abiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "Number of Staging Records found: " + listSize);


            int chunkSize = 1000;
            int statusReportSize = 100;
            for (int i = 0; i < listSize; i += chunkSize) {
                int startIndex = i;
                int endIndex = startIndex + chunkSize;
                if (endIndex > listSize) {
                    endIndex = listSize;
                }
                List<String> subList = idList.subList(startIndex, endIndex);
                abiSpreadsheetUtility.logMessage(category, requestId, "Comparing staging records " +
                        startIndex + " to " + endIndex + " against Packaging." +
                        " Status is reported every " + statusReportSize + " records.");
                List<AbiCatalogStaging> records = abiCatalogStagingDao.findByIds(subList);
                int innerCount = startIndex;
                for (AbiCatalogStaging record : records) {
                    if ((innerCount % statusReportSize) == 0) {
                        abiSpreadsheetUtility.reportStatus(category, requestId, innerCount, requestRecord);
                    }
                    writeDetailRecord(writer, record);
                    innerCount++;
                }
            }
            abiSpreadsheetUtility.logMessage(category, requestId, "Packaging Worksheet generation is complete. Sending file to File Manager.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.PackagingWorksheet;
            uploadPackagingWorksheetSummary(aBiManagerUploadFileBuilder, recordsMissingPackaging);
            abiSpreadsheetUtility.logMessage(category, requestId, "File is ready for download.");
        } catch (IOException ex) {
            logger.error("An error occurred while generating the Packaging Worksheet: " + ex.getMessage());
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    private void uploadPackagingWorksheetSummary(ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder, List<String> recordsMissingPackaging) throws ApplicationException, IOException {
        int missingCount = recordsMissingPackaging.size();
        String category = aBiManagerUploadFileBuilder.category;
        String requestId = aBiManagerUploadFileBuilder.requestId;
        abiSpreadsheetUtility.logMessage(category, requestId, "Number of Staging Records without matching Packaging: " +
                missingCount);
        if (missingCount > 0) {
            abiSpreadsheetUtility.logMessage(category, requestId, "Uploading Packaging Worksheet Summary.");
            String filename = abiFileManager.generateTempFilename("PackagingWorksheetSummary", "tsv");
            abiSpreadsheetUtility.logMessage(category, requestId, "Packaging Worksheet Summary File: " + filename);

            Path filePath = Paths.get(filename);
            try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
                writer.write("enterpriseProductIdentifier\tmmcProductIdentifier\r\n");
                writer.flush();
                for (String entry : recordsMissingPackaging) {
                    String[] parts = entry.split(";");
                    writer.write(parts[0] + "\t" + parts[1] + "\r\n");
                    writer.flush();
                }
                abiSpreadsheetUtility.logMessage(category, requestId, "Packaging Worksheet Summary generation is complete. Sending file to File Manager.");
                aBiManagerUploadFileBuilder.exceptionFilename = filename;
            } catch (IOException ex) {
                logger.error("An error occurred while generating the Packaging Worksheet Summary: " + ex.getMessage());
                throw ex;
            }
        }
    }

    protected void writeHeader(BufferedWriter writer) throws IOException {
        String[] headings = {
                "id",
                "epi",
                "matchStyle",
                "siteCount",
                "mmcProductIdentifier",
                "shortItemDescription",
                "longItemDescription",
                "manufacturer",
                "ndc",
                "manufacturerCatalogNumber",
                "gtin1",
                "hibcc1",
                "gudidIdentifierType1",
                "packageUnit1",
                "packageQuantity1",
                "gtin2",
                "hibcc2",
                "gudidIdentifierType2",
                "packageUnit2",
                "packageQuantity2",
                "gtin3",
                "hibcc3",
                "gudidIdentifierType3",
                "packageUnit3",
                "packageQuantity3",
                "secondaryProductIdentifier",
                "netContentText",
                "netContentQuantity"
        };
        String line = abiSpreadsheetUtility.buildTabbedValueLine(headings);
        writer.write(line);
        writer.flush();
    }

    private void writeDetailRecord(BufferedWriter writer, AbiCatalogStaging record) throws IOException {
        List<String> mmcIdStringList = abiSpreadsheetUtility.buildStringListFromIntegerList(record.mmcProductIdentifiers);
        for (String mmcId : mmcIdStringList) {
            StringBuilder sb = new StringBuilder(100);

            sb.append(StringUtil.doubleQuote(record.getId()));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.enterpriseProductIdentifier));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(ID));
            sb.append("\t");
            sb.append(StringUtil.replaceNullWithEmptyString(record.siteCount));
            sb.append("\t");
            sb.append(mmcId);
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.shortItemDescription));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.longItemDescription));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.manufacturer));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.ndc));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(record.manufacturerCatalogNumber));
            sb.append("\t");
            // gtin1 - empty
            sb.append("\t");
            // hibcc1 - empty
            sb.append("\t");
            // gudidIdentifierType1 - empty
            sb.append("\t");
            // packageUnit1 - empty
            sb.append("\t");
            // packageQuantity1 - empty
            sb.append("\t");
            // gtin2 - empty
            sb.append("\t");
            // hibcc2 - empty
            sb.append("\t");
            // gudidIdentifierType2 - empty
            sb.append("\t");
            // packageUnit2 - empty
            sb.append("\t");
            // packageQuantity2 - empty
            sb.append("\t");
            // gtin3 - empty
            sb.append("\t");
            // hibcc3 - empty
            sb.append("\t");
            // gudidIdentifierType3 - empty
            sb.append("\t");
            // packageUnit3 - empty
            sb.append("\t");
            // packageQuantity3 - empty
            sb.append("\t");
            // secondaryProductIdentifier - empty
            sb.append("\t");
            // netContentText - empty
            sb.append("\t");
            // netContentQuantity – empty

            sb.append("\r\n");
            String line = sb.toString();
            writer.write(line);
            writer.flush();
        }
    }
}
