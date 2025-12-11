package logicole.servers.product.dao;

import com.mongodb.client.model.FindOneAndReplaceOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.util.JSON;
import logicole.common.datamodels.ehr.equipment.EItemMasterSupplyItemDeltaType;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.product.Product;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.text;

@Dependent
public class OfferDao extends BaseProductDao<Offer> {

    private static final int LIMIT = 250;

    public OfferDao() {
        super(Offer.class, "offer", true);
    }

    public Offer getOffer(Document filter) {
        return findFirst(filter);
    }

    public List<Offer> getOfferList(Document filter) {
        return find(filter).limit(LIMIT).into(new ArrayList<>());
    }

    public String saveDocument(String jsonDocument) {
        Document document = Document.parse(jsonDocument);
        String id = document.getString("id");
        document.remove("id");
        if (StringUtil.isEmptyOrNull(id)) {
            id = ObjectId.get().toHexString();
        }
        Document returnDoc = findOneAndReplace(eq("_id", new ObjectId(id)), document, new FindOneAndReplaceOptions().upsert(true).returnDocument(ReturnDocument.AFTER));
        returnDoc.putIfAbsent("id", Objects.requireNonNull(returnDoc).getObjectId("_id").toHexString());
        returnDoc.remove("_id");
        return returnDoc.toJson();
    }

    public List<Offer> textSearchOffer(String siteId, String searchString) {
        return find(and(text(searchString), eq("organizationIdentifier", siteId))).limit(LIMIT).into(new ArrayList<>());
    }

    public long updateSellerIdAndName(String sellerName, String newSellerId, String newSellerName, String newSellerType) {
        Query<Offer> query = getQuery();
        query.field("sellerName").equal(sellerName);

        UpdateOperations<Offer> updateOperations = getDatabaseOperation();
        updateOperations.set("sellerIdentifier", newSellerId);
        updateOperations.set("sellerName", newSellerName);
        updateOperations.set("sellerType", newSellerType);
        return updateMany(query.getFilter(), updateOperations);
    }

    @SuppressWarnings("deprecation")
    public String aggregateSearchOffer(String searchText, String criteria, String projection, Integer limit) {
        // Build pipeline stages
        Document matchStageText = Document.parse("{ $match: { $text: { $search: \"" + searchText + "\"} } }");
        Document matchStageCriteria = Document.parse("{ $match: " + criteria + "}");
        Document sortStage = Document.parse("{ $sort: { \"score\": { $meta: \"textScore\" }, \"product.siteCount\" : -1 } }"); // Best matches first
        Document limitStage = Document.parse("{ $limit: " + limit.toString() + " }");
        if (StringUtil.isEmptyOrNull(projection)) projection = "{\"product._id\":0}";
        Document facetStage = Document.parse(
                "{ $facet: {" +
                        "\"sellerName\": [ { $sortByCount: \"$sellerName\" } ]," +
                        "\"manufacturer\": [ { $sortByCount: \"$product.manufacturer\" } ]," +
                        "\"commodityType\": [ { $sortByCount: \"$product.commodityType\" } ]," +
                        "\"productType\": [ { $sortByCount: \"$product.productType\" } ]," +
                        "\"productProperties\": [" +
                        "  { $unwind: \"$product.productProperties\" }," +
                        "  { $sortByCount: \"$product.productProperties\" } ]," +
                        "\"sizeShape\": [ { $sortByCount: \"$product.sizeShape\" } ]," +
                        "\"results\": [ { $match: {} }, " +
                        "               { $project: " + projection + " }, " +
                        "               { $addFields: { \"_score\": { $meta: \"textScore\" } } } ]" +
                        "} }");
        List<Document> pipeline = Arrays.asList(matchStageText, matchStageCriteria, sortStage, limitStage, facetStage); // the order matters

        // Execute aggregation
        List<Document> aggregation = aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());

        // Convert and return result
        return JSON.serialize(aggregation);
    }

    //EHR
    public List<Offer> findByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        Query<Offer> query = getQuery();
        query.criteria("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);

        return query.asList();
    }

    //EHR
    public List<Offer> findByEnterpriseProductIdentifier(String siteOrgId,
                                                         String customerId,
                                                         String enterpriseProductIdentifier) {
        Query<Offer> query = getQuery();
        query.criteria("organizationIdentifier").equal(siteOrgId);
        if (!StringUtil.isEmptyOrNull(customerId)) {
            query.criteria("customerIdentifier").equal(customerId);
        }
        query.criteria("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);

        return query.asList();
    }

    //EHR
    public List<Offer> findActiveEHROffersByEnterpriseProductIdentifier(String siteOrgId,
                                                                        String customerId,
                                                                        String enterpriseProductIdentifier) {
        Query<Offer> query = getQuery();
        query.criteria("organizationIdentifier").equal(siteOrgId);
        if (!StringUtil.isEmptyOrNull(customerId)) {
            query.criteria("customerIdentifier").equal(customerId);
        }
        query.criteria("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        query.field("isEhrCatalogItem").equal(true);
        query.field("isActive").equal(true);
        return query.asList();
    }

    //EHR
    public List<Offer> findByEnterpriseItemIdentifier(String siteOrgId,
                                                      String customerId,
                                                      String enterpriseItemIdentifier) {
        String itemId = enterpriseItemIdentifier;

        if (!StringUtil.safeToUppercase(enterpriseItemIdentifier).startsWith(StringUtil.safeToUppercase(siteOrgId))) {
            itemId = siteOrgId + itemId;
        }

        Query<Offer> query = getQuery();
        query.criteria("organizationIdentifier").equal(siteOrgId);
        query.criteria("customerIdentifier").equal(customerId);
        query.criteria("enterpriseItemIdentifier").equal(itemId);

        return query.asList();
    }

    //EHR
    public List<Offer> findBySiteItemIdentifier(String siteOrgId,
                                                String customerId,
                                                String siteItemIdentifier) {
        Query<Offer> query = getQuery();
        query.criteria("organizationIdentifier").equal(siteOrgId);
        query.criteria("customerIdentifier").equal(customerId);
        query.criteria("siteItemIdentifier").equal(siteItemIdentifier);

        return query.asList();
    }


    //EHR
    public List<Offer> findActiveEHROffersBySiteItemIdentifier(String siteOrgId,
                                                               String customerId,
                                                               String siteItemIdentifier) {
        Query<Offer> query = getQuery();
        query.criteria("organizationIdentifier").equal(siteOrgId);
        if (!StringUtil.isEmptyOrNull(customerId)) {
            query.criteria("customerIdentifier").equal(customerId);
        }
        query.criteria("siteItemIdentifier").equal(siteItemIdentifier);
        query.field("isEhrCatalogItem").equal(true);
        query.field("isActive").equal(true);
        return query.asList();
    }

        public List<Offer> getEhrEnabledOfferByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        Query<Offer> query = getQuery();

        query.criteria("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        query.field("isEhrCatalogItem").equal(true);

        return query.asList();
    }

    public List<Offer> findByNDC(String siteOrgId, String ndc) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(siteOrgId);
        query.field("product.ndc").equal(ndc);

        return query.asList();
    }

    public List<Offer> findByManufacturerNameAndCatalogNumber(String siteOrgId, String manufacturerNm, String manufCatNum) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(siteOrgId);
        query.field("product.manufacturer").equal(manufacturerNm);
        query.field("product.manufacturerCatalogNumber").equal(manufCatNum);

        return query.asList();
    }

    public List<Offer> findByManufacturerCatalogNumber(String siteOrgId, String manufCatNum) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(siteOrgId);
        query.field("product.manufacturerCatalogNumber").equal(manufCatNum);

        return query.asList();
    }

    public List<Offer> findByMMCId(String siteOrgId, Integer mmcId) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(siteOrgId);
        query.field("product.mmcProductIdentifier").equal(mmcId);

        return query.asList();
    }

    public List<Offer> findBySiteItemId(String siteOrgId, String siteItemId) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(siteOrgId);
        query.field("siteItemIdentifier").equal(siteItemId);

        return query.asList();
    }


    public List<Offer> findByProductSeqId(String siteOrgId, Integer productSeqId) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(siteOrgId);
        query.field("product.mmcProductIdentifier").equal(productSeqId);

        return query.asList();
    }

    public List<Offer> findBySiteCustomer(String siteId, String customerId) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(siteId);
        query.field("customerIdentifier").equal(customerId);
        return query.asList();
    }

    public List<Offer> findEhrBySiteCustomer(String siteId, String customerId, Date sinceDate) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(siteId);
        query.field("customerIdentifier").equal(customerId);
        if (sinceDate == null) {
            query.field("isEhrCatalogItem").equal(true);
        } else {
            query.or(
                    query.and(query.field("isEhrCatalogItem").equal(true),
                            query.criteria("ehrModifiedDate").greaterThan(sinceDate)),
                    query.criteria("ehrDeletedDate").greaterThan(sinceDate)
            );
        }
        return query.asList();
    }

    public List<Offer> findByEHRSearchCriteria(EhrSearchCriteria ehrSearchCriteria) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(ehrSearchCriteria.siteOrgId);
        query.field("customerIdentifier").equal(ehrSearchCriteria.customerOrgId);

        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.description)) {
            getFormattedQuery(query, "product.longItemDescription", ehrSearchCriteria.description);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.enterpriseProductIdentifier)) {
            getFormattedQuery(query, "enterpriseProductIdentifier", ehrSearchCriteria.enterpriseProductIdentifier);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.manufacturer)) {
            getFormattedQuery(query, "product.manufacturer", ehrSearchCriteria.manufacturer);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.manufacturerCatalogNumber)) {
            getFormattedQuery(query, "product.manufacturerCatalogNumber", ehrSearchCriteria.manufacturerCatalogNumber);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.packageUnit)) {
            getFormattedQuery(query, "packageUnit", ehrSearchCriteria.packageUnit);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.sellerName)) {
            getFormattedQuery(query, "sellerName", ehrSearchCriteria.sellerName);
        }
        if (!StringUtil.isEmptyOrNull(ehrSearchCriteria.itemId)) {
            getFormattedQuery(query, "siteItemIdentifier", ehrSearchCriteria.itemId);
        }
        if (ehrSearchCriteria.unspscCode != null) {
            query.field("product.unspscCode").equal(ehrSearchCriteria.unspscCode);
        }

        if (ehrSearchCriteria.isEhrEnabled != null) {
            query.field("isEhrCatalogItem").equal(ehrSearchCriteria.isEhrEnabled);
        }

        query.limit(LIMIT);

        return query.asList();
    }

    private String getFormattedSearchString(String searchString) {
        return StringUtil.escapeRegExSpecialCharacters(searchString.trim());
    }

    private void getFormattedQuery(Query<Offer> query, String field, String searchString) {
        String searchStringFormatted = getFormattedSearchString(searchString);
        String searchStringNoDashes = searchStringFormatted.replaceAll("-", "");
        query.or(
          query.field(field).regexMatchIgnoreCase(searchString),
          query.field(field).regexMatchIgnoreCase(searchStringNoDashes)
        );
    }

    public int validateEhrOffer(Offer offer,  Date ehrLastItemSyncDate) {
        Query<Offer> query = getQuery();
        if (offer.getId() != null) {
            query.field("_id").notEqual(new ObjectId(offer.getId()));
        }
        query.field("organizationIdentifier").equal(offer.organizationIdentifier);
        query.field("customerIdentifier").equal(offer.customerIdentifier);
        query.field("enterpriseProductIdentifier").regexMatchIgnoreCase(getFormattedSearchString(offer.enterpriseProductIdentifier));
        query.field("isEhrCatalogItem").equal(true);
        UpdateOperations<Offer> ops = getDatabaseOperation();
        ops.set("isEhrCatalogItem", false);
        ops.set("ehrAddedDate", null);
        ops.set("ehrDeletedDate", null);
        ops.set("ehrModifiedDate", null);

        return update(query, ops);

    }

    public int disableAddedIsEHRCatalogItemAfterLastSyncDate(Offer offer, Date ehrLastItemSyncDate) {

        Query<Offer> query = getQuery();
        if (offer.getId() != null) {
            query.field("_id").notEqual(new ObjectId(offer.getId()));
        }
        query.field("organizationIdentifier").equal(offer.organizationIdentifier);
        query.field("customerIdentifier").equal(offer.customerIdentifier);
        query.field("enterpriseProductIdentifier").regexMatchIgnoreCase(getFormattedSearchString(offer.enterpriseProductIdentifier));
        query.field("ehrAddedDate").greaterThan(ehrLastItemSyncDate);

        UpdateOperations<Offer> ops = getDatabaseOperation();
        ops.set("isEhrCatalogItem", false);
        ops.set("ehrAddedDate", null);
        ops.set("ehrDeletedDate", null);
        ops.set("ehrModifiedDate", null);

        return update(query, ops);

    }

    public int disableDeletedIsEHRCatalogItemAfterLastSyncDate(Offer offer, Date ehrLastItemSyncDate) {

        Query<Offer> query = getQuery();
        if (offer.getId() != null) {
            query.field("_id").notEqual(new ObjectId(offer.getId()));
        }
        query.field("organizationIdentifier").equal(offer.organizationIdentifier);
        query.field("customerIdentifier").equal(offer.customerIdentifier);
        query.field("enterpriseProductIdentifier").regexMatchIgnoreCase(getFormattedSearchString(offer.enterpriseProductIdentifier));
        query.field("ehrDeletedDate").greaterThan(ehrLastItemSyncDate);

        UpdateOperations<Offer> ops = getDatabaseOperation();
        ops.set("isEhrCatalogItem", false);
        ops.set("ehrAddedDate", null);
        ops.set("ehrDeletedDate", null);
        ops.set("ehrModifiedDate", null);

        return update(query, ops);

    }

    public int removeEhrEnabled(String organizationIdentifier, String customerIdentifier, String enterpriseProductIdentifier, Date ehrLastItemSyncDate) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(organizationIdentifier);
        query.field("customerIdentifier").equal(customerIdentifier);
        query.field("enterpriseProductIdentifier").regexMatchIgnoreCase(getFormattedSearchString(enterpriseProductIdentifier));
        query.or(
                query.field("isEhrCatalogItem").equal(true),
                query.field("ehrDeletedDate").greaterThan(ehrLastItemSyncDate)
        );
        UpdateOperations<Offer> ops = getDatabaseOperation();
        ops.set("isEhrCatalogItem", false);
        ops.set("ehrAddedDate", null);
        ops.set("ehrDeletedDate", null);
        ops.set("ehrModifiedDate", null);

        return update(query, ops);
    }


    public int disableIsEHRCatalogItemAfterLastSyncDate(String organizationIdentifier, String customerIdentifier, String enterpriseProductIdentifier, Date ehrLastItemSyncDate) {
        Query<Offer> query = getQuery();
        query.field("organizationIdentifier").equal(organizationIdentifier);
        query.field("customerIdentifier").equal(customerIdentifier);
        query.field("enterpriseProductIdentifier").regexMatchIgnoreCase(getFormattedSearchString(enterpriseProductIdentifier));
        query.field("isEhrCatalogItem").equal(true);
        query.field("ehrAddedDate").greaterThan(ehrLastItemSyncDate);

        UpdateOperations<Offer> ops = getDatabaseOperation();
        ops.set("isEhrCatalogItem", false);
        ops.set("ehrAddedDate", null);
        ops.set("ehrDeletedDate", null);
        ops.set("ehrModifiedDate", null);

        return update(query, ops);
    }


    //EHR
    public List<Document> getRecordCountByEnterpriseProductIdentifiersEHREnabled(List<String> enterpriseProductIdentifiers) {

    String temp = enterpriseProductIdentifiers.toString();

    temp = temp.replace("[", "[\"").replace(", ", "\",\"").replace("]","\"]");

        Document match1 = Document.parse(
                "{\"$match\": {" +
                        "    \"enterpriseProductIdentifier\": {\"$in\": " + temp + "}," +
                        "    \"isEhrCatalogItem\": true" +
                        "}}"
        );

        Document group = Document.parse(
                "{$group : {" +
                        "\"_id\" : \"$customerIdentifier\", " +
                        "\"count\": {\"$sum\" : 1}" +
                        "}} "
        );

        Document sort = Document.parse(
                "{\"$sort\": {\n" +
                        "\"count\" : -1 " +
                        "}}"
        );

        Document limit = Document.parse(
                "{\"$limit\": 1}"
        );

        List<Document> pipeline = Arrays.asList(match1, group, sort, limit); // the order matters

        // Execute aggregation
        List<Document> aggregation = aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());

        return aggregation;
    }
    //EHR
    public Long getRecordCountByEnterpriseProductIdentifierEHREnabled(String enterpriseProductIdentifiers) {
        Query<Offer> query = getQuery();
        query.criteria("enterpriseProductIdentifier").equal(enterpriseProductIdentifiers);
        query.criteria("isEhrCatalogItem").equal(true);
        return query.count();
    }

    public void updateOfferProduct(String enterpriseProductId, Product product) {
        Query<Offer> query = getQuery();
        query.field("enterpriseProductIdentifier").equal(enterpriseProductId);

        UpdateOperations<Offer> op = getDatabaseOperation();
        op.set("product", product);

        this.update(query, op);
    }

    public void updateEPI(String epi, String updatedEpi, Boolean isEhrCatalogItem) {
        // Update Previous EPI
        Query<Offer> query = getQuery();
        query.field("enterpriseProductIdentifier").equal(epi);
        query.or(
                query.field("previousEnterpriseProductIdentifier").equal(""),
                query.field("previousEnterpriseProductIdentifier").doesNotExist()
        );

        UpdateOperations<Offer> op = getDatabaseOperation();
        op.set("previousEnterpriseProductIdentifier", epi);
        this.update(query, op);

        // Update EPI
        query = getQuery();

        query.field("enterpriseProductIdentifier").equal(epi);
        if (isEhrCatalogItem) {
            query.field("isEhrCatalogItem").equal(true);
        } else {
            query.field("isEhrCatalogItem").notEqual(true);
        }

        op = getDatabaseOperation();
        op.set("enterpriseProductIdentifier", updatedEpi);

        if (isEhrCatalogItem) {
            op.set("ehrModifiedDate", new Date());
        }


        this.update(query, op);
    }

    public int updateWhereEhrFieldChanges(Product product, String enterpriseProductId) {
        Query<Offer> query = getQuery();
        query.field("enterpriseProductIdentifier").equal(enterpriseProductId);
        query.field("isEhrCatalogItem").equal(true);
        query.or(
                query.criteria("product.longItemDescription").notEqual(product.longItemDescription),
                query.criteria("product.shortItemDescription").notEqual(product.shortItemDescription),
                query.criteria("product.manufacturer").notEqual(product.manufacturer),
                query.criteria("product.manufacturerCatalogNumber").notEqual(product.manufacturerCatalogNumber),
                query.criteria("product.implant").notEqual(product.implant),
                query.criteria("product.latexCode").notEqual(product.latexCode),
                query.criteria(" product.hcpcsCode").notEqual(product.hcpcsCode),
                query.criteria("product.unspscCode").notEqual(product.unspscCode),
                query.criteria("product.packaging").notEqual(product.packaging)
        );

        UpdateOperations<Offer> op = getDatabaseOperation();
        op.set("ehrModifiedDate", new Date());
        return this.update(query, op);
    }

    public List<Document> getEpiDuplicates(String epi) {

        Document match1 = Document.parse(
                "{\"$match\": {" +
                        "    \"enterpriseProductIdentifier\": {\"$eq\": \"" + epi + "\"}" +
                        "}}"
        );

        Document group = Document.parse(
                "{$group : {" +
                        "\"_id\" : {" +
                        "\"epi\": \"$enterpriseProductIdentifier\", " +
                        "\"orgId\": \"$organizationIdentifier\", " +
                        "\"custId\": \"$customerIdentifier\", " +
                        "\"packageUnit\" : \"$packageUnit\", " +
                        "\"packageQuantity\" : \"$packageQuantity\", " +
                        "\"sellerType\" : \"$sellerType\" " +
                        "}, " +
                        "\"docCount\" : {\"$sum\" : 1} " +
                        "}} "
        );


        Document match2 = Document.parse(
                "{\"$match\": {\n" +
                        "\"docCount\" : {\"$gt\": 1} " +
                        "}}"
        );


        List<Document> pipeline = Arrays.asList(match1, group, match2); // the order matters

        // Execute aggregation
        List<Document> aggregation = aggregate(pipeline).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
        return aggregation;
    }

    public List<Offer> getOffersByNaturalKey(String epi, String custId, String orgId, String packageQuantity,
                                             String packageUnit, String sellerType) {
        Query<Offer> query = getQuery();
        query.field("enterpriseProductIdentifier").equal(epi);
        query.field("customerIdentifier").equal(custId);
        query.field("organizationIdentifier").equal(orgId);
        query.field("packageQuantity").equal(packageQuantity);
        query.field("packageUnit").equal(packageUnit);
        query.field("sellerType").equal(sellerType);

        return query.asList();

    }

    public EItemMasterSupplyItemDeltaType getProductEHRDeltaType(Date sinceDate, String enterpriseProductIdentifier) {
        Query<Offer> query = getQuery();
        query.field("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        query.field("isEhrCatalogItem").equal(true);
        query.criteria("ehrModifiedDate").lessThan(sinceDate);
        if (query.count() > 0 ){
            return EItemMasterSupplyItemDeltaType.UPDATE;
        }

        Query<Offer> queryAdd = getQuery();
        queryAdd.field("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        queryAdd.field("isEhrCatalogItem").equal(true);
        queryAdd.criteria("ehrAddedDate").greaterThanOrEq(sinceDate);
        if (queryAdd.count() > 0 ){
            return EItemMasterSupplyItemDeltaType.ADD;
        }

        Query<Offer> queryDelete = getQuery();
        queryDelete.field("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        queryDelete.field("isEhrCatalogItem").equal(false);
        queryDelete.criteria("ehrDeletedDate").greaterThanOrEq(sinceDate);
        if (queryDelete.count() > 0 ){
            return EItemMasterSupplyItemDeltaType.DELETE;
        }

        return EItemMasterSupplyItemDeltaType.UPDATE;
    }

}