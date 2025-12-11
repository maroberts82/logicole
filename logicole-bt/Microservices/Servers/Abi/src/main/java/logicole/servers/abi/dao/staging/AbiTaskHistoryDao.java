package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.AbiTaskHistory;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AbiTaskHistoryDao extends BaseAbiDao<AbiTaskHistory> {

    public AbiTaskHistoryDao() {
        super(AbiTaskHistory.class, "abiTaskHistory", true);
    }

    private static final String REQUEST_ID = "requestId";

    public List<AbiTaskHistory> getTaskHistoryByCategory(String category) {
        Query<AbiTaskHistory> query = this.getQuery();
        query.criteria("category").equal(category);
        return query.asList();
    }

    public long getTaskHistoryByRequestIdRecordCount(String requestId) {
        Query<AbiTaskHistory> query = this.getQuery();
        query.criteria(REQUEST_ID).equal(requestId);
        return query.count();
    }

    public List<AbiTaskHistory> getTaskHistoryByRequestId(String requestId) {
        Query<AbiTaskHistory> query = this.getQuery();
        query.criteria(REQUEST_ID).equal(requestId);
        return query.asList();
    }

    public Integer deleteEntriesForCategory(String category) {
        Query<AbiTaskHistory> query = this.getQuery();
        query.criteria("category").equal(category);
        List<AbiTaskHistory> records = query.asList();
        Integer numDeleted = 0;
        if (null != records) {
            for (AbiTaskHistory record : records) {
                delete(record);
                numDeleted++;
            }
        }
        return numDeleted;
    }

    public void deleteEntriesForRequestId(String deltaRequestId) {
        Query<AbiTaskHistory> query = this.getQuery();
        query.criteria(REQUEST_ID).equal(deltaRequestId);
        List<AbiTaskHistory> records = query.asList();
        if (null != records) {
            for (AbiTaskHistory record : records
            ) {
                delete(record);
            }
        }
    }
}
