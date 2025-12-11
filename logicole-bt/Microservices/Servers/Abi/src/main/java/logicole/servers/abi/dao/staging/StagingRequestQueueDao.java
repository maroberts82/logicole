package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.staging.StagingRequestQueueRecord;
import logicole.common.datamodels.abi.types.StagingRequestStatusType;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Dependent
public class StagingRequestQueueDao extends BaseAbiDao<StagingRequestQueueRecord> {

    public StagingRequestQueueDao() {
        super(StagingRequestQueueRecord.class, "stagingRequestQueue", true);
    }

    private static final String REQUEST_ID = "requestId";

    public List<StagingRequestQueueRecord> getStagingRequests(Boolean showSubtasks) {
        Query<StagingRequestQueueRecord> query = this.getQuery();
        if ((showSubtasks != null) && (!showSubtasks)) {
            query.or(
                query.criteria("parentRequestId").doesNotExist(),
                query.criteria("parentRequestId").equal(null)
            );
        }
        query.order(Sort.descending("requestDate"));
        query.project("argumentList", false);

        return query.asList();
    }

    public boolean isRequestTypeQueued(String stagingRequestType) {
        boolean isRequestTypeQueued;

        Query<StagingRequestQueueRecord> query = this.getQuery();
        query.criteria("requestType").equal(stagingRequestType);
        query.or(
                query.criteria("status").equal(StagingRequestStatusType.QUEUED),
                query.criteria("status").equal(StagingRequestStatusType.PROCESSING)
        );
        long numQueued = query.count();
        isRequestTypeQueued = (numQueued > 0);
        return isRequestTypeQueued;
    }

    public boolean doesRequestIdAlreadyExist(String requestId) {
        Query<StagingRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_ID).equal(requestId);
        long recordCount = query.count();
        return (recordCount != 0);
    }

    public boolean deleteStagingRequest(String stagingRequestId) {
        Query<StagingRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_ID).equal(stagingRequestId);
        StagingRequestQueueRecord stagingRequestQueueRecord = query.get();
        if (null != stagingRequestQueueRecord) {
            delete(stagingRequestQueueRecord);
            return true;
        }
        return false;
    }

    public Long getPriorStagingRequestCount(Date priorDate) {
        Query<StagingRequestQueueRecord> query = this.getQuery();
        query.criteria("requestDate").lessThan(priorDate);
        return query.count();
    }

    public List<String> getPriorStagingRequestIdList(Date priorDate) {
        List<String> requestIdList = new ArrayList<>();

        Query<StagingRequestQueueRecord> query = this.getQuery();
        query.criteria("requestDate").lessThan(priorDate);
        query.project(REQUEST_ID, true);
        List<StagingRequestQueueRecord> list = query.asList();
        for (StagingRequestQueueRecord record : list) {
            requestIdList.add(record.requestId);
        }
        return requestIdList;
    }


    public StagingRequestQueueRecord findByStagingRequestId(String requestId) {
        Query<StagingRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_ID).equal(requestId);
        StagingRequestQueueRecord queueRecord = query.get();
        return queueRecord;
    }

}
