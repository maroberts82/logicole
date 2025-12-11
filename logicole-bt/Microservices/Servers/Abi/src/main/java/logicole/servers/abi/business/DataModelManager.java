package logicole.servers.abi.business;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.staging.UpdateManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.lang.reflect.Field;
import java.util.List;

@ApplicationScoped
public class DataModelManager extends BaseManager {
    @Inject
    private UpdateManager updateManager;

    private static DataModelManager instance = null;

    public static DataModelManager getInstance() {
        if (instance == null) {
            instance = new DataModelManager();
        }
        return instance;
    }

    public boolean dataObjectsAreEqual(AbiCatalogBase leftRecord, AbiCatalogBase rightRecord, List<String> fieldsToIgnore) {
        boolean dataObjectsAreEqual = true;
        try {
            for (Field currentField : updateManager.getAllModelFields(AbiCatalogBase.class)) {
                String fieldName = currentField.getName();
                if (fieldsToIgnore.contains(fieldName)) {
                    continue;
                }
                currentField.setAccessible(true);
                Object leftVal = currentField.get(leftRecord);
                Object rightVal = currentField.get(rightRecord);
                if (updateManager.valuesAreDifferent(leftVal, rightVal)) {
                    dataObjectsAreEqual = false;
                    break;
                }
            }
        } catch (SecurityException | IllegalArgumentException | IllegalAccessException ex) {
            logger.error("Error in DataModelManager.dataObjectsAreEqual(): " + ex.getMessage());
        }
        return dataObjectsAreEqual;
    }
}
