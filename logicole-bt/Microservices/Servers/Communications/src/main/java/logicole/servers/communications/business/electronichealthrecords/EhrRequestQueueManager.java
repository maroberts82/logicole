package logicole.servers.communications.business.electronichealthrecords;

import logicole.common.datamodels.communications.ehr.*;
import logicole.common.datamodels.communications.ehr.wrappers.EhrRequestWrapper;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.communications.BaseEhrBackgroundTaskManagerMicroservice;
import logicole.servers.communications.business.CommunicationsQueueManager;
import logicole.servers.communications.dao.EhrRequestQueueDao;
import logicole.servers.communications.dao.EhrTaskHistoryDao;

import java.io.IOException;
import java.util.*;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrRequestQueueManager extends BaseManager {
    @Inject
    private JmsClient jmsClient;
    @Inject
    private EhrRequestQueueDao ehrRequestQueueDao;
    @Inject
    private EhrTaskHistoryDao ehrTaskHistoryDao;
    @Inject
    private DateUtil dateUtil;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private CommunicationsQueueManager communicationsQueueManager;
    @Inject
    private EhrRequestTypeManager ehrRequestTypeManager;
    @Inject
    private EhrTaskHistoryManager ehrTaskHistoryManager;

    private static final int MAX_REQUEST_RETENTION_DAYS = 120;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  ehrRequestQueueDao;
    }

    public List<EhrRequestQueueRecord> getRequests(DateRange dateRange) {

        return ehrRequestQueueDao.getRequests(dateRange);
    }

    public String autoPurgeOldRequests() {
        String message = null;
        Long numDeleted = deletePriorRequests(MAX_REQUEST_RETENTION_DAYS);
        if (numDeleted > 0) {
            message = numDeleted + " EHR requests older than " +
                MAX_REQUEST_RETENTION_DAYS + " days were deleted.";
            this.logger.info("EhrRequestQueueManager.autoPurgeOldRequests: " + message);
        }
        return message;
    }

    public Long getPriorRequestCount(Integer olderThanDays) {

        if (olderThanDays == null) {
            olderThanDays = 0;
        }

        Date priorDate = getPriorDate(olderThanDays);

        return ehrRequestQueueDao.getPriorRequestCount(priorDate);
    }

    public Long deleteRequest(String requestId) {

        ehrTaskHistoryDao.deleteEntriesForRequestId(requestId);
        return ehrRequestQueueDao.deleteRequest(requestId);
    }

    public Long deletePriorRequests(Integer olderThanDays) {
        Long numDeleted = 0L;

        if (olderThanDays == null) {
            olderThanDays = 0;
        }

        Date priorDate = getPriorDate(olderThanDays);
        List<String> requestIdList = ehrRequestQueueDao.getPriorRequestIdList(priorDate);
        for (String requestId : requestIdList) {
            numDeleted += deleteRequest(requestId);
        }
        return numDeleted;
    }

    public void sendRequest(EhrRequest request) {
        try {
            if (request.currentUserBtRef == null) {
                request.currentUserBtRef = getCurrentUser();
            }

            String requestJSON = jsonUtil.serialize(request);

            communicationsQueueManager.addResponseToQueue(requestJSON,
                CommunicationsQueueManager.EHR_REQUEST_BROKER_QUEUE);
        } catch (IOException ex) {
            throw new FatalProcessingException("Error: Could not send request: " + ex.getMessage(), ex);
        }
    }

    protected Date getPriorDate(Integer olderThanDays) {
        Date currentDate = Calendar.getInstance().getTime();
        return dateUtil.manipulateDate(currentDate, Calendar.DAY_OF_YEAR, -olderThanDays);
    }

// **************

    public void processEhrRequest(EhrRequestWrapper wrapper) {
        String category = getCategoryForRequestType(wrapper.request.requestType);
        wrapper.requestRecord = ehrRequestQueueDao.getByRequestRequestId(wrapper.request.requestId);
        if (Objects.isNull(wrapper.requestRecord)) {
            // This should not happen - gateway now is responsible for creating queue record
            wrapper.requestRecord = createQueueRecord(wrapper.request);
        }
        
        try {
            ehrTaskHistoryManager.info(category, wrapper.request.requestId,
                "Starting task ", wrapper.request.currentUserBtRef.pkiDn);
            BaseEhrBackgroundTaskManagerMicroservice btm = ehrRequestTypeManager.getTaskManagerForRequestType(wrapper.request.requestType);
            btm.run(wrapper);
        } catch (Exception ex) {
            // Catching all exceptions here - if any exceptions get through,  the message
            // doesn't get removed from the queue and it will continue to try to process
            // it indefinitely
            logError(
                category,
                wrapper.request.requestId,
                "An error occurred while processing the request: " +
                    ex.getMessage(),
                ex,
                wrapper.request.currentUserBtRef.pkiDn);
            wrapper.requestRecord.status = EEhrRequestStatusType.ERROR.toString();
            wrapper.requestRecord.notes = "Error processing request.";
            ehrRequestQueueDao.update(wrapper.requestRecord);
            this.logger.error("Error Processing EHR Request " + ex.getMessage());
        }
    }

    public String getCategoryForRequestType(EEhrRequestType requestType) {
        return ehrRequestTypeManager.getCategoryForRequestType(requestType);
    }

    public boolean doesRequestAlreadyExist(EhrRequest request) {
        return ehrRequestQueueDao.doesRequestIdAlreadyExist(request.requestId);
    }

    public void logError(EhrErrorInformation errorInfo) {
        logError(errorInfo.category, errorInfo.requestId, errorInfo.message, errorInfo.ex, errorInfo.sendingPki);
    }

    public void logError(String category, String requestId, String message, Exception ex, String sendingPki) {
        ehrTaskHistoryManager.error(category, requestId, message, ex, sendingPki);
    }

    public EhrRequestQueueRecord createQueueRecord(EhrRequest ehrRequest) {
        EhrRequestQueueRecord requestRecord = new EhrRequestQueueRecord();

        requestRecord.requestDate = dateUtil.getCurrentUTCDate();
        requestRecord.requestType = ehrRequest.requestType.toString();
        requestRecord.status = EEhrRequestStatusType.QUEUED.toString();
        requestRecord.requestId = ehrRequest.requestId;
        requestRecord.argumentList = ehrRequest.argumentList;
        requestRecord = ehrRequestQueueDao.insert(requestRecord);
        return requestRecord;
    }

    public EhrRequestQueueRecord updateRequestQueueRecord(EhrRequestQueueRecord ehrRequestQueueRecord) {
        return ehrRequestQueueDao.update(ehrRequestQueueRecord);
    }

}
