package logicole.servers.abi.dao.production;

import logicole.common.datamodels.abi.BusinessRef;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AbiCatalogDao extends BaseAbiDao<AbiCatalogRecord> {

    public AbiCatalogDao() {
        super(AbiCatalogRecord.class, "abiCatalog");
    }

    public void incrementEquipmentCount(String ecriGuid, int adjustment) {
        Query<AbiCatalogRecord> query = this.getQuery();
        query.field("ecriGuid").equal(ecriGuid);

        UpdateOperations<AbiCatalogRecord> op = this.getDatabaseOperation();
        op.inc("equipmentCount",adjustment);

        this.update(query, op);
    }

    public List<AbiCatalogRecord> findByEHRSearchCriteria(EhrSearchCriteria ehrSearchCriteria) {
        Query<AbiCatalogRecord> query = this.getQuery();

        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.description)) {
            getFormattedQuery(query, "longItemDescription", ehrSearchCriteria.description);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.enterpriseProductIdentifier)) {
            getFormattedQuery(query, "enterpriseProductIdentifier", ehrSearchCriteria.enterpriseProductIdentifier);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.manufacturer)) {
            getFormattedQuery(query, "manufacturer", ehrSearchCriteria.manufacturer);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.manufacturerCatalogNumber)) {
            getFormattedQuery(query, "manufacturerCatalogNumber", ehrSearchCriteria.manufacturerCatalogNumber);
        }
        if (ehrSearchCriteria.unspscCode != null) {
            query.field("unspscCode").equal(ehrSearchCriteria.unspscCode);
        }

        query.limit(1000);

        return query.asList();
    }

    private String getFormattedSearchString(String searchString) {
        return StringUtil.escapeRegExSpecialCharacters(searchString.trim());
    }

    private void getFormattedQuery(Query<AbiCatalogRecord> query, String field, String searchString) {
        String searchStringFormatted = getFormattedSearchString(searchString);
        String searchStringNoDashes = searchStringFormatted.replace("-", "");
        query.or(
                query.field(field).regexMatchIgnoreCase(searchString),
                query.field(field).regexMatchIgnoreCase(searchStringNoDashes)
        );
    }

    public List<AbiCatalogRecord> getEcriEquipmentRecordCounts() {
        Query<AbiCatalogRecord> query = this.getQuery();
        query.criteria("ecriGuid").exists();
        return query.asList();
    }

    public void setEquipmentCount(String ecriGuid, int equipmentCount) {
        Query<AbiCatalogRecord> query = this.getQuery();
        query.field("ecriGuid").equal(ecriGuid);

        UpdateOperations<AbiCatalogRecord> op = this.getDatabaseOperation();
        op.set("equipmentCount",equipmentCount);

        this.update(query, op);
    }

    public AbiCatalogRecord findByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        Query<AbiCatalogRecord> query = this.getQuery();
        query.field("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        return query.get();
    }

    public int updateAbiCatalogEnterpriseProductIdentifier(String oldEnterpriseProductIdentifier, String newEnterpriseProductIdentifier) {
        Query<AbiCatalogRecord> query = this.getQuery();
        query.field("enterpriseProductIdentifier").equal(oldEnterpriseProductIdentifier);
        UpdateOperations<AbiCatalogRecord> op = this.getDatabaseOperation();
        op.set("enterpriseProductIdentifier", newEnterpriseProductIdentifier);
        return this.update(query, op);
    }

    public void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref) {
        Query<AbiCatalogRecord> query = this.getQuery();
        query.field("criticalItemCategoryRef.id").equal(ref.id);
        UpdateOperations<AbiCatalogRecord> op = this.getDatabaseOperation();
        op.set("criticalItemCategoryRef", ref);
        this.update(query, op);
    }

    public AbiCatalogRecord findByEcriGuid(String ecriGuid) {
        Query<AbiCatalogRecord> query = this.getQuery();
        query.field("ecriGuid").equal(ecriGuid);
        return query.get();
    }

    public List<String> getDistinctManufacturerNames() {
        Query<String> query = getQueryForType();
        return query.distinct("manufacturer", query.getFilter(), String.class);
    }
    public void populateBusinessRefsForManufacturer(String manufacturer, BusinessRef businessRef) {
        Query<AbiCatalogRecord> query = getQuery();
        query.criteria("manufacturer").equal(manufacturer);
        UpdateOperations<AbiCatalogRecord> databaseOperation = getDatabaseOperation();
        databaseOperation.set("businessRef", businessRef);
        databaseOperation.set("manufacturer", businessRef.businessName);
        update(query, databaseOperation);
    }

}
