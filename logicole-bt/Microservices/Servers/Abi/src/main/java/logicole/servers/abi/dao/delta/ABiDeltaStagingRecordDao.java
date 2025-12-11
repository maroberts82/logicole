package logicole.servers.abi.dao.delta;

import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.delta.DeltaStagingRecord;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class ABiDeltaStagingRecordDao extends BaseAbiDao<DeltaStagingRecord> {

    public ABiDeltaStagingRecordDao() {
        super(DeltaStagingRecord.class, "abiDeltaStaging", true);
    }

    private static final String MERGED_TO = "mergedTo";
    private static final String GHX_PRODUCT_IDENTIFIER = "ghxProductIdentifier";
    private static final String ENTERPISE_PRODUCT_IDENTIFIER = "enterpriseProductIdentifier";
    private static final String CRITICAL_ITEM_CATEGORY_REF = "criticalItemCategoryRef";

    public List<String> getIdList() {
        Query<DeltaStagingRecord> query = this.getQuery();
        query.project("_id", true);
        List<DeltaStagingRecord> recordList = query.asList();

        List<String> idList = new ArrayList<>();
        for (DeltaStagingRecord record : recordList) {
            idList.add(record.getId());
        }
        return idList;
    }

    public long countAll() {
        Query query = getQuery();
        return query.count();
    }

    public List<String> getListOfGHXIds(List<DeltaStagingRecord> deltaStagingRecords) {
        List<String> idList = new ArrayList<>();

        for (DeltaStagingRecord record : deltaStagingRecords
        ) {
            Query<DeltaStagingRecord> query = this.getQuery();
            query.criteria(GHX_PRODUCT_IDENTIFIER).equal(record.ghxProductIdentifier);
            DeltaStagingRecord deltaStagingRecord = query.get();
            idList.add(deltaStagingRecord.getId());
        }
        return idList;
    }

    public List<String> getListOfScriptProIds(List<DeltaStagingRecord> deltaStagingRecords) {
        List<String> idList = new ArrayList<>();

        for (DeltaStagingRecord record : deltaStagingRecords
        ) {
            Query<DeltaStagingRecord> query = this.getQuery();
            query.criteria(ENTERPISE_PRODUCT_IDENTIFIER).equal(record.enterpriseProductIdentifier);
            DeltaStagingRecord deltaStagingRecord = query.get();
            idList.add(deltaStagingRecord.getId());
        }
        return idList;
    }

    public void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref) {
        Query<DeltaStagingRecord> query = this.getQuery();
        query.criteria(CRITICAL_ITEM_CATEGORY_REF+".id").equal(ref.id);

        UpdateOperations<DeltaStagingRecord> ops = getDatabaseOperation();
        ops.set(CRITICAL_ITEM_CATEGORY_REF,ref);
        this.update(query, ops);
    }

    public long criticalItemCategoryRefCount(String recordId) {
        Query<DeltaStagingRecord> query = this.getQuery();
        query.criteria(MERGED_TO).doesNotExist();
        query.criteria("criticalItemCategoryRef.id").equal(recordId);
        return query.count();
    }

}
