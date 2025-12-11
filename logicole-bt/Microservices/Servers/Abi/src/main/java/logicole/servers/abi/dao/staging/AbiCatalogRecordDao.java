package logicole.servers.abi.dao.staging;

import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Constraint;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.business.staging.UpdateManager;
import logicole.servers.abi.dao.BaseAbiDao;
import logicole.common.servers.persistence.UpdateInformation;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;


@Dependent
public class AbiCatalogRecordDao extends BaseAbiDao<AbiCatalogRecord> {

    public AbiCatalogRecordDao() {
        super(AbiCatalogRecord.class, "abiCatalog", ABiCatalogRecordRef.class, true);
    }

    @Inject
    private UpdateManager updateManager;

    private static final String ENTERPRISE_PRODUCT_IDENTIFIER = "enterpriseProductIdentifier";
    private static final String GHX_PRODUCT_IDENTIFIER = "ghxProductIdentifier";
    private static final String MMC_PRODUCT_IDENTIFIERS = "mmcProductIdentifiers";
    private static final String MERGED_TO = "mergedTo";
    private static final String RECORD_STATUS = "recordStatus";
    private static final String MANUFACTURER = "manufacturer";
    private static final String MANUFACTURER_CATALOG_NUMBER = "manufacturerCatalogNumber";
    private static final String ID = "_id";
    private static final String RESEARCH = "RESEARCH";
    private static final String EMPTY_STRING = "";


    public AbiCatalogRecord getGhxStagingRecord(Integer ghxProdIdentifier) {
        AbiCatalogRecord result;
        Query<AbiCatalogRecord> query = this.getQuery();
        query.criteria(GHX_PRODUCT_IDENTIFIER).equal(ghxProdIdentifier);
        result = query.get();
        return result;
    }

    public AbiCatalogRecord getScriptProStagingRecordByNdc(String ndc) {
        AbiCatalogRecord result;
        Query<AbiCatalogRecord> query = this.getQuery();
        query.criteria("ndc").equal(ndc);
        result = query.get();
        return result;
    }

    public AbiCatalogRecord getResearchItemRecord(String manufacturer, String manufacturerCatalogNumber, Integer mmcProductIdentifier) {

        AbiCatalogRecord result = null;
        Query<AbiCatalogRecord> query = this.getQuery();

        query = buildResearchItemRecordQuery(query, manufacturer, manufacturerCatalogNumber, mmcProductIdentifier);
        query.criteria(MERGED_TO).doesNotExist();
        result = query.get();

        if (result == null) {
            query = this.getQuery();
            query = buildResearchItemRecordQuery(query, manufacturer, manufacturerCatalogNumber, mmcProductIdentifier);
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

    public Query buildResearchItemRecordQuery(Query query, String manufacturer, String manufacturerCatalogNumber, Integer mmcProductIdentifier) {


        query.criteria("catalogSource").equalIgnoreCase(RESEARCH);

        if (mmcProductIdentifier == null) {
            query.and(
                    query.criteria(MANUFACTURER).equalIgnoreCase(manufacturer),
                    query.criteria(MANUFACTURER_CATALOG_NUMBER).equalIgnoreCase(manufacturerCatalogNumber)
            );
        } else if (StringUtil.isEmptyOrNull(manufacturer) || StringUtil.isEmptyOrNull(manufacturerCatalogNumber)) {
            query.criteria("mmcProductIdentifiers").equal(mmcProductIdentifier);
        } else {
            query.or(
                    query.and(
                            query.criteria("MANUFACTURER").equalIgnoreCase(manufacturer),
                            query.criteria("MANUFACTURER_CATALOG_NUMBER").equalIgnoreCase(manufacturerCatalogNumber)
                    ),
                    query.criteria("mmcProductIdentifiers").equal(mmcProductIdentifier)
            );
        }
        return query;
    }

    public AbiCatalogRecord findByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        AbiCatalogRecord result;
        Query<AbiCatalogRecord> query = this.getQuery();
        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        result = query.get();
        return result;
    }

    public AbiCatalogRecord findByMmcProductIdentifier(Integer mmcId) {
        AbiCatalogRecord result;
        Query<AbiCatalogRecord> query = this.getQuery();
        query.criteria("mmcProductIdentifiers").equal(mmcId);
        result = query.get();
        return result;
    }

    public UpdateInformation<AbiCatalogRecord> updateRecord(AbiCatalogRecord sourceRecord, AbiCatalogBase recordWithUpdates, List<String> fieldsToIgnore) {
        Query<AbiCatalogRecord> query;
        query = this.getQuery();
        ObjectId oid = new ObjectId(sourceRecord.getId());
        query.criteria("_id").equal(oid);

        UpdateInformation<AbiCatalogRecord> updateInfo = updateManager.buildUpdateOperations(this.getDatabaseOperation(), sourceRecord, recordWithUpdates, fieldsToIgnore, true);
        if (updateInfo != null) {
            this.update(query, updateInfo.updateOperations);
        }
        return updateInfo;
    }

    public Query<AbiCatalogRecord> getABiCatalogQuery() {
        return this.getQuery();
    }

    public Integer updateSiteCountForEnterpriseProductIdentifier(String enterpriseProductIdentifier, Integer siteCount) {
        if ((StringUtil.isEmptyOrNull(enterpriseProductIdentifier)) || (siteCount == null)) {
            return 0;
        }
        Query<AbiCatalogRecord> query = this.getQuery();
        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        query.criteria(MERGED_TO).doesNotExist();
        UpdateOperations<AbiCatalogRecord> ops = this.getDatabaseOperation();
        ops.set("siteCount", siteCount);
        String inUseIndicator = (siteCount > 0) ? "Y" : "N";
        ops.set("inUseIndicator", inUseIndicator);
        return this.update(query, ops);
    }

    public void adjustEcriEquipmentCount(String val, Integer cnt) {
        Query<AbiCatalogRecord> query = getQuery();
        query.field("ecriGuid").equal(val);

        UpdateOperations<AbiCatalogRecord> op = getDatabaseOperation();
        op.inc("equipmentCount", cnt);

        this.update(query, op);
    }

    public List<AbiCatalogRecord> findByGHX(AbiCatalogStaging stagingRecord) {
        Query<AbiCatalogRecord> query = this.getQuery();

        List<Constraint> manufacturerConstraints = new ArrayList<>();

        if ((Objects.nonNull(stagingRecord.manufacturer)) && (!StringUtil.isEmptyOrNull(stagingRecord.manufacturer))) {
            manufacturerConstraints.add(query.criteria(MANUFACTURER).notEqual(null));
            manufacturerConstraints.add(query.criteria(MANUFACTURER).notEqual(EMPTY_STRING));
            manufacturerConstraints.add(query.criteria(MANUFACTURER).equalIgnoreCase(stagingRecord.manufacturer));
        }
        if ((Objects.nonNull(stagingRecord.manufacturerCatalogNumber)) && (!StringUtil.isEmptyOrNull(stagingRecord.manufacturerCatalogNumber))) {
            manufacturerConstraints.add(query.criteria(MANUFACTURER_CATALOG_NUMBER).notEqual(null));
            manufacturerConstraints.add(query.criteria(MANUFACTURER_CATALOG_NUMBER).notEqual(EMPTY_STRING));
            manufacturerConstraints.add(query.criteria(MANUFACTURER_CATALOG_NUMBER).equalIgnoreCase(stagingRecord.manufacturerCatalogNumber));
        }


        if ((Objects.nonNull(stagingRecord.mmcProductIdentifiers)) && (!stagingRecord.mmcProductIdentifiers.isEmpty())
                && !manufacturerConstraints.isEmpty()
        ) {
            List<Constraint> mmcProdIdConstraints = new ArrayList<>();
            mmcProdIdConstraints.add(query.criteria(MMC_PRODUCT_IDENTIFIERS).notEqual(null));
            mmcProdIdConstraints.add(query.criteria(MMC_PRODUCT_IDENTIFIERS).notEqual(EMPTY_STRING));
            mmcProdIdConstraints.addAll(getMmcProductIdentifierConstraints(query, stagingRecord.mmcProductIdentifiers));
            query.or(
                    query.criteria(ID).equal(new ObjectId(stagingRecord.getId())),
                    query.and(
                            query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(null),
                            query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(EMPTY_STRING),
                            query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(stagingRecord.enterpriseProductIdentifier)
                    ),
                    query.and(
                            query.criteria(GHX_PRODUCT_IDENTIFIER).notEqual(null),
                            query.criteria(GHX_PRODUCT_IDENTIFIER).notEqual(EMPTY_STRING),
                            query.criteria(GHX_PRODUCT_IDENTIFIER).equal(stagingRecord.ghxProductIdentifier)
                    ),

                    query.or(
                            query.and(manufacturerConstraints),
                            query.and(mmcProdIdConstraints)
                    )

            );

        } else if (!manufacturerConstraints.isEmpty()) {
            query.or(
                    query.criteria(ID).equal(new ObjectId(stagingRecord.getId())),
                    query.and(
                            query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(null),
                            query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(EMPTY_STRING),
                            query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(stagingRecord.enterpriseProductIdentifier)
                    ),
                    query.and(
                            query.criteria(GHX_PRODUCT_IDENTIFIER).notEqual(null),
                            query.criteria(GHX_PRODUCT_IDENTIFIER).notEqual(EMPTY_STRING),
                            query.criteria(GHX_PRODUCT_IDENTIFIER).equal(stagingRecord.ghxProductIdentifier)
                    ),
                    query.and(manufacturerConstraints)
            );
        } else {
            query.or(
                    query.criteria(ID).equal(new ObjectId(stagingRecord.getId())),
                    query.and(
                            query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(null),
                            query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(EMPTY_STRING),
                            query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(stagingRecord.enterpriseProductIdentifier)
                    ),
                    query.and(
                            query.criteria(GHX_PRODUCT_IDENTIFIER).notEqual(null),
                            query.criteria(GHX_PRODUCT_IDENTIFIER).notEqual(EMPTY_STRING),
                            query.criteria(GHX_PRODUCT_IDENTIFIER).equal(stagingRecord.ghxProductIdentifier)
                    )
            );
        }
        return query.asList();
    }

    public List<AbiCatalogRecord> findBySCRIPTPRO(AbiCatalogStaging stagingRecord) {
        Query<AbiCatalogRecord> query = this.getQuery();
        List<Constraint> mmcProdIdConstraints = new ArrayList<>();
        mmcProdIdConstraints.add(query.criteria(MMC_PRODUCT_IDENTIFIERS).notEqual(null));
        mmcProdIdConstraints.add(query.criteria(MMC_PRODUCT_IDENTIFIERS).notEqual(EMPTY_STRING));
        mmcProdIdConstraints.addAll(getMmcProductIdentifierConstraints(query, stagingRecord.mmcProductIdentifiers));

        query.or(
                query.criteria(ID).equal(new ObjectId(stagingRecord.getId())),
                query.and(
                        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(null),
                        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(EMPTY_STRING),
                        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(stagingRecord.enterpriseProductIdentifier)
                ),
                query.and(
                        query.criteria("ndc").notEqual(null),
                        query.criteria("ndc").notEqual(EMPTY_STRING),
                        query.criteria("ndc").equal(stagingRecord.ndc)
                )
        );
        if ((Objects.nonNull(stagingRecord.mmcProductIdentifiers)) && (!stagingRecord.mmcProductIdentifiers.isEmpty())) {
            query.or(query.and(mmcProdIdConstraints));
        }
        return query.asList();
    }

    public List<AbiCatalogRecord> findByDEFAULT(AbiCatalogStaging stagingRecord) {
        Query<AbiCatalogRecord> query = this.getQuery();
        query.or(
                query.criteria(ID).equal(new ObjectId(stagingRecord.getId())),
                query.and(
                        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(null),
                        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).notEqual(EMPTY_STRING),
                        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(stagingRecord.enterpriseProductIdentifier)
                )
        );
        return query.asList();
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
