package logicole.servers.abi.dao.item;

import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.datamodels.abi.item.ItemTaskRequestDetail;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.UpdateOperations;
import logicole.servers.abi.dao.BaseAbiDao;

import javax.enterprise.context.Dependent;
import java.util.Date;

@Dependent
public class ItemTaskRequestDao extends BaseAbiDao<ItemTaskRequest> {

    private static final String COLLECTION_NAME = "ItemTaskRequest";

    private static final String STATUS = "status";
    private static final String DETAILS = "details";

    public ItemTaskRequestDao() {
        super(ItemTaskRequest.class, COLLECTION_NAME);
    }

    public ItemTaskRequest updateStatus(String id, String status) {
        UpdateOperations ops = this.getDatabaseOperation();
        ops.set(STATUS, status);
        ItemTaskRequest updatedItemTaskRequest = findOneAndUpdate(id, ops);
        return updatedItemTaskRequest;
    }

    public ItemTaskRequest addDetail(String id, String category, String detailLevel, String message) {
        ItemTaskRequestDetail detail = createDetail(detailLevel, category, detailLevel, message);

        UpdateOperations ops = this.getDatabaseOperation();
        ops.push(DETAILS, detail);
        ItemTaskRequest updatedItemTaskRequest = findOneAndUpdate(id, ops);
        return updatedItemTaskRequest;
    }

    public ItemTaskRequest addException(String id, String category, String message, Exception ex) {
        String exceptionText = StringUtil.getExceptionText(ex, true);
        ItemTaskRequestDetail detail = createDetail("Exception", category, ItemTaskRequestDetail.ERROR, message, exceptionText);

        UpdateOperations ops = this.getDatabaseOperation();
        ops.push(DETAILS, detail);
        ItemTaskRequest updatedItemTaskRequest = findOneAndUpdate(id, ops);
        return updatedItemTaskRequest;
    }

    private ItemTaskRequestDetail createDetail(String requestId, String category, String detailLevel, String message) {
        return createDetail(requestId, category, detailLevel, message,null);
    }

    private ItemTaskRequestDetail createDetail(String requestId, String category, String detailLevel, String message, String exceptionText) {
        ItemTaskRequestDetail detail = new ItemTaskRequestDetail();
        detail.entryDate = new Date();
        detail.category = category;
        detail.requestId = requestId;
        detail.detailLevel = detailLevel;
        detail.message = message;
        detail.exceptionText = exceptionText;
        return detail;
    }
}
