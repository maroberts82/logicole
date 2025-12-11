package logicole.servers.assemblage.dao;

import com.mongodb.client.AggregateIterable;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.model.InsertOneModel;
import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.WriteModel;
import io.jsonwebtoken.lang.Collections;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.assemblage.AssemblageItemRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;
import org.apache.commons.lang3.StringUtils;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

@Dependent
public class AssemblageItemDao extends BaseAssemblageDao<AssemblageItem> {

    private static final String COLLECTION_NAME = "AssemblageItem";
    private static final boolean ALLOW_DELETE = false;

    private static final String ID_FIELD = "_id";
    private static final String ASSEMBLAGE_REF = "assemblageRef";
    private static final String AUTHORITATIVE_ASSEMBLAGE_PRODUCT_REF = "authoritativeAssemblageProductRef";
    private static final String MINIMUM_QUANTITY_ALLOWANCE = "minimumQuantityAllowance";
    private static final String ITEM_REF = "itemRef";
    private static final String IS_COMMINGLED = "isCommingled";
    private static final String COMMINGLED_NOTE = "commingledNote";
    private static final String COMMINGLED_QUANTITY = "commingledQuantity";
    private static final String IS_CRITICAL = "isCritical";
    private static final String CRITICAL_REF = "criticalRef";
    private static final String CRITICAL_QUANTITY = "criticalQuantity";
    private static final String CRITICAL_NOTE = "criticalNote";
    private static final String IS_DEFERRED = "isDeferred";
    private static final String DEFERRED_REF = "deferredRef";
    private static final String DEFERRED_NOTE = "deferredNote";
    private static final String DEFERRED_QUANTITY = "deferredQuantity";
    private static final String ASSEMBLAGE_REF_ID = "assemblageRef.id";
    private static final String CRITICAL_CODE = "criticalRef.criticalCode";
    private static final String EMPTY_STRING = "";
    private static final String ITEM_REF_ID = "itemRef.id";
    private static final String PRIME_ITEM_REF = "primeItemRef";
    private static final String PRIME_ITEM_REF_ID = "primeItemRef.id";
    private static final String PRIME_RATIO = "primeRatio";
    private static final String SUB_RATIO = "subRatio";
    private static final String END_ITEM_REF = "endItemRef";
    private static final String END_ITEM_REF_ID = "endItemRef.id";
    private static final String SUPPORT_ITEM_REF = "supportItemRef";
    private static final String SUPPORT_ITEM_REF_ID = "supportItemRef.id";
    private static final String UNSET = "$unset";
    private static final String SET = "$set";
    private static final String ON_HAND_QUANTITY = "onHandQuantity";
    private static final String CATALOG_REF = "catalogRef";
    private static final String CATALOG_ITEM_IDENTIFIER = "catalogRef.catalogItemIdentifier";
    private static final String ENTERPRISE_PRODUCT_IDENTIFIER = "itemRef.enterpriseProductIdentifier";
    private static final String MANAGED_BY_NODE_REF = "assemblageRef.managedByNodeRef";
    private static final String CUSTOMER_NODE_REF = "assemblageRef.customerNodeRef";

    public AssemblageItemDao() {
        super(AssemblageItem.class, COLLECTION_NAME, AssemblageItemRef.class, ALLOW_DELETE);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        int count = 0;
        count += updateRefs(MANAGED_BY_NODE_REF, organizationRef);
        count += updateRefs(CUSTOMER_NODE_REF, organizationRef);
        return count;
    }

    public AssemblageItem getAssemblageItemById(String id) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(ID_FIELD).equal(new ObjectId(id));
        return query.get();
    }

    public List<AssemblageItem> getItemsByAssemblageId(String assemblageId) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(ASSEMBLAGE_REF_ID).equal(assemblageId);
        return query.asList();
    }

    public List<AssemblageItem> getItemsByAssemblageIds(List<String> assemblageIds) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(ASSEMBLAGE_REF_ID).in(assemblageIds);
        return query.asList();
    }

    public List<AssemblageItem> getItemsByAssemblageItemIds(List<String> assemblageIds) {
        Query<AssemblageItem> query = this.getQuery();
        List<ObjectId> objectIds = new ArrayList<>();
        assemblageIds.forEach(id -> objectIds.add(new ObjectId(id)));
        query.field(ID_FIELD).in(objectIds);
        return query.asList();
    }

    public List<AssemblageItem> getAssemblageItemsByItemId(String itemId) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(ITEM_REF_ID).equal(itemId);
        return query.asList();
    }

    public int addAssemblageItems(List<AssemblageItem> items) {
        List<WriteModel<AssemblageItem>> writes = new ArrayList<>();
        for (AssemblageItem item : items) {
            writes.add(new InsertOneModel<>(item));
        }
        return this.bulkUpdate(writes);
    }

    public String getItemCountByAssemblageId(String assemblageId) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(ASSEMBLAGE_REF_ID).equal(assemblageId);
        return String.valueOf(query.count());
    }

    public String getCriticalItemCountByAssemblageId(String assemblageId) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(ASSEMBLAGE_REF_ID).equal(assemblageId);
        query.criteria(CRITICAL_CODE).notEqual(EMPTY_STRING);
        query.criteria(CRITICAL_CODE).notEqual(null);
        return String.valueOf(query.count());
    }

    public int savePrimeSubItems(List<AssemblageItem> assemblageItems) {
        List<WriteModel<AssemblageItem>> writes = new ArrayList<>();

        List<Document> updates;

        for (AssemblageItem assemblageItem: assemblageItems) {
            if(assemblageItem.primeItemRef != null)
            {
                updates = new ArrayList<>();
                updates.add(new Document(SET, new Document(PRIME_RATIO, assemblageItem.primeRatio)));
                updates.add(new Document(SET, new Document(SUB_RATIO, assemblageItem.subRatio)));
                updates.add(new Document(SET, new Document(PRIME_ITEM_REF, assemblageItem.primeItemRef)));
            }
            else
            {
                updates = new ArrayList<>();
                updates.add(new Document(UNSET, PRIME_RATIO));
                updates.add(new Document(UNSET, SUB_RATIO));
                updates.add(new Document(UNSET, PRIME_ITEM_REF));
            }

                writes.add(
                        new UpdateOneModel<>(
                                new Document("_id", assemblageItem._id),
                                updates
                        )
                );


        }

        return this.bulkUpdate(writes);
    }

    public List<AssemblageItem> getAssemblageItemsByPrimeItemId(String itemId) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(PRIME_ITEM_REF_ID).equal(itemId);
        return query.asList();
    }

    public List<AssemblageItem> getItemsAvailableForPrimeSub(String id) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(ASSEMBLAGE_REF_ID).equal(id);
        query.or(
                query.field(PRIME_ITEM_REF_ID).equal(null),
                query.field(PRIME_ITEM_REF_ID).equal(""));
        return query.asList();
    }

    public List<AssemblageItem> getCurrentEndItems(String itemId) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(END_ITEM_REF_ID).equal(itemId);
        return query.asList();
    }

    public int saveEndItems(List<AssemblageItem> assemblageItems) {
        List<AssemblageItemRef> newEndItemRefs = new ArrayList<>();
        List<WriteModel<AssemblageItem>> writes = new ArrayList<>();
        List<Document> updates;
        for (AssemblageItem assemblageItem: assemblageItems) {
            if(assemblageItem.endItemRef == null || Collections.isEmpty(assemblageItem.endItemRef)) {
                updates = new ArrayList<>();
                updates.add(new Document(UNSET, END_ITEM_REF));
            } else {
                for (AssemblageItemRef endItemRef : assemblageItem.endItemRef) {
                    if(StringUtils.isNotEmpty(endItemRef.id)) {
                        newEndItemRefs.add(endItemRef);
                    }
                }

                assemblageItem.endItemRef.clear();
                if(!Collections.isEmpty(newEndItemRefs))                {

                    assemblageItem.endItemRef.addAll(newEndItemRefs);
                }
            }
            updates = new ArrayList<>();
            updates.add(new Document(SET, new Document(END_ITEM_REF, assemblageItem.endItemRef)));
            writes.add(
                    new UpdateOneModel<>(
                            new Document("_id", assemblageItem._id),
                            updates
                    )
            );
        }
        return this.bulkUpdate(writes);
    }

    public List<AssemblageItem> getCurrentSupportItems(String itemId) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(SUPPORT_ITEM_REF_ID).equal(itemId);
        return query.asList();
    }

    public int saveSupportItems(List<AssemblageItem> assemblageItems) {
        List<AssemblageItemRef> newSupportItemRefs = new ArrayList<>();
        List<WriteModel<AssemblageItem>> writes = new ArrayList<>();
        List<Document> updates;
        for (AssemblageItem assemblageItem: assemblageItems) {
            if(assemblageItem.supportItemRef == null || Collections.isEmpty(assemblageItem.supportItemRef)) {
                updates = new ArrayList<>();
                updates.add(new Document(UNSET, SUPPORT_ITEM_REF));
            } else {
                for (AssemblageItemRef supportItemRef : assemblageItem.supportItemRef) {
                    if(StringUtils.isNotEmpty(supportItemRef.id)) {
                        newSupportItemRefs.add(supportItemRef);
                    }
                }

                assemblageItem.supportItemRef.clear();
                if(!Collections.isEmpty(newSupportItemRefs))                {

                    assemblageItem.supportItemRef.addAll(newSupportItemRefs);
                }
            }
            updates = new ArrayList<>();
            updates.add(new Document(SET, new Document(SUPPORT_ITEM_REF, assemblageItem.supportItemRef)));
            writes.add(
                    new UpdateOneModel<>(
                            new Document("_id", assemblageItem._id),
                            updates
                    )
            );
        }
        return this.bulkUpdate(writes);
    }

    public AssemblageItem updateOnHandQuantity(String assemblageId, String itemId, Integer onHandQuantity) {
        Query<AssemblageItem> query = getQuery();
        query.field(ASSEMBLAGE_REF_ID).equal(assemblageId);
        query.field(ITEM_REF_ID).equal(itemId);
        UpdateOperations<AssemblageItem> updateOperations = getDatabaseOperation();
        updateOperations.set(ON_HAND_QUANTITY, onHandQuantity);
        return this.findOneAndUpdate(query, updateOperations);
    }

    public List<AssemblageItem> getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(String assemblageId, String customerItemId, String enterpriseProductId) {
        Query<AssemblageItem> query = this.getQuery();
        query.field(ASSEMBLAGE_REF_ID).equal(assemblageId);
        query.field(CATALOG_ITEM_IDENTIFIER).equal(customerItemId);
        query.field(ENTERPRISE_PRODUCT_IDENTIFIER).equal(enterpriseProductId);
        return query.asList();
    }

    public  List<HashMap<String, String>>  getExistingAssemblageItems(List<AssemblageItem> assemblageItemsToAdd) {
        Document filterDocument;
        StringBuilder filterExpression = new StringBuilder();

        filterExpression.append("{\n")
                .append("   $match: \n")
                .append("{      \n")
                .append("    $or: \n")
                .append("    [\n");
        for (AssemblageItem assemblageItem : assemblageItemsToAdd) {
            filterExpression.append("      {   \n")
                    .append("       $and: \n")
                    .append("       [\n")
                    .append("           { \"assemblageRef.id\" : '").append(assemblageItem.assemblageRef.id).append("'}, \n")
                    .append("           { \"catalogRef.catalogItemIdentifier\" : '").append(assemblageItem.catalogRef.catalogItemIdentifier).append("'},   \n")
                    .append("           { \"itemRef.enterpriseProductIdentifier\" : '").append(assemblageItem.itemRef.enterpriseProductIdentifier).append("'},   \n")
                    .append("       ] \n")
                    .append("   }\n");
        }
        filterExpression.append("     ] \n")
                .append("}\n")
                .append("}\n");

        filterDocument = Document.parse(filterExpression.toString());


        List<HashMap<String, String>> foundItems = new ArrayList<>();
        List<Document> pipeline = Arrays.asList(filterDocument);
        AggregateIterable<Document> aggregation = aggregate(pipeline).allowDiskUse(Boolean.TRUE);
        MongoCursor<Document> rows = aggregation.iterator();
        while (rows.hasNext()) {
            Document row = rows.next();
            HashMap<String, String> hm = new HashMap<>();
            hm.put("id", StringUtils.defaultString(row.get("_id").toString()));
            hm.put("assemblageId", StringUtils.defaultString(row.getEmbedded(Arrays.asList(ASSEMBLAGE_REF,"id"), String.class)));
            hm.put("catalogItemIdentifier", StringUtils.defaultString(row.getEmbedded(Arrays.asList(CATALOG_REF,"catalogItemIdentifier"), String.class)));
            hm.put("enterpriseProductIdentifier", StringUtils.defaultString(row.getEmbedded(Arrays.asList(ITEM_REF,"enterpriseProductIdentifier"), String.class)));
            foundItems.add(hm);
        }
        return foundItems;
    }

    public int updateItemsAllowance(List<AssemblageItem> assemblageItems) {
        List<WriteModel<AssemblageItem>> writes = new ArrayList<>();
        for (AssemblageItem assemblageItem : assemblageItems) {
            writes.add(
                    new UpdateOneModel<>(
                            new Document("_id", new ObjectId(assemblageItem.id)),
                            new Document("$set", assemblageItem)
                    )
            );
        }
        return this.bulkUpdate(writes);
    }
}
