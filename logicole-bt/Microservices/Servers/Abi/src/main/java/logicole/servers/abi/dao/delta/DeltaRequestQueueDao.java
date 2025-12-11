package logicole.servers.abi.dao.delta;

import com.mongodb.BasicDBObject;
import logicole.common.datamodels.abi.delta.DeltaRequestQueueRecord;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.dao.BaseAbiDao;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Dependent
public class DeltaRequestQueueDao extends BaseAbiDao<DeltaRequestQueueRecord> {

    public DeltaRequestQueueDao() {
        super(DeltaRequestQueueRecord.class, "deltaRequestQueue", true);
    }

    private static final String REQUEST_ID = "requestId";

    public List<String> getDeltaRequestIdList() {
        Query<DeltaRequestQueueRecord> query = this.getQuery();
        BasicDBObject bdo = new BasicDBObject(REQUEST_ID, new BasicDBObject("$ne", null));
        return query.distinct(REQUEST_ID, bdo);
    }

    public Long getPriorDeltaRequestCount(Date priorDate) {
        Query<DeltaRequestQueueRecord> query = this.getQuery();
        query.criteria("requestDate").lessThan(priorDate);
        return query.count();
    }

    public List<DeltaRequestQueueRecord> getQueueRecordsForRequestId(String deltaRequestId) {
        Query<DeltaRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_ID).equal(deltaRequestId);
        return query.asList();
    }

    public Integer deleteDeltaRequest(String deltaRequestId) {
        Query<DeltaRequestQueueRecord> query = this.getQuery();
        query.criteria(REQUEST_ID).equal(deltaRequestId);
        List<DeltaRequestQueueRecord> records = query.asList();
        Integer numDeleted = 0;
        if (null != records) {
            for (DeltaRequestQueueRecord record : records
            ) {
                delete(record);
                numDeleted++;
            }
        }
        return numDeleted;
    }

    public List<String> getPriorDeltaRequestIdList(Date priorDate) {
        List<String> requestIdList = new ArrayList<>();

        Query<DeltaRequestQueueRecord> query = this.getQuery();
        query.criteria("requestDate").lessThan(priorDate);
        query.project(REQUEST_ID, true);
        List<DeltaRequestQueueRecord> list = query.asList();
        for (DeltaRequestQueueRecord record : list) {
            requestIdList.add(record.requestId);
        }
        return requestIdList;
    }

    public DeltaRequestQueueRecord updateStatus(DeltaRequestQueueRecord recordToUpdate, String newStatus) {
        return updateStatus(recordToUpdate, newStatus, null);
    }

    public DeltaRequestQueueRecord updateStatus(DeltaRequestQueueRecord recordToUpdate, String newStatus, String notes) {
        DeltaRequestQueueRecord existingRecordDO = null;
        if (recordToUpdate.getId() != null) {
            existingRecordDO = this.findById(recordToUpdate.getId());
        }

        if (existingRecordDO != null) {
            this.logger.debug("DeltaRequestQueueDao.updateRecord: UPDATING RECORD...");
            Query<DeltaRequestQueueRecord> query = this.getQuery();
            ObjectId oid = new ObjectId(existingRecordDO.getId());
            query.criteria("_id").equal(oid);
            UpdateOperations<DeltaRequestQueueRecord> ops = this.getDatabaseOperation();
            ops.set("status", newStatus);
            if (notes != null) {
                ops.set("notes", notes);
            }
            Integer numRecordsUpdated = this.update(query, ops);
            existingRecordDO = this.findById(recordToUpdate.getId());
            this.logger.debug("*** Saved Delta Record. Num Records Changed: " + numRecordsUpdated);
        }

        return existingRecordDO;
    }

    public boolean queueRecordAlreadyExists(String requestId, String deltaRecordId) {
        Query<DeltaRequestQueueRecord> query = this.getQuery();
        query.and(
                query.criteria(REQUEST_ID).equal(requestId),
                query.criteria("deltaRecordId").equal(deltaRecordId)
        );
        long numRecords = query.count();
        return (numRecords > 0);
    }
}
