package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.EcriUploadRecordType;
import logicole.common.datamodels.abi.types.EProcessInputLineStatus;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.datamodels.abi.types.StagingUploadUpdateResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.staging.ABiStagingUtility;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.dao.staging.AbiCatalogRecordDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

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
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

;

@ApplicationScoped
public class EcriUploadManager extends BaseManager {
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Inject
    private ABiStagingUtility spreadsheetUtility;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private AbiCatalogRecordDao abiCatalogRecordDao;
    @Inject
    private ABiFileManager abiFileManager;
    @Inject
    private EcriDataFileManager ecriDataFileManager;
    @Inject
    private ObjectMapper objectMapper;

    public ABiManagerUploadFileBuilder processIncomingRequest(StagingRequestQueueRecord requestRecord)
            throws IOException, ApplicationException {
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        String requestId = requestRecord.requestId;
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String filename = requestRecord.argumentList.get(0);
        logInfoMessage(category, requestId,
                "Starting update from uploaded ECRI Equipment Data File.  Using file " + filename);
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = processUploadFile(category, requestId, requestRecord, filename);
        requestRecord.status = StagingRequestStatusType.COMPLETE;
        String message = "Upload ECRI Equipment Data File Processing is complete. Number of records processed: "
                + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalInputRecords;
        logInfoMessage(category, requestId, message);
        requestRecord.notes = message;
        logInfoMessage(category, requestId, ">     Number of records Updated: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalRecordsUpdated);
        logInfoMessage(category, requestId, "> Number of records Not Updated: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalRecordsNotUpdated);
        logInfoMessage(category, requestId, ">    Number of records Rejected: " + aBiManagerUploadFileBuilder.stagingUploadUpdateResult.totalRecordsRejected);
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder processUploadFile(String category, String requestId,
                                                          StagingRequestQueueRecord requestRecord, String filename) throws IOException, ApplicationException {

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        StagingUploadUpdateResult result = new StagingUploadUpdateResult();
        int numRecords = 0;

        String resultsFilename = abiFileManager.generateTempFilename("ApplyEcriUploadDataResults", "tsv");
        spreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + resultsFilename);
        Path filePath = Paths.get(resultsFilename);

        try (FileReader reader = new FileReader(filename);
             BufferedReader bufferedReader = new BufferedReader(reader);
             BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8,
                     StandardOpenOption.CREATE)) {
            writeHeader(writer);
            List<String> rejectionFileLines = new ArrayList<>();

            String inputLine = null;
            int recordNumber = 1;
            int statusReportSize = 100;
            while ((inputLine = bufferedReader.readLine()) != null) {
                if ((recordNumber % statusReportSize) == 0) {
                    spreadsheetUtility.reportStatus(category, requestId, recordNumber, requestRecord);
                }
                // skip first record which is a header row
                if ((numRecords > 0) && (!lineIsEmpty(inputLine))) {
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

            spreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = resultsFilename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyUploadedEcriDataResults;

        } catch (Exception ex) {
            throw new IOException(
                    "Error reading input file '" + filename + "'. Processing stopped on line " + numRecords + ".", ex);
        }
        result.totalInputRecords = (numRecords - 1);
        aBiManagerUploadFileBuilder.stagingUploadUpdateResult = result;
        return aBiManagerUploadFileBuilder;
    }

    private boolean lineIsEmpty(String inputLine) {
        return (StringUtil.isEmptyOrNull(inputLine) || (StringUtil.isEmptyOrNull(inputLine.replace("\t", " ").trim())));
    }

    private EProcessInputLineStatus processInputLine(BufferedWriter summaryWriter, int recordNumber, String inputLine)
            throws ApplicationException, IOException {
        EProcessInputLineStatus status = EProcessInputLineStatus.Rejected;

        EcriUploadRecordType inputRecord = ecriDataFileManager.parseInputRecord(recordNumber, inputLine);
        List<String> validationErrors = ecriDataFileManager.validateInputData(inputRecord);
        if (validationErrors.isEmpty()) {
            createABiRecords(inputRecord, summaryWriter);
            status = EProcessInputLineStatus.Updated;
        } else {
            writeSummaryDetail(summaryWriter, "Rejected", String.join(ABiStagingUtility.NEWLINE_WITH_TWO_TABS, validationErrors),
                    null, null, inputRecord);
        }
        return status;
    }

    private void createABiRecords(EcriUploadRecordType inputRecord, BufferedWriter summaryWriter) throws IOException {
        AbiCatalogStaging catStagingRec = ecriDataFileManager.convertToABiStagingRecord(inputRecord);
        AbiCatalogStaging newCatStagingRec = abiCatalogStagingDao.insert(catStagingRec);

        AbiCatalogRecord catRec;
        catRec = objectMapper.getObject(AbiCatalogRecord.class, catStagingRec);
        AbiCatalogRecord newCatRec = abiCatalogRecordDao.insert(catRec);

        writeSummaryDetail(summaryWriter, "Inserted", "created Catalog Staging and Catalog Records.",
                newCatStagingRec.getId(), newCatRec.getId(), inputRecord);

    }

    protected void writeHeader(BufferedWriter writer) throws IOException {
        String[] headings = {"Date", "Result", "Messages",
                "abiCatalogStaging ID", "abiCatalog ID",
                "Record Number",
                "ECRI Standardized Sourcebase Manufacturer",
                "ECRI Standardized Sourcebase Code", "ECRI Standardized Product", "ECRI Standardized Catalog Number",
                "ECRI Standardized UMDNS", "ECRI Standardized UMDNS Code", "ECRI Standardized Product Identifier",};
        String line = spreadsheetUtility.buildTabbedValueLine(headings);
        writer.write(line);
        writer.flush();
    }

    private void logInfoMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }

    private void writeSummaryDetail(BufferedWriter summaryWriter, String result, String messages,
                                    String abiCatalogStagingId,
                                    String abiCatalogId,
                                    EcriUploadRecordType inputRecord) throws IOException {
        StringBuilder sb = new StringBuilder(1024);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(result);
        sb.append("\t");
        sb.append(messages);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(abiCatalogStagingId));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(abiCatalogId));
        sb.append("\t");
        sb.append(StringUtil.replaceNullWithEmptyString(inputRecord.recordNumber));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(inputRecord.sourcebaseManufacturer));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(inputRecord.sourcebaseCode));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(inputRecord.product));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(inputRecord.catalogNumber));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(inputRecord.umdns));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(inputRecord.umdnsCode));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(inputRecord.productIdentifier));
        sb.append("\r\n");
        String line = sb.toString();
        summaryWriter.write(line);
        summaryWriter.flush();
    }
}