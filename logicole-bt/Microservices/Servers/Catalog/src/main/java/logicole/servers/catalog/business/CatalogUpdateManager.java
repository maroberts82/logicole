package logicole.servers.catalog.business;

import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.catalog.*;
import logicole.common.datamodels.catalog.update.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.catalog.dao.CatalogDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

@ApplicationScoped
public class CatalogUpdateManager extends BaseManager {
    @Inject
    private CatalogDao catalogDao;
    @Inject
    private CatalogChangeHistoryManager catalogChangeHistoryManager;
    @Inject
    private CatalogManager catalogManager;
    @Inject
    private ObjectMapper objectMapper;
    @Inject
    private CatalogSearchTextValuesManager catalogSearchTextValuesManager;

    private JSONUtil jsonUtility = new JSONUtil();

    private static final String STRING = "string";
    private static final String OBJECT = "object";
    private static final String VALUE_ERROR = "error getting value";

    public Catalog saveCatalogRecord(Catalog catalogRecord) {
        return saveCatalogRecord(catalogRecord, null);
    }

    public Catalog saveCatalogRecord(Catalog catalogRecord, List<String> fieldNames) {
        List<Field> modelFields = null;
        if ((Objects.isNull(fieldNames)) || (fieldNames.size() == 0)) {
            modelFields = getAllModelFields();
        } else {
            modelFields = getSelectedCatalogModelFields(fieldNames);
        }

        Catalog newCatalogRecord;
        if (!StringUtil.isEmptyOrNull(catalogRecord.getId())) {
            newCatalogRecord = catalogDao.findById(catalogRecord.getId());
        } else {
            newCatalogRecord = createDefaultCatalogRecord();
        }

        List<Field> changedFields = getChangedFields(newCatalogRecord, catalogRecord, modelFields);
        if (catalogRecord.isPreferredSource) {
            Long updatereturn = catalogDao.updateIsPreferredSource(catalogRecord.getId(), catalogRecord.catalogItemIdentifier, catalogRecord.buyerRef.getId());
        }
        catalogSearchTextValuesManager.updateSearchTextValues(catalogRecord);
        Catalog updatedCatalogRecord = catalogDao.save(catalogRecord);
        addCatalogChangeHistory(updatedCatalogRecord.getId(), newCatalogRecord, updatedCatalogRecord, changedFields, "create");

        return updatedCatalogRecord;
    }

    public CatalogUpdateResult updateCatalogFields(CatalogUpdateRequest catalogUpdateRequest, List<String> fieldNames) {
        // need to add validation and formatting support for just supplied fieldnames
        Catalog initialCatalogRecord = objectMapper.getObject(Catalog.class, catalogUpdateRequest.initialCatalogItemRecord);
        Catalog updatedCatalogRecord = objectMapper.getObject(Catalog.class, catalogUpdateRequest.updatedCatalogItemRecord);

        applyPreUpdateEdits(initialCatalogRecord, updatedCatalogRecord, fieldNames);
        return updateCatalogFields(initialCatalogRecord, updatedCatalogRecord, fieldNames);
    }

    protected void applyPreUpdateEdits(Catalog initialCatalogRecord, Catalog updatedCatalogRecord,
                                       List<String> fieldNames){

        List<String> additionalCatalogItemIdentifiers = new ArrayList<>();
        if (Objects.isNull(updatedCatalogRecord.additionalCatalogItemIdentifiers)) {
            updatedCatalogRecord.additionalCatalogItemIdentifiers = new ArrayList<>();
        }
        for (String catalogItemIdentifier: updatedCatalogRecord.additionalCatalogItemIdentifiers){
            additionalCatalogItemIdentifiers.add(StringUtil.safeToUppercase(catalogItemIdentifier));
        }
        updatedCatalogRecord.additionalCatalogItemIdentifiers = additionalCatalogItemIdentifiers;

        if ( ! initialCatalogRecord.catalogItemIdentifier.equals(updatedCatalogRecord.catalogItemIdentifier) ) {
            addFieldIfMissing(fieldNames, "catalogItemIdentifier");
            addFieldIfMissing(fieldNames, "additionalCatalogItemIdentifiers");
            if ( ! updatedCatalogRecord.additionalCatalogItemIdentifiers.contains(initialCatalogRecord.catalogItemIdentifier) ){
                updatedCatalogRecord.additionalCatalogItemIdentifiers.add(initialCatalogRecord.catalogItemIdentifier);
            }
        }
        catalogSearchTextValuesManager.updateSearchTextValues(updatedCatalogRecord);
        for (String fieldName : catalogSearchTextValuesManager.getSearchTextValuesFieldList()) {
            addFieldIfMissing(fieldNames, fieldName);
        }
    }

    protected void addFieldIfMissing(List<String> fieldNames, String fieldName) {
        if ( ! fieldNames.contains(fieldName) ){
            fieldNames.add(fieldName);
        }
    }

    protected CatalogUpdateResult updateCatalogFields(Catalog initialCatalogRecord, Catalog updatedCatalogRecord,
                                                      List<String> fieldNames) {
        catalogManager.validateCatalogRecord(updatedCatalogRecord);

        Catalog databaseItem = null;
        List<Field> fieldList = getSelectedCatalogModelFields(fieldNames);

        CatalogUpdateResult result = null;
        List<Field> changedFields = getChangedFields(initialCatalogRecord, updatedCatalogRecord, fieldList);
        if (changedFields.isEmpty()) {
            // scenario 1 – user saved without making any changes
            result = new CatalogUpdateResult();
            result.updatedSuccessfully = true;
            result.updatedFieldCount = 0;
            CatalogItem catalogItem = objectMapper.getObject(CatalogItem.class, updatedCatalogRecord);
            result.databaseCatalogItemRecord = catalogItem;
        } else {
            databaseItem = catalogDao.findById(updatedCatalogRecord.getId());
            List<Field> dbChangedFields = getChangedFields(initialCatalogRecord, databaseItem, fieldList);
            // do we need to check date as well?
            if (dbChangedFields.isEmpty()) {
                // scenario 2 – no background changes, or no changes to card attributes.
                // Can apply changed fields to database
                result = findByIdAndUpdate(initialCatalogRecord, updatedCatalogRecord, changedFields);
                addCatalogChangeHistory(updatedCatalogRecord.getId(), initialCatalogRecord, updatedCatalogRecord, changedFields, "update");
            } else {
                List<Field> conflictingFields = getConflictingFields(changedFields, dbChangedFields);
                if (!conflictingFields.isEmpty()) {
                    // scenario 3 – background changes occurred to one or more card attributes edited by user
                    result = buildErrorResult(initialCatalogRecord, updatedCatalogRecord, databaseItem, conflictingFields);
                } else {
                    // scenario 4 - background changes occurred to card attributes but not in conflict with fields
                    // edited by user
                    result = findByIdAndUpdate(initialCatalogRecord, updatedCatalogRecord, changedFields);
                }
            }
        }
        return result;
    }

    private List<Field> getSelectedCatalogModelFields(List<String> fieldNames) {
        List<Field> fields = new ArrayList<>();
        Class modelClass = Catalog.class;
        do {
            for (Field field : modelClass.getDeclaredFields()) {
                String fieldName = field.getName();
                if (fieldNames.contains(fieldName)) {
                    fields.add(field);
                }
            }
            modelClass = modelClass.getSuperclass();
        } while (modelClass != null);
        return fields;
    }

    private List<Field> getChangedFields(Catalog leftItem, Catalog rightItem, List<Field> fieldList) {
        List<Field> changedFields = new ArrayList<>();
        for (Field field : fieldList) {
            try {
                Object leftVal = field.get(leftItem);
                Object rightVal = field.get(rightItem);
                if (!Objects.equals(leftVal, rightVal)) {
                    changedFields.add(field);
                }
            } catch (IllegalAccessException e) {
                throw new ApplicationException("Error getting changed fields.", e);
            }
        }
        return changedFields;
    }

    private CatalogUpdateResult findByIdAndUpdate(Catalog initialItem, Catalog updatedItem, List<Field> changedFields) {
        CatalogUpdateResult result = new CatalogUpdateResult();
        Boolean catalogItemIdentifierUpdated = Boolean.FALSE;
        try {
            Catalog dbItem = catalogDao.findByIdAndUpdate(updatedItem, changedFields);
            result.updatedSuccessfully = true;
            result.updatedFieldCount = changedFields.size();
            result.databaseCatalogItemRecord = objectMapper.getObject(CatalogItem.class, dbItem);
            for (Field field : changedFields) {
                FieldUpdate update = new FieldUpdate();
                update.initialFieldValue = buildFieldValue(initialItem, field);
                update.updatedFieldValue = buildFieldValue(updatedItem, field);
                result.updatedFields.add(update);
                if ((field.getName().equals("catalogItemIdentifier")) ||  (field.getName().equals("commodityCodeRef")) ){
                    catalogItemIdentifierUpdated = Boolean.TRUE;
                }
            }

        } catch (IllegalAccessException ex) {
            result.updatedSuccessfully = false;
            result.updatedFieldCount = 0;
            result.errorMessage = "Could not save changes.";
        }
        if (Boolean.TRUE.equals(result.updatedSuccessfully) && Boolean.TRUE.equals(catalogItemIdentifierUpdated)) {
            // TODO: use buyerRef.managedByNodeRef.getId() instead of buyerRef.getId()? Is the managedByNodeRef of a site = itself? (don't want parent of a site)
            Long recordsUpdated = catalogDao.updateCatalogItemIdentifier(updatedItem.buyerRef.managedByNodeRef.getId(), initialItem, updatedItem);
            logger.info("Updated catalogItemIdentifier for " + recordsUpdated.toString() + " additional records");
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

    private CatalogUpdateResult buildErrorResult(Catalog initialItem, Catalog updatedItem, Catalog databaseItem, List<Field> conflictingFields) {
        CatalogUpdateResult result = new CatalogUpdateResult();
        result.updatedFieldCount = 0;
        result.databaseCatalogItemRecord = objectMapper.getObject(CatalogItem.class, databaseItem);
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

    private FieldChange buildFieldChange(Catalog left, Catalog right, Field field) {
        FieldChange fieldChange = new FieldChange();
        fieldChange.fieldName = field.getName();
        String initialFieldType = null;
        String initialValue = null;
        try {
            Object obj = field.get(left);
            initialFieldType = getFieldType(field, obj);
            initialValue = getFieldValue(initialFieldType, obj);
        } catch (IllegalAccessException | IOException ex) {
            initialFieldType = STRING;
            initialValue = VALUE_ERROR;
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
            updatedValue = VALUE_ERROR;
        }
        fieldChange.updatedValue = updatedValue;

        return fieldChange;
    }

    private FieldValue buildFieldValue(Catalog item, Field field) {
        FieldValue fieldValue = new FieldValue();
        fieldValue.fieldName = field.getName();
        String fieldType = null;
        String value = null;
        try {
            Object obj = field.get(item);
            fieldType = getFieldType(field, obj);
            value = getFieldValue(fieldType, obj);
        } catch (IllegalAccessException | IOException ex) {
            fieldType = STRING;
            value = VALUE_ERROR;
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
                return STRING;
            } else {
                return OBJECT;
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
                case STRING:
                    return STRING;
                case "Boolean":
                    return "boolean";
                default:
                    return OBJECT;
            }
        }
    }

    private String getFieldValue(String fieldType, Object obj) throws IOException {
        if (obj != null) {
            if (OBJECT.equalsIgnoreCase(fieldType)) {
                return jsonUtility.serialize(obj);
            } else {
                return obj.toString();
            }
        } else {
            return "No Value";
        }
    }

    public ChangeHistory addCatalogChangeHistory(String updatedRecordId, Catalog left, Catalog right,
                                                 List<Field> changedFields, String operation) {
        ChangeHistory newChangeHistory = new ChangeHistory();

        newChangeHistory.changedRecordId = updatedRecordId;
        newChangeHistory.collectionName = "catalog";
        newChangeHistory.changedBy = getCurrentUser();
        newChangeHistory.operation = operation;

        List<FieldChange> updatedFields = new ArrayList<>();
        for (Field field : changedFields) {
            updatedFields.add(buildFieldChange(left, right, field));
        }
        newChangeHistory.fieldChanges = updatedFields;

        return catalogChangeHistoryManager.addHistory(newChangeHistory);
    }

    public List<Field> getAllModelFields() {
        return Arrays.asList(Catalog.class.getFields());
    }

    private Catalog createDefaultCatalogRecord() {
        Catalog catalog = new Catalog();

        catalog.catalogItemIdentifier = "";
        catalog.isActive = false;
        catalog.isElectronicHealthRecord = false;
        catalog.isPreferredSource = false;
        catalog.isStandardized = false;
        catalog.longDescription = "";
        catalog.shortDescription = "";
        catalog.itemPackaging = new PackagingDetail();
        catalog.buyerRef = null;
        catalog.commodityCodeRef = null;
        catalog.itemRef = null;
        catalog.sellerRef = null;
        catalog.price = null;
        catalog.priceEffectiveDate = null;
        catalog.priceExpireDate = null;
        catalog.pricingAgreementIdentifier = "";
        catalog.pricingAgreementType = "";
        catalog.sellerPackageQuantity = 0;
        catalog.sellerPackageUnit = "";
        catalog.sellerPackageUnitText = "";
        catalog.sellerProductIdentifier = "";
        catalog.customAttributes = null;
        catalog.sellerProductIdentifierType = null;
        catalog.leadTimeDays = null;
        catalog.minimumOrderQuantity = null;
        catalog.maximumOrderQuantity = null;
        catalog.multipleOrderQuantity = null;

        return catalog;
    }
}
