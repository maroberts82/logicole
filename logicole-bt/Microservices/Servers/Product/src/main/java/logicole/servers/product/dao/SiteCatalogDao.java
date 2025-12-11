package logicole.servers.product.dao;

import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoCursor;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.product.ItemId;
import logicole.common.datamodels.product.Offer;
import logicole.common.datamodels.product.ProductSeqIdInfo;
import logicole.common.datamodels.product.SiteCatalogRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Dependent
public class SiteCatalogDao extends BaseProductDao<SiteCatalogRecord> {

    private static final String ALL = "ALL";
    private static final int LIMIT = 250;

    public SiteCatalogDao() {
        super(SiteCatalogRecord.class, "siteCatalog");
    }

    public List<SiteCatalogRecord> getByProductSeqId(String siteId, Integer productSeqId) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("productSeqId").equal(productSeqId);
        if (!ALL.equalsIgnoreCase(siteId)) {
            query.field("siteDodaac").equal(siteId);
        }
        return query.asList();
    }

    public List<SiteCatalogRecord> getByEnterpriseProductId(String siteId, String enterpriseProductIdentifier) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);

        if (!ALL.equalsIgnoreCase(siteId)) {
            query.field("siteDodaac").equal(siteId);
        }
        return query.asList();
    }

    public Integer getSiteCountByEnterpriseProductId(String siteId, String enterpriseProductIdentifier) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        query.field("deleteInd").notEqual("Y");

        if (!ALL.equalsIgnoreCase(siteId)) {
            query.field("siteDodaac").equal(siteId);
        }
        return Math.toIntExact(query.count());
    }

    public SiteCatalogRecord getByEnterpriseItemId(String enterpriseItemIdentifier) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("enterpriseItemIdentifier").equal(enterpriseItemIdentifier);

        return query.findFirst();
    }

    public SiteCatalogRecord getByItemId(String siteId, String itemId) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("itemId").equal(itemId);

        return query.findFirst();
    }

    public List<SiteCatalogRecord> getBySite(String siteId) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        return query.asList();
    }

    public List<SiteCatalogRecord> getBySite(String siteId, String commType) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("commType").equal(commType);
        return query.asList();
    }

    public List<SiteCatalogRecord> getByBarcode(String siteId, String barcode) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("sources.packaging.barcodes").equal(barcode);
        return query.asList();
    }

    public List<SiteCatalogRecord> getByCustomer(String siteId, String customerId) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("customerCatalogs.orgId").equal(customerId);
        return query.asList();
    }

    public List<SiteCatalogRecord> getByCustomer(String siteId, String customerId, String commType) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("customerCatalogs.orgId").equal(customerId);
        query.field("commType").equal(commType);
        return query.asList();
    }

    public List<SiteCatalogRecord> getBySupplier(String siteId, String supplierNm) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("sources.supplierNm").equal(supplierNm);
        return query.asList();
    }

    public List<SiteCatalogRecord> getBySupplier(String siteId, String supplierNm, String commType) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("sources.supplierNm").equal(supplierNm);
        query.field("commType").equal(commType);
        return query.asList();
    }

    public List<SiteCatalogRecord> getEquipmentByPartialMatch(String siteId, String searchString) {
        Query<SiteCatalogRecord> query = getQuery();
        int recordLimit = 500;

        searchString = StringUtil.escapeRegExSpecialCharacters(searchString.trim());
        Pattern contains = Pattern.compile(searchString, Pattern.CASE_INSENSITIVE);

        query.field("siteDodaac").equal(siteId);
        query.field("commType").equal("Q");
        query.or(
                query.field("itemId").regexMatchIgnoreCase(contains.pattern()),
                query.field("shortItemDesc").regexMatchIgnoreCase(contains.pattern()),
                query.field("manufacturerNm").regexMatchIgnoreCase(contains.pattern()),
                query.field("manufCatNum").regexMatchIgnoreCase(contains.pattern()),
                query.field("deviceCd").regexMatchIgnoreCase(contains.pattern()),
                query.field("deviceText").regexMatchIgnoreCase(contains.pattern())
        );
        query.limit(recordLimit);
        return query.asList();
    }

    public List<SiteCatalogRecord> getEquipmentByItemId(String siteId, String partialItemId) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("itemId").regexMatch("^" + partialItemId);
        query.field("commType").equal("Q");
        return query.asList();
    }

    public List<ItemId> getEquipmentItemIds(String siteId, String partialItemId) {
        Query<ItemId> query = getQueryForType();
        query.field("siteDodaac").equal(siteId);
        query.field("itemId").regexMatch("^" + partialItemId);
        query.field("commType").equal("Q");
        query.order(Sort.ascending("itemId"));
        query.project("_id", true);
        query.project("itemId", true);
        return query.asList(ItemId.class);
    }

    public List<SiteCatalogRecord> searchEquipment(String siteId, String itemId, String shortItemDesc, String longItemDesc, String manufacturerNm, String manufCatNum, String deviceText) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("commType").equal( "Q");

        if (itemId != null) {
            query.field("itemId").regexMatch("^" + itemId);
        }
        if (shortItemDesc != null) {
            query.field("shortItemDesc").regexMatch(shortItemDesc);
        }
        if (longItemDesc != null) {
            query.field("longItemDesc").regexMatch(longItemDesc);
        }
        if (manufacturerNm != null) {
            query.field("manufacturerNm").regexMatch("^" + manufacturerNm);
        }
        if (manufCatNum != null) {
            query.field("manufCatNum").regexMatch(manufCatNum);
        }
        if (deviceText != null) {
            query.field("deviceText").regexMatch(deviceText);
        }

        query.order(Sort.ascending("itemId"));
        return query.asList();

    }

    public List<SiteCatalogRecord> textSearch(String siteId, String searchString) {
        Query<SiteCatalogRecord> query = getQuery();

        if (!ALL.equalsIgnoreCase(siteId)) {
            query.field("siteDodaac").equal(siteId);
        }

        query.textSearch(searchString);
        query.limit(LIMIT);
        return query.asList();
    }

    public List<SiteCatalogRecord> textSearchCommType(String siteId, String commType, String searchString) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteId);
        query.field("commType").equal(commType);
        query.textSearch(searchString);
        query.limit(LIMIT);
        return query.asList();
    }

    public List<Integer> getProductSeqIdList() {
        Query<Integer> query = getQueryForType();
        List<Integer> list = query.distinctWhereExists("productSeqId", Integer.class);
        Collections.sort(list);
        return list;
    }

    public List<String> getNdcList() {
        Query<String> query = getQueryForType();
        return query.distinctWhereExists("ndc", String.class);
    }

    public Integer updateEnterpriseProductIdentifier(String enterpriseItemIdentifier, String enterpriseProductIdentifier) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("enterpriseItemIdentifier").equal(enterpriseItemIdentifier);
        UpdateOperations<SiteCatalogRecord> op = getDatabaseOperation();

        if (StringUtil.isEmptyOrNull(enterpriseProductIdentifier)) {
            op.unset("enterpriseProductIdentifier");
        } else {
            op.set("enterpriseProductIdentifier", enterpriseProductIdentifier);
        }
        int modifiedCount = this.update(query, op);
        this.logger.debug("enterpriseProductIdentifier for " + enterpriseItemIdentifier + " changed to " + enterpriseProductIdentifier);
        return modifiedCount;
    }

    public Integer updateMmcProductIdentifier(String enterpriseItemIdentifier, Integer mmcProductIdentifier) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("enterpriseItemIdentifier").equal(enterpriseItemIdentifier);
        UpdateOperations<SiteCatalogRecord> op = getDatabaseOperation();

        if (mmcProductIdentifier == null) {
            op.unset("productSeqId");
        } else {
            op.set("productSeqId", mmcProductIdentifier);
        }
        int modifiedCount = this.update(query, op);
        this.logger.debug("productSeqId for " + enterpriseItemIdentifier + " changed to " + mmcProductIdentifier);
        return modifiedCount;
    }

    public Integer updateProductSeqId(Integer oldProductSeqId, Integer newProductSeqId) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("productSeqId").equal(oldProductSeqId);
        UpdateOperations<SiteCatalogRecord> op = getDatabaseOperation();

        if (newProductSeqId == null) {
            op.unset("productSeqId");
        } else {
            op.set("productSeqId", newProductSeqId);
        }
        int modifiedCount = this.update(query, op);
        this.logger.debug("productSeqId for " + oldProductSeqId + " changed to " + newProductSeqId);
        return modifiedCount;
    }

    public Integer updateEnterpriseProductId(String oldEnterpriseProductIdentifier, String newEnterpriseProductIdentifier) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("enterpriseProductIdentifier").equal(oldEnterpriseProductIdentifier);

        UpdateOperations<SiteCatalogRecord> op = getDatabaseOperation();
        op.set("enterpriseProductIdentifier", newEnterpriseProductIdentifier);

        Long updated = this.updateMany(query.getFilter(), op);
        return updated.intValue();
    }

    public Integer updateEpiFromMmcId(Integer mmcProductIdentifier, String oldEnterpriseProductIdentifier, String newEnterpriseProductIdentifier) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("productSeqId").equal(mmcProductIdentifier);
        query.field("enterpriseProductIdentifier").equal(oldEnterpriseProductIdentifier);

        UpdateOperations<SiteCatalogRecord> op = getDatabaseOperation();
        op.set("enterpriseProductIdentifier", newEnterpriseProductIdentifier);

        Long updated = this.updateMany(query.getFilter(), op);
        return updated.intValue();
    }

    public Integer updateSiteCatalogRecordFromABi(String currentEnterpriseProductIdentifier, 
                                                  String updatedEnterpriseProductIdentifier) {
        int modifiedCount = 0;
        if (updatedEnterpriseProductIdentifier != null) {
            Query<SiteCatalogRecord> query = getQuery();
            query.field("enterpriseProductIdentifier").equal(currentEnterpriseProductIdentifier);
            UpdateOperations<SiteCatalogRecord> op = getDatabaseOperation();
            if (!updatedEnterpriseProductIdentifier.equals(currentEnterpriseProductIdentifier)) {
                op.set("enterpriseProductIdentifier", updatedEnterpriseProductIdentifier);
                Long updated = this.updateMany(query.getFilter(), op);
                modifiedCount = updated.intValue();
            }
        }

        return modifiedCount;
    }

    public List<ProductSeqIdInfo> getMedicalSupplyProductSeqIdInfo() {
        this.logger.debug("getGhxProductSeqIdInfo: Starting Aggregation...");
        int recordLimit = 150000;

        AggregateIterable<Document> aggregation = getMedicalSupplyProdSeqInfoAggregation(recordLimit);
        MongoCursor<Document> rows = aggregation.iterator();
        this.logger.debug("getGhxProductSeqIdInfo: Aggregation complete.  Building GhxProductSeqIdInfo ArrayList...");

        List<ProductSeqIdInfo> prodSeqIdList = new ArrayList<>();
        int rowsProcessed = 0;
        while (rows.hasNext()) {
            try {
                Document row = rows.next();
                ProductSeqIdInfo info = new ProductSeqIdInfo();
                Integer prodSeqId = propertyToInteger(row, "_id");
                Double orderCost = propertyToMonetaryValue(row);
                Integer orderCount = propertyToInteger(row, "orderCount");

                List<Document> dodaacList = row.get("dodaacList", ArrayList.class);
                Integer siteCount = dodaacList.toArray().length;

                info.productSeqId = prodSeqId;
                info.orderCost = orderCost;
                info.siteCount = siteCount;
                info.orderCount = orderCount;
                prodSeqIdList.add(info);
                rowsProcessed++;
            } catch (Exception ex) {
                this.logger.error("Got an exception: " + ex.getMessage());
            }
        }
        this.logger.debug("getGhxProductSeqIdInfo: Processed " + rowsProcessed + " records.");
        prodSeqIdList.sort(Comparator.comparing(o -> o.productSeqId));
        return prodSeqIdList;
    }

    private AggregateIterable<Document> getMedicalSupplyProdSeqInfoAggregation(int recordLimit) {
        Document filterDocument = Document.parse(
                "{ \n"
                        + "    $match: { \n"
                        + "        $and : [\n"
                        + "            { \"productSeqId\": { $ne : null }},\n"
                        + "            { \"commodityClsNm\": { $in : [ \"SUPPLY-EXPENDABLE MEDICAL\", \"SUPPLY-DURABLE MEDICAL\" ] } },\n"
                        + "            { \"manufCatNum\" : { $ne : null }},\n"
                        + "            { \n"
                        + "                $or : [\n"
                        + "                    { \"orderCount\" : { $gt : 0 }},\n"
                        + "                    { \"pocsItemInd\" : { $eq : 'Y' }}\n"
                        + "                ]\n"
                        + "            }\n"
                        + "        ]\n"
                        + "    }\n"
                        + "}\n");
        //    { $group: { _id: "$productSeqId", orderCost: { $sum: "$orderCost" }, dodaacList: { $addToSet: "$siteDodaac" } } },
        Document groupDocument = Document.parse(
                "{ \n"
                        + "    $group: { \n"
                        + "        _id: \"$productSeqId\", \n"
                        + "        orderCost: { \n"
                        + "            $sum: \"$orderCost\" \n"
                        + "        }, \n"
                        + "        dodaacList: { \n"
                        + "            $addToSet: \"$siteDodaac\" \n"
                        + "        }, \n"
                        + "        orderCount: { \n"
                        + "            $sum: \"$orderCount\" \n"
                        + "        }, \n"
                        + "    } \n"
                        + "}\n");

        //    { $LIMIT: 150000 },

        Document limitDocument = Document.parse("{ $limit: " + recordLimit + " }");
        Document sortDocument = Document.parse("{ $sort: { productSeqId: 1 } }");

        List<Document> pipeline = Arrays.asList(filterDocument, groupDocument, limitDocument, sortDocument);
        return aggregate(pipeline).allowDiskUse(true);
    }

    private String propertyToString(Document row, String propertyName) {
        String retVal = null;
        Object o = row.get(propertyName);
        if (o != null) {
            retVal = o.toString();
        }
        return retVal;
    }

    private Double propertyToMonetaryValue(Document row) {
        return new Double(propertyToString(row, "orderCost"));
    }

    private Integer propertyToInteger(Document row, String propertyName) {
        Integer retVal = null;
        String str = propertyToString(row, propertyName);
        if (str != null) {
            if (NumberUtil.canParseInteger(str)) {
                retVal = Integer.parseInt(str);
            } else if (NumberUtil.canParseDouble(str)) {
                retVal = (Integer) (int) Double.parseDouble(str);
            } else if (NumberUtil.canParseFloat(str)) {
                retVal = (Integer) (int) Float.parseFloat(str);
            }
        }
        return retVal;
    }

    public List<String> getDistinctManufacturerNames() {
        Query<String> query = getQueryForType();
        List<String> list = query.distinct("manufacturerNm", query.getFilter(), String.class);
        Collections.sort(list);
        return list;
    }

    public List<String> getDistinctUnlinkedManufacturerNames() {
        Query<String> query = getQueryForType();
        query.criteria("enterpriseProductIdentifier").doesNotExist();
        return query.distinct("manufacturerNm", query.getFilter(), String.class);
    }

    public List<SiteCatalogRecord> getRecordsWithoutEnterpriseProductIdentifier(String manufacturerNm,
                                                                                Boolean mmcExists) throws ApplicationException {
        try {
            Query<SiteCatalogRecord> query = this.getQuery();
            query.criteria("manufacturerNm").equal(manufacturerNm);
            query.criteria("enterpriseProductIdentifier").doesNotExist();
            query.criteria("deleteInd").notEqual("Y");
            query.criteria("orderCount").greaterThan(0);

            if (mmcExists) {
                query.criteria("productSeqId").exists();
            } else {
                query.criteria("productSeqId").doesNotExist();
            }

            query.order("manufacturerNm");
            query.order("ndc");
            query.order("manufCatNum");

            query.project("_id", true);
            query.project("manufacturerNm", true);
            query.project("ndc", true);
            query.project("manufCatNum", true);
            query.project("orderCount", true);
            query.project("orderCost", true);
            query.project("commodityClsNm", true);
            query.project("productSeqId", true);
            query.project("shortItemDesc", true);
            query.project("siteDodaac", true);

            return query.asList();
        } catch (Exception me) {
            throw new ApplicationException(
                    "Error in SiteCatalogRecordDao.getRecordsWithoutEnterpriseProductIdentifier(): " +
                            me.getMessage(), me);
        }
    }

    public List<SiteCatalogRecord> getByNDC(String ndc) {
        Query<SiteCatalogRecord> query = this.getQuery();
        query.criteria("ndc").equal(ndc);
        return query.asList();
    }

    public List<SiteCatalogRecord> getByManufacturerNameAndCatalogNumber(String manufacturerNm, String manufCatNum) {
        Query<SiteCatalogRecord> query = this.getQuery();
        Pattern pattern = buildPattern(manufacturerNm);
        Pattern pattern2 = buildPattern(manufCatNum);
        query.criteria("manufacturerNm").regexMatchIgnoreCase(pattern.pattern());
        query.criteria("manufCatNum").regexMatchIgnoreCase(pattern2.pattern());
        return query.asList();
    }

    public List<SiteCatalogRecord> getByManufacturerCatalogNumber(String manufCatNum) {
        Query<SiteCatalogRecord> query = this.getQuery();
        Pattern pattern = buildPattern(manufCatNum);
        query.criteria("manufCatNum").regexMatchIgnoreCase(pattern.pattern());
        return query.asList();
    }

    public List<SiteCatalogRecord> getByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        Query<SiteCatalogRecord> query = this.getQuery();
        Pattern pattern = buildPattern(enterpriseProductIdentifier);
        query.criteria("enterpriseProductIdentifier").regexMatchIgnoreCase(pattern.pattern());
        return query.asList();
    }

    public List<SiteCatalogRecord> getByProductSeqId(Integer productSeqId) {
        Query<SiteCatalogRecord> query = this.getQuery();
        query.criteria("productSeqId").equal(productSeqId);
        return query.asList();
    }

    public List<SiteCatalogRecord> getByProductSeqIdList(List<Integer> productSeqIdList) {
        Query<SiteCatalogRecord> query = this.getQuery();
        query.criteria("productSeqId").in(productSeqIdList);
        return query.asList();
    }

    public List<SiteCatalogRecord> getByEnterpriseItemIdentifier(String enterpriseItemIdentifier) {
        Query<SiteCatalogRecord> query = this.getQuery();
        query.criteria("enterpriseItemIdentifier").equal(enterpriseItemIdentifier);
        return query.asList();
    }

    public SiteCatalogRecord getTewlsRecord(Integer tlammCatalogSeqId) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("tlammCatalogSeqId").equal(tlammCatalogSeqId);
        List<String> dodaacList = Arrays.asList("WK4FV1", "W91R2L", "WT4J8S"); // List of TEWLS dodaacs
        query.field("siteDodaac").in(dodaacList);

        return query.findFirst();
    }

    protected Pattern buildPattern(String queryValue) {
        String quotedString = StringUtil.escapeRegExSpecialCharacters(queryValue);
        return Pattern.compile(quotedString, Pattern.CASE_INSENSITIVE);
    }

    public Integer updateEnterpriseProductIdentifiersByIds(String enterpriseProductIdentifier, List<String> idList) {
        int numRecordsUpdated = 0;
        if ((!StringUtil.isEmptyOrNull(enterpriseProductIdentifier)) &&
                (idList != null) &&
                (!idList.isEmpty())) {
            Query<SiteCatalogRecord> query = this.getQuery();
            query.criteria("_id").in(convertToObjectIdList(idList));
            UpdateOperations<SiteCatalogRecord> ops = this.getDatabaseOperation();
            ops.set("enterpriseProductIdentifier", enterpriseProductIdentifier);
            numRecordsUpdated = this.update(query, ops);
        }
        return numRecordsUpdated;
    }

    public Integer updateEnterpriseProductIdentifierByMfrPartNumberMmcid(String enterpriseProductIdentifier, String manufacturer, String manufacturerCatalogNumber, Integer mmcProductIdentifier) {

        Query<SiteCatalogRecord> query = getQuery();

        query.or(
                query.and(
                        query.criteria("manufacturerNm").equal(manufacturer),
                        query.criteria("manufCatNum").equal(manufacturerCatalogNumber),
                        query.criteria("enterpriseProductIdentifier").doesNotExist(),
                        query.criteria("manufacturerNm").notEqual(null),
                        query.criteria("manufCatNum").notEqual(null)
                ),
                query.and(
                        query.criteria("productSeqId").equal(mmcProductIdentifier),
                        query.criteria("enterpriseProductIdentifier").doesNotExist(),
                        query.criteria("productSeqId").notEqual(null)
                )
        );

        UpdateOperations<SiteCatalogRecord> op = getDatabaseOperation();
        op.set("enterpriseProductIdentifier", enterpriseProductIdentifier);
        Long modCount = this.updateMany(query.getFilter(), op);

        this.logger.debug("enterpriseProductIdentifier for " + manufacturer + "/" + manufacturerCatalogNumber + " or " + mmcProductIdentifier + " changed to " + enterpriseProductIdentifier);
        return modCount.intValue();

    }

    private List<ObjectId> convertToObjectIdList(List<String> idList) {
        List<ObjectId> objIdList = new ArrayList<>();
        idList.forEach(id -> objIdList.add(new ObjectId(id)));
        return objIdList;
    }

    public SiteCatalogRecord getById(String id) {
        return this.findById(id);
    }

    public Integer removeEnterpriseProductIdentifiersByIds(List<String> idList) {
        int numRecordsUpdated = 0;
        if ((idList != null) &&
                (!idList.isEmpty())) {
            Query<SiteCatalogRecord> query = this.getQuery();
            query.criteria("_id").in(convertToObjectIdList(idList));
            UpdateOperations<SiteCatalogRecord> ops = this.getDatabaseOperation();
            ops.unset("enterpriseProductIdentifier");
            numRecordsUpdated = this.update(query, ops);
        }
        return numRecordsUpdated;
    }

    public SiteCatalogRecord findByMeNaturalKey(String siteDoDDAC, String itemId, int packQty, String sosTypeCode) {
        Query<SiteCatalogRecord> query = getQuery();
        query.field("siteDodaac").equal(siteDoDDAC);
        query.field("itemId").equal(itemId);
        query.field("sources.packaging.ipPackQty").equal(packQty);
        query.field("sources.sosTypeCd").equal(sosTypeCode);

        return query.get();
    }

    public List<Offer> generateOffersFromItem(String enterpriseItemIdentifier) {

        // Build pipeline stages
        Document match1 = Document.parse("{$match: {enterpriseItemIdentifier: '" + enterpriseItemIdentifier + "'}}");
        Document unwind1 = new Document("$unwind", "$customerCatalogs");
        Document unwind2 = new Document("$unwind", "$sources");
        Document match2 = Document.parse("{$match: {'sources.sosTypeCd': 'LOG'}}");
        Document unwind3 = new Document("$unwind", "$sources.packaging");
        Document projection = Document.parse("{$project: {commodityClassName: '$commodityClsNm'," +
                "customerIdentifier: '$customerCatalogs.orgId'," +
                "customerName: '$customerCatalogs.orgNm'," +
                "defaultSource: '$legacySupplierNm'," +
                "effectiveDate: {$dateFromString: {dateString: '$sources.packaging.priceEffDt'}}," +
                "ehrIndicator: '$pocsItemInd'," +
                "ehrPackageQuantity: '$sources.packaging.ipPackQty'," +
                "ehrPackageUnit: '$sources.packaging.ipPackCd'," +
                "ehrPrice: '$sources.packaging.burdenedPriceAmt'," +
                "enterpriseItemIdentifier: '$enterpriseItemIdentifier'," +
                "enterpriseProductIdentifier: '$enterpriseProductIdentifier'," +
                "expirationDate: {$dateFromString: {dateString: '$sources.packaging.priceExpDt'}}," +
                "gtin: '$sources.packaging.gtin'," +
                "maximumOrderQuantity: '$sources.packaging.maximumOrderQty'," +
                "minimumOrderQuantity: '$sources.packaging.minimumOrderQty'," +
                "multipleOrderQuantity: '$sources.packaging.multipleOrderQty'," +
                "nsn: '$sources.packaging.nsn'," +
                "organizationIdentifier: '$siteDodaac'," +
                "organizationName: '$siteName'," +
                "packageQuantity: '$sources.packaging.ipPackQty'," +
                "packageUnit: '$sources.packaging.ipPackCd'," +
                "packageUnitDescription: {$concat: ['$sources.packaging.ipPackCd', ' of ', {$substr: ['$sources.packaging.ipPackQty', 0, 99999]}]}," +
                "price: '$sources.packaging.burdenedPriceAmt'," +
                "pricingAgreementIdentifier: '$sources.dapaNum'," +
                "pricingAgreementType: '$sources.contractTypeCode'," +
                "productIdentifier: '$enterpriseProductIdentifier'," +
                "sellerName: {$concat: ['$sources.supplierNm', {$cond: [{$in: ['$sources.sosTypeCd', ['CAI', 'LOG']]}, {$concat: [' - ', '$siteDodaac']}, '']}]}," +
                "sellerProductIdentifier: '$sources.vendItemNum'," +
                "sellerProductIdentifierType: '$sources.typeItemId'," +
                "sellerType: '$sources.sosTypeCd'," +
                "siteIpPackSerial: '$sources.packaging.ipPackSerial'," +
                "siteItemIdentifier: '$itemId'," +
                "_id: 0 } }");
        List<Document> pipeline = Arrays.asList(match1, unwind1, unwind2, match2, unwind3, projection); // the order matters

        // Execute aggregation
        return aggregate(pipeline, Offer.class).allowDiskUse(Boolean.TRUE).into(new ArrayList<>());
    }

    public List<SiteCatalogRecord> getByABiCatalogRecords(List<ABiCatalogRecordRef> aBiCatalogRecordRefs) {
        List<String> enterpriseProductIdentifiers = aBiCatalogRecordRefs
                .stream()
                .map(r -> r.enterpriseProductIdentifier)
                .collect(Collectors.toList());
        Query<SiteCatalogRecord> query = getQuery();
        query.criteria("enterpriseProductIdentifier").in(enterpriseProductIdentifiers);
        return query.asList();
    }

}
