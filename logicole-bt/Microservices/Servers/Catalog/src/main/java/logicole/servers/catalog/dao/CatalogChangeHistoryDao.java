package logicole.servers.catalog.dao;

import logicole.common.datamodels.catalog.update.ChangeHistory;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CatalogChangeHistoryDao extends BaseCatalogDao<ChangeHistory> {
    private static final String COLLECTION_NAME = "ChangeHistory";

    public CatalogChangeHistoryDao() { super(ChangeHistory.class, COLLECTION_NAME); }

    public Long getRecordCount(String changedRecordId) {
        Query<ChangeHistory> query = getQuery();
        query.criteria("changedRecordId").equal(changedRecordId);
        query.criteria("collectionName").equal("catalog");
        return query.count();
    }

    public List<ChangeHistory> getHistoryRecords(String changedRecordId,
                                                 Long start,
                                                 Long maxRecords) {
        Query<ChangeHistory> query = getQuery();
        query.criteria("changedRecordId").equal(changedRecordId);
        query.criteria("collectionName").equal("catalog");
        query.order(Sort.descending("changedDate"));

        // TODO : get only records start to maxRecords
        query.limit(maxRecords.intValue());
        return query.asList();
    }

    public List<ChangeHistory> getAllHistoryRecords(String changedRecordId) {
        Query<ChangeHistory> query = getQuery();
        query.criteria("changedRecordId").equal(changedRecordId);
        query.criteria("collectionName").equal("catalog");

        query.order(Sort.descending("changedDate"));
        return query.asList();
    }

    public ChangeHistory addHistory(ChangeHistory newHistoryRecord){
        return insert(newHistoryRecord);
    }
}

