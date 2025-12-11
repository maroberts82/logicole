package logicole.servers.abi.dao.item;

import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ItemChangeHistoryDao extends BaseAbiDao<ChangeHistory> {
    private static final String COLLECTION_NAME = "ChangeHistory";

    public ItemChangeHistoryDao() { super(ChangeHistory.class, COLLECTION_NAME); }

    public Long getRecordCount(String changedRecordId) {
        Query<ChangeHistory> query = getQuery();
        query.criteria("changedRecordId").equal(changedRecordId);
        query.criteria("collectionName").equal("item");
        return query.count();
    }

    public List<ChangeHistory> getHistoryRecords(String changedRecordId,
                                                 Long start,
                                                 Long maxRecords) {
        Query<ChangeHistory> query = getQuery();
        query.criteria("changedRecordId").equal(changedRecordId);
        query.criteria("collectionName").equal("item");
        query.order(Sort.descending("changedDate"));

        // TODO : get only records start to maxRecords
        query.limit(maxRecords.intValue());
        return query.asList();
    }

    public List<ChangeHistory> getAllHistoryRecords(String changedRecordId) {
        Query<ChangeHistory> query = getQuery();
        query.criteria("changedRecordId").equal(changedRecordId);
        query.criteria("collectionName").equal("item");
        query.order(Sort.descending("changedDate"));
        return query.asList();
    }

    public ChangeHistory addHistory(ChangeHistory newHistoryRecord){
        return insert(newHistoryRecord);
    }
}
