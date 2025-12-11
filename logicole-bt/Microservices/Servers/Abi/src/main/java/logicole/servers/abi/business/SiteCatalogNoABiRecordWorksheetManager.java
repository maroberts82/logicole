package logicole.servers.abi.business;

import logicole.common.datamodels.abi.AbiTaskHistory;
import logicole.common.datamodels.abi.AbiTempData;
import logicole.common.datamodels.abi.ManufacturerSiteCatalogRecords;
import logicole.common.datamodels.abi.staging.EAbiFileType;
import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.datamodels.abi.types.TempDataLineType;
import logicole.common.datamodels.product.SiteCatalogRecord;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.business.staging.business.ABiStagingRequestQueueManager;
import logicole.servers.abi.dao.staging.AbiTaskHistoryDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.*;

// Moving this logic down to microservice
@ApplicationScoped
public class SiteCatalogNoABiRecordWorksheetManager extends BaseManager {
    @Inject
    private AbiTaskHistoryDao abiTaskHistoryDao;
    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private ConfigurationManager configurationManager;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private TempDataManager tempDataManager;

    public List<String> buildSiteCatalogNoABiRecordWorksheet(String requestId, String category, Integer minimumGroupSize,
                                                                   Integer minimumOrderSize, Boolean mmcExists,
                                                                   List<ManufacturerSiteCatalogRecords> mfrSiteCatRecList,
                                                                   String reportName) throws IOException {

        try {
            String title = tempDataManager.generateDataTitle(reportName, ".tsv");
            AbiTempData dataFile = tempDataManager.createTempDataEntry(requestId, category, title);
            String dataFileId = dataFile.tempDataId;

            title = tempDataManager.generateDataTitle(reportName + ".ProcessLog", ".tsv");
            AbiTempData processLog = tempDataManager.createTempDataEntry(requestId, category, title);
            String processLogId = processLog.tempDataId;

            logToTaskHistory(requestId, category, "Site Catalog No ABi Record Worksheet File: " + dataFile.title);
            logToTaskHistory(requestId, category, "Site Catalog No ABi Record Worksheet Process Log File: " + processLog.title);
            writeHeader(dataFileId);
            writeLogHeader(processLogId);
            writeLogDetails(processLogId, requestId, category, "Number of Manufacturers: " +
                    mfrSiteCatRecList.size());

            String currentMfrGroup = "";
            for (ManufacturerSiteCatalogRecords mfrSiteCatalog : mfrSiteCatRecList) {
                String thisMfrGroup = null;
                if (!StringUtil.isEmptyOrNull(mfrSiteCatalog.manufacturerName)) {
                    thisMfrGroup = mfrSiteCatalog.manufacturerName.substring(0, 1);


                    if (currentMfrGroup.compareTo(thisMfrGroup) != 0) {
                        String msg = "Examining site catalog records for manufacturer names starting with '" + thisMfrGroup + "'.";
                        writeLogDetails(processLog.tempDataId, requestId, category, msg);
                        logToTaskHistory(requestId, category, msg);
                        currentMfrGroup = thisMfrGroup;
                    }
                }

                long numRecords = mfrSiteCatalog.siteCatalogRecordList.size();
                String msg = "Num records for Manufacturer " + mfrSiteCatalog.manufacturerName + ": " + numRecords;
                writeLogDetails(processLog.tempDataId, requestId, INFORMATION, msg);
                logToTaskHistory(requestId, category, msg);
                if (numRecords == 0) {
                    continue;
                }
                sortSiteCatalogRecords(mfrSiteCatalog);
                processManufacturerData(dataFileId, processLog.tempDataId, requestId, category,
                        minimumGroupSize, minimumOrderSize, mfrSiteCatalog.siteCatalogRecordList);
            }

            logToTaskHistory(requestId, category, "Finished processing data.");
            List<String> tempDataIdList = new ArrayList<>();
            generateAndUploadSpreadsheets(dataFile, processLog);

            tempDataIdList.add(dataFile.tempDataId);
            tempDataIdList.add(processLog.tempDataId);
            return tempDataIdList;
        } catch (Exception ex) {
            StagingRequestQueueRecord requestRecord = stagingRequestQueueDao.findByStagingRequestId(requestId);
            requestRecord.status = StagingRequestStatusType.ERROR;
            requestRecord.notes = "Error processing request.";
            abiTaskHistoryManager.error(category, requestId,
                    "An error occurred while processing the request: " + ex.getMessage() +
                            " (Error Type: " + ex.getClass().toString() + ")", ex);
            abiStagingRequestQueueManager.updateStagingRequestQueue(requestRecord);
            throw ex;
        }
    }

    private void generateAndUploadSpreadsheets(AbiTempData dataFile, AbiTempData processLog) throws IOException {
        tempDataManager.generateAndUploadSpreadsheet(dataFile, new String[] { dataFile.requestId },
                EAbiFileType.SiteCatalogNoABiRecordWorksheet);
        tempDataManager.generateAndUploadSpreadsheet(processLog, new String[] { processLog.requestId },
                EAbiFileType.SiteCatalogNoABiRecordWorksheetProcessLog);
    }

    protected void logToTaskHistory(String requestId, String category, String message) {
        AbiTaskHistory msg = new AbiTaskHistory();
        msg.entryDate = new Date();
        msg.requestId = requestId;
        msg.category = category;
        msg.logLevel = "Information";
        msg.message = message;
        msg.userPkiDn = "LogiCole";
        abiTaskHistoryDao.insertNewRecord(msg);
    }


    // these were stolen and modified by SiteCatalogWorksheetProcesser

    private static final String INFORMATION = "INFORMATION";
    private static final String ABOVE_THRESHOLD = "ABOVE THRESHOLD";
    private static final String BELOW_THRESHOLD = "BELOW_THRESHOLD";


    protected void writeHeader(String logTempDataId) {
        StringBuilder sb = new StringBuilder(100);

        sb.append("manufacturerNm");
        sb.append("\t");
        sb.append("ndc");
        sb.append("\t");
        sb.append("manufCatNum");
        sb.append("\t");
        sb.append("Record Count");
        sb.append("\t");
        sb.append("Number of Sites");
        sb.append("\t");
        sb.append("Total Order Count");
        sb.append("\t");
        sb.append("Total Cost");
        sb.append("\t");
        sb.append("shortItemDesc");
        sb.append("\t");
        sb.append("productSeqId");
        sb.append("\t");
        sb.append("commodityClsNm");

        sb.append("\r\n");
        String line = sb.toString();
        tempDataManager.tempDataWrite(logTempDataId, TempDataLineType.HEADER, line);
    }

    private void writeLogHeader(String logTempDataId) {
        tempDataManager.tempDataWrite(logTempDataId, TempDataLineType.HEADER,"Date/Time\tCategory\tMessage\tManufacturer" +
                "\tNDC\tMfr Catalog Number\tRecord Count\tNumber of Sites\tTotal Orders\tTotal Cost\r\n");
    }

    public void logArguments(String logTempDataId,
                             String category, String requestId,
                             Integer minimumGroupSize,
                             Integer minimumOrderSize, Boolean mmcExists) {
        String msg = "Minimum Order Count: " + minimumGroupSize;
        writeLogDetails(logTempDataId, requestId, INFORMATION, msg);
        logToTaskHistory(requestId, category, msg);

        msg = "Minimum Order Size: " + minimumOrderSize;
        writeLogDetails(logTempDataId, requestId, INFORMATION, msg);
        logToTaskHistory(requestId, category, msg);

        msg = "MMC ID Exists? " + mmcExists;
        writeLogDetails(logTempDataId, requestId, INFORMATION, msg);
        logToTaskHistory(requestId, category, msg);
    }

    private void processManufacturerData(String dataTempDataId, String logTempDataId, String requestId, String category,
                                         Integer minimumGroupSize, Integer minimumOrderSize,
                                         List<SiteCatalogRecord> siteCatalogRecords) {
        String currentLevel = null;
        Integer totalOrders = 0;
        int totalCost = 0;
        List<SiteCatalogRecord> groupRecords = new ArrayList<>();

        for (SiteCatalogRecord record : siteCatalogRecords) {
            String recordLevel = getRecordLevelString(record);
            if (currentLevel == null) {
                currentLevel = recordLevel;
            }

            if (!recordLevel.equals(currentLevel)) {
                processLevelBreak(dataTempDataId, logTempDataId, requestId, category, minimumGroupSize, minimumOrderSize, groupRecords, totalOrders, totalCost);
                currentLevel = recordLevel;
                totalOrders = 0;
                totalCost = 0;
                groupRecords.clear();
            }
            totalOrders += record.orderCount;
            totalCost = totalCost + record.orderCost.getDoubleVal().intValue();
            groupRecords.add(record);
        }
        if (!groupRecords.isEmpty()) {
            processLevelBreak(dataTempDataId, logTempDataId, requestId, category, minimumGroupSize, minimumOrderSize,
                    groupRecords, totalOrders, totalCost);
        }
    }

    private void processLevelBreak(String dataTempDataId, String logTempDataId,
                                   String requestId, String category,
                                   Integer minimumGroupSize, Integer minimumOrderSize,
                                   List<SiteCatalogRecord> groupRecords,
                                   Integer totalOrders, Integer totalCost) {

        if ((totalOrders > minimumGroupSize) || (totalCost > minimumOrderSize)) {
            writeLogDetails(logTempDataId, requestId, category,
                    ABOVE_THRESHOLD,
                    groupRecords,
                    totalOrders,
                    totalCost);

            writeDetails(dataTempDataId, groupRecords, totalOrders, totalCost);
        } else {
            writeLogDetails(logTempDataId, requestId, category, BELOW_THRESHOLD,
                    groupRecords,
                    totalOrders,
                    totalCost);
        }
    }

    private String getRecordLevelString(SiteCatalogRecord record) {
        return record.manufacturerNm + "," + record.ndc + "," + record.manufCatNum;
    }

    private int getNumberOfSites(List<SiteCatalogRecord> records) {
        List<String> sites = new ArrayList<>();
        if (records != null) {
            records.forEach((record) -> {
                String site = record.siteDodaac;
                if (!sites.contains(site)) {
                    sites.add(site);
                }
            });
        }
        return sites.size();
    }

    private void writeLogDetails(String tempDataId, String requestId, String category, String message) {
        tempDataManager.tempDataWrite(tempDataId,TempDataLineType.RECORD, DateUtil.formatDateForTsv(Calendar.getInstance().getTime()) + "\t" +
                category + "\t" +
                message +
                "\t\t\t\t\t\t\t" +
                "\r\n");
    }

    private void writeLogDetails(String tempDataId, String requestId, String category,
                                 String logCategory,
                                 List<SiteCatalogRecord> records,
                                 Integer totalOrders,
                                 Integer totalCost) {

        SiteCatalogRecord record = records.get(0);
        String manufacturerName = record.manufacturerNm;
        String ndc = record.ndc;
        String manufacturerCatalogNumber = record.manufCatNum;

        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(logCategory));
        sb.append("\t");
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(manufacturerName));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(ndc));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(manufacturerCatalogNumber));
        sb.append("\t");
        sb.append(records.size());
        sb.append("\t");
        sb.append(getNumberOfSites(records));
        sb.append("\t");
        sb.append(totalOrders);
        sb.append("\t");
        sb.append(totalCost);

        sb.append("\r\n");
        String line = sb.toString();
        tempDataManager.tempDataWrite(tempDataId,TempDataLineType.RECORD, line);
    }

    private void writeDetails(String tempDataId, List<SiteCatalogRecord> records,
                              Integer totalOrders, Integer totalCost) {
        StringBuilder sb = new StringBuilder(100);
        SiteCatalogRecord record = records.get(0);
        if (!StringUtil.isEmptyOrNull(record.manufacturerNm)) {
            sb.append(StringUtil.doubleQuote(record.manufacturerNm));
        }
        sb.append("\t");
        if (!StringUtil.isEmptyOrNull(record.ndc)) {
            sb.append(StringUtil.doubleQuote(record.ndc));
        }
        sb.append("\t");
        if (!StringUtil.isEmptyOrNull(record.manufCatNum)) {
            sb.append(StringUtil.doubleQuote(record.manufCatNum));
        }
        sb.append("\t");
        sb.append(records.size());
        sb.append("\t");
        sb.append(getNumberOfSites(records));
        sb.append("\t");
        sb.append(totalOrders);
        sb.append("\t");
        sb.append(totalCost);
        sb.append("\t");
        if (!StringUtil.isEmptyOrNull(record.shortItemDesc)) {
            sb.append(StringUtil.doubleQuote(record.shortItemDesc));
        }
        sb.append("\t");
        if (null != record.productSeqId) {
            sb.append(StringUtil.doubleQuote(record.productSeqId.toString()));
        }
        sb.append("\t");
        if (!StringUtil.isEmptyOrNull(record.commodityClsNm)) {
            sb.append(StringUtil.doubleQuote(record.commodityClsNm));
        }

        sb.append("\r\n");
        String line = sb.toString();
        tempDataManager.tempDataWrite(tempDataId,TempDataLineType.RECORD, line);
    }

    private void sortSiteCatalogRecords(ManufacturerSiteCatalogRecords mfrSiteCatalogRecords) {
        Collections.sort(mfrSiteCatalogRecords.siteCatalogRecordList, (left, right) -> {
            int result;
            if ((left.ndc == null) && (right.ndc == null)) {
                result = 0;
            } else if ((left.ndc != null) && (right.ndc == null)) {
                result = -1;
            } else if ((left.ndc == null) && (right.ndc != null)) {
                result = 1;
            } else {
                result = left.ndc.compareTo(right.ndc);
            }
            if (result == 0) {
                if ((left.manufCatNum == null) && (right.manufCatNum == null)) {
                    result = 0;
                } else if ((left.manufCatNum != null) && (right.manufCatNum == null)) {
                    result = -1;
                } else if ((left.manufCatNum == null) && (right.manufCatNum != null)) {
                    result = 1;
                } else {
                    result = left.manufCatNum.compareTo(right.manufCatNum);
                }
            }
            return result;
        });
    }

}
