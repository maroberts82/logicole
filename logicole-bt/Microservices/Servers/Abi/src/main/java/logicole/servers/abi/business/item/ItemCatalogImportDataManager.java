package logicole.servers.abi.business.item;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.datamodels.abi.item.CatalogImportData;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.general.constants.DateAndTime;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.dao.item.CatalogImportDataDao;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.lang.reflect.Field;
import java.util.*;

@ApplicationScoped
public class ItemCatalogImportDataManager extends BaseManager {
    @Inject
    private CatalogImportDataDao catalogImportDataDao;

    public List<CatalogImportData> getAllCatalogImportData() {
        return catalogImportDataDao.findAll();
    }

    public List<Date> getRequestDateList() {
        List<Date> requestDates = catalogImportDataDao.distinctWhereExists(Date.class, "requestDate");
        return requestDates;
    }

    public List<CatalogImportData> getCatalogImportDataByRequestDate(Date requestDate) {
        return catalogImportDataDao.findByRequestDate(requestDate);
    }

    public CatalogImportData getCatalogImportDataById(String id) {
        return catalogImportDataDao.findById(id);
    }

    public List<CatalogImportData> getCatalogImportDataByRequestName(String requestName) {
        return catalogImportDataDao.getCatalogImportDataByRequestName(requestName);
    }

    public List<CatalogImportData> getCatalogImportDataByRequestId(String requestId) {
        return catalogImportDataDao.getCatalogImportDataByRequestId(requestId);
    }

    public CatalogImportData updateCatalogImportData(CatalogImportData catalogUploadData) {
        // TODO: Need to do a findOneAndUpdate here - figure out the build operations
        CatalogImportData databaseRecord = catalogImportDataDao.findById(catalogUploadData.getId());
        UpdateOperations<CatalogImportData> ops = getUpdateOperations(databaseRecord, catalogUploadData);
        catalogUploadData = catalogImportDataDao.findOneAndUpdate(catalogUploadData.getId(), ops);
        return catalogUploadData;
    }

    public List<CatalogImportData> getCatalogImportDataByIds(List<String> idsToProcess) {
        List<CatalogImportData> catalogImportData = catalogImportDataDao.findByIds(idsToProcess);
        return catalogImportData;
    }

    public Integer deleteCatalogImportDataByIdList(List<String> idsToDelete) {
        List<ObjectId> objectIdsToDelete = new ArrayList<>();
        for (String id : idsToDelete) {
            objectIdsToDelete.add(new ObjectId(id));
        }
        catalogImportDataDao.deleteByIds(objectIdsToDelete);
        return objectIdsToDelete.size();
    }

    private UpdateOperations<CatalogImportData> getUpdateOperations(CatalogImportData databaseRecord, CatalogImportData catalogUploadData) {
        UpdateOperations<CatalogImportData> ops = catalogImportDataDao.getDatabaseOperation();

        List<Field> fieldList = Arrays.asList(CatalogImportData.class.getFields());
        for (Field field : fieldList) {
            try {
                Object leftVal = field.get(databaseRecord);
                Object rightVal = field.get(catalogUploadData);
                if (valuesAreDifferent(leftVal, rightVal)) {
                    if (Objects.isNull(rightVal)) {
                        ops.unset(field.getName());
                    } else {
                        ops.set(field.getName(), rightVal);
                    }
                }
            } catch (IllegalAccessException e) {
                throw new ApplicationException("Error getting changed fields.", e);
            }
        }
        return ops;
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


}
