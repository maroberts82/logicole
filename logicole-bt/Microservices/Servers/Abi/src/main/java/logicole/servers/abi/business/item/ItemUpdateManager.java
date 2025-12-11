package logicole.servers.abi.business.item;

import logicole.common.datamodels.abi.ProductIdentifier;
import logicole.common.datamodels.abi.item.*;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.catalog.update.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.SearchTextValuesManager;
import logicole.servers.abi.dao.item.ItemDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

@ApplicationScoped
public class ItemUpdateManager extends BaseManager {
    @Inject
    private ItemDao itemDao;
    @Inject
    private PostProcessManager postProcessManager;
    @Inject
    private ItemManager itemManager;
    @Inject
    private ItemChangeHistoryManager itemChangeHistoryManager;
    @Inject
    private SearchTextValuesManager searchTextValuesManager;

    private JSONUtil jsonUtil = new JSONUtil();

    public Item saveItem(Item itemRecord) {
        Item newItemRecord = createDefaultItem();
        List<Field> modelFields = getAllModelFields();
        List<Field> changedFields = getChangedFields(newItemRecord, itemRecord, modelFields);
        Item updatedItemRecord = itemDao.save(itemRecord);
        addItemChangeHistory(updatedItemRecord.getId(), newItemRecord, updatedItemRecord, changedFields, "create");

        return updatedItemRecord;
    }

    public ItemUpdateResult updateItemFields(ItemUpdateRequest itemUpdateRequest, List<String> fieldNames) {
        // need to add validation and formatting support for just supplied fieldnames
        Item initialItem = itemUpdateRequest.initialItem;
        Item updatedItem = itemUpdateRequest.updatedItem;
        if (!Objects.equals(initialItem.enterpriseProductIdentifier, updatedItem.enterpriseProductIdentifier)){
            updateSecondaryProductIdentifiers(itemUpdateRequest);
        }
        itemManager.validateItem(updatedItem, fieldNames);
        updatedItem = postProcessManager.postProcessItem(updatedItem, fieldNames);
        searchTextValuesManager.updateSearchTextValues(updatedItem);

        Item databaseItem = null;
        List<Field> fieldList = getSelectedItemModelFields(fieldNames);

        ItemUpdateResult result = null;
        List<Field> changedFields = getChangedFields(initialItem, updatedItem, fieldList);
        if (changedFields.isEmpty()) {
            // scenario 1 – user saved without making any changes
            result = new ItemUpdateResult();
            result.updatedSuccessfully = true;
            result.updatedFieldCount = 0;
            result.databaseItem = updatedItem;
        } else {
            databaseItem = itemDao.findById(updatedItem.getId());
            List<Field> dbChangedFields = getChangedFields(initialItem, databaseItem, fieldList);
            // do we need to check date as well?
            if (dbChangedFields.isEmpty()) {
                // scenario 2 – no background changes, or no changes to card attributes.
                // Can apply changed fields to database
                result = findByIdAndUpdate(initialItem, updatedItem, changedFields);

                addItemChangeHistory(updatedItem.getId(), initialItem, updatedItem, changedFields, "update");
            } else {
                List<Field> conflictingFields = getConflictingFields(changedFields, dbChangedFields);
                if ((conflictingFields != null) && (!conflictingFields.isEmpty())) {
                    // scenario 3 – background changes occurred to one or more card attributes edited by user
                    result = buildErrorResult(initialItem, updatedItem, databaseItem, conflictingFields);
                } else {
                    // scenario 4 - background changes occurred to card attributes but not in conflict with fields
                    // edited by user
                    result = findByIdAndUpdate(initialItem, updatedItem, changedFields);
                }
            }
        }
        return result;
    }

    protected void updateSecondaryProductIdentifiers(ItemUpdateRequest request) {
        List<ProductIdentifier> secondaryProductIdentifiers = request.updatedItem.secondaryProductIdentifiers;
        boolean foundEntProdId = false;
        for (ProductIdentifier prodIdent : secondaryProductIdentifiers) {
            if (prodIdent.identifier.compareTo(request.initialItem.enterpriseProductIdentifier) == 0) {
                foundEntProdId = true;
                break;
            }
        }
        if (!foundEntProdId) {
            ProductIdentifier newProdIdent = new ProductIdentifier();
            newProdIdent.identifier = request.initialItem.enterpriseProductIdentifier;
            newProdIdent.identifierType = "Prior EnterpriseProductIdentifier";
            secondaryProductIdentifiers.add(newProdIdent);
        }
    }

    private List<Field> getSelectedItemModelFields(List<String> fieldNames) {
        List<Field> fields = new ArrayList<>();
        Class modelClass = Item.class;
        do {
            for (Field field : modelClass.getDeclaredFields()) {
                String fieldName = field.getName();
                if (fieldNames.contains(fieldName)) {
                    fields.add(field);
                } else if (fieldName.equals("searchTextValues")) {
                    fields.add(field);
                }
            }
            modelClass = modelClass.getSuperclass();
        } while (modelClass != null);
        return fields;
    }

    private List<Field> getChangedFields(Item leftItem, Item rightItem, List<Field> fieldList) {
        List<Field> changedFields = new ArrayList<>();
        for (Field field : fieldList) {
            try {
                Object leftVal = field.get(leftItem);
                Object rightVal = field.get(rightItem);
                if (valuesAreDifferent(leftVal, rightVal)) {
                    changedFields.add(field);
                }
            } catch (IllegalAccessException e) {
                throw new ApplicationException("Error getting changed fields.", e);
            }
        }
        return changedFields;
    }

    private ItemUpdateResult findByIdAndUpdate(Item initialItem, Item updatedItem, List<Field> changedFields) {
        ItemUpdateResult result = new ItemUpdateResult();
        try {
            Item dbItem = itemDao.findByIdAndUpdate(updatedItem, changedFields);
            result.updatedSuccessfully = true;
            result.updatedFieldCount = changedFields.size();
            result.databaseItem = dbItem;
            for (Field field : changedFields) {
                FieldUpdate update = new FieldUpdate();
                update.initialFieldValue = buildFieldValue(initialItem, field);
                update.updatedFieldValue = buildFieldValue(updatedItem, field);
                result.updatedFields.add(update);
            }

        } catch (IllegalAccessException ex) {
            result.updatedSuccessfully = false;
            result.updatedFieldCount = 0;
            result.errorMessage = "Could not save changes.";
        }
        return result;
    }

    private List<Field> getConflictingFields(List<Field> leftFields, List<Field> rightFields) {
        List<Field> conflictingFields = new ArrayList<>();
        for (Field leftField : leftFields) {
            for (Field rightField : rightFields) {
                if (Objects.equals(leftField.getName(), rightField.getName())) {
                    conflictingFields.add(leftField);
                    break;
                }
            }
        }
        return conflictingFields;
    }

    private ItemUpdateResult buildErrorResult(Item initialItem, Item updatedItem, Item databaseItem, List<Field> conflictingFields) {
        ItemUpdateResult result = new ItemUpdateResult();
        result.updatedFieldCount = 0;
        result.databaseItem = databaseItem;
        result.updateConflicts = new ArrayList<>();
        if ((conflictingFields != null) && (!conflictingFields.isEmpty())) {
            for (Field field : conflictingFields) {
                FieldConflict conflict = new FieldConflict();
                conflict.initialFieldValue = buildFieldValue(initialItem, field);
                conflict.updatedFieldValue = buildFieldValue(updatedItem, field);
                conflict.databaseFieldValue = buildFieldValue(databaseItem, field);
                result.updateConflicts.add(conflict);
            }
        }
        result.updatedSuccessfully = false;
        result.errorMessage = "Record was updated by another user. Please review changes, make updates, and save again.";
        return result;
    }

    private FieldChange buildFieldChange(Item left, Item right, Field field) {
        FieldChange fieldChange = new FieldChange();
        fieldChange.fieldName = field.getName();
        String initialFieldType = null;
        String initialValue = null;
        try {
            Object obj = field.get(left);
            initialFieldType = getFieldType(field, obj);
            initialValue = getFieldValue(initialFieldType, obj);
        } catch (IllegalAccessException | IOException ex) {
            initialFieldType = "string";
            initialValue = "error getting value";
        }
        fieldChange.fieldType = initialFieldType;
        fieldChange.initialValue = initialValue;

        String updatedFieldType = null;
        String updatedValue = null;
        try {
            Object obj = field.get(right);
            updatedFieldType = getFieldType(field, obj);
            updatedValue = getFieldValue(updatedFieldType, obj);
        } catch (IllegalAccessException | IOException ex) {
            updatedValue = "error getting value";
        }
        fieldChange.updatedValue = updatedValue;

        return fieldChange;
    }

    private FieldValue buildFieldValue(Item item, Field field) {
        FieldValue fieldValue = new FieldValue();
        fieldValue.fieldName = field.getName();
        String fieldType = null;
        String value = null;
        try {
            Object obj = field.get(item);
            fieldType = getFieldType(field, obj);
            value = getFieldValue(fieldType, obj);
        } catch (IllegalAccessException | IOException ex) {
            fieldType = "string";
            value = "error getting value";
        }
        fieldValue.fieldType = fieldType;
        fieldValue.value = value;

        return fieldValue;
    }

    private String getFieldType(Field field, Object type) {
        if (type != null) {
            if (type instanceof Number) {
                return "number";
            } else if (type instanceof Boolean) {
                return "boolean";
            } else if (type instanceof String) {
                return "string";
            } else {
                return "object";
            }
        } else {
            String canonicalName = field.getType().getCanonicalName();
            String packageName = field.getType().getPackageName();
            String simpleTypeName = canonicalName.replace(packageName, "").substring(1);
            switch (simpleTypeName) {
                case "AtomicInteger":
                case "AtomicLong":
                case "BigDecimal":
                case "BigInteger":
                case "Byte":
                case "Double":
                case "DoubleAccumulator":
                case "DoubleAdder":
                case "Float":
                case "Integer":
                case "Long":
                case "LongAccumulator":
                case "LongAdder":
                case "Short":
                    return "number";
                case "String":
                    return "string";
                case "Boolean":
                    return "boolean";
                default:
                    return "object";
            }
        }
    }

    private String getFieldValue(String fieldType, Object obj) throws IOException {
        if (obj != null) {
            if ("object".equalsIgnoreCase(fieldType)) {
                return jsonUtil.serialize(obj);
            } else {
                return obj.toString();
            }
        } else {
            return "No Value";
        }
    }

    public boolean valuesAreDifferent(Object destVal, Object srcVal) {
        boolean valuesAreDifferent = false;
        if ((null == destVal) && (null != srcVal)) {
            valuesAreDifferent = true;
        } else if ((null != destVal) && (null == srcVal)) {
            valuesAreDifferent = true;
        } else if (null != destVal && null != srcVal && !destVal.equals(srcVal)) {
            valuesAreDifferent = true;
        }
        return valuesAreDifferent;
    }

    public ChangeHistory addItemChangeHistory(String updatedRecordId, Item left, Item right,
                                              List<Field> changedFields, String operation) {
        ChangeHistory newChangeHistory = new ChangeHistory();

        newChangeHistory.changedRecordId = updatedRecordId;
        newChangeHistory.collectionName = "item";
        newChangeHistory.changedBy = getCurrentUser();
        newChangeHistory.operation = operation;

        List<FieldChange> updatedFields = new ArrayList<FieldChange>();
        for (Field field : changedFields) {
            updatedFields.add(buildFieldChange(left, right, field));
        }
        newChangeHistory.fieldChanges = updatedFields;

        return itemChangeHistoryManager.addHistory(newChangeHistory);
    }

    public List<Field> getAllModelFields() {
        return Arrays.asList(Item.class.getFields());
    }

    public Item createDefaultItem() {
        Item item = new Item();
        item.enterpriseProductIdentifier = "";
        item.clinicalDescription = "";
        item.shortItemDescription = "";
        item.longItemDescription = "";
        item.fullDescription = "";
        item.manufacturer = "";
        item.manufacturerCatalogNumber = "";
        item.ndc = "";
        item.ghxProductIdentifier = 0;
        item.commodityType = "";
        item.productStatus = "";
        item.recordStatus = "";
        item.approvedBy = "";
        item.approvalNote = "";
        item.unspscSegment = "";
        item.unspscFamily = "";
        item.unspscClass = "";
        item.unspscCommodity = "";
        item.hcpcsCode = "";
        item.hcpcsDescription = "";
        item.hcpcsStatus = "";
        item.productNoun = "";
        item.productType = "";
        item.age = "";
        item.gender = "";
        item.sizeShape = "";
        item.color = "";
        item.flavor = "";
        item.fragrance = "";
        item.sterileNonsterile = "";
        item.hazardCode = "";
        item.latexCode = "";
        item.offMarket = "";
        item.disposableReusable = "";
        item.productUrl = "";
        item.diameter = "";
        item.volume = "";
        item.weight = "";
        item.lengthWidthHeight = "";
        item.lengthWidthHeight2 = "";
        item.brandGeneric = "";
        item.deaCode = "";
        item.dosageForm = "";
        item.drugCategory = "";
        item.drugStrength = "";
        item.drugUnit = "";
        item.genericId = 0;
        item.genericName = "";
        item.spDrugCode = "";
        item.upc = 0;
        item.ecriDeviceCode = "";
        item.ecriStandardizedProduct = "";
        item.ecriStandardizedCatalogNumber = "";
        item.ecriStandardizedManufacturer = "";
        item.ghxManufacturer = "";
        item.scriptproManufacturer = "";
        item.catalogSource = "";
        item.enterpriseProductIdentifierType = "";
        item.productSubstituteGroup = "";
        item.productGroup = "";
        item.ecriGuid = "";
        item.mergedTo = "";
        item.packagingDescription = "";
        item.netContentText = "";
        item.netContentQuantity = 0D;
        item.inUseIndicator = "";
        item.chargeableIndicator = "";
        item.ehrIndicator = "";
        item.siteCount = 0;
        item.preferredProductIndicator = "";
        item.ghxStandardizedCatalogNumber = "";
        item.storageType = "";
        item.implant = "";
        item.deviceCode = "";
        item.deviceText = "";
        item.deviceClassCode = "";
        item.deviceClassText = "";
        item.commonModel = "";
        item.equipmentCount = 0;
        item.configurableItem = "";
        item.customizableItem = "";
        item.innerQuantity = 0D;
        item.brandName = "";
        item.labelName = "";
        item.metricUnit = "";
        item.metricQuantity = 0D;
        item.packageType = "";

        item.hasExpirationDate = false;
        item.hasLotNumber = false;
        item.hasManufactureDate = false;
        item.isExtendableExpirationDate = false;
        item.isGreenProduct = false;
        item.isColdChainManaged = false;
        item.isOneTimeBuy = false;
        item.isSterile = false;
        item.isHazardous = false;

        return item;
    }
}
