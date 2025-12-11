package logicole.servers.communications.dao;

import com.mongodb.BasicDBObject;
import logicole.common.datamodels.communications.ehr.EhrTaskHistoryRecord;
import logicole.common.datamodels.general.DateRange;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import java.util.Date;
import java.util.List;
import javax.enterprise.context.Dependent;

@Dependent
public class EhrTaskHistoryDao extends BaseCommunicationsDao<EhrTaskHistoryRecord> {
    private static final String COLLECTION_NAME = "EhrTaskHistoryRecord";

    public EhrTaskHistoryDao() {
        super(EhrTaskHistoryRecord.class, COLLECTION_NAME);
    }

    public List<EhrTaskHistoryRecord> searchTaskHistory(DateRange dateRange,
                                                          String category,
                                                          int startIndex,
                                                          int maxRowsToReturn) {
        Query<EhrTaskHistoryRecord> query = getBaseQuery(dateRange.startDate, dateRange.endDate, category);

        query.offset(startIndex).limit(maxRowsToReturn);
        List<EhrTaskHistoryRecord> list = query.asList();

        return list;
    }

    public List<EhrTaskHistoryRecord> getTaskHistoryByRequestId(String requestId, int startIndex, int maxRowsToReturn) {
        Query<EhrTaskHistoryRecord> query = this.getQuery();
        query.criteria("requestId").equal(requestId);
        query.offset(startIndex).limit(maxRowsToReturn);
        List<EhrTaskHistoryRecord> list = query.asList();
        return list;
    }

    public List<String> getTaskHistoryCategories() {
        Query<EhrTaskHistoryRecord> query = this.getQuery();
        BasicDBObject bdo = new BasicDBObject("category", new BasicDBObject("$ne", null));
        List<String> categoryList = query.distinct("category", bdo);
        return categoryList;
    }

    public long getSearchTaskHistoryRecordCount(DateRange dateRange,
                                                String category) {
        Query<EhrTaskHistoryRecord> query = getBaseQuery(dateRange.startDate, dateRange.endDate, category);
        return query.count();
    }

    public long getTaskHistoryByRequestIdRecordCount(String requestId) {
        Query<EhrTaskHistoryRecord> query = this.getQuery();
        query.criteria("requestId").equal(requestId);
        return query.count();
    }

    public Integer deleteEntriesForRequestId(String deltaRequestId) {
        Integer deleteCount = 0;
        Query<EhrTaskHistoryRecord> query = this.getQuery();
        query.criteria("requestId").equal(deltaRequestId);

        List<EhrTaskHistoryRecord> list = query.asList();

        for (EhrTaskHistoryRecord taskHistoryRecordToDelete : list) {
            delete(taskHistoryRecordToDelete);
            deleteCount++;
        }

        return deleteCount;
    }

    public Integer deleteEntriesForCategory(String category) {
        EhrTaskHistoryRecord taskHistoryRecordToDelete = new EhrTaskHistoryRecord();

        Query<EhrTaskHistoryRecord> query = this.getQuery();
        query.criteria("category").equal(category);
        taskHistoryRecordToDelete = query.get();
        delete(taskHistoryRecordToDelete);
        return 1;
    }


    protected Query<EhrTaskHistoryRecord> getBaseQuery(Date startDate,
                                                         Date endDate,
                                                         String category) {
        Query<EhrTaskHistoryRecord> query = this.getQuery();
        if ((startDate != null) && (endDate != null)) {
            query.and(
                query.criteria("entryDate").greaterThanOrEq(startDate),
                query.criteria("entryDate").lessThan(endDate)
            );
        }
        if (!StringUtil.isEmptyOrNull(category)) {
            query.criteria("category").equal(category);
        }

        query.order(Sort.descending("entryDate"));

        return query;
    }
}
