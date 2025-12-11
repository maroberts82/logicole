package logicole.servers.abi;

import logicole.apis.abi.item.IItemTaskRequestMicroserviceApi;
import logicole.apis.abi.item.IItemUploadMicroserviceApi;
import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.item.ItemTaskRequestManager;
import logicole.servers.abi.business.item.ItemUploadManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class ItemTaskRequestMicroservice extends Microservice implements IItemTaskRequestMicroserviceApi {
    @Inject
    private ItemTaskRequestManager itemTaskRequestManager;

    public ItemTaskRequestMicroservice() {
        super("Item Task Request");
    }

    @Override
    public List<ItemTaskRequest> getAllItemTaskRequests() {
        return itemTaskRequestManager.getAllItemTaskRequests();
    }

    @Override
    public Integer deleteTaskRequest(String id) {
        return itemTaskRequestManager.deleteTaskRequest(id);
    }
    
    @Override
    public ItemTaskRequest saveRequest(ItemTaskRequest request) {
        return itemTaskRequestManager.saveRequest(request);
    }

    @Override
    public ItemTaskRequest updateStatus(String id, String status) {
        return itemTaskRequestManager.updateStatus(id, status);
    }

    @Override
    public ItemTaskRequest addInformationMessage(String id, String category, String message) {
        return itemTaskRequestManager.addInformationMessage(id, category, message);
    }

    @Override
    public ItemTaskRequest addErrorMessage(String id, String category, String message) {
        return itemTaskRequestManager.addErrorMessage(id, category, message);
    }

    @Override
    public ItemTaskRequest addException(String id, String category, Exception exception) {
        return itemTaskRequestManager.addException(id, category, exception);
    }
}
