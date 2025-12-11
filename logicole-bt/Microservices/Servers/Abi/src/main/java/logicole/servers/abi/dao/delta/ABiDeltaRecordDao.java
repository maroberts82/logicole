package logicole.servers.abi.dao.delta;

import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.delta.DeltaRecord;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.business.staging.ApprovalManager;
import logicole.servers.abi.business.staging.UpdateManager;
import logicole.servers.abi.dao.BaseAbiDao;
import logicole.common.servers.persistence.UpdateInformation;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.List;
import java.util.regex.Pattern;

@Dependent
public class ABiDeltaRecordDao extends BaseAbiDao<DeltaRecord> {

    public ABiDeltaRecordDao() {
        super(DeltaRecord.class, "abiDelta", true);
    }

    @Inject
    private UpdateManager updateManager;
    @Inject
    private ApprovalManager approvalManager;

    public Integer updateRecord(DeltaRecord recordToUpdate, DeltaRecord existingRecordDO, List<String> fieldsToIgnore) {
        int numRecordsUpdated = 0;
        Query<DeltaRecord> query = this.getQuery();
        ObjectId oid = new ObjectId(existingRecordDO.getId());
        query.criteria("_id").equal(oid);
        UpdateInformation<DeltaRecord> updateInfo = updateManager.buildUpdateOperations(this.getDatabaseOperation(), existingRecordDO, recordToUpdate, fieldsToIgnore, true);
        if (updateInfo != null) {
            String changedFields = updateManager.getChangedFieldsString(updateInfo.changedFields);
            if (changedFields != null) {
                approvalManager.prependApprovalNote(recordToUpdate, "Record updated. Changed fields: "
                        + changedFields);
                updateInfo.updateOperations.set("approvalNote", recordToUpdate.approvalNote);
            }
            numRecordsUpdated = this.update(query, updateInfo.updateOperations);
        }
        return numRecordsUpdated;
    }

    public long countAll() {
        Query query = getQuery();
        return query.count();
    }

    public List<DeltaRecord> searchRecords(String filterData) {

        Query<DeltaRecord> query = getQuery();
        if (StringUtil.isEmptyOrNull(filterData)) {
            query.limit(1000);
        } else {
            filterData = filterData.trim();
            query.limit(1000);
            Pattern pattern = Pattern.compile(filterData, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
            query.or(
                    query.criteria("ndc").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("manufacturer").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("catalogSource").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("longItemDescription").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("shortItemDescription").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("manufacturerCatalogNumber").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("enterpriseProductIdentifier").regexMatchIgnoreCase(pattern.pattern())
            );

        }
        return query.asList();
    }

    public void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref) {
        Query<DeltaRecord> query = getQuery();
        query.field("criticalItemCategoryRef.id").equal(ref.id);

        UpdateOperations<DeltaRecord> op = getDatabaseOperation();
        op.set("criticalItemCategoryRef", ref);
        this.update(query, op);
    }
}
