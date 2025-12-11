package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.delta.DeltaRecord;
import logicole.common.datamodels.abi.staging.*;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.persistence.UpdateInformation;
import logicole.common.servers.persistence.query.UpdateOperations;

import java.lang.reflect.Field;
import java.util.*;
import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UpdateManager extends BaseManager {

    private static UpdateManager instance = null;

    public static UpdateManager getInstance() {
        if (instance == null) {
            instance = new UpdateManager();
        }
        return instance;
    }

    public UpdateInformation<AbiCatalogStaging> buildUpdateOperations(UpdateOperations ops, AbiCatalogStaging srcRec,
                                                                      AbiCatalogBase destRec, List<String> fieldsToIgnore, boolean includeNullDestFields) {
        List<ChangedField> changedFields = determineChangedFields(ops, srcRec, destRec, fieldsToIgnore, includeNullDestFields);
        UpdateInformation<AbiCatalogStaging> updateInfo = new UpdateInformation<>();
        updateInfo.updateOperations = ops;
        updateInfo.changedFields = changedFields;

        return updateInfo;
    }

    public UpdateInformation<AbiCatalogRecord> buildUpdateOperations(UpdateOperations ops, AbiCatalogRecord srcRec,
                                                                     AbiCatalogBase destRec, List<String> fieldsToIgnore, boolean includeNullDestFields) {
        List<ChangedField> changedFields = determineChangedFields(ops, srcRec, destRec, fieldsToIgnore, includeNullDestFields);
        UpdateInformation<AbiCatalogRecord> updateInfo = new UpdateInformation<>();
        updateInfo.updateOperations = ops;
        updateInfo.changedFields = changedFields;
        return updateInfo;
    }

    public UpdateInformation<DeltaRecord> buildUpdateOperations(UpdateOperations ops, DeltaRecord srcRec,
                                                                AbiCatalogBase destRec, List<String> fieldsToIgnore, boolean includeNullDestFields) {
        List<ChangedField> changedFields = determineChangedFields(ops, srcRec, destRec, fieldsToIgnore, includeNullDestFields);
        UpdateInformation<DeltaRecord> updateInfo = new UpdateInformation<>();
        updateInfo.updateOperations = ops;
        updateInfo.changedFields = changedFields;
        return updateInfo;
    }

    private List<ChangedField> determineChangedFields(UpdateOperations ops,
                                                      AbiCatalogBase srcRec,
                                                      AbiCatalogBase destRec,
                                                      List<String> fieldsToIgnore,
                                                      boolean includeNullDestFields) {
        Class c = srcRec.getClass();
        List<Field> fieldList = getAllModelFields(c);
        List<ChangedField> changedFields = new ArrayList<>();
        int updatedFieldCount = 0;
        try {
            for (Field currentField : fieldList) {
                String fieldName = currentField.getName();
                if ("_id".equals(fieldName)) {
                    continue;
                }
                if ((fieldsToIgnore != null) && (fieldsToIgnore.contains(fieldName))) {
                    continue;
                }
                currentField.setAccessible(true);
                Object destVal = currentField.get(destRec);

                if ((destVal == null) && (includeNullDestFields == false)){
                    continue;
                }

                Object srcVal = currentField.get(srcRec);
                if (valuesAreDifferent(destVal, srcVal) && fieldName.startsWith("_metadata") == false && ops != null) {
                    changedFields.add(new ChangedField(fieldName,
                            (srcVal == null) ? "null" : srcVal.toString(),
                            (destVal == null) ? "null" : destVal.toString()));
                    if ((destVal == null) || (isEmptyList(destVal))) {
                        ops.unset(fieldName);
                    } else {
                        ops.set(fieldName, destVal);
                    }
                    this.logger.debug("***** Setting fieldName (" + fieldName + ") to value: " +
                            ((destVal == null) ? "null" : destVal.toString()));
                    updatedFieldCount++;
                }
            }
        } catch (SecurityException | IllegalArgumentException | IllegalAccessException ex) {
            logger.error("Error building Update Operations: " + ex.getMessage());
        } finally {
            if (updatedFieldCount == 0) {
                ops = null;
            }
        }
        return changedFields;
    }

    public List<Field> getAllModelFields(Class aClass) {
        List<Field> fields = new ArrayList<>();
        do {
            Collections.addAll(fields, aClass.getDeclaredFields());
            aClass = aClass.getSuperclass();
        } while (aClass != null);
        return fields;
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

    private boolean isEmptyList(Object destVal) {
        boolean isEmptyList = false;
        if (destVal instanceof List) {
            List l = (List) destVal;
            isEmptyList = (l == null) || (l.isEmpty());
        }
        return isEmptyList;
    }

    public String getChangedFieldsString(List<ChangedField> changedFieldNames) {
        StringBuilder sb = new StringBuilder(100);

        if (changedFieldNames != null) {
            for (ChangedField field : changedFieldNames) {
                if (field.fieldName == null) {
                    continue;
                }
                switch (field.fieldName) {
                    case "approvalNote":
                    case "updatedDate":
                    case "recordStatus":
                    case "approvedBy":
                    case "publishedDate":
                        break;
                    default:
                        sb.append(field.fieldName);
                        sb.append(" (Before: ");
                        sb.append(field.previousValue);
                        sb.append(", After: ");
                        sb.append(field.newValue);
                        sb.append(")");
                        sb.append(", ");
                        break;
                }
            }
        }

        if (sb.length() > 0) {
            int start = sb.length() - 2;
            int end = sb.length() - 1;
            sb.delete(start, end);
        }

        String changedFieldsString = sb.toString().trim();
        if (changedFieldsString.isEmpty()) {
            changedFieldsString = null;
        }
        return changedFieldsString;
    }
}
