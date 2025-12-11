package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.staging.ABiManagerUploadFileBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.EAbiFileType;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.MmcManager;
import logicole.servers.abi.business.staging.ABiStagingUtility;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Objects;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class MmcExceptionReportManager extends BaseManager {
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private ABiFileManager abiFileManager;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private MmcManager mmcManager;
    @Inject
    private ABiStagingUtility aBiSpreadsheetUtility;

    public ABiManagerUploadFileBuilder buildMmcExceptionReport(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        aBiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "Starting MMC Exception Report generation...");
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = createSpreadsheet(category, requestRecord);
        requestRecord.status = StagingRequestStatusType.COMPLETE;
        requestRecord.notes = "MMC Exception Report generation is complete.";
        aBiSpreadsheetUtility.logMessage(category, requestRecord.requestId, "MMC Exception Report generation is complete.");
        stagingRequestQueueDao.update(requestRecord);
        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder createSpreadsheet(String category, StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        String filename = abiFileManager.generateTempFilename("MmcExceptionResults", "tsv");
        aBiSpreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeHeader(writer);
            List<String> idList = abiCatalogStagingDao.getMmcIdStagingRecordsWIds();
            int listSize = idList.size();
            aBiSpreadsheetUtility.logMessage(category, requestId, "Number of records with an MMC Product Identifier  to examine: " + listSize);

            long recordsFoundInMmcProductLookup = 0;
            long recordsNotFoundInMmcProductLookup = 0;

            int chunkSize = 1000;
            int statusReportSize = 100;
            for (int i = 0; i < listSize; i += chunkSize) {
                int startIndex = i;
                int endIndex = startIndex + chunkSize;
                if (endIndex > listSize) {
                    endIndex = listSize;
                }
                List<String> subList = idList.subList(startIndex, endIndex);
                aBiSpreadsheetUtility.logMessage(category, requestId, "Analyzing records " + startIndex + " to " + endIndex + "." +
                        " Status is reported every " + statusReportSize + " records.");
                List<AbiCatalogStaging> records = abiCatalogStagingDao.findByIds(subList);
                int innerCount = startIndex;
                for (AbiCatalogStaging stagingRecord : records) {
                    if ((innerCount % statusReportSize) == 0) {
                        aBiSpreadsheetUtility.reportStatus(category, requestId, innerCount, requestRecord);
                    }
                    if ((Objects.nonNull(stagingRecord.mmcProductIdentifiers)) && (!stagingRecord.mmcProductIdentifiers.isEmpty())) {
                        for (Integer mmcId : stagingRecord.mmcProductIdentifiers) {
                            if (Objects.nonNull(mmcManager.getMmcItem(mmcId))) {
                                recordsFoundInMmcProductLookup++;
                            } else {
                                writeDetailRecord(writer, stagingRecord);
                                recordsNotFoundInMmcProductLookup++;
                            }
                        }
                    }
                    innerCount++;
                }
            }
            if (recordsFoundInMmcProductLookup == 0) {
                writer.write("No records were found with Data Quality issues.\r\n");
                writer.flush();
            }
            aBiSpreadsheetUtility.logMessage(category, requestId, "MMC Exception Report generation Summary:");
            aBiSpreadsheetUtility.logMessage(category, requestId, ">   Number of records not found in MMC Product Table: " + recordsNotFoundInMmcProductLookup);
            aBiSpreadsheetUtility.logMessage(category, requestId, ">   Number of records found in MMC Product Table: " + recordsFoundInMmcProductLookup);
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.MmcExceptionResults;
        } catch (IOException ex) {
            logger.error("An error occurred while generating the GHX Ongoing Data Export Spreadsheet: " + ex.getMessage());
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    protected void writeHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append(StringUtil.doubleQuote("ID"));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote("Enterprise Product Identifier"));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote("Manufacturer Name"));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote("Mfr Catalog Number"));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote("NDC"));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote("Short Item Description"));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote("MMC Product Identifier"));
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeDetailRecord(BufferedWriter writer, AbiCatalogStaging stagingRecord) throws IOException {
        List<String> mmcIdStringList = aBiSpreadsheetUtility.buildStringListFromIntegerList(stagingRecord.mmcProductIdentifiers);
        for (String mmcId : mmcIdStringList) {
            StringBuilder sb = new StringBuilder(100);
            sb.append(StringUtil.doubleQuote(stagingRecord.getId()));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(stagingRecord.enterpriseProductIdentifier));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(stagingRecord.manufacturer));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(stagingRecord.manufacturerCatalogNumber));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(stagingRecord.ndc));
            sb.append("\t");
            sb.append(StringUtil.doubleQuote(stagingRecord.shortItemDescription));
            sb.append("\t");
            sb.append(mmcId);
            sb.append("\r\n");
            String line = sb.toString();
            writer.write(line);
            writer.flush();
        }
    }
}
