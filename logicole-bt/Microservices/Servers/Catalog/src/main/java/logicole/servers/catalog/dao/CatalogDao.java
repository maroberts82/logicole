package logicole.servers.catalog.dao;

import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.catalog.Catalog;
import logicole.common.datamodels.catalog.CatalogRef;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.general.search.ItemSearchCriteria;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.apache.poi.util.ArrayUtil;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.regex.Pattern;

@Dependent
public class CatalogDao extends BaseCatalogDao<Catalog> {
    private static final String COLLECTION_NAME = "Catalog";
    private static final String UNSPSC_COMMODITY = "itemRef.unspscCommodity";
    private static final String PRODUCT_GROUP = "itemRef.productGroup";
    private static final String PRODUCT_SUBSTITUTE_GROUP = "itemRef.productSubstituteGroup";
    private static final String SITE_ORG = "buyerRef.managedByNodeRef.nodeIdentifier";
    private static final String CATALOG_ITEM_IDENTIFIER = "catalogItemIdentifier";
    private static final String ADDITIONAL_CATALOG_ITEM_IDENTIFIER = "additionalCatalogItemIdentifiers";
    private static final String BUYER_REF_ID = "buyerRef.id";
    private static final String MANAGED_BY_ID = "buyerRef.managedByNodeRef.id";
    private static final String ITEM_REF = "itemRef";
    private static final String BUYER_REF_CURRENT_NODE_REF_ID = "buyerRef.currentNodeRef.id";
    private static final String SELLER_REF_ID = "sellerRef.id";
    private static final String ITEM_REF_ID = "itemRef.id";
    private static final String COMMODITY_CODE_REF = "commodityCodeRef";


    public CatalogDao() {
        super(Catalog.class, COLLECTION_NAME, CatalogRef.class);
    }

    public List<Catalog> findCatalogRecordsByCriteria(Catalog catalog) {
        Query<Catalog> query = getQuery();
        query.criteria("commodityCodeRef.type").equal(catalog.commodityCodeRef.type);
        query.criteria("sellerRef.id").equal(catalog.sellerRef.id);
        query.criteria("price").equal(catalog.price);
        query.criteria("sellerPackageUnit").equal(catalog.sellerPackageUnit);
        query.criteria("sellerPackageQuantity").equal(catalog.sellerPackageQuantity);
        query.and(
                query.or(
                        query.criteria("itemRef.manufacturerCatalogNumber").equal(catalog.itemRef.manufacturerCatalogNumber)
                ),
                query.or(
                        query.criteria("itemRef.ndc").equal(catalog.itemRef.ndc)
                )
        );
        return query.asList();
    }

    public Catalog getCatalogByUniqueKey(String catalogItemIdentifier, String sellerId, String packageUnit, String buyerId) {
        Query<Catalog> query = getQuery();
        query.criteria(CATALOG_ITEM_IDENTIFIER).equal(catalogItemIdentifier);
        query.criteria(BUYER_REF_ID).equal(buyerId);
        if (!StringUtil.isEmptyOrNull(packageUnit)) {
            query.criteria("itemPackaging.packageUnit").equal(packageUnit);
        }
        if (!StringUtil.isEmptyOrNull(sellerId)) {
            query.criteria("sellerRef.id").equal(sellerId);
        }
        return query.get();
    }

    public List<Catalog> getPreferredSourcesByEnterpriseProductIdentifier(String buyerId, String enterpriseProductIdentifier, boolean preferredSource) {
        Query<Catalog> query = getQuery();
        query.criteria("itemRef.enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        query.criteria("isPreferredSource").equal(preferredSource);
        query.criteria(BUYER_REF_ID).equal(buyerId);
        return query.asList();
    }

    public List<Catalog> getRecordsByCatalogItemIdentifier(String buyerId, String itemIdentifier) {
        Query<Catalog> query = getQuery();
        query.criteria(CATALOG_ITEM_IDENTIFIER).equal(itemIdentifier);
        query.criteria("buyerRef.currentNodeRef.id").equal(buyerId);
        return query.asList();
    }

    public List<Catalog> getRecordsByCustomerItemIdentifierOrDescription(String buyerId, String searchText) {
        Query<Catalog> query = getQuery();
        query.criteria("buyerRef.currentNodeRef.id").equal(buyerId);

        searchText = searchText.trim();

        Pattern pattern = Pattern.compile(searchText, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
        query.or(
                query.criteria(CATALOG_ITEM_IDENTIFIER).regexMatchIgnoreCase(pattern.pattern()),
                query.criteria("itemRef.shortItemDescription").regexMatchIgnoreCase(pattern.pattern())
        );
        return query.asList();
    }

    public List<Catalog> getAncestryRecordsByCustomerItemIdentifierOrDescription(String buyerId, String searchText) {
        Query<Catalog> query = getQuery();
        query.criteria("buyerRef.currentNodeRef.ancestry").contains(buyerId);

        searchText = searchText.trim();

        Pattern pattern = Pattern.compile(searchText, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
        query.or(
                query.criteria(CATALOG_ITEM_IDENTIFIER).regexMatchIgnoreCase(pattern.pattern()),
                query.criteria("itemRef.shortItemDescription").regexMatchIgnoreCase(pattern.pattern())
        );
        return query.asList();
    }

    public List<Catalog> getDefaultRecordsByEnterpriseProductIdentifier(String buyerId, String enterpriseProductIdentifier) {
        Query<Catalog> query = getQuery();
        query.filter(BUYER_REF_ID, buyerId);
        query.filter("itemRef.enterpriseProductIdentifier", enterpriseProductIdentifier);
        query.filter("isPreferredSource", true);
        return query.asList();
    }

    public Catalog findByIdAndUpdate(Catalog updatedItem, List<Field> changedFields) throws IllegalAccessException {
        Query<Catalog> query = getQuery();
        query.field("_id").equal(new ObjectId(updatedItem.getId()));

        UpdateOperations<Catalog> updateOperations = getDatabaseOperation();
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
            isEmptyList = (l == null) || (l.isEmpty());
        }
        return isEmptyList;
    }

    public List<Document> getCatalogSearchResultsForAssemblage(List<String> catalogIds) {
        String temp = catalogIds.toString();
        temp = temp.replace("[", "[ObjectId(\"").replace(", ", "\"), ObjectId(\"").replace("]", "\")]");
        Document match = Document.parse("{ $match:{'_id':{\"$in\": " + temp + " }}}");
        return aggregate(List.of(match)).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public List<Catalog> getMedicalEquipmentRepairParts(String managedByNodeId) {
        List<String> repairPartCommodityClassNames = List.of("Repair Part Medical", "Repair Part-Medical");

        Query<Catalog> query = getQuery();
        query.field(MANAGED_BY_ID).equal(managedByNodeId);
        query.field("commodityCodeRef.commodityClassName").in(repairPartCommodityClassNames);

        return query.asList();
    }

    public void deleteBuyerRef(BuyerRef buyerRef) {
        deleteRefs("buyerRef", buyerRef);
    }

    public void updateBuyerRef(BuyerRef buyerRef) {
        updateRefs("buyerRef", buyerRef);
    }

    public void deleteCommodityCodeRef(CommodityCodeRef commodityCodeRef) {
        deleteRefs("commodityCodeRef", commodityCodeRef);
    }

    public void updateCommodityCodeRef(CommodityCodeRef commodityCodeRef) {
        updateRefs("commodityCodeRef", commodityCodeRef);
    }

    public void deleteItemRef(ItemRef itemRef) {
        deleteRefs(ITEM_REF, itemRef);
    }

    public void updateItemRef(ItemRef itemRef) {
        updateRefs(ITEM_REF, itemRef);
    }

    public void deleteSellerRef(SellerRef sellerRef) {
        deleteRefs("sellerRef", sellerRef);
    }

    public void updateSellerRef(SellerRef sellerRef) {
        updateRefs("sellerRef", sellerRef);
    }

    public List<Catalog> getCatalogCommodityResults(String searchText, String siteId) {
        Query<Catalog> query = getQuery();
        query.criteria(UNSPSC_COMMODITY).equalIgnoreCase(searchText);
        query.criteria(SITE_ORG).equalIgnoreCase(siteId);
        return query.asList();
    }

    public List<Catalog> getCatalogProductGroupResults(String searchText, String siteId) {
        Query<Catalog> query = getQuery();
        query.criteria(PRODUCT_GROUP).equalIgnoreCase(searchText);
        query.criteria(SITE_ORG).equalIgnoreCase(siteId);
        return query.asList();
    }

    public List<Catalog> getCatalogProductSubstituteGroupResults(String searchText, String siteId) {
        Query<Catalog> query = getQuery();
        query.criteria(PRODUCT_SUBSTITUTE_GROUP).equalIgnoreCase(searchText);
        query.criteria(SITE_ORG).equalIgnoreCase(siteId);
        return query.asList();
    }

    public List<Catalog> findCatalogByCriteria(ItemSearchCriteria searchInput) {
        Query<Catalog> query = this.getQuery();
        if (!StringUtil.isEmptyOrNull(searchInput.manufacturerCatalogNumber)) {
            // Search should be case-insensitive and ignore spaces or special characters
            String parsedCatalogNumber = searchInput.manufacturerCatalogNumber.replaceAll("[^a-zA-Z0-9]", "");
            query.criteria("itemRef.manufacturerCatalogNumber").regexMatchIgnoreCase(Pattern.compile("^" + Pattern.quote(parsedCatalogNumber)).pattern());
            if (!StringUtil.isEmptyOrNull(searchInput.manufacturerName)) {
                Pattern pattern = Pattern.compile(searchInput.manufacturerName, Pattern.CASE_INSENSITIVE | Pattern.LITERAL);
                query.criteria("itemRef.manufacturer").regexMatchIgnoreCase(pattern.pattern());
            }
        }
        if (!StringUtil.isEmptyOrNull(searchInput.ndc)) {
            query.criteria("itemRef.ndc").startsWithIgnoreCase(searchInput.ndc);
        }
        query.criteria(MANAGED_BY_ID).in(searchInput.managedByNodeIds);
        return query.asList();
    }

    public Long updateCatalogItemIdentifier(String managedById, Catalog initialItem, Catalog updatedItem) {
        Query<Catalog> query = getQuery();
        query.field(MANAGED_BY_ID).equal(managedById);
        query.field(CATALOG_ITEM_IDENTIFIER).equal(initialItem.catalogItemIdentifier);
        UpdateOperations<Catalog> op = getDatabaseOperation();
        op.set(CATALOG_ITEM_IDENTIFIER, updatedItem.catalogItemIdentifier);
        op.set(ADDITIONAL_CATALOG_ITEM_IDENTIFIER, updatedItem.additionalCatalogItemIdentifiers);
        op.set(COMMODITY_CODE_REF, updatedItem.commodityCodeRef);
        return this.updateMany(query.getFilter(), op);
    }

    public List<Catalog> getCatalogRecordsByCatalogItemIdentifier(String catalogItemIdentifier, String currentNodeId) {
        Query<Catalog> query = getQuery();
        query.field(CATALOG_ITEM_IDENTIFIER).equal(catalogItemIdentifier);
        query.criteria(BUYER_REF_CURRENT_NODE_REF_ID).equal(currentNodeId);
        return query.asList();
    }

    public List<Catalog> getSupplierCatalogRecordsByCatalogItemIdentifier(String catalogItemIdentifier,
                                                                          String sellerRefId, String currentNodeId) {
        Query<Catalog> query = getQuery();
        query.field(CATALOG_ITEM_IDENTIFIER).equal(catalogItemIdentifier);
        query.criteria(SELLER_REF_ID).equal(sellerRefId);
        query.criteria(BUYER_REF_CURRENT_NODE_REF_ID).equal(currentNodeId);
        return query.asList();
    }

    public Long updateIsPreferredSource(String catalogId, String catalogItemIdentifier,String buyerRefId) {
        Query<Catalog> query = getQuery();
        query.field(CATALOG_ITEM_IDENTIFIER).equal(catalogItemIdentifier);
        query.field(BUYER_REF_ID).equal(buyerRefId);
        query.field("isPreferredSource").equal(true);
        UpdateOperations<Catalog> op = getDatabaseOperation();
        op.set("isPreferredSource", false);
        return this.updateMany(query.getFilter(), op);

    }

    public List<Catalog> getAllRecordsWithCatalogItemIdentifier(String catalogItemIdentifier, String currentNodeId) {
        Query<Catalog> query = getQuery();
        query.field(CATALOG_ITEM_IDENTIFIER).equal(catalogItemIdentifier);
        query.criteria(BUYER_REF_CURRENT_NODE_REF_ID).equal(currentNodeId);
        return query.asList();
    }

    public Integer getCountByCustomer(String itemId) {
        Query<Catalog> query = getQuery();
        query.field(ITEM_REF_ID).equal(itemId);
        List<String> buyerList =  query.distinct(BUYER_REF_ID,query.getFilter(),String.class);
        return buyerList.size();
    }


    public Map<String, Long> getCatalogRecordCountForItemIdMap(List<String> stringList) {
        Map<String, Long> m = new TreeMap<>();

        String temp = stringList.toString();

        temp = temp.replace("[", "[\"").replace(", ", "\",\"").replace("]","\"]");

        String matchText = "{\"$match\": {" +
                "    \"itemRef.id\": {\"$in\": " + temp + "}" +
                "}} ";
        Document match1 = Document.parse(
                matchText
        );
        Document group1 = Document.parse(" {\"$group\" : {_id:{\"buyer\":\"$buyerRef\",\"CID\":\"$catalogItemIdentifier\", \"EPI\":\"$itemRef.id\"}}}");
        Document group2 = Document.parse(" {\"$group\" : {_id:\"$_id.EPI\", count:{$sum:1}}}");
        List<Document> pipeline = Arrays.asList(match1, group1, group2); // the order matters

        // Execute aggregation
        List<Document> aggregation = aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
        for (Document d: aggregation){
            m.put(d.getString("_id"), (d.getInteger("count")).longValue() );
        }
        return m;
    }

    public List<Catalog> getCatalogListByUniqueKey(String catalogItemIdentifier, String packageUnit, String buyerId, List<String> sellerIds) {
        Query<Catalog> query = getQuery();
        query.field(CATALOG_ITEM_IDENTIFIER).equal(catalogItemIdentifier);
        query.field(BUYER_REF_ID).equal(buyerId);
        if (!StringUtil.isEmptyOrNull(packageUnit)) {
            query.field("itemPackaging.packageUnit").equal(packageUnit);
        }
        query.field("sellerRef.id").in(sellerIds);
        return query.asList();
    }

    public Catalog getPreferredSourceCatalog(String catalogItemIdentifier, String buyerId) {
        Query<Catalog> query = getQuery();
        query.filter(BUYER_REF_ID, buyerId);
        query.filter(CATALOG_ITEM_IDENTIFIER, catalogItemIdentifier);
        query.filter("isPreferredSource", true);
        return query.get();
    }
}