package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.ehr.EhrRequestQueueRecord;
import logicole.common.datamodels.communications.ehr.EEhrRequestStatusType;
import logicole.common.datamodels.communications.ehr.EEhrRequestType;
import logicole.common.datamodels.general.DateRange;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Dependent
public class EhrRequestQueueDao extends BaseCommunicationsDao<EhrRequestQueueRecord> {
    private static final String COLLECTION_NAME = "EhrRequestQueueRecord";
    private static final String REQUEST_ID_PARAMETER = "requestId";
    private static final String REQUEST_DATE_PARAMETER = "requestDate";

    public EhrRequestQueueDao() {
        super(EhrRequestQueueRecord.class, COLLECTION_NAME);
    }

    public boolean isRequestTypeQueued(EEhrRequestType ehrRequestType) {
        boolean isRequestTypeQueued = false;

        Query<EhrRequestQueueRecord> query = this.getQuery();
        query.criteria("requestType").equal(ehrRequestType.toString());
        query.or(
            query.criteria("status").equal(EEhrRequestStatusType.QUEUED.toString()),
            query.criteria("status").equal(EEhrRequestStatusType.PROCESSING.toString())
        );
        long numQueued = query.count();
        isRequestTypeQueued = (numQueued > 0);

        return isRequestTypeQueued;
    }

    public List<EhrRequestQueueRecord> getRequests(DateRange dateRange) {
        Query<EhrRequestQueueRecord> query = this.getQuery();

        if (dateRange.startDate != null) {
            query.criteria(REQUEST_DATE_PARAMETER).greaterThanOrEq(dateRange.startDate);
        }
        if (dateRange.endDate != null) {
            query.criteria(REQUEST_DATE_PARAMETER).lessThan(dateRange.endDate);
        }

        return query.asList();
    }

    public Long getPriorRequestCount(Date priorDate) {
        Query<EhrRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_DATE_PARAMETER).lessThan(priorDate);
        return query.count();
    }

    public Long deleteRequest(String stagingRequestId) {
        Long deleteCount = 0L;
        Query<EhrRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_ID_PARAMETER).equal(stagingRequestId);

        List<EhrRequestQueueRecord> list = query.asList();

        for (EhrRequestQueueRecord ehrRequestQueueRecordToDelete : list) {
            delete(ehrRequestQueueRecordToDelete);
            deleteCount++;
        }

        return deleteCount;
    }

    public List<String> getPriorRequestIdList(Date priorDate) {
        List<String> requestIdList = new ArrayList<>();

        Query<EhrRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_DATE_PARAMETER).lessThan(priorDate);
        query.project(REQUEST_ID_PARAMETER, true);
        List<EhrRequestQueueRecord> list = query.asList();

        for (EhrRequestQueueRecord record : list) {
            requestIdList.add(record.requestId);
        }

        return requestIdList;
    }

    public boolean doesRequestIdAlreadyExist(String requestId) {
        Query<EhrRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_ID_PARAMETER).equal(requestId);
        long recordCount = query.count();

        return (recordCount != 0);
    }

    public EhrRequestQueueRecord getByRequestRequestId(String requestId){
        Query<EhrRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_ID_PARAMETER).equal(requestId);
        return query.get();
    }



}
