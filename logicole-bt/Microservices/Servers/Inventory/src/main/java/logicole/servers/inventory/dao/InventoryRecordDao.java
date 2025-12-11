package logicole.servers.inventory.dao;


import com.mongodb.client.model.UpdateOneModel;
import com.mongodb.client.model.WriteModel;
import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.assemblage.AssemblageItemRef;
import logicole.common.datamodels.general.PackageUnit;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.sale.seller.SellerRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.Document;

import javax.enterprise.context.Dependent;
import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

@Dependent
public class InventoryRecordDao extends BaseInventoryDao<InventoryRecord> {
    private static final String UNWIND_LOCATIONS = "{$unwind: '$itemLocations'}";
    private static final String UNWIND_STORAGE = "{$unwind: '$itemLocations.itemStorage'}";

    private static final boolean ALLOW_DELETE = false;
    private static final String COLLECTION_NAME = "InventoryRecord";
    private static final String INVENTORY_SYSTEM_ORG_ID = "inventorySystemRef.organizationId";
    private static final String INVENTORY_SYSTEM_ID = "inventorySystemRef.id";
    private static final String INVENTORY_SYSTEM = "inventorySystemRef";
    private static final String STORAGE_LOCATION_REF = "itemLocations.locationRef";
    private static final String STORAGE_LOCATION_REF_ID = "itemLocations.locationRef.id";
    private static final String STORAGE_LOCATION_EXPIRATION_DATE = "itemLocations.itemStorage.expirationDate";
    private static final String SELLER_REF = "sellerRef";
    private static final String SELLER_REF_ID = "sellerRef.id";
    private static final String ITEM_REF = "itemRef";
    private static final String ITEM_REF_ID = "itemRef.id";
    private static final String ASSEMBLAGE_REF_ID = "assemblageRef.id";
    private static final String ASSEMBLAGE_ITEM_REF = "assemblageItemRef";
    private static final String ASSEMBLAGE_ITEM_REF_ID = "assemblageItemRef.id";
    private static final String STRATIFICATION_REF_NAME = "itemLocations.itemStorage.stratificationRef.name";
    private static final String ASSEMBLAGE_SERVICEABLE = "Assemblage Serviceable";
    private static final String ASSEMBLAGE_REF_ORGANIZATION_REF_MANAGED_BY_NODE_REF = "assemblageRef.managedByNodeRef";
    private static final String ASSEMBLAGE_REF_ORGANIZATION_REF_CUSTOMER_NODE_REF = "assemblageRef.customerNodeRef";

    public InventoryRecordDao() {
        super(InventoryRecord.class, COLLECTION_NAME, ALLOW_DELETE);
    }


    public List<InventoryRecord> getRecordsByOrgId(String orgId) {
        Query<InventoryRecord> query = getQuery();
        query.field(INVENTORY_SYSTEM_ORG_ID).equal(orgId);
        return query.asList();

    }

    public List<InventoryRecord> getRecordsByOrgIds(List<String> orgIds) {
        Query<InventoryRecord> query = getQuery();
        query.field(INVENTORY_SYSTEM_ORG_ID).in(orgIds);
        return query.asList();

    }

    public List<InventoryRecord> getInventoryRecordsByLocation(String locationId) {
        Query<InventoryRecord> query = getQuery();
        query.field("itemLocations.locationRef.id").equal(locationId);
        return query.asList();
    }

    public InventoryRecord getInventoryRecordByLocationAndItemAndInventorySystem(String locationId, String itemId, String inventorySystemId) {
        Query<InventoryRecord> query = getQuery();
        query.field("itemLocations.locationRef.id").equal(locationId);
        query.field("itemRef.id").equal(itemId);
        query.field("inventorySystemRef.id").equal(inventorySystemId);
        return query.get();
    }

    public InventoryRecord getRecordByInvOwnerAndEnterpriseProductId(String inventorySystemId,
                                                                     String enterpriseProductIdentifier) {
        Query<InventoryRecord> query = getQuery();
        query.filter(INVENTORY_SYSTEM_ID, inventorySystemId);
        query.filter("itemRef.enterpriseProductIdentifier", enterpriseProductIdentifier);

        // inventoryOwnerRef.id
        // product.enterpriseProductIdentifier
        // These 2 fields comprise unique logical key to identify single record

        return query.get();
    }

    public List<InventoryRecord> getRecordsByProduct(String enterpriseProductIdentifier) {
        Query<InventoryRecord> query = getQuery();
        query.filter("itemRef.enterpriseProductIdentifier", enterpriseProductIdentifier);
        return query.asList();
    }

    public List<InventoryRecord> getRecordsByProductIdAndOrg(String enterpriseProductId, String inventorySystemId) {
        Query<InventoryRecord> query = getQuery();
        query.filter("itemRef.enterpriseProductIdentifier", enterpriseProductId);
        query.filter(INVENTORY_SYSTEM_ID, inventorySystemId);
        return query.asList();
    }

    public List<InventoryRecord> findInventoryRecordItems(String searchString, String inventorySystemId, String itemStatus) {
        Query<InventoryRecord> query = getQuery();
        query.field(INVENTORY_SYSTEM_ID).equal(inventorySystemId);
        if (itemStatus.equalsIgnoreCase(EInventoryRecordStatus.ACTIVE.name())
                || itemStatus.equalsIgnoreCase(EInventoryRecordStatus.INACTIVE.name())) {
            query.field("recordStatus").equal(itemStatus);
        }
        if (!Objects.isNull(searchString)) {
            query.or(
                    query.field("itemRef.shortItemDescription").regexMatchIgnoreCase(searchString),
                    query.field("itemRef.id").regexMatchIgnoreCase(searchString),
                    query.field("itemRef.commodityClassRef.name").regexMatchIgnoreCase(searchString),
                    query.field("itemRef.enterpriseProductIdentifier").regexMatchIgnoreCase(searchString),
                    query.field("itemRef.longItemDescription").regexMatchIgnoreCase(searchString),
                    query.field("sellerRef.sellerName").regexMatchIgnoreCase(searchString));
        }
        query.order("itemRef.shortItemDescription"); // TODO then by short description is not always available?
        return query.asList();
    }

    public void setTotalInventoryRecordOnHandQuantity(@NotNull InventoryRecord inventoryRecord) {
        Document match = Document.parse("{$match: {'_id': ObjectId('" + inventoryRecord._id.toString() + "')} }");
        Document unwindLocations = Document.parse(UNWIND_LOCATIONS);
        Document unwindStorage = Document.parse(UNWIND_STORAGE);
        Document group = Document.parse(
         " {$group: {\n" +
                 "         _id: 'itemOnHandQty', \n" +
                 "         'totalOnHandQty': {$sum: '$itemLocations.itemStorage.onHandQty' }\n" +
                 "     }}"
        );
        List<Document> pipeline = Arrays.asList(match, unwindLocations, unwindStorage, group);
        Document value = aggregate(pipeline, Document.class).first();
        if (!Objects.isNull(value)) {
            // if the record and locations units match
            ItemQuantity recordQuantity = new ItemQuantity();
            recordQuantity.onHandQuantity = value.getInteger("totalOnHandQty");
            recordQuantity.onHandUnit = inventoryRecord.unitOfInventory;
            inventoryRecord.recordTotalOnHandBalance = recordQuantity;
           this.setTotalLocationOnHandQuantity(inventoryRecord);
           // TODO this doesn't seem to be available via item
           // this.setControlledItemValue(inventoryRecord);
        }
    }
    
    private void setTotalLocationOnHandQuantity(@NotNull InventoryRecord inventoryRecord) {
        // TODO assumes the location and record unit are the same - as of Feb. 2021
        inventoryRecord.itemLocations.forEach(location -> {
            ItemQuantity locationItemQuantity = new ItemQuantity();
            if (this.unitOfInventoryIsNullOrEmpty(location.unitOfInventory)) {
                location.unitOfInventory = inventoryRecord.unitOfInventory;
            }
            locationItemQuantity.onHandUnit = inventoryRecord.unitOfInventory;
            location.itemStorage.forEach(storage -> {
                locationItemQuantity.onHandQuantity += storage.onHandQty;
            });
            location.locationTotalOnHandBalance = locationItemQuantity;

        });
    }

    private boolean unitOfInventoryIsNullOrEmpty(PackageUnit packageUnit) {
        boolean isNullOrEmpty = false;
        if (Objects.isNull(packageUnit)) {
            isNullOrEmpty = true;
        } else if (StringUtil.isEmptyOrNull(packageUnit.name) || StringUtil.isEmptyOrNull(packageUnit.packageBase.packageUnit)) {
            isNullOrEmpty = true;
        }
        return isNullOrEmpty;

    }

    List<ItemQuantity> setTotalLocationOnHandQuantities(@NotNull InventoryRecord inventoryRecord) {
        List<ItemQuantity> itemQuantities = new ArrayList<>();
        inventoryRecord.itemLocations.forEach(location -> {
            ItemQuantity itemQuantity = new ItemQuantity();
            itemQuantity.onHandUnit = inventoryRecord.unitOfInventory;
            location.itemStorage.forEach(storage -> {
                itemQuantity.onHandQuantity  += storage.onHandQty;
                itemQuantities.add(itemQuantity);
            });
        });
        return itemQuantities;
    }


    // TODO see if the locations have different units of inventory from the record - if different calculate locations separately
    private boolean locationAndRecordUnitsMatch(InventoryRecord inventoryRecord) {
        AtomicBoolean unitsMatch = new AtomicBoolean(true);
        PackageUnit recordUnit = inventoryRecord.unitOfInventory;

        inventoryRecord.itemLocations.forEach(location -> {
            int compare = location.unitOfInventory.compareTo(recordUnit);
            unitsMatch.set(compare == 0);

        });
        return unitsMatch.get();
    }

      // TODO fix or remove. Where is the value in item?
//    private void setControlledItemValue(@NotNull InventoryRecord inventoryRecord) {
//        inventoryRecord.item.isControlledItem = StringUtil.isYesValue(inventoryRecord.item.controlledItemIndicator);
//    }

    public int updateRecordSystemRefs(InventorySystemRef ref) {
        Query<InventoryRecord> query = getQuery();
        query.criteria(INVENTORY_SYSTEM_ID).equal(ref.id);
        UpdateOperations<InventoryRecord> updateOperations = getDatabaseOperation();
        updateOperations.set(INVENTORY_SYSTEM, ref);
        return update(query, updateOperations);
    }

    public int updateRecordLocationRefs(StorageLocationRef ref) {
        Query<InventoryRecord> query = getQuery();
        query.criteria(STORAGE_LOCATION_REF_ID).equal(ref.id);
        UpdateOperations<InventoryRecord> updateOperations = getDatabaseOperation();
        updateOperations.set(STORAGE_LOCATION_REF, ref);
        return update(query, updateOperations);
    }

    public void updateAssemblageItemRefs(AssemblageItemRef ref) {
        updateRefs(ASSEMBLAGE_ITEM_REF, ref);
    }

    public int updateOrganizationRefs(OrganizationRef ref) {
        int count = 0;
        count += updateRefs(ASSEMBLAGE_REF_ORGANIZATION_REF_MANAGED_BY_NODE_REF, ref);
        count += updateRefs(ASSEMBLAGE_REF_ORGANIZATION_REF_CUSTOMER_NODE_REF, ref);
        return count;
    }

    public int updateRecordSellerRefs(SellerRef ref) {
        Query<InventoryRecord> query = getQuery();
        query.criteria(SELLER_REF_ID).equal(ref.id);
        UpdateOperations<InventoryRecord> updateOperations = getDatabaseOperation();
        updateOperations.set(SELLER_REF, ref);
        return update(query, updateOperations);
    }

    public int updateRecordItemRefs(ItemRef ref) {
        Query<InventoryRecord> query = getQuery();
        query.criteria(ITEM_REF_ID).equal(ref.id);
        UpdateOperations<InventoryRecord> updateOperations = getDatabaseOperation();
        updateOperations.set(ITEM_REF, ref);
        return update(query, updateOperations);
    }

    public InventoryRecord getInventoryRecordByAssemblageAndItem(String assemblageId, String itemId) {
        Query<InventoryRecord> query = getQuery();
        query.criteria(ITEM_REF_ID).equal(itemId);
        query.criteria(ASSEMBLAGE_REF_ID).equal(assemblageId);
        return query.get();
    }

    public List<InventoryRecord> getInventoryRecordsForAssemblages(List<String> assemblageIds) {
        Query<InventoryRecord> query = getQuery();
        query.criteria(ASSEMBLAGE_REF_ID).in(assemblageIds);
        return query.asList();
    }

    public List<InventoryRecord> getInventoryRecordsForTransferableAssemblageItems(String itemId) {
        Query<InventoryRecord> query = getQuery();
        query.field(ASSEMBLAGE_ITEM_REF_ID).exists();
        query.criteria(ITEM_REF_ID).equal(itemId);
        query.criteria(STRATIFICATION_REF_NAME).equal(ASSEMBLAGE_SERVICEABLE);
        return query.asList();
    }

    public List<InventoryRecord> getInventoryRecordsForAssemblageByExpirationDate(String assemblageId, Date expirationDateStart, Date expirationDateEnd) {
        Query<InventoryRecord> query = getQuery();
        query.criteria(ASSEMBLAGE_REF_ID).equal(assemblageId);
        query.field(STORAGE_LOCATION_EXPIRATION_DATE).greaterThan(expirationDateStart.toInstant());
        query.field(STORAGE_LOCATION_EXPIRATION_DATE).lessThanOrEqual(expirationDateEnd.toInstant());
        return query.asList();
    }

    public int updateInventoryRecords(List<InventoryRecord> inventoryRecords) {
        List<WriteModel<InventoryRecord>> writes = new ArrayList<>();

        for (InventoryRecord inventoryRecord: inventoryRecords) {
            writes.add(
                    new UpdateOneModel<>(
                            new Document("_id", inventoryRecord._id),
                            new Document("$set", inventoryRecord)
                    )
            );
        }

        return this.bulkUpdate(writes);
    }


    public InventoryRecord getInventoryRecordByProductAndInventorySystem(String enterpriseProductIdentifier, String inventorySystemId) {
        Query<InventoryRecord> query = getQuery();
        query.field("itemRef.enterpriseProductIdentifier").equal(enterpriseProductIdentifier);
        query.field("inventorySystemRef.id").equal(inventorySystemId);
        return query.get();
    }

    public int deleteInventoryRecordsForAssemblages(List<String> assemblageIds) {
        int docsDeleted = 0;
        DeleteResult deleteResult = null;
        Query<InventoryRecord> query = this.getQuery();
        for (String assemblageId: assemblageIds) {
            query.criteria(ASSEMBLAGE_REF_ID).equal(assemblageId);
            deleteResult = deleteMany(query.getFilter());
            docsDeleted += deleteResult.getDeletedCount();
        }
        return docsDeleted;
    }
}
