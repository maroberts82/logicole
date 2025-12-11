package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.BusinessRef;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.AbiCatalogStatistics;
import logicole.common.datamodels.abi.types.CatalogSourceType;
import logicole.common.datamodels.abi.types.RecordStatusType;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.UpdateInformation;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.business.staging.ApprovalManager;
import logicole.servers.abi.business.staging.UpdateManager;
import logicole.servers.abi.dao.BaseAbiDao;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Dependent
public class AbiCatalogStagingDao extends BaseAbiDao<AbiCatalogStaging> {

    @Inject
    private UpdateManager updateManager;
    @Inject
    private ApprovalManager approvalManager;

    public AbiCatalogStagingDao() {
        super(AbiCatalogStaging.class, "abiCatalogStaging", true);
    }

    private static final String MERGED_TO = "mergedTo";
    private static final String ENTERPRISE_PRODUCT_IDENTIFIER_TYPE = "enterpriseProductIdentifierType";
    private static final String MMC_PRODUCT_IDENTIFIERS = "mmcProductIdentifiers";
    private static final String IN_USE_INDICATOR = "inUseIndicator";
    private static final String RECORD_STATUS = "recordStatus";
    private static final String ENTERPRISE_PRODUCT_IDENTIFIER = "enterpriseProductIdentifier";
    private static final String CATALOG_SOURCE = "catalogSource";
    private static final String PACKAGING_ENTERPRISE_PACKAGE_IDENTIFIER = "packaging.enterprisePackageIdentifier";
    private static final String PACKAGING_NSN = "packaging.nsn";
    private static final String SITE_COUNT = "siteCount";
    private static final String CRITICAL_ITEM_CATEGORY_REF_ID = "criticalItemCategoryRef.id";
    private static final String CRITICAL_ITEM_CATEGORY_REF = "criticalItemCategoryRef";

    public AbiCatalogStatistics getStatistics() {
        AbiCatalogStatistics stats = new AbiCatalogStatistics();
        Query<AbiCatalogStaging> query = getQuery();
        stats.stagingRecordCount = query.count();

        query.criteria(IN_USE_INDICATOR).equal("Y");
        query.criteria(RECORD_STATUS).notEqual(RecordStatusType.APPROVED);
        query.criteria(RECORD_STATUS).notEqual(RecordStatusType.PUBLISHED);
        stats.inUseCount = query.count();

        query = getQuery();
        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGED);
        query.criteria(MERGED_TO).equal(null);
        stats.mergedRecordsCount = query.count();

        query = getQuery();
        query.criteria(RECORD_STATUS).equal(RecordStatusType.PENDING_APPROVAL);
        stats.pendingApprovalCount = query.count();

        query = getQuery();
        query.criteria(RECORD_STATUS).equal(RecordStatusType.APPROVED);
        stats.approvedCount = query.count();

        query = getQuery();
        query.criteria(RECORD_STATUS).equal(RecordStatusType.PUBLISHED);
        stats.publishedCount = query.count();
        query = getQuery();
        query.or(
                query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGE_INITIATED),
                query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGING));
        query.criteria(MERGED_TO).equal(null);
        stats.mergingCount = query.count();

        query = getQuery();
        query.or(
                (query.criteria(RECORD_STATUS).equal(RecordStatusType.INCOMPLETE)),
                (query.criteria(RECORD_STATUS).equal(RecordStatusType.UNVERIFIED)),
                (query.criteria(RECORD_STATUS).equal(RecordStatusType.VERIFIED)));

        stats.incompleteCount = query.count();

        return stats;
    }

    public List<AbiCatalogStaging> searchRecords(String mode, String matchOption, String filterData) {
        Query<AbiCatalogStaging> query = buildSearchQuery(mode, matchOption, filterData);
        return query.asList();
    }

    private Query<AbiCatalogStaging> buildSearchQuery(String mode, String matchOption, String filterData) {
        String trimmedFilterData = filterData.trim();
        String quotedString = StringUtil.escapeRegExSpecialCharacters(trimmedFilterData);
        Pattern startsWith = Pattern.compile("^" + quotedString + " ", Pattern.CASE_INSENSITIVE);
        Pattern endsWith = Pattern.compile(" " + quotedString + "$", Pattern.CASE_INSENSITIVE);
        Pattern contains = Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);

        Query<AbiCatalogStaging> query = getQuery();

        matchOption = StringUtil.safeToUppercase(matchOption);
        Pattern pattern;
        switch (matchOption) {
            case "BEGINS_WITH":
                pattern = startsWith;
                break;
            case "ENDS_WITH":
                pattern = endsWith;
                break;
            case "CONTAINS":
            default:
                pattern = contains;
                break;
        }

        mode = StringUtil.safeToUppercase(mode);
        switch (mode) {
            case "IN_USE":
                query.criteria(IN_USE_INDICATOR).equal("Y");
                break;
            case "MERGED":
                query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGED);
                query.criteria(MERGED_TO).equal(null);
                query.criteria(RECORD_STATUS).notEqual(RecordStatusType.APPROVED);
                break;
            case "PENDING_APPROVAL":
                query.criteria(RECORD_STATUS).equal(RecordStatusType.PENDING_APPROVAL);
                break;
            case "APPROVED":
                query.criteria(RECORD_STATUS).equal(RecordStatusType.APPROVED);
                break;
            case "PUBLISHED":
                query.criteria(RECORD_STATUS).equal(RecordStatusType.PUBLISHED);
                break;
            case "INCOMPLETE":
                query.or(
                        (query.criteria(RECORD_STATUS).equal(RecordStatusType.UNVERIFIED)),
                        (query.criteria(RECORD_STATUS).equal(RecordStatusType.VERIFIED)),
                        (query.criteria(RECORD_STATUS).equal(RecordStatusType.INCOMPLETE)));
                break;
            case "MERGING":
                query.or(
                        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGE_INITIATED),
                        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGING)
                );
                query.criteria(MERGED_TO).equal(null);
                query.criteria(RECORD_STATUS).notEqual(RecordStatusType.APPROVED);
                break;
            case "INCOMPLETE_IN_USE":
                query.or(
                        (query.criteria(RECORD_STATUS).equal(RecordStatusType.UNVERIFIED)),
                        (query.criteria(RECORD_STATUS).equal(RecordStatusType.VERIFIED)),
                        (query.criteria(RECORD_STATUS).equal(RecordStatusType.INCOMPLETE)));
                query.criteria(IN_USE_INDICATOR).equal("Y");
                break;
            case "ALL":
            default:
                break;
        }
        if (StringUtil.isEmptyOrNull(filterData)) {
            query.limit(1000);
            if ((!"MERGED".equals(mode)) && (!"MERGING".equals(mode))) {
                query.criteria(RECORD_STATUS).notEqual(RecordStatusType.MERGED);
            }
            query.criteria(MERGED_TO).equal(null);
        } else {
            ObjectId oid = null;
            if (ObjectId.isValid(trimmedFilterData)) {
                oid = new ObjectId(trimmedFilterData);
            }
            query.limit(1000)
                    .and(query.criteria(RECORD_STATUS).notEqual(RecordStatusType.MERGED),
                            query.criteria(MERGED_TO).equal(null));
            query.or(
                    (query.criteria("_id").equal(oid)),
                    (query.criteria("ndc").regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria("manufacturer").regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria(CATALOG_SOURCE).regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria("longItemDescription").regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria("shortItemDescription").regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria("manufacturerCatalogNumber").regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria("productGroup").regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria("secondaryProductIdentifiers.identifier").regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria(PACKAGING_ENTERPRISE_PACKAGE_IDENTIFIER).regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria("packaging.otherPackageIdentifiers").contains(quotedString)),
                    (query.criteria("criticalItemCategoryRef.name").regexMatchIgnoreCase(pattern.pattern())),
                    (query.criteria(PACKAGING_NSN).contains(quotedString)));

        }
        return query;
    }

    public List<AbiCatalogStaging> getEnterpriseProductIdentifierQuery() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(MERGED_TO).doesNotExist();
        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).exists();
        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(null);
        query.project(ENTERPRISE_PRODUCT_IDENTIFIER, true);
        query.project("_id", true);
        return query.asList();
    }

    public long getEnterpriseProductIdentifierCount(String recordId, String enterpriseProductIdentifier) {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.and(
                query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier),
                query.criteria("_id").notEqual(new ObjectId(recordId)),
                query.criteria(MERGED_TO).doesNotExist()
        );
        return query.count();
    }

    public long getEnterpriseProductIdentifierCount(String enterpriseProductIdentifier) {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.and(
                query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier),
                query.criteria(MERGED_TO).doesNotExist()
        );
        return query.count();
    }

    public List<AbiCatalogStaging> getEnterprisePackageIdentifierQuery() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(MERGED_TO).doesNotExist();
        query.criteria(PACKAGING_ENTERPRISE_PACKAGE_IDENTIFIER).exists();
        query.criteria(PACKAGING_ENTERPRISE_PACKAGE_IDENTIFIER).notEqual(null);
        query.project(PACKAGING_ENTERPRISE_PACKAGE_IDENTIFIER, true);
        query.project("_id", true);
        return query.asList();
    }

    public long getEnterprisePackageIdentifierCount(String recordId, String enterprisePackageIdentifier) {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.and(
                query.field(PACKAGING_ENTERPRISE_PACKAGE_IDENTIFIER).hasAnyOf(List.of(enterprisePackageIdentifier)),
                query.criteria("_id").notEqual(new ObjectId(recordId)),
                query.criteria(MERGED_TO).doesNotExist()
        );
        return query.count();
    }

    public UpdateInformation<AbiCatalogStaging> updateRecord(AbiCatalogStaging sourceRecordDO, AbiCatalogBase recordWithUpdatesDO, List<String> fieldsToIgnore, boolean includeNullDestFields) {
        Query<AbiCatalogStaging> query = this.getQuery();
        ObjectId oid = new ObjectId(sourceRecordDO.getId());
        query.criteria("_id").equal(oid);

        UpdateInformation<AbiCatalogStaging> updateInfo = updateManager.buildUpdateOperations(this.getDatabaseOperation(), sourceRecordDO, recordWithUpdatesDO, fieldsToIgnore, includeNullDestFields);
        if (updateInfo != null) {
            if ((updateInfo.changedFields != null) && (!updateInfo.changedFields.isEmpty())) {
                int numRecordsUpdated = this.update(query, updateInfo.updateOperations);
                logger.debug("updated Staging Record " + sourceRecordDO.getId() + " From Source Record: Number of Records Updated=" + numRecordsUpdated);
            }
            String changedFields = updateManager.getChangedFieldsString(updateInfo.changedFields);
            if (changedFields != null) {
                approvalManager.prependApprovalNote(recordWithUpdatesDO, "Record updated. Changed fields: " +
                        changedFields);
                UpdateOperations approvalNoteUpdateOps = this.getDatabaseOperation();
                approvalNoteUpdateOps.set("approvalNote", recordWithUpdatesDO.approvalNote);

                int numRecordsUpdated = this.update(query, approvalNoteUpdateOps);
                logger.debug("updated Staging Record " + sourceRecordDO.getId() + " Approval Note: Number of Records Updated=" + numRecordsUpdated);
            }
        }
        return updateInfo;
    }

    public List<AbiCatalogStaging> getMergedChildren(String stagingRecordId) {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(MERGED_TO).equal(stagingRecordId);
        return query.asList();
    }

    public AbiCatalogStaging getGhxStagingRecord(Integer ghxProdIdentifier) {
        AbiCatalogStaging result;
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria("ghxProductIdentifier").equal(ghxProdIdentifier);
        query.criteria(MERGED_TO).doesNotExist();
        result = query.get();
        if (result == null) {
            query = this.getQuery();
            query.criteria("ghxProductIdentifier").equal(ghxProdIdentifier);
            query.criteria(MERGED_TO).exists();
            query.criteria(RECORD_STATUS).equal("Merged.Child");
            result = query.get();
            if (result != null) {
                String mergeParent = result.mergedTo;
                // if we found a merge child record, return the parent record for the corresponding staging record.
                if (mergeParent != null) {
                    result = this.findById(mergeParent);
                }
            }
        }
        return result;
    }

    public AbiCatalogStaging getScriptProStagingRecord(String ndc) {
        AbiCatalogStaging result;
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria("ndc").equal(ndc);
        query.criteria(MERGED_TO).doesNotExist();
        result = query.get();
        if (result == null) {
            query = this.getQuery();
            query.criteria("ndc").equal(ndc);
            query.criteria(MERGED_TO).exists();
            query.criteria(RECORD_STATUS).equal("Merged.Child");
            result = query.get();
            if (result != null) {
                String mergeParent = result.mergedTo;
                // if we found a merge child record, return the parent record for the corresponding staging record.
                if (mergeParent != null) {
                    result = this.findById(mergeParent);
                }
            }
        }
        return result;
    }

    public AbiCatalogStaging getResearchItemRecord(String manufacturer, String manufacturerCatalogNumber, List<Integer> mmcProductIdentifiers) {

        AbiCatalogStaging result;
        Query<AbiCatalogStaging> query = this.getQuery();

            query =  buildResearchItemRecordQuery(query, manufacturer, manufacturerCatalogNumber, mmcProductIdentifiers);
            query.criteria(MERGED_TO).doesNotExist();
            result = query.get();

        if (result == null) {
            query = this.getQuery();
            query =  buildResearchItemRecordQuery(query, manufacturer, manufacturerCatalogNumber, mmcProductIdentifiers);
            query.criteria(MERGED_TO).exists();
            query.criteria(RECORD_STATUS).equal("Merged.Child");
            result = query.get();
            if (result != null) {
                String mergeParent = result.mergedTo;
                // if we found a merge child record, return the parent record for the corresponding staging record.
                if (mergeParent != null) {
                    result = this.findById(mergeParent);
                }
            }
        }
        return result;
    }

    public Query buildResearchItemRecordQuery(Query query, String manufacturer, String manufacturerCatalogNumber, List<Integer> mmcProductIdentifiers) {

        if ((Objects.isNull(mmcProductIdentifiers)) || (mmcProductIdentifiers.isEmpty())) {
            query.and(
                    query.criteria("manufacturer").equalIgnoreCase(manufacturer),
                    query.criteria("manufacturerCatalogNumber").equalIgnoreCase(manufacturerCatalogNumber)
            );
        } else if (StringUtil.isEmptyOrNull(manufacturer) || StringUtil.isEmptyOrNull(manufacturerCatalogNumber)) {
            List<Constraint> mmcCriteria = getMmcProductIdentifierConstraints(query, mmcProductIdentifiers);
            query.and(mmcCriteria);
        } else {
            List<Constraint> mmcCriteria = getMmcProductIdentifierConstraints(query, mmcProductIdentifiers);
            query.or(
                    query.and(
                            query.criteria("manufacturer").equalIgnoreCase(manufacturer),
                            query.criteria("manufacturerCatalogNumber").equalIgnoreCase(manufacturerCatalogNumber)
                    ),
                    query.and(mmcCriteria)
            );
        }
        return query;
    }

    private List<Constraint> getMmcProductIdentifierConstraints(Query query, List<Integer> mmcProductIdentifiers) {
        List<Constraint> mmcCriteria = new ArrayList<>();
        for (Integer mmcId: mmcProductIdentifiers) {
            Constraint c = query.criteria("mmcProductIdentifiers").equal(mmcId);
            mmcCriteria.add(c);
        }
        return mmcCriteria;
    }

    public List<String> getInUseRecordIds() {
        Query<AbiCatalogStaging> query = getInUseRecordQuery();

        List<String> idList = new ArrayList<>();
        List<AbiCatalogStaging> records;
        records = query.asList();

        for (AbiCatalogStaging record : records) {
            idList.add(record.getId());
        }
        return idList;
    }

    private Query<AbiCatalogStaging> getInUseRecordQuery() {
        Query<AbiCatalogStaging> query = this.getQuery();

        query.and(
                query.criteria(MERGED_TO).doesNotExist(),
                query.or(
                        query.and(
                                query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.SCRIPTPRO),
                                query.criteria(IN_USE_INDICATOR).equal("Y")
                        ),
                        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.GHX),
                        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.RESEARCH),
                        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.ECRI),
                        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGED)
                )
        );

        query.project("id", true);
        query.project(IN_USE_INDICATOR, true);
        return query;
    }

    public List<AbiCatalogStaging> buildNsnPackageQuantityQuery() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.and(
                (query.criteria(IN_USE_INDICATOR).equal("Y")),
                (query.criteria("packaging").exists()),
                (query.criteria(PACKAGING_NSN).exists()),
                (query.criteria(MERGED_TO).doesNotExist())
        );

        query.project(ENTERPRISE_PRODUCT_IDENTIFIER, true);
        query.project(PACKAGING_NSN, true);
        query.project("packaging.packageQuantity", true);
        return query.asList();
    }

    public AbiCatalogStaging findGhxRecordByMmcProductIdentifier(int mmcProductIdentifier) {
        AbiCatalogStaging result;
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(CATALOG_SOURCE).equal("GHX");
        query.criteria(MMC_PRODUCT_IDENTIFIERS).equal(mmcProductIdentifier);
        query.criteria(MERGED_TO).doesNotExist();
        result = query.get();
        return result;
    }

    public AbiCatalogStaging getByMmcProductIdentifier(int mmcProductIdentifier) {
        AbiCatalogStaging result;
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(MMC_PRODUCT_IDENTIFIERS).equal(mmcProductIdentifier);
        query.criteria(MERGED_TO).doesNotExist();
        result = query.get();
        return result;
    }

    public List<String> getMmcIdStagingRecordsWIds() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.and(
                (query.criteria(MMC_PRODUCT_IDENTIFIERS).exists()),
                (query.criteria(MERGED_TO).doesNotExist())
        );
        return executeQueryAndReturnIdList(query);
    }

    public List<String> getHcpcsCodeRecordIds() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.and(
                query.criteria(MERGED_TO).doesNotExist(),
                query.criteria("hcpcsCode").exists()
        );
        return executeQueryAndReturnIdList(query);
    }

    public List<String> getStagingRecordIds(String mode, String matchOption, String filterData) {
        Query<AbiCatalogStaging> query = buildSearchQuery(mode, matchOption, filterData);
        return executeQueryAndReturnIdList(query);
    }

    public List<String> getProvisionalInUseStagingRecordIds(String mode, String matchOption, String filterData) {
        Query<AbiCatalogStaging> query = buildSearchQuery(mode, matchOption, filterData);

        query.and(
                query.criteria(MERGED_TO).doesNotExist(),
                query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER_TYPE).equal("Provisional"),
                query.or(
                        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.GHX),
                        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.RESEARCH)
                )
        );
        return executeQueryAndReturnIdList(query);
    }

    public AbiCatalogStaging getByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        AbiCatalogStaging record;
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        query.criteria(MERGED_TO).doesNotExist();
        record = query.get();
        return record;
    }

    public List<String> getUnspscCodeRecordIds() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.and(
                query.criteria(MERGED_TO).doesNotExist(),
                query.criteria("unspscCode").exists()
        );
        return executeQueryAndReturnIdList(query);
    }

    public List<String> getGenericIdRecordIds() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.and(
                query.criteria(MERGED_TO).doesNotExist(),
                query.criteria("genericId").exists()
        );
        return executeQueryAndReturnIdList(query);
    }

    public Query<AbiCatalogStaging> getABiCatalogStagingQuery() {
        return this.getQuery();
    }

    public List<String> getGhxOrInUseStagingRecordIdsWithMmcId() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.or(
                query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.GHX),
                query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.MERGED),
                query.and(
                        query.criteria(CATALOG_SOURCE).equal(CatalogSourceType.SCRIPTPRO),
                        query.criteria(IN_USE_INDICATOR).equal("Y")
                )
        );
        query.criteria(MERGED_TO).doesNotExist();
        query.criteria(MMC_PRODUCT_IDENTIFIERS).exists();

        return executeQueryAndReturnIdList(query);
    }

    public List<String> getPendingApprovalCandidateRecordIds(String catalogSource) {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(MERGED_TO).doesNotExist();
        query.criteria(CATALOG_SOURCE).equal(catalogSource);
        query.or(
                (query.criteria(RECORD_STATUS).equal(RecordStatusType.UNVERIFIED)),
                (query.criteria(RECORD_STATUS).equal(RecordStatusType.INCOMPLETE))
        );
        query.criteria(SITE_COUNT).greaterThan(0);
        query.criteria(IN_USE_INDICATOR).equal("Y");
        return executeQueryAndReturnIdList(query);
    }

    public Integer updateSiteCountForEnterpriseProductIdentifier(String enterpriseProductIdentifier, Integer siteCount) {
        if ((StringUtil.isEmptyOrNull(enterpriseProductIdentifier)) || (siteCount == null)) {
            return 0;
        }
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        query.criteria(MERGED_TO).doesNotExist();
        UpdateOperations<AbiCatalogStaging> ops = this.getDatabaseOperation();
        ops.set(SITE_COUNT, siteCount);
        String inUseIndicator = (siteCount > 0) ? "Y" : "N";
        ops.set(IN_USE_INDICATOR, inUseIndicator);
        return this.update(query, ops);
    }

    public List<AbiCatalogStaging> getRecordsInIdList(List<String> idList, List<String> projectFields) {
        Query<AbiCatalogStaging> query = this.getQuery();

        List<ObjectId> keys = new ArrayList<>();
        for (String id : idList) {
            keys.add(new ObjectId(id));
        }

        query.field("_id").hasAnyOf(keys);
        for (String projectField : projectFields) {
            query.project(projectField, true);
        }

        return query.asList();
    }

    public List<AbiCatalogStaging> searchForWordInStagingRecords(List<String> searchFields,
                                                                 String searchString,
                                                                 Boolean matchEntireAttribute,
                                                                 List<String> projectFields) {
        Query<AbiCatalogStaging> query = buildSearchQuery(searchFields, searchString, matchEntireAttribute);

        for (String projectField : projectFields) {
            query.project(projectField, true);
        }

        return query.asList();
    }

    private Query<AbiCatalogStaging> buildSearchQuery(List<String> searchFields,
                                                      String searchString,
                                                      Boolean matchEntireAttribute) {
        Query<AbiCatalogStaging> query = this.getQuery();

        List<Constraint> constraints = new ArrayList<>();
        for (String searchField : searchFields) {
            if (!matchEntireAttribute) {
                constraints.add(query.criteria(searchField).startsWithIgnoreCase(searchString));
                constraints.add(query.criteria(searchField).endsWithIgnoreCase(searchString));
                constraints.add(query.criteria(searchField).containsIgnoreCase(searchString));
            }
            constraints.add(query.criteria(searchField).equal(searchString));
        }

        Constraint[] args = new Constraint[constraints.size()];
        constraints.toArray(args);
        query.or(args);

        return query;
    }

    public List<String> replaceWordInStagingRecords(List<String> searchFields, String oldString, String newString, Boolean matchEntireAttribute) throws ApplicationException {
        Query<AbiCatalogStaging> query = buildSearchQuery(searchFields, oldString, matchEntireAttribute);
        List<String> updatedRecordIds = new ArrayList<>();
        List<AbiCatalogStaging> records = query.asList();

        for (AbiCatalogStaging stagingRecord : records
        ) {
            replaceWordInStagingRecord(stagingRecord, searchFields, oldString, newString, matchEntireAttribute);
            this.update(stagingRecord);
            updatedRecordIds.add(stagingRecord.getId());
        }
        return updatedRecordIds;
    }

    private void replaceWordInStagingRecord(AbiCatalogStaging stagingRecord,
                                            List<String> searchFields,
                                            String oldString,
                                            String newString,
                                            Boolean matchEntireAttribute) throws ApplicationException {
        String quotedString = StringUtil.escapeRegExSpecialCharacters(oldString.trim());
        Pattern startsWith = Pattern.compile("^" + quotedString + " ");
        Pattern endsWith = Pattern.compile(" " + quotedString + "$");
        Pattern contains = Pattern.compile(quotedString);
        Pattern exact = Pattern.compile("^" + quotedString + "$");

        List<String> changedFieldsList = new ArrayList<>();

        Class c = stagingRecord.getClass();
        for (String searchField : searchFields) {
            Object o = new Object();
            try {
                Field f = getField(c, searchField);
                if (null != f) {
                    f.setAccessible(true);
                    o = f.get(stagingRecord);
                }
                String currentVal;
                String originalVal;
                if (o != null) {
                    currentVal = o.toString();
                    originalVal = currentVal;
                } else {
                    continue;
                }
                String result;

                if (!matchEntireAttribute) {
                    result = replaceWithRegEx(startsWith, currentVal, newString + " ");
                    if (result != null) {
                        currentVal = result;
                    }
                    result = replaceWithRegEx(endsWith, currentVal, " " + newString);
                    if (result != null) {
                        currentVal = result;
                    }
                    result = replaceWithRegEx(contains, currentVal, " " + newString + " ");
                    if (result != null) {
                        currentVal = result;
                    }
                }
                result = replaceWithRegEx(exact, currentVal, newString);
                if (result != null) {
                    currentVal = result;
                }
                if ((currentVal != null) && (!currentVal.equals(originalVal))) {
                    String updatedFieldNote =
                            searchField +
                                    " (Before: '" +
                                    originalVal +
                                    "', After: '" +
                                    currentVal +
                                    "')";
                    changedFieldsList.add(updatedFieldNote);
                    if (null != f) {
                        f.set(stagingRecord, currentVal);
                    }
                }
            } catch (IllegalAccessException ex) {
                // Throw an unchecked exception here
                throw new ApplicationException("Error using Reflection on Staging Record for Search and Replace: " +
                        ex.getMessage(), ex);
            }
        }
        String changedFields = String.join(", ", changedFieldsList);
        approvalManager.prependApprovalNote(stagingRecord, "Record updated via Search and Replace. Changed fields: " +
                changedFields);
    }

    private Field getField(Class c, String searchField) {
        Field field = null;
        do {
            for (Field f : c.getDeclaredFields()) {
                if (f.getName().equals(searchField)) {
                    field = f;
                    break;
                }
            }
            if (field == null) {
                c = c.getSuperclass();
            } else {
                field.setAccessible(true);
                break;
            }

        } while (c != null);
        return field;
    }

    private String replaceWithRegEx(Pattern p, String oldValue, String newValue) {
        String result = null;
        Matcher m = p.matcher(oldValue);
        if (m.find()) {
            result = m.replaceAll(newValue);
        }
        return result;
    }

    public boolean doesEnterpriseProductIdentifierExist(String enterpriseProductIdentifier) {
        AbiCatalogStaging record = getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
        return (record != null);
    }

    public void adjustEcriEquipmentCount(String ecriGuid, Integer adjustment) {
        Query<AbiCatalogStaging> query = getQuery();
        query.field("ecriGuid").equal(ecriGuid);

        UpdateOperations<AbiCatalogStaging> op = getDatabaseOperation();
        op.inc("equipmentCount", adjustment);

        this.update(query, op);
    }

    public List<AbiCatalogStaging> getEcriEquipmentRecordCounts() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria("ecriGuid").exists();
        return query.asList();
    }

    public void setEquipmentCount(String ecriGuid, int equipmentCount) {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.field("ecriGuid").equal(ecriGuid);

        UpdateOperations<AbiCatalogStaging> op = this.getDatabaseOperation();
        op.set("equipmentCount", equipmentCount);

        this.update(query, op);
    }

    public Long getInUseRecordCount() {
        return getInUseRecordQuery().count();
    }

    public Long getRecordCount() {
        Query<AbiCatalogStaging> query = getQuery();
        return query.count();
    }

    public AbiCatalogStaging getAbiCatalogStagingRecordByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    public List<ABiCatalogRecordRef> getAbiStagingCatalogRecordRefListforCriticalItems() {
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(MERGED_TO).doesNotExist();
        query.criteria(CRITICAL_ITEM_CATEGORY_REF_ID).exists();
        List<AbiCatalogStaging> abiCatalogStagings = query.asList();

        return abiCatalogStagings.stream()
                .map(record -> record.getRef())
                .collect(Collectors.toList());
    }

    public long criticalItemCategoryRefCount(String id){
        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(MERGED_TO).doesNotExist();
        query.criteria(CRITICAL_ITEM_CATEGORY_REF_ID).equal(id);
        return query.count();
    }

    public void updateCriticalItemCategoryRef(ReferenceObject criticalItemCategoryRef) {
        if (criticalItemCategoryRef == null) return;
        if (StringUtil.isEmptyOrNull(criticalItemCategoryRef.id)) return;

        Query<AbiCatalogStaging> query = this.getQuery();
        query.criteria(CRITICAL_ITEM_CATEGORY_REF_ID).equal(criticalItemCategoryRef.id);

        UpdateOperations<AbiCatalogStaging> op = this.getDatabaseOperation();
        op.set(CRITICAL_ITEM_CATEGORY_REF, criticalItemCategoryRef);

        this.update(query, op);
    }

    public List<String> getIdsForSources(List<String> recordSourceList) {
        Query<AbiCatalogStaging> query = this.getQuery();
        List<Constraint> sourceCriteria = new ArrayList<>();
        recordSourceList.forEach((source) -> sourceCriteria.add(query.criteria(CATALOG_SOURCE).equalIgnoreCase(source)));
        query.or(sourceCriteria);
        return executeQueryAndReturnIdList(query);
    }

    private List<String> executeQueryAndReturnIdList(Query<AbiCatalogStaging> query) {
        query.project("id", true);
        List<String> idList = new ArrayList<>();
        List<AbiCatalogStaging> records;
        records = query.asList();
        records.forEach((AbiCatalogStaging record) -> {
            String id = record.getId();
            idList.add(id);
        });
        return idList;
    }

    public List<String> getDistinctManufacturerNames() {
        Query<String> query = getQueryForType();
        return query.distinct("manufacturer", query.getFilter(), String.class);
    }
    public void populateBusinessRefsForManufacturer(String manufacturer, BusinessRef businessRef) {
        Query<AbiCatalogStaging> query = getQuery();
        query.criteria("manufacturer").equal(manufacturer);
        UpdateOperations<AbiCatalogStaging> databaseOperation = getDatabaseOperation();
        databaseOperation.set("businessRef", businessRef);
        databaseOperation.set("manufacturer", businessRef.businessName);
        update(query, databaseOperation);
    }

}
