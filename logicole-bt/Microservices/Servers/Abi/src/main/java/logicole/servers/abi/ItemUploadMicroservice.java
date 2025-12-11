package logicole.servers.abi;

import logicole.apis.abi.item.IItemUploadMicroserviceApi;
import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.item.ItemUploadManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.io.IOException;

@ApplicationScoped
public class ItemUploadMicroservice extends Microservice implements IItemUploadMicroserviceApi {
    @Inject
    private ItemUploadManager itemUploadManager;

    public ItemUploadMicroservice() {
        super("Item Upload");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = itemUploadManager;
    }

    @Override
    public ItemTaskRequest processUploadRequest(String requestId, String filePath) {
        return itemUploadManager.processUploadRequest(requestId, filePath);
    }
}
