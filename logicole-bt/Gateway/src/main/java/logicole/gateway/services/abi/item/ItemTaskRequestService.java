package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemTaskRequestMicroserviceApi;
import logicole.common.datamodels.abi.item.ItemTaskRequest;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.EDateTimeFormat;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class ItemTaskRequestService extends BaseGatewayService<IItemTaskRequestMicroserviceApi> {
    @Inject
    private JmsClient jmsClient;

    public static final String ITEM_TASK_MESSAGE = "ItemTask";

    public ItemTaskRequestService() {
        super("Item");
    }

    public List<ItemTaskRequest> getAllItemTaskRequests() {
        return microservice.getAllItemTaskRequests();
    }

    public Integer deleteTaskRequest(String id) {
        return microservice.deleteTaskRequest(id);
    }

    public ItemTaskRequest saveRequest(ItemTaskRequest request) {
        return microservice.saveRequest(request);
    }

    public ItemTaskRequest updateStatus(String id, String status) {
        return microservice.updateStatus(id, status);
    }

    public ItemTaskRequest addInformationMessage(String id, String category, String message) {
        return microservice.addInformationMessage(id, category, message);
    }

    public ItemTaskRequest addErrorMessage(String id, String category, String message) {
        return microservice.addErrorMessage(id, category, message);
    }

    public ItemTaskRequest addException(String id, String category, Exception ioe) {
        return microservice.addException(id, category, ioe);
    }

    public void sendRequest(ItemTaskRequest request) {
        try {
            JSONUtil ju = new JSONUtil();
            String requestJSON = ITEM_TASK_MESSAGE + ":" + ju.serialize(request);
            jmsClient.sendTextMessageToQueue(requestJSON, "ABiStagingRequestBroker", JmsClient.BUSINESS_EVENT, null);
        } catch (IOException ex) {
            throw new FatalProcessingException("Error: Could not send request: " + ex.getMessage(), ex);
        }
    }

    public String generateRequestName(String uploadCatalogData) {
        return uploadCatalogData + "." + EDateTimeFormat.DATE_TIME_PATTERN_YYYYMMYDD_HHMMSS.format(new Date());
    }
}
