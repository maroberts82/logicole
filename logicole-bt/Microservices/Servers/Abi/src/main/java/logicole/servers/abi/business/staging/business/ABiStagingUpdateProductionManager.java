package logicole.servers.abi.business.staging.business;

import logicole.common.datamodels.abi.AbiTempData;
import logicole.common.datamodels.abi.ExceptionInformation;
import logicole.common.datamodels.abi.staging.*;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.datamodels.abi.types.StagingRequestType;
import logicole.common.datamodels.abi.types.TempDataLineType;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.ABiFileManager;
import logicole.servers.abi.business.TempDataManager;
import logicole.servers.abi.business.staging.ABiStagingUtility;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.staging.AbiStagingMoveRecordsManager;
import logicole.servers.abi.business.staging.AbiTaskHistoryManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.StagingRequestQueueDao;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.UUID;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ABiStagingUpdateProductionManager extends BaseManager {

    @Inject
    private StagingRequestQueueDao stagingRequestQueueDao;
    @Inject
    private AbiTaskHistoryManager abiTaskHistoryManager;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private ABiStagingRequestQueueManager abiStagingRequestQueueManager;
    @Inject
    private AbiStagingMoveRecordsManager abiStagingMoveRecordsManager;
    @Inject
    private ABiFileManager abiFileManager;
    @Inject
    private ABiStagingUtility abiSpreadsheetUtility;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private TempDataManager tempDataManager;
    @Inject
    private JSONUtil jsonUtil;

    public ABiManagerUploadFileBuilder applyStagingChangesToProduction(StagingRequestQueueRecord requestRecord) throws ApplicationException, IOException {
        ABiManagerUploadFileBuilder aBiManagerUploadFileBuilder = new ABiManagerUploadFileBuilder();
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        String requestId = requestRecord.requestId;
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);

        List<String> idList = abiCatalogStagingDao.getInUseRecordIds();
        int listSize = idList.size();
        int chunkSize = 2000;
        Integer startIndex = 0;
        Integer finalEndIndex = listSize;
        if (!ListUtil.isEmpty(requestRecord.argumentList)) {
            String startIndexStr = requestRecord.argumentList.get(0);
            String endIndexStr = requestRecord.argumentList.get(1);
            String chunkSizeStr = requestRecord.argumentList.get(2);
            if (!StringUtil.isBlankOrNull(startIndexStr)) {
                startIndex = NumberUtil.tryParseInteger(startIndexStr, startIndex);
            }
            if (!StringUtil.isBlankOrNull(endIndexStr)) {
                finalEndIndex = NumberUtil.tryParseInteger(endIndexStr, finalEndIndex);
            }
            if (!StringUtil.isBlankOrNull(chunkSizeStr)) {
                chunkSize = NumberUtil.tryParseInteger(chunkSizeStr, chunkSize);
            }
        }
        Integer endIndex = startIndex + chunkSize;

        String basename = "ApplyStagingUpdatesToProduction.Records." + startIndex + ".to." + finalEndIndex + ".ofTotal." + listSize;
        String title = tempDataManager.generateDataTitle(basename, ".tsv");
        AbiTempData dataFile = tempDataManager.createTempDataEntry(requestId, category, title);
        String dataFileId = dataFile.tempDataId;

        writeHeader(dataFileId);
        abiTaskHistoryManager.info(category, requestRecord.requestId, "Starting Apply In-Use Staging Changes to Production.");
        abiTaskHistoryManager.info(category, requestRecord.requestId, "Getting In-Use Records list.");

        abiTaskHistoryManager.info(category, requestRecord.requestId, "Writing In-Use Records list to temp data.");
        AbiTempData inUseRecordIdListTempData = tempDataManager.createTempDataEntry(requestId, category, "InUseRecordIdList");
        for (String id : idList) {
            tempDataManager.tempDataWrite(inUseRecordIdListTempData.tempDataId, TempDataLineType.RECORD, id);
        }

        abiTaskHistoryManager.info(category, requestRecord.requestId, "Candidate Records Count: " + listSize);

        if (startIndex > listSize) {
            String message = "Start Index must be less than " + listSize + ".";
            abiTaskHistoryManager.error(category, requestId, message);
            requestRecord.status = StagingRequestStatusType.ERROR;
            requestRecord.notes = message;
            stagingRequestQueueDao.update(requestRecord);

        } else {
            AbiStagingUpdateProductionChunk slc =
                    new AbiStagingUpdateProductionChunk(dataFile, requestId, startIndex, finalEndIndex,
                            endIndex, chunkSize, inUseRecordIdListTempData.tempDataId);
            StagingRequestResponse response = createApplyStagingUpdatesToProductionSubTaskRequest(slc);
            abiTaskHistoryManager.info(category, requestId, response.notes);
            requestRecord.status = StagingRequestStatusType.PROCESSING;
            requestRecord.notes = response.notes;
            stagingRequestQueueDao.update(requestRecord);
        }
        return null;
    }

    public List<MoveRecordsResponse> applyStagingChangesToProductionSubtask(StagingRequestQueueRecord requestRecord) throws IOException {
        String category = abiStagingRequestQueueManager.getCategoryForRequestType(requestRecord.requestType);
        String requestId = requestRecord.requestId;
        requestRecord.status = StagingRequestStatusType.PROCESSING;
        stagingRequestQueueDao.update(requestRecord);
        List<MoveRecordsResponse> moveRecordsResponseList = new ArrayList<>();

        String[] requestIds = new String[]{requestId, requestRecord.parentRequestId};

        try {
            if (!ListUtil.isEmpty(requestRecord.argumentList)) {
                String jsonArg = requestRecord.argumentList.get(0);
                AbiStagingUpdateProductionChunk slc = jsonUtil.deserialize(jsonArg, AbiStagingUpdateProductionChunk.class);

                String message = "Processing records " + slc.startIndex + " to " +
                        slc.endIndex + ".";
                abiTaskHistoryManager.logInfoMessageToIdList(category, requestIds, message);
                requestRecord.notes = message;
                stagingRequestQueueDao.update(requestRecord);

                List<String> idList = tempDataManager.getDataByTempDataId(slc.inUseRecordListTempDataId);
                if(slc.endIndex > idList.size()) {
                    slc.endIndex = idList.size();
                }

                int chunkSize = (slc.chunkSize / 10);

                for (int i = slc.startIndex; i < slc.endIndex; i += chunkSize) {
                    int startIndex = i;
                    int endIndex = startIndex + chunkSize;
                    if (endIndex > slc.endIndex) {
                        endIndex = slc.endIndex;
                    }

                    this.logger.info("AbiStagingUpdateProductionManager: proocessing records " + slc.startIndex + " to " + slc.endIndex + ".");
                    this.logger.info("AbiStagingUpdateProductionManager: proocessing records sublist index  " + startIndex + " to " + endIndex + ".");
                    this.logger.info("AbiStagingUpdateProductionManager: proocessing records final end  index  " + slc.finalEndIndex + ".");

                    List<String> subList = idList.subList(startIndex, endIndex);
                    message = "Processing records " + startIndex + " to " + endIndex + ".";
                    abiTaskHistoryManager.logInfoMessageToIdList(category, requestIds, message);
                    requestRecord.notes = message;
                    stagingRequestQueueDao.update(requestRecord);

                    MoveRecordsResponse moveRecordsResponse = abiStagingMoveRecordsManager.applyStagingRecordChangesToProduction(subList);
                    moveRecordsResponseList.add(moveRecordsResponse);
                    slc.recordsUpdated += moveRecordsResponse.idsThatWereMoved.size();
                    slc.recordsSkipped += moveRecordsResponse.idsThatWereNotMoved.size();

                    logDetails(slc.tempData.tempDataId, category, requestId, moveRecordsResponse);
                }

                int listSize = idList.size();

                if ((slc.endIndex < slc.finalEndIndex) && (slc.endIndex < listSize)) {
                    Integer startIndex = slc.endIndex;
                    Integer endIndex = startIndex + slc.chunkSize;
                    if (endIndex > listSize) {
                        endIndex = listSize;
                    }

                    AbiStagingUpdateProductionChunk newSlc =
                            new AbiStagingUpdateProductionChunk(slc, startIndex, endIndex);
                    StagingRequestResponse response = createApplyStagingUpdatesToProductionSubTaskRequest(newSlc);
                    abiTaskHistoryManager.logInfoMessageToIdList(category, requestIds, response.notes);
                    requestRecord.notes = response.notes;
                    stagingRequestQueueDao.update(requestRecord);
                } else {
                    abiTaskHistoryManager.logInfoMessageToIdList(category, requestIds, "Total Records Updated: " + slc.recordsUpdated);
                    abiTaskHistoryManager.logInfoMessageToIdList(category, requestIds, "Total Records Skipped: " + slc.recordsSkipped);
                    requestRecord.status = StagingRequestStatusType.COMPLETE;
                    requestRecord.notes = "Apply In-Use Staging changes to Production Processing is complete.";
                    stagingRequestQueueDao.update(requestRecord);
                    abiTaskHistoryManager.logInfoMessageToIdList(category, requestIds, requestRecord.notes);
                    abiTaskHistoryManager.logInfoMessageToIdList(category, requestIds, "Generating results file and uploading to file manager.");
                    tempDataManager.generateAndUploadSpreadsheet(slc.tempData, requestIds, EAbiFileType.ApplyStagingUpdatesToProductionResults);
                    abiTaskHistoryManager.logInfoMessageToIdList(category, requestIds, "File upload complete.");

                    tempDataManager.deleteTempData(slc.inUseRecordListTempDataId);
                    StagingRequestQueueRecord parentRecord = stagingRequestQueueDao.findByStagingRequestId(slc.parentRequestId);
                    parentRecord.status = StagingRequestStatusType.COMPLETE;
                    stagingRequestQueueDao.update(parentRecord);
                }
            }

            requestRecord.status = StagingRequestStatusType.COMPLETE;
            stagingRequestQueueDao.update(requestRecord);
        } catch (Exception ex) {
            String message = "ERROR: Type=" + ex.getClass().getName() + ", message: " + ex.getMessage();
            ExceptionInformation exceptionInfo = new ExceptionInformation("Error", StringUtil.getExceptionText(ex));
            abiTaskHistoryManager.logErrorMessageToIdList(category, requestIds, exceptionInfo);

            String notes = "An error was encountered while applying staging updates to production.";
            String status = StagingRequestStatusType.ERROR;
            abiStagingRequestQueueManager.updateStatus(requestRecord, notes, status);
            String parentRequestId = requestRecord.parentRequestId;
            if (!StringUtil.isBlankOrNull(parentRequestId)) {
                StagingRequestQueueRecord parentRequest = abiStagingRequestQueueManager.findByStagingRequestId(parentRequestId);
                abiStagingRequestQueueManager.updateStatus(parentRequest, notes, status);
            }
            throw ex;
        }
        return moveRecordsResponseList;
    }

    public StagingRequestResponse createApplyStagingUpdatesToProductionSubTaskRequest(
            AbiStagingUpdateProductionChunk slc) throws IOException {
        StagingRequestResponse response = new StagingRequestResponse();
        response.stagingRequestId = UUID.randomUUID().toString();
        List<String> argumentList = new ArrayList<>();
        argumentList.add(jsonUtil.serialize(slc));

        StagingRequest request = StagingRequest.create(response.stagingRequestId, slc.parentRequestId,
                StagingRequestType.APPLY_STAGING_CHANGES_TO_PRODUCTION_SUBTASK, argumentList);
        abiStagingManager.sendRequest(request);

        response.notes = "Apply Staging Changes to Production subtask (Records " + slc.startIndex + " to " + slc.endIndex +
                ") was queued for processing.";
        return response;
    }


    protected void writeHeader(String logTempDataId) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append("Date");
        sb.append("\t");
        sb.append("Action");
        sb.append("\t");
        sb.append("Enterprise Product Identifier");
        sb.append("\r\n");
        String line = sb.toString();
        tempDataManager.tempDataWrite(logTempDataId, TempDataLineType.HEADER, line);
    }

    private void logDetails(String logTempDataId, String category, String requestId, MoveRecordsResponse response) throws IOException {
        String message = "Updated " + response.idsThatWereMoved.size() + " production records.  There were " +
                response.idsThatWereNotMoved.size() + " records that had no changes.";
        abiTaskHistoryManager.info(category, requestId, message);

        List<AbiCatalogStaging> recordsWithNoChanges = abiCatalogStagingDao.findByIds(response.idsThatWereNotMoved);
        for (AbiCatalogStaging record : recordsWithNoChanges) {
            writeDetail(logTempDataId, "NO CHANGES IN STAGING", record.enterpriseProductIdentifier);
        }

        List<AbiCatalogStaging> recordsThatHadChanges = abiCatalogStagingDao.findByIds(response.idsThatWereMoved);
        for (AbiCatalogStaging record : recordsThatHadChanges) {
            writeDetail(logTempDataId, "UPDATE PRODUCTION", record.enterpriseProductIdentifier);
        }
    }

    private void writeDetail(String logTempDataId, String action, String enterpriseProductIdentifier) throws IOException {
        StringBuilder sb = new StringBuilder(100);
        sb.append(DateUtil.formatDateForTsv(Calendar.getInstance().getTime()));
        sb.append("\t");
        sb.append(StringUtil.doubleQuote(action));
        sb.append("\t");
        sb.append("=" + StringUtil.doubleQuote(enterpriseProductIdentifier));
        sb.append("\r\n");
        String line = sb.toString();
        tempDataManager.tempDataWrite(logTempDataId,TempDataLineType.RECORD, line);
    }
}
