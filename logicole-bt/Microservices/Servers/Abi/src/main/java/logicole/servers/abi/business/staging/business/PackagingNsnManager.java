package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.MmcNsnMap;
import logicole.common.datamodels.abi.PackagingDetail;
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
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.MmcNsnMapDao;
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
import java.util.Calendar;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class PackagingNsnManager extends BaseManager {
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
    private ABiStagingUtility spreadsheetUtility;
    @Inject
    private MmcNsnMapDao mmcNsnMapDao;


    public ABiManagerUploadFileBuilder applyNsnsToPackagingRecords(StagingRequestQueueRecord requestRecord) throws IOException, ApplicationException {
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        logMessage(category, requestRecord.requestId, "Starting Apply NSNs to Packaging Records Request...");

        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = applyNsnsToPackagingRecords(category, requestRecord);

        requestRecord.status = StagingRequestStatusType.COMPLETE;
        logMessage(category, requestRecord.requestId, "Apply NSNs to Packaging Records Request is complete.");
        stagingRequestQueueDao.update(requestRecord);

        return aBiManagerUploadFileBuilder;
    }

    public boolean applyNsnsToPackagingRecord(AbiCatalogStaging record) {
        return applyNsnsToPackagingRecord(record, null);
    }


    private ABiManagerUploadFileBuilder applyNsnsToPackagingRecords(String category, StagingRequestQueueRecord requestRecord)
            throws IOException, ApplicationException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String requestId = requestRecord.requestId;
        List<String> idList = abiCatalogStagingDao.getGhxOrInUseStagingRecordIdsWithMmcId();
        int listSize = idList.size();
        logMessage(category, requestId, "Number of records with an MMC ID Code to examine: " + listSize);

        String filename = abiFileManager.generateTempFilename("ApplyNsnsToPackagingRecordsResults", "tsv");
        spreadsheetUtility.logMessage(category, requestId, "Using Temp File: " + filename);

        long updatedRecordCount = 0;
        long notUpdatedRecordCount = 0;

        Path filePath = Paths.get(filename);
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8, StandardOpenOption.CREATE)) {
            writeApplyNsnsToPackagingRecordsHeader(writer);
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
                        spreadsheetUtility.reportStatus(category, requestId, innerCount, requestRecord);
                    }
                    if (updateNsnsOnPackagingRecord(writer, record)) {
                        updatedRecordCount++;
                        requestRecord.notes = "Staging Records Updated: " + updatedRecordCount;
                    } else {
                        notUpdatedRecordCount++;
                    }
                    innerCount++;
                }
            }
            logMessage(category, requestId, "Apply NSNs to Packaging Records Summary:");
            logMessage(category, requestId, ">   Number of records updated: " + updatedRecordCount);
            logMessage(category, requestId, ">   Number of records not updated: " + notUpdatedRecordCount);

            requestRecord.notes = "Update Attributes Complete. Updated: " + updatedRecordCount +
                    ", Not Updated: " + notUpdatedRecordCount;
            stagingRequestQueueDao.update(requestRecord);
            spreadsheetUtility.logMessage(category, requestId, "Spreadsheet generation is complete.");
            aBiManagerUploadFileBuilder.category = category;
            aBiManagerUploadFileBuilder.requestId = requestId;
            aBiManagerUploadFileBuilder.fileName = filename;
            aBiManagerUploadFileBuilder.abiFileType = EAbiFileType.ApplyNsnsToPackagingRecordsResults;
        } catch (IOException ex) {
            logger.error("An error occurred while writing the Apply NSNs to Packaging Records Detail Spreadsheet: " + ex.getMessage());
            throw ex;
        }
        return aBiManagerUploadFileBuilder;
    }

    private boolean updateNsnsOnPackagingRecord(BufferedWriter writer, AbiCatalogStaging record) throws IOException {
        List<MmcNsnMap> usedInUpdate = new ArrayList<>();
        boolean updatedNsns = applyNsnsToPackagingRecord(record, usedInUpdate);
        if (updatedNsns) {
            writeStagingRecordUpdated(writer, record, usedInUpdate);
        } else {
            writeStagingRecordNotUpdated(writer, record);
        }
        return updatedNsns;
    }

    private void writeApplyNsnsToPackagingRecordsHeader(BufferedWriter writer) throws IOException {
        String[] headerFields = new String[]{
                "Date",
                "Result",
                "StagingRecordId",
                "Enterprise Product Identifier",
                "MMC Product Identifier",
                "Package Quantity",
                "NSN"
        };
        writer.write(String.join("\t", headerFields) + "\r\n");
        writer.flush();
    }

    private void writeStagingRecordNotUpdated(BufferedWriter writer, AbiCatalogStaging record) throws IOException {
        writeDetailRecords(writer, "NOT UPDATED", record, null);
    }

    private void writeStagingRecordUpdated(BufferedWriter writer, AbiCatalogStaging record,
                                           List<MmcNsnMap> usedInUpdate) throws IOException {
        writeDetailRecords(writer, "UPDATED NSN", record, usedInUpdate);
    }

    private void writeDetailRecords(BufferedWriter writer, String result, AbiCatalogStaging record,
                                    List<MmcNsnMap> usedInUpdate) throws IOException {
        String id = record.getId();
        String entProdId = record.enterpriseProductIdentifier;
        if ((usedInUpdate == null) || (usedInUpdate.isEmpty())) {
            if (Objects.nonNull(record.mmcProductIdentifiers)) {
                for (Integer mmcProdId : record.mmcProductIdentifiers) {
                    writeDetailRecord(writer, result, id, entProdId, mmcProdId, null);
                }
            } else {
                writeDetailRecord(writer, result, id, entProdId, null, null);
            }
        } else {
            for (MmcNsnMap mapRecord : usedInUpdate) {
                if (Objects.nonNull(record.mmcProductIdentifiers)) {
                    for (Integer mmcProdId : record.mmcProductIdentifiers) {
                        writeDetailRecord(writer, result, id, entProdId, mmcProdId, mapRecord);
                    }
                } else {
                    writeDetailRecord(writer, result, id, entProdId, null, mapRecord);
                }
            }
        }
    }

    private void writeDetailRecord(BufferedWriter writer, String result, String id, String entProdId, Integer mmcProdId, MmcNsnMap mapRecord) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(result);
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(id));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(entProdId));
        sb.append("\t");
        sb.append(StringUtil.replaceNullWithEmptyString(mmcProdId));
        sb.append("\t");
        sb.append((mapRecord != null) ?
                StringUtil.replaceNullWithEmptyString(mapRecord.packageQuantity) :
                "");
        sb.append("\t");
        sb.append((mapRecord != null) ?
                StringUtil.doubleQuote(mapRecord.nsn) :
                "");
        sb.append("\t");

        sb.append("\r\n");
        String line = sb.toString();
        writer.write(line);
        writer.flush();
    }

    private boolean applyNsnsToPackagingRecord(AbiCatalogStaging record, List<MmcNsnMap> usedInUpdate) {
        boolean recordWasUpdated = false;

        if (record != null) {
            // Integer mmcProdId = record.mmcProductIdentifier;
            List<PackagingDetail> packagingRecords = record.packaging;
            if ((packagingRecords != null) && (!packagingRecords.isEmpty())) {
                if ((Objects.nonNull(record.mmcProductIdentifiers)) && (!record.mmcProductIdentifiers.isEmpty())) {
                    for (Integer mmcProdId : record.mmcProductIdentifiers) {
                        List<MmcNsnMap> mapRecords = mmcNsnMapDao.getByMmcProductIdentifier(mmcProdId);
                        if ((mapRecords != null) && (!mapRecords.isEmpty())) {
                            for (MmcNsnMap mapRecord : mapRecords) {
                                for (PackagingDetail packagingRecord : packagingRecords) {
                                    if (addNsnsToPackagingDetail(mapRecord, packagingRecord)) {
                                        if (usedInUpdate != null) {
                                            usedInUpdate.add(mapRecord);
                                        }
                                        recordWasUpdated = true;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (recordWasUpdated) {
            abiCatalogStagingDao.update(record);
        }
        return recordWasUpdated;
    }

    protected void logMessage(String category, String requestId, String message) {
        abiTaskHistoryManager.info(category, requestId, message);
    }

    private boolean addNsnsToPackagingDetail(MmcNsnMap mapRecord, PackagingDetail packagingRecord) {
        boolean recordWasUpdated = false;
        Integer pkgQuantity = mapRecord.packageQuantity;
        String nsn = mapRecord.nsn;
        if ((pkgQuantity != null) && (!StringUtil.isEmptyOrNull(nsn))) {
            List<String> nsnList = packagingRecord.nsn;
            Integer recordPkgQty = packagingRecord.packageQuantity;
            if ((recordPkgQty != null) && (recordPkgQty.compareTo(pkgQuantity) == 0)) {
                if (nsnList == null) {
                    nsnList = new ArrayList<>();
                }
                if (!nsnList.contains(nsn)) {
                    nsnList.add(nsn);
                    recordWasUpdated = true;
                }
            }
        }
        return recordWasUpdated;
    }
}
