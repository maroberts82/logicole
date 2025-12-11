package logicole.servers.equipment.dao;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.datamodels.equipment.record.EquipRecordDashboardInfo;
import logicole.common.datamodels.equipment.record.EquipmentRecord;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.RequestData;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import java.util.*;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;

@Dependent
public class EquipmentRecordDao extends BaseEquipmentDao<EquipmentRecord> {

    @Inject
    private RequestData requestData;

    private static final String COLLECTION_NAME = "EquipmentRecords";
    private static final String SITE_DODAAC = "siteDodaac";



    public EquipmentRecordDao() {
        super(EquipmentRecord.class, COLLECTION_NAME);
    }

    public List<EquipmentRecord> getDmlssEquipmentRecord(String dodaac, int meId) {
        Query<EquipmentRecord> query = this.getQuery();
        query.field(SITE_DODAAC).equal(dodaac);
        query.field("meId").equal(meId);
        return query.asList();
    }

    public List<EquipmentRecord> findRecordByEcnAndCustomerId(String dodaac, String ecn, String customerId) {
        Query<EquipmentRecord> query = this.getQuery();
        query.field(SITE_DODAAC).equal(dodaac);
        query.field("meEcnId").equal(ecn);
        query.field("orgID").equal(customerId);
        return query.asList();
    }

    public List<EquipmentRecord> search(String siteOrgId, String customerOrgId,
                    String enterpriseProductIdentifierFilter, String descriptionFilter,
                    String manufacturerFilter, String modelNumberFilter) {

        Query<EquipmentRecord> query = this.getQuery();
        processSiteOrgIdCriteria(query, siteOrgId);
        processCustomerOrgIdCriteria(query, customerOrgId);
        processEnterpriseProductIdentifierCriteria(query, enterpriseProductIdentifierFilter);
        processDescriptionCriteria(query, descriptionFilter);
        processManufacturerCriteria(query, manufacturerFilter);
        processModelNumberCriteria(query, modelNumberFilter);

        return query.asList();

    }

    protected void processSiteOrgIdCriteria(Query<EquipmentRecord> query, String siteOrgId) {
        if (!StringUtil.isEmptyOrNull(siteOrgId)) {
            query.criteria("siteOrgId").equal(siteOrgId);
        }
    }

    protected void processCustomerOrgIdCriteria(Query<EquipmentRecord> query, String customerOrgId) {
        if (!StringUtil.isEmptyOrNull(customerOrgId)) {
            query.criteria("custOrgSerial").equal(customerOrgId);
        }
    }

    protected void processEnterpriseProductIdentifierCriteria(Query<EquipmentRecord> query, String enterpriseProductIdentifierFilter) {
        if (!StringUtil.isEmptyOrNull(enterpriseProductIdentifierFilter)) {
            query.criteria("product.enterpriseProductIdentifier").regexMatch(enterpriseProductIdentifierFilter);
        }
    }

    protected void processDescriptionCriteria(Query<EquipmentRecord> query, String deviceTextFilter) {
        if (!StringUtil.isEmptyOrNull(deviceTextFilter)) {
            query.or(
                    query.criteria("longDescription").regexMatch(deviceTextFilter),
                    query.criteria("equipmentDescription").regexMatch(deviceTextFilter)
            );
        }
    }

    private void processManufacturerCriteria(Query<EquipmentRecord> query, String manufacturerFilter) {
        if (!StringUtil.isEmptyOrNull(manufacturerFilter)) {
            query.criteria("manufacturer").regexMatch(manufacturerFilter);
        }
    }

    private void processModelNumberCriteria(Query<EquipmentRecord> query, String modelNumberFilter) {
        if (!StringUtil.isEmptyOrNull(modelNumberFilter)) {
            query.criteria("modelNumber").regexMatch(modelNumberFilter);
        }
    }

    public List<EquipmentRecord> getDmlssEquipmentByEntProdId(String enterpriseProductIdentifier) {
        Query<EquipmentRecord> query = getQuery();
        processEnterpriseProductIdentifierCriteria(query, enterpriseProductIdentifier);
        return query.asList();
    }

    public EquipRecordDashboardInfo getDmlssEquipRecordDashboardStats(List<String> siteDodaacs) {
        EquipRecordDashboardInfo equipRecordDashboardInfo = new EquipRecordDashboardInfo();
        Query<EquipmentRecord> query = getQuery();
        query.field("deleteInd").equal("N");
        query.field(SITE_DODAAC).in(siteDodaacs);
        query.field("eiAccntblCd").equal("Y");
        equipRecordDashboardInfo.accountableRecords = ((Number) query.count()).intValue();

        query = getQuery();
        query.field("deleteInd").equal("N");
        query.field(SITE_DODAAC).in(siteDodaacs);
        equipRecordDashboardInfo.activeRecords = ((Number) query.count()).intValue();

        query = getQuery();
        query.field("deleteInd").equal("N");
        query.field(SITE_DODAAC).in(siteDodaacs);
        query.field("eiMaintReqrCd").equal("Y");
        equipRecordDashboardInfo.maintenanceRequiredRecords = ((Number) query.count()).intValue();

        query.project("_id",false);
        query.project("totalAqcCost", true);
        query.field("deleteInd").equal("N");
        query.field(SITE_DODAAC).in(siteDodaacs);
        equipRecordDashboardInfo.totalCost = new MonetaryValue(0.00);
        ArrayList<EquipmentRecord> equipmentRecords = (ArrayList) query.asList();
        if (!equipmentRecords.isEmpty()) {
            for (EquipmentRecord value : equipmentRecords) {
                if (value.totalAqcCost != null) {
                    equipRecordDashboardInfo.totalCost = equipRecordDashboardInfo.totalCost.add(value.totalAqcCost);
                }
            }
        }
        return equipRecordDashboardInfo;
    }

    public List<EquipmentRecord> findBySiteCustOrg(String dodaac, String customerOrgId) {
        Query<EquipmentRecord> query = getQuery();
        query.field(SITE_DODAAC).equal(dodaac);
        query.field("orgID").equal(customerOrgId);
        query.field("isEhrEnabled").equal(true);

        return query.asList();
    }

    public List<EquipmentRecord> findDeltaBySiteCustOrg(String siteOrgId, String customerOrgId, Date lastUpdated) {
        Query<EquipmentRecord> query = getQuery();
        query.field(SITE_DODAAC).equal(siteOrgId);
        query.field("orgID").equal(customerOrgId);

        if (lastUpdated == null) {
            query.field("isEhrEnabled").equal(true);
        } else {
            query.field("ehrModifiedDate").greaterThan(lastUpdated);
        }
        return query.asList();
    }

    public List<EquipmentRecord> findBySiteMeId(String siteDodaac, Integer meId) {
        Query<EquipmentRecord> query = getQuery();
        query.field(SITE_DODAAC).equal(siteDodaac);
        query.field("meId").equal(meId);
        return query.asList();
    }

    public HashMap<String,Integer> getEcriProductCounts() {
        HashMap<String, Integer> results = new HashMap<>();

        this.logger.debug("Getting EcriProductCounts");

        Query<EquipmentRecord> query = this.getQuery();

        query.and(
                query.criteria("ecriProductId").greaterThan(""),
                query.criteria("deleteInd").notEqual("Y")
        );

        query.project("ecriProductId", true);

        List<EquipmentRecord> equipmentRecords = query.asList();


        equipmentRecords.forEach(entry -> {
            String meEcriProductId = entry.ecriProductId;
            this.logger.debug(" {}" + meEcriProductId );

            results.compute(meEcriProductId, (k, v) -> {
                return v == null ? 1 : ++v;
            });
        });

        return results;
    }


    public List<EquipmentRecord> getByEcriGuid(String ecriGuid){
        Query<EquipmentRecord> query = getQuery();
        query.field("ecriProductId").equal(ecriGuid);
        return query.asList();
    }

    public List<EquipmentRecord> getEhrEquipmentRecords(EhrSearchCriteria ehrSearchCriteria) {
        Query<EquipmentRecord> query = getQuery();
        query.field(SITE_DODAAC).equal(ehrSearchCriteria.siteOrgId);
        query.field("orgID").equal(ehrSearchCriteria.customerOrgId);

        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.description)) {
            getFormattedQuery(query, "product.longItemDescription", ehrSearchCriteria.description);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.itemId)) {
            getFormattedQuery(query, "itemId", ehrSearchCriteria.itemId);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.manufacturer)) {
            getFormattedQuery(query, "product.manufacturer", ehrSearchCriteria.manufacturer);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.modelNumber)) {
            getFormattedQuery(query, "product.commonModel", ehrSearchCriteria.modelNumber);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.ecn)) {
            getFormattedQuery(query, "meEcnId", ehrSearchCriteria.ecn);
        }
        if (null != ehrSearchCriteria.isEhrEnabled) {
            query.field("isEhrEnabled").equal(ehrSearchCriteria.isEhrEnabled);
        }

        query.project("_id", true);
        query.project("meId", true);
        query.project(SITE_DODAAC, true);
        query.project("mtfOrgID", true);
        query.project("ecriProductId", true);
        query.project("deleteInd", true);
        query.project("deviceText", true);
        query.project("nameplateModel", true);
        query.project("meMfgSerialId", true);
        query.project("itemSerial", true);
        query.project("enterpriseProductIdentifier", true);
        query.project("ehrPreviousEnterpriseProductIdentifier", true);
        query.project("itemId", true);
        query.project("meEcnId", true);
        query.project("isEhrEnabled", true);
        query.project("equipAccountingStatusCd", true);
        query.project("meGuid", true);
        query.project("product", true);
        return query.asList();
    }

    private String getFormattedSearchString(String searchString) {
        return StringUtil.escapeRegExSpecialCharacters(searchString.trim());
    }

    private void getFormattedQuery(Query<EquipmentRecord> query, String field, String searchString) {
        String searchStringFormatted = getFormattedSearchString(searchString);
        String searchStringNoDashes = searchStringFormatted.replaceAll("-", "");
        query.or(
                query.field(field).regexMatchIgnoreCase(searchString),
                query.field(field).regexMatchIgnoreCase(searchStringNoDashes)
        );
    }

    public void setEquipmentEhrEnabled(String id, boolean isEhrEnabled, String name) {
        Query<EquipmentRecord> query = getQuery();
        query.field("_id").equal(new ObjectId(id));

        Date now = new Date();

        UpdateOperations<EquipmentRecord> ops = getDatabaseOperation();
        ops.set("isEhrEnabled", isEhrEnabled);
        Date added;
        Date deleted;
        if (isEhrEnabled) {
            added = new Date();
            deleted = null;
        } else {
            added = null;
            deleted = new Date();
        }
        ops.set("ehrAddedDate", added);
        ops.set("ehrDeletedDate", deleted);
        ops.set("ehrModifiedDate", now);

        update(query, ops);
    }

    public List<EquipmentRecord> findByAbiCatalogRef(String id) {
        Query<EquipmentRecord> query = getQuery();
        query.field("abiCatalogRecordRef.id").equal(id);
        return query.asList();
    }

    public List<EquipmentRecord> getEquipItemDetails(String dodaac) {
        Query<EquipmentRecord> query = getQuery();
        query.field(SITE_DODAAC).equal(dodaac);
        query.field("abiCatalogRecordRef").exists();
        return query.asList();
    }
}
