package logicole.servers.abi.dao.item;

import logicole.common.datamodels.abi.BusinessRef;
import logicole.common.datamodels.abi.ControlledInventoryItemCodeRef;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.general.search.ItemSearchCriteria;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.dao.BaseAbiDao;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.lang.reflect.Field;
import java.util.*;
import java.util.regex.Pattern;


@Dependent
public class ItemDao extends BaseAbiDao<Item> {
    private static final String COLLECTION_NAME = "Item";
    public static final String DEVICE_CODE = "deviceCode";
    private static final String ENTERPRISE_PRODUCT_IDENTIFIER = "enterpriseProductIdentifier";
    private static final String UNSPSC_COMMODITY = "unspscCommodity";
    private static final String PRODUCT_GROUP = "productGroup";
    private static final String PRODUCT_SUBSTITUTE_GROUP = "productSubstituteGroup";
    private static final String ID_FIELD = "_id";
    private static final String HAS_EXPIRATION_DATE = "hasExpirationDate";

    public ItemDao() {
        super(Item.class, COLLECTION_NAME, ItemRef.class, true);
    }

    public List<Item> findByDeviceCode(String deviceCode) {
        Query<Item> query = getQuery();
        query.field(DEVICE_CODE).equal(deviceCode);
        return query.asList();
    }

    public Item findByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        Query<Item> query = getQuery();
        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        return query.get();
    }

    public Item findByMmcProductIdentifier(Integer mmcProductIdentifier) {
        Query<Item> query = getQuery();
        query.field("mmcProductIdentifiers").equal(mmcProductIdentifier);
        return query.get();
    }

    public Item findByEnterpriseProductIdentifierOrNsn(String productId) {
        Query<Item> query = getQuery();
        query.or(
                query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(productId),
                query.criteria("packaging.nsn").equal(productId)
        );
        return query.get();
    }

    public List<Item> findByEnterpriseProductIdOrDescription(String searchText) {
        Query<Item> query = this.getQuery();

        searchText = searchText.trim();

        Pattern pattern = Pattern.compile(searchText, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
        query.or(
                query.criteria("shortItemDescription").regexMatchIgnoreCase(pattern.pattern()),
                query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).regexMatchIgnoreCase(pattern.pattern())
        );

        return query.asList();
    }

    public Item getByManufacturerNameAndCatalogNumber(String manufacturer, String manufacturerCatalogNumber) {
        Query<Item> query = this.getQuery();
        query.criteria("manufacturer").equal(manufacturer);
        query.criteria("manufacturerCatalogNumber").equal(manufacturerCatalogNumber);
        return query.get();
    }

    public Item findItemByBarcode(String barcode) {
        Query<Item> query = this.getQuery();
        query.field("packaging.barcodes").contains(barcode);
        return query.get();
    }

    public List<Item> findAllWithDeviceCode() {
        Query<Item> query = getQuery();
        query.field(DEVICE_CODE).exists();
        return query.asList();
    }

    public List<Item> findByCatalogNumberOrNdc(String manufacturerName, String manufacturerCatalogNumber, String ndc, int searchResultLimit) {
        Query<Item> query = this.getQuery();
        if (!StringUtil.isEmptyOrNull(manufacturerCatalogNumber)) {
            // Search should be case insensitive and ignore spaces or special characters
            String parsedCatalogNumber = manufacturerCatalogNumber.replaceAll("[^a-zA-Z0-9]", "");
            query.criteria("manufacturerCatalogNumber").regexMatchIgnoreCase(Pattern.compile("^" + Pattern.quote(parsedCatalogNumber)).pattern());
            if (!StringUtil.isEmptyOrNull(manufacturerName)) {
                Pattern pattern = Pattern.compile(manufacturerName, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
                query.criteria("manufacturer").regexMatchIgnoreCase(pattern.pattern());
            }
        }
        if (!StringUtil.isEmptyOrNull(ndc)) {
            query.criteria("ndc").startsWithIgnoreCase(ndc);
        }
        query.limit(searchResultLimit);
        return query.asList();
    }

    public long findByEnterpriseProductIdentifierCount(String enterpriseProductIdentifier) {
        Query<Item> query = getQuery();
        query.criteria(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductIdentifier);
        query.project(ENTERPRISE_PRODUCT_IDENTIFIER, true); // index query faster
        return query.count();
    }

    public List<Item> getItemCommodityResults(String searchText){
        Query<Item> query = getQuery();
        query.criteria(UNSPSC_COMMODITY).equal(searchText);
        return query.asList();
    }

    public List<Item> getItemProductGroupResults(String searchText){
        Query<Item> query = getQuery();
        query.criteria(PRODUCT_GROUP).equal(searchText);
        return query.asList();
    }

    public List<Item> getItemProductSubstituteGroupResults(String searchText){
        Query<Item> query = getQuery();
        query.criteria(PRODUCT_SUBSTITUTE_GROUP).equal(searchText);
        return query.asList();
    }

    public Item findByIdAndUpdate(Item updatedItem, List<Field> changedFields) throws IllegalAccessException {
        Query<Item> query = getQuery();
        query.field("_id").equal(new ObjectId(updatedItem.getId()));

        UpdateOperations<Item> updateOperations = getDatabaseOperation();
        for (Field field : changedFields) {
            Object updatedValue = field.get(updatedItem);
            if ((Objects.isNull(updatedValue)) || (isEmptyList(updatedValue))) {
                updateOperations.unset(field.getName());
            } else {
                updateOperations.set(field.getName(), updatedValue);
            }
        }

        return this.findOneAndUpdate(query, updateOperations);
    }

    private boolean isEmptyList(Object destVal) {
        boolean isEmptyList = false;
        if (destVal instanceof List) {
            List l = (List) destVal;
            isEmptyList = (l.isEmpty());
        }
        return isEmptyList;
    }

    public void deleteManagedByNodeRef(OrganizationRef managedByNodeRef) {
        deleteRefs("managedByNodeRef", managedByNodeRef);
    }

    public void updateManagedByNodeRef(OrganizationRef managedByNodeRef) {
        updateRefs("managedByNodeRef", managedByNodeRef);
    }

    public void deleteControlledInventoryItemCodeRef(ControlledInventoryItemCodeRef controlledInventoryItemCodeRef) {
        deleteRefs("controlledInventoryItemCodeRef", controlledInventoryItemCodeRef);
    }

    public void updateControlledInventoryItemCodeRef(ControlledInventoryItemCodeRef controlledInventoryItemCodeRef) {
        updateRefs("controlledInventoryItemCodeRef", controlledInventoryItemCodeRef);
    }

    public void deleteNomenclatureRef(NomenclatureRef nomenclatureRef) {
        deleteArrayRefs("nomenclatureRefList", nomenclatureRef);
    }

    public void updateNomenclatureRef(NomenclatureRef nomenclatureRef) {
        updateArrayRefs("nomenclatureRefList", nomenclatureRef);
    }

    public void deleteBusinessRef(BusinessRef businessRef) {
        deleteRefs("businessRef", businessRef);
    }

    public void updateBusinessRef(BusinessRef businessRef) {
        updateRefs("BusinessRef", businessRef);
    }

    public List<Item> getByCatalogNumberOrNdcByManagedByNodeId(ItemSearchCriteria searchInput, int searchResultLimit) {

        Query<Item> query = this.getQuery();
        if (!StringUtil.isEmptyOrNull(searchInput.manufacturerCatalogNumber)) {
            // Search should be case insensitive and ignore spaces or special characters
            String parsedCatalogNumber = searchInput.manufacturerCatalogNumber.replaceAll("[^a-zA-Z0-9]", "");
            query.criteria("manufacturerCatalogNumber").regexMatchIgnoreCase(Pattern.compile("^" + Pattern.quote(parsedCatalogNumber)).pattern());
            if (!StringUtil.isEmptyOrNull(searchInput.manufacturerName)) {
                Pattern pattern = Pattern.compile(searchInput.manufacturerName, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
                query.criteria("manufacturer").regexMatchIgnoreCase(pattern.pattern());
            }
        }
        if (!StringUtil.isEmptyOrNull(searchInput.ndc)) {
            query.criteria("ndc").startsWithIgnoreCase(searchInput.ndc);
        }
        query.criteria("managedByNodeRef.id").in(searchInput.managedByNodeIds);
        query.limit(searchResultLimit);
        return query.asList();
    }

    public void sendItemRefs(Item item) {
        this.sendRefUpdate(item, -1);
    }

    public List<String> getDistinctManufacturerNames() {
        Query<String> query = getQueryForType();
        return query.distinct("manufacturer", query.getFilter(), String.class);
    }

    public void populateBusinessRefsForManufacturer(String manufacturer, BusinessRef businessRef) {
            Query<Item> query = getQuery();
            query.criteria("manufacturer").equal(manufacturer);
            UpdateOperations<Item> databaseOperation = getDatabaseOperation();
            databaseOperation.set("businessRef", businessRef);
            databaseOperation.set("manufacturer", businessRef.businessName);
            update(query, databaseOperation);
    }

    public Long getItemRecordCountForManufacturer(String searchText) {
        Query<Item> query = this.getQuery();
        searchText = searchText.trim();
        Pattern pattern = Pattern.compile(searchText, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
        query.criteria("manufacturer").regexMatchIgnoreCase(pattern.pattern());
        return query.count();
    }

    public List<Item> getItemsWithExpirationDate(List<String> itemIds) {
        Query<Item> query = this.getQuery();
        List<ObjectId> objectIds = new ArrayList<>();
        itemIds.forEach(id -> objectIds.add(new ObjectId(id)));
        query.field(ID_FIELD).in(objectIds);
        query.field(HAS_EXPIRATION_DATE).equal(true);
        return query.asList();
}
    
    public Map<String, Long> getItemRecordCountForManufacturerMap(List<String> stringList) {
        Map<String, Long> m = new TreeMap<>();

        String total = "[";
        boolean first = true;
        for(String businessName: stringList){
            if (first){
                total += "\"" + businessName.replace("\\", "\\\\").replace("\"","\\\"") + "\"";
                first = false;
            } else {
                total += ",\"" + businessName.replace("\\", "\\\\").replace("\"","\\\"") + "\"";
            }
        }
        total += "]";

        String matchText = "{\"$match\": {" +
                "    \"businessRef.businessName\": {\"$in\": " + total + "}" +
                "}} ";

        Document match1 = Document.parse(
                matchText
        );

        Document group = Document.parse(
                "{$group : {" +
                        "\"_id\" : \"$businessRef.businessName\", " +
                        "\"count\": {\"$sum\" : 1}" +
                        "}} "
        );

        List<Document> pipeline = Arrays.asList(match1, group); // the order matters

        // Execute aggregation
        List<Document> aggregation = aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
        for (Document d: aggregation){
            m.put(d.getString("_id"), (d.getInteger("count")).longValue() );
        }
        return m;
    }

}
