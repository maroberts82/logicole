package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.HcpcsImplant;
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
import logicole.servers.abi.dao.staging.HcpcsImplantDao;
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
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

;

@ApplicationScoped
public class ABiStagingUpdateAttributesManager extends BaseManager {
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private HcpcsImplantDao hcpcsImplantDao;
    @Inject
    private ABiFileManager abiFileManager;
    @Inject
    private ABiStagingUtility abiSpreadsheetUtility;
    @Inject
    private ApprovalManager approvalManager;

    private static final String YES = "Yes";
    private static final String NO = "No";

    public ABiManagerUploadFileBuilder updateImplantAttributes(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        logMessage(category, requestRecord.requestId, "Starting ABi Staging Update Implant Attributes Request...");

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = updateImplantAttributes(category, requestRecord);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        logMessage(category, requestRecord.requestId, "ABi Staging Update Implant Attributes Request is complete.");
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    private ABiManagerUploadFileBuilder updateImplantAttributes(String category, StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        List<String> idList = abiCatalogStagingDao.getHcpcsCodeRecordIds();
        int listSize = idList.size();
        logMessage(category, requestId, "Number of records with an HCPCS Code to examine: " + listSize);

        String filename = abiFileManager.generateTempFilename("ApplyImplantAttributeInfoResults", "tsv");
        abiSpreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        long updatedRecordCount = 0;
        long notUpdatedRecordCount = 0;
        long notInHcpcsTable = 0;

        List<String> hcpcsImplantList = createHcpcsImplantList();
        List<String> missingCodes = new ArrayList<>();

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeHeader(writer);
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
                    String hcpcsCode = record.hcpcsCode;
                    String implant = record.implant;

                    String lookupImplant = hcpcsImplantList.contains(hcpcsCode) ? YES : NO;
                    boolean needToUpdate = false;
                    if (StringUtil.isEmptyOrNull(implant) || !implant.equals(lookupImplant)) {
                        needToUpdate = true;
                    }
                    if (needToUpdate) {
                        writeMessage(writer, "UPDATED",
                                record.enterpriseProductIdentifier,
                                hcpcsCode,
                                implant,
                                lookupImplant);
                        record.implant = lookupImplant;
                        String updatedFieldNote =
                                "implant: (Before: '" +
                                        implant +
                                        "', After: '" +
                                        lookupImplant +
                                        "')";
                        approvalManager.prependApprovalNote(record,
                                "Record updated via Apply Implant Attribute Info. Changed fields: " + updatedFieldNote);
                        abiCatalogStagingDao.update(record);
                        updatedRecordCount++;
                    } else {
                        writeMessage(writer, "UNCHANGED",
                                record.enterpriseProductIdentifier,
                                hcpcsCode,
                                implant,
                                implant);
                        notUpdatedRecordCount++;
                    }
                    if ( ! hcpcsImplantList.contains(hcpcsCode) &&
                                 YES.equalsIgnoreCase(implant)) {
                        notInHcpcsTable++;
                        if (!missingCodes.contains(hcpcsCode)) {
                            missingCodes.add(hcpcsCode);
                        }
                    }

                innerCount++;
            }
        }
        logMessage(category, requestId, "ABi Staging Update Implant Attributes Summary:");
        logMessage(category, requestId, ">   Number of records updated: " + updatedRecordCount);
        logMessage(category, requestId, ">   Number of records not updated: " + notUpdatedRecordCount);
        logMessage(category, requestId, ">   HCPCS Codes not found: " + notInHcpcsTable);

        String missingCodeList = String.join(",", missingCodes);
        logMessage(category, requestId, "Missing HCPCS Code Summary:");
        logMessage(category, requestId, ">   Count: " + missingCodeList.length());
        logMessage(category, requestId, ">   Missing Codes: [ " + missingCodeList + " ]");

        requestRecord.notes = "Update Attributes Complete. Updated: " + updatedRecordCount +
                ", Not Updated: " + notUpdatedRecordCount +
                ", Not Found: " + notInHcpcsTable;
        stagingRequestQueueDao.update(requestRecord);
        abiSpreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
        aBiManagerUploadFileBuilder.category = category;
        aBiManagerUploadFileBuilder.requestId = requestId;
        aBiManagerUploadFileBuilder.fileName = filename;
        aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyImplantAttributeInfoResults;
    } catch (IOException ex) {
        logger.error("An error occurred while writing the apply Implant Attribute Detail Spreadsheet: " + ex.getMessage());
        throw ex;
    }
        return aBiManagerUploadFileBuilder;
}

    private List<String> createHcpcsImplantList() {
        List<String> lookup = new ArrayList<>();
        List<HcpcsImplant> records = hcpcsImplantDao.getAllData();
        for (HcpcsImplant record : records) {
            if (!record.get_isDeleted()) {
                lookup.add(record.hcpcsCode);
            }
        }
        return lookup;
    }

    protected void logMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }

    protected void writeHeader(BufferedWriter writer) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("Date");
        sb.append("\t");
        sb.append("Result");
        sb.append("\t");
        sb.append("Enterprise Product Identifier");
        sb.append("\t");
        sb.append("HCPCS Code:");
        sb.append("\t");
        sb.append("Old Implant Value");
        sb.append("\t");
        sb.append("New Implant Value");
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private void writeMessage(BufferedWriter writer, String result, String enterpriseProductIdentifier,
                              String hcpcsCode, String oldImplantValue, String newImplantValue) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(result);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(enterpriseProductIdentifier));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(hcpcsCode));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(oldImplantValue));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(newImplantValue));
        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }
}
