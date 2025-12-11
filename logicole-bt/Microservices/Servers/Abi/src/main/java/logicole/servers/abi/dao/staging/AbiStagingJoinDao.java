package logicole.servers.abi.dao.staging;

import com.mongodb.client.AggregateIterable;
import logicole.common.crossservice.util.PersistedEntityUtil;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.CatalogSourceType;
import logicole.common.datamodels.abi.staging.join.JoinStagingRecordsState;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.UpdateInformation;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.business.staging.ApprovalManager;
import logicole.servers.abi.business.staging.UpdateManager;
import logicole.servers.abi.dao.BaseAbiDao;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.*;
import java.util.regex.Pattern;

@Dependent
public class AbiStagingJoinDao extends BaseAbiDao<AbiCatalogStaging> {

    public AbiStagingJoinDao() {
        super(AbiCatalogStaging.class, "abiCatalogStaging", true);
    }

    @Inject
    private UpdateManager updateManager;
    @Inject
    private ApprovalManager approvalManager;
    @Inject
    private PersistedEntityUtil persistedEntityUtil;

    private static final String CATALOG_SOURCE = "catalogSource";
    private static final String MERGE_TO = "mergedTo";
    private static final String RECORD_STATUS = "recordStatus";
    private static final String MMC_PRODUCT_IDENTIFIERS = "mmcProductIdentifiers";

    public Integer updateMasterRecord(AbiCatalogStaging existingMasterRecordDO, AbiCatalogStaging updatedMasterRecordDO, List<String> fieldsToIgnore) {
        int numRecordsUpdated = 0;
        Query<AbiCatalogStaging> query = this.getQuery();
        ObjectId oid = new ObjectId(existingMasterRecordDO.getId());
        query.criteria("_id").equal(oid);
        UpdateInformation<AbiCatalogStaging> updateInfo = updateManager.buildUpdateOperations(this.getDatabaseOperation(), existingMasterRecordDO, updatedMasterRecordDO, fieldsToIgnore, true);

        if (null != updateInfo && updateInfo.changedFields != null) {
            numRecordsUpdated = this.update(query, updateInfo.updateOperations);

            String changedFields = updateManager.getChangedFieldsString(updateInfo.changedFields);
            updateApprovalNote(updatedMasterRecordDO, changedFields);
        }
        return numRecordsUpdated;
    }

    private void updateApprovalNote(AbiCatalogStaging updatedMasterRecordDO, String changedFields) {
        approvalManager.prependApprovalNote(updatedMasterRecordDO, "Updated Merged Record. Changed Fields: "
                + changedFields);
        UpdateOperations<AbiCatalogStaging> ops = this.getDatabaseOperation();
        ops.set("approvalNote", updatedMasterRecordDO.approvalNote);

        Query<AbiCatalogStaging> query = this.getQuery();
        ObjectId oid = new ObjectId(updatedMasterRecordDO.getId());
        query.criteria("_id").equal(oid);

        this.update(query, ops);

    }

    public Integer setMergedToField(String childId, String mergedToId) {
        UpdateOperations<AbiCatalogStaging> ops = this.getDatabaseOperation();
        ops.set(MERGE_TO, mergedToId);
        ops.set(RECORD_STATUS, "Merged.Child");
        Query<AbiCatalogStaging> query = this.getQuery();
        ObjectId oid = new ObjectId(childId);
        query.criteria("_id").equal(oid);
        return this.update(query, ops);
    }

    public void deleteMergeInitiatedRecord(String masterRecordId) {
        AbiCatalogStaging masterRecord = this.findById(masterRecordId);
        if ((masterRecord != null) && (masterRecord.catalogSource != null)
                && (masterRecord.catalogSource.equalsIgnoreCase(CatalogSourceType.MERGE_INITIATED))) {
            this.deleteById(masterRecordId);
        }
    }

    public Iterator<Document> getMergePossibilitiesByMmc() {
        logger.debug("Inside of getMergePossibilitiesByMmc");
        AggregateIterable<Document> mmcAggregation = getAggregationByMmcDocument();
        return mmcAggregation.iterator();
    }

    public AbiCatalogStaging findMasterByMmcIdList(List<Integer> mmcIdList) {
        AbiCatalogStaging masterRecord = null;
        Query<AbiCatalogStaging> query = this.getQuery();
        List<Constraint> mmcProdIdConstraints = getMmcProductIdentifierConstraints(query, mmcIdList);
        query.and(mmcProdIdConstraints);
        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGING);
        List<AbiCatalogStaging> records = query.asList();
        if (!Objects.isNull(records) && !records.isEmpty()) {
            masterRecord = records.get(0);
        }
        return masterRecord;
    }

    private AggregateIterable<Document> getAggregationByMmcDocument() {
        Document earlyFilter = getEarlyFilterDocument();
        Document projectionFilter = getProjectionFilterDocument();
        Document unwindFilter = getUnwindFilterDocument();
        Document groupDocument = getGroupDocument();
        Document sortDocument = getSortDocument();
        Document finalFilter = getFinalFilterDocument();
        Document limit = getLimitDocument();
        List<Document> pipeline = Arrays.asList(
                earlyFilter,
                projectionFilter,
                unwindFilter,
                groupDocument,
                sortDocument,
                finalFilter,
                limit);
        return aggregate(pipeline)
                .allowDiskUse(Boolean.TRUE);
    }

    private Document getEarlyFilterDocument() {
        Document earlyFilter;
        String earlyFilterExpression
                = "{\n"
                + "   $match: \n"
                + "{      \n"
                + "       $and: \n"
                + "       [\n"
                + "           { \"mmcProductIdentifiers.0\" : { $exists: true }},\n"
                + "           { recordStatus: { $ne: 'Merged' } },\n"
                + "           { mergedTo: { $eq: null } },\n"
                + "       ] \n"
                + "   }\n"
                + "}\n";
        earlyFilter = Document.parse(earlyFilterExpression);
        return earlyFilter;
    }

    private Document getProjectionFilterDocument() {
        Document projectionFilter;
        String projectionFilterExpression
                = "{\n"
                + "        $project: {\n"
                + "            enterpriseProductIdentifier: \"$siteOrgId\",\n"
                + "            mmcProductIdentifiers: \"$mmcProductIdentifiers\",\n"
                + "            _id: \"$_id\",\n"
                + "        }\n"
                + "}\n";
        projectionFilter = Document.parse(projectionFilterExpression);
        return projectionFilter;
    }

    private Document getUnwindFilterDocument() {
        Document unwindFilter;
        String unwindFilterExpression
                = "{\n"
                + "        $unwind: \"$mmcProductIdentifiers\"\n"
                + "}\n";
        unwindFilter = Document.parse(unwindFilterExpression);
        return unwindFilter;
    }

    private Document getGroupDocument() {
        String groupExpr
                = "{\n"
                + "            $group : \n"
                + "            { \n"
                + "                 _id: { mmcProductIdentifier: \"$mmcProductIdentifiers\" },\n"
                + "                 count: { $sum: 1 },\n"
                + "                 record: { $addToSet: { _id: \"$_id\", mmcProductIdentifier: \"$mmcProductIdentifiers\" }}\n"
                + "            }"
                + "}";
        return Document.parse(groupExpr);
    }

    private Document getSortDocument() {
        String sortExpr = "{ $sort: { _id : 1 } }";
        return Document.parse(sortExpr);
    }

    private Document getFinalFilterDocument() {
        String filterExpr = "{ $match: { count: { $gt: 1 }} }";
        return Document.parse(filterExpr);
    }

    private Document getLimitDocument() {
        String limitExpr = "{ $limit: 250 }";
        return Document.parse(limitExpr);
    }

    public List<AbiCatalogStaging> getMergedRecordList(String filterData) {
        Query<AbiCatalogStaging> query = getQuery();
        if (StringUtil.isEmptyOrNull(filterData)) {
            query.limit(1000)
                    .and(
                            query.criteria(CATALOG_SOURCE).notEqual(CatalogSourceType.MERGE_INITIATED),
                            query.criteria(CATALOG_SOURCE).notEqual(CatalogSourceType.MERGING),
                            query.criteria(MERGE_TO).equal(null),
                            query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGED));
        } else {
            filterData = filterData.trim();
            Pattern pattern = Pattern.compile(filterData, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
            query.limit(1000)
                    .and(
                            query.criteria(CATALOG_SOURCE).notEqual(CatalogSourceType.MERGE_INITIATED),
                            query.criteria(CATALOG_SOURCE).notEqual(CatalogSourceType.MERGING),
                            query.criteria(MERGE_TO).equal(null),
                            query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGED));
            query.or(
                    query.criteria("ndc").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("manufacturer").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("longItemDescription").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("shortItemDescription").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("manufacturerCatalogNumber").regexMatchIgnoreCase(pattern.pattern()),
                    query.criteria("enterpriseProductIdentifier").regexMatchIgnoreCase(pattern.pattern())
            );
        }
        return query.asList();
    }

    public List<AbiCatalogStaging> undoMerge(String masterRecordId) {
        // find records with mergedTo == masterRecordId
        Query<AbiCatalogStaging> childrenRecordsQuery = this.getQuery();
        childrenRecordsQuery.criteria(MERGE_TO).equal(masterRecordId);
        childrenRecordsQuery.project("_id", true);

        List<AbiCatalogStaging> childrenRecords = childrenRecordsQuery.asList();

        // and update children records setting mergedTo to null
        UpdateOperations<AbiCatalogStaging> ops
                = this.getDatabaseOperation();
        ops.unset(MERGE_TO);
        ops.set(RECORD_STATUS, "Incomplete");
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(MERGE_TO).equal(masterRecordId);
        int numRecordsUpdated = this.update(query, ops);
        this.logger.debug("*** undoMerge() -> Update children records with mergedTo = '" + masterRecordId
                + "' merged to field to null.   Update Count: " + numRecordsUpdated);

        // delete record with masterRecordId
        this.deleteById(masterRecordId);

        // build list of children records and return
        Query<AbiCatalogStaging> findChildrenQuery = this.getQuery();
        List<ObjectId> idList = persistedEntityUtil.getObjectIds(childrenRecords);

        findChildrenQuery.criteria("_id").hasAnyOf(idList);
        childrenRecords = findChildrenQuery.asList();
        return childrenRecords;
    }

    public JoinStagingRecordsState getJoinStagingRecordsState(String masterRecordId) {
        JoinStagingRecordsState joinState = new JoinStagingRecordsState();

        // find records with mergedTo == masterRecordId
        Query<AbiCatalogStaging> childrenRecordsQuery = this.getQuery();
        childrenRecordsQuery.criteria(MERGE_TO).equal(masterRecordId);
        childrenRecordsQuery.project("_id", true);
        List<AbiCatalogStaging> childrenRecords = childrenRecordsQuery.asList();

        for (AbiCatalogStaging rdo : childrenRecords) {
            AbiCatalogStaging rec = this.findById(rdo.getId());
            joinState.joinCandidates.add(rec);
        }
        joinState.preferredRecordIndex = 0;

        joinState.masterRecord = this.findById(masterRecordId);
        return joinState;
    }

    private List<Constraint> getMmcProductIdentifierConstraints(Query query, List<Integer> mmcProductIdentifiers) {
        List<Constraint> mmcCriteria = new ArrayList<>();
        for (Integer mmcId : mmcProductIdentifiers) {
            Constraint c = query.criteria(MMC_PRODUCT_IDENTIFIERS).equal(mmcId);
            mmcCriteria.add(c);
        }
        return mmcCriteria;
    }
}
