package logicole.servers.abi.business.delta;

import logicole.common.datamodels.abi.delta.*;
import logicole.common.general.event.BusinessEvent;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.delta.ABiDeltaStagingRecordDao;
import logicole.servers.abi.dao.delta.DeltaRequestQueueDao;
import logicole.servers.abi.dao.staging.AbiTaskHistoryDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.*;

@ApplicationScoped
public class DeltaRequestQueueManager extends BaseManager {

    @Inject
    private JmsClient jmsClient;
    @Inject
    private DeltaRequestQueueDao deltaRequestQueueDao;
    @Inject
    private AbiTaskHistoryDao abiTaskHistoryDao;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private ABiDeltaManager abiDeltaManager;
    @Inject
    private ABiDeltaStagingRecordDao abiDeltaStagingRecordDao;
    @Inject
    private ABiDeltaStagingManager aBiDeltaStagingManager;
    @Inject
    private DeltaRequestTaskHistoryManager deltaRequestTaskHistoryManager;

    private static final String DELTA_RECORD_ID = ", deltaRecordId=";


    public DeltaRequestResponse autoMoveDeltaToStaging() {
        DeltaRequestResponse response = new DeltaRequestResponse();

        List<String> deltaIdList = abiDeltaStagingRecordDao.getIdList();

        response.recordsToProcess = deltaIdList.size();
        if (response.recordsToProcess > 0) {
            response.deltaRequestId = UUID.randomUUID().toString();
            for (String idToQueue : deltaIdList) {
                DeltaRequest request = DeltaRequest.create(response.deltaRequestId, DeltaRequestType.MOVE_TO_STAGING, idToQueue);
                sendRequest(request);
            }
            response.notes = "Processing " + response.recordsToProcess + " records for moving to Staging.";
        } else {
            response.notes = "No delta records were found for processing.";
        }

        return response;
    }

    public List<DeltaRequestStatus> getDeltaRequestStatusList() {
        List<String> requestIdList = deltaRequestQueueDao.getDeltaRequestIdList();
        List<DeltaRequestStatus> statusList = new ArrayList<>();
        for (String requestId : requestIdList) {
            DeltaRequestStatus status = getDeltaRequestStatus(requestId);
            statusList.add(status);
        }
        return statusList;
    }

    public DeltaRequestStatus getDeltaRequestStatus(String deltaRequestId) {
        List<DeltaRequestQueueRecord> queueRecords = deltaRequestQueueDao.getQueueRecordsForRequestId(deltaRequestId);

        DeltaRequestStatus status = new DeltaRequestStatus();
        status.deltaRequestId = deltaRequestId;
        boolean setDate = false;
        for (DeltaRequestQueueRecord record : queueRecords) {
            if (!setDate) {
                status.requestDate = record.requestDate;
                setDate = true;
            }
            status.recordCount++;
            switch (record.status) {
                case DeltaRequestStatusType.COMPLETE_ALREADY_EXISTS:
                    status.alreadyExistsCount++;
                    break;
                case DeltaRequestStatusType.COMPLETE_MOVED:
                    status.movedCount++;
                    break;
                case DeltaRequestStatusType.COMPLETE_NOT_MOVED:
                    status.notMovedCount++;
                    break;
                case DeltaRequestStatusType.PROCESSING:
                    status.processingCount++;
                    break;
                case DeltaRequestStatusType.QUEUED:
                    status.queuedCount++;
                    break;
                case DeltaRequestStatusType.PROCESSING_ERROR:
                    status.errorCount++;
                    break;
                case DeltaRequestStatusType.POST_PROCESSING_COMPLETE:
                    status.postProcessingCompleteCount++;
                    break;
                case DeltaRequestStatusType.POST_PROCESSING_ERROR:
                    status.postProcessingErrorCount++;
                    break;
                default:
                    break;
            }
        }
        status.logRecordCount = abiTaskHistoryDao.getTaskHistoryByRequestIdRecordCount(deltaRequestId);
        return status;
    }

    public Integer deleteDeltaRequest(String deltaRequestId) {
        Integer status = deltaRequestQueueDao.deleteDeltaRequest(deltaRequestId);
        abiTaskHistoryDao.deleteEntriesForRequestId(deltaRequestId);
        return status;
    }

    public Long deletePriorDeltaRequests(Integer olderThanDays) {
        Long numDeleted = 0L;
        Date priorDate = getPriorDate(olderThanDays);
        List<String> requestIdList = deltaRequestQueueDao.getPriorDeltaRequestIdList(priorDate);
        for (String requestId : requestIdList) {
            numDeleted += deleteDeltaRequest(requestId);
        }
        return numDeleted;
    }

    public String runProcessImportedDeltaRecord(DeltaQueueBuilder deltaQueueBuilder) {
        DeltaRequestQueueRecord requestRecord = deltaQueueBuilder.requestRecord;
        String requestId = requestRecord.requestId;
        String deltaRecordId = requestRecord.deltaRecordId;
        try {
            deltaRequestTaskHistoryManager.logAutoMoveToStagingEvent(requestId, "runProcessImportedDeltaRecord Starting: requestId=" + requestId + DELTA_RECORD_ID + deltaRecordId);
            DeltaStagingRecord processedRecord = aBiDeltaStagingManager.processImportedDeltaRecord(deltaQueueBuilder.deltaStagingRecord);
            // insert completed record into abiDelta collection
            abiDeltaManager.insertRecord(processedRecord);
            // remove completed record from abiDeltaStagingCollection
            abiDeltaStagingRecordDao.deleteById(processedRecord.getId());
            return DeltaRequestStatusType.POST_PROCESSING_COMPLETE;
        } catch (Exception ex) {
            deltaRequestTaskHistoryManager.logAutoMoveToStagingError(requestId,
                    "An error occurred while post processing the imported delta record. requestId=" + requestId + DELTA_RECORD_ID + deltaRecordId,
                    ex);
            return DeltaRequestStatusType.POST_PROCESSING_ERROR;
        }
    }

    public void sendRequest(DeltaRequest request) {
        if (request != null) {
            try {
                JSONUtil ju = new JSONUtil();
                String requestJSON = ju.serialize(request);
                BusinessEvent event = new BusinessEvent();
                event.name = request.requestType;
                event.parameterJson = requestJSON;

                jmsClient.sendTextMessageToQueue(requestJSON, "ABiDeltaRequestBroker", JmsClient.BUSINESS_EVENT, null);
                deltaRequestTaskHistoryManager.logSendMessageEvent(request.requestId, "Sent JMS message for deltaRequestID=" + request.deltaRecordId);
            } catch (IOException ex) {
                deltaRequestTaskHistoryManager.logSendMessageEvent(request.requestId, "ERROR: " + ex.getMessage() + " - deltaRequestID=" + request.deltaRecordId);
                throw new FatalProcessingException("Error: Could not send request: " + ex.getMessage(), ex);
            }
        }
    }

    public void processMoveToStagingDeltaRequest(DeltaQueueBuilder deltaQueueBuilder) {
        String requestId = deltaQueueBuilder.deltaRequest.requestId;
        String deltaRecordId = deltaQueueBuilder.deltaRequest.deltaRecordId;
        DeltaRequestQueueRecord requestRecord = deltaQueueBuilder.requestRecord;
        try {
            String returnStatus = runProcessImportedDeltaRecord(deltaQueueBuilder);
            deltaRequestQueueDao.updateStatus(requestRecord, returnStatus);
            if (returnStatus.equals(DeltaRequestStatusType.POST_PROCESSING_ERROR)) {
                return;
            }
        } catch (Exception ex) {
            String errorMessage = "An Error occurred while running post process edits on the Delta record: requestId=" +
                    requestId + DELTA_RECORD_ID + deltaRecordId;
            deltaRequestQueueDao.updateStatus(requestRecord, DeltaRequestStatusType.PROCESSING_ERROR, errorMessage);
            deltaRequestTaskHistoryManager.logAutoMoveToStagingError(requestId, errorMessage, ex);
            throw ex;
        }

        requestRecord = deltaRequestQueueDao.updateStatus(requestRecord, DeltaRequestStatusType.PROCESSING);

        try {
            String returnStatus = abiDeltaManager.processMoveToStaging(requestRecord);
            deltaRequestQueueDao.updateStatus(requestRecord, returnStatus);
        } catch (Exception ex) {
            String errorMessage = "An Error occurred while moving the delta record to staging: requestId=" +
                    requestId + DELTA_RECORD_ID + deltaRecordId;
            deltaRequestQueueDao.updateStatus(requestRecord, DeltaRequestStatusType.PROCESSING_ERROR, errorMessage);
            deltaRequestTaskHistoryManager.logAutoMoveToStagingError(requestId, errorMessage, ex);
            throw ex;
        }
    }

    private Date getPriorDate(Integer olderThanDays) {
        Date currentDate = Calendar.getInstance().getTime();
        return dateUtil.manipulateDate(currentDate, Calendar.DAY_OF_YEAR, -olderThanDays);
    }

    public boolean queueRecordAlreadyExists(String requestId, String deltaRecordId) {
        return deltaRequestQueueDao.queueRecordAlreadyExists(requestId, deltaRecordId);
    }

    public DeltaRequestQueueRecord createQueueRecord(DeltaRequestQueueRecord requestRecord) {
        return deltaRequestQueueDao.insert(requestRecord);
    }

    public DeltaStagingRecord getDeltaStagingRecord(String deltaRecordId) {
        return abiDeltaStagingRecordDao.findById(deltaRecordId);
    }

    public Long getPriorDeltaRequestCount(Integer olderThanDays) {
        Date priorDate = getPriorDate(olderThanDays);
        return deltaRequestQueueDao.getPriorDeltaRequestCount(priorDate);
    }
}

