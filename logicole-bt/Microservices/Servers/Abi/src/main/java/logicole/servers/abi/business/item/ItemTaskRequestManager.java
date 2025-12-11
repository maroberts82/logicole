package logicole.servers.abi.business.item;

import logicole.common.datamodels.abi.item.CatalogImportData;
import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.datamodels.abi.item.ItemTaskRequestDetail;
import logicole.common.general.util.ListUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.abi.dao.item.CatalogImportDataDao;
import logicole.servers.abi.dao.item.ItemTaskRequestDao;
import org.apache.commons.lang3.ArrayUtils;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class ItemTaskRequestManager extends BaseManager {
    @Inject
    private ItemTaskRequestDao itemTaskRequestDao;
    @Inject
    private CatalogImportDataDao catalogImportDataDao;

    public List<ItemTaskRequest> getAllItemTaskRequests() {
        return itemTaskRequestDao.findAll();
    }

    public Integer deleteTaskRequest(String id) {
        itemTaskRequestDao.deleteById(id);
        deleteCatalogImportDataByRequestId(id);
        return 1;
    }

    public ItemTaskRequest saveRequest(ItemTaskRequest request) {
        return itemTaskRequestDao.save(request);
    }

    public ItemTaskRequest updateStatus(String id, String status) {
        return itemTaskRequestDao.updateStatus(id, status);
    }

    public ItemTaskRequest addDetail(String id, String category, String detailLevel, String message) {
        return itemTaskRequestDao.addDetail(id, category, detailLevel, message);
    }

    public ItemTaskRequest addInformationMessage(String id, String category, String message) {
        return itemTaskRequestDao.addDetail(id, category, ItemTaskRequestDetail.INFORMATION, message);
    }

    public ItemTaskRequest addErrorMessage(String id, String category, String message) {
        return itemTaskRequestDao.addDetail(id, category, ItemTaskRequestDetail.ERROR, message);
    }

    public ItemTaskRequest addException(String id, String category, Exception exception) {
        return addException(id, category, "Processing error: " + exception.getMessage(),
                exception);
    }

    public ItemTaskRequest addException(String id, String category, String message, Exception exception) {
        return itemTaskRequestDao.addException(id, category, message, exception);
    }


    private Integer deleteCatalogImportDataByRequestId(String requestId) {
        List<CatalogImportData> results = catalogImportDataDao.getCatalogImportDataByRequestId(requestId);
        Integer numDeleted = 0;
        if (!ListUtil.isEmpty(results)) {
            List<ObjectId> idList = new ArrayList<>();
            for (CatalogImportData cid : results) {
                idList.add(new ObjectId(cid.getId()));
            }
            catalogImportDataDao.deleteByIds(idList);
            numDeleted = idList.size();
        }
        return numDeleted;
    }

}
