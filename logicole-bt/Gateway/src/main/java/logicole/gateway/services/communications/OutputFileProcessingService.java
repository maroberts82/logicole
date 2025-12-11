package logicole.gateway.services.communications;

import logicole.apis.communications.IOutputFileProcessingMicroserviceApi;
import logicole.common.datamodels.communications.CommunicationRequest;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.common.BaseGatewayService;

import java.io.IOException;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class OutputFileProcessingService extends BaseGatewayService<IOutputFileProcessingMicroserviceApi> {

    public OutputFileProcessingService(){
        super("OutputFileProcessing");
    }

    @Inject
    private JSONUtil jsonUtil;

    public CurrentUser getCurrentUser() {
        CurrentUser currentUser = currentUserBT.getCurrentUser();
        return currentUser;
    }

    public void sendFileData(CommunicationRequest communicationRequest) throws IOException {

        String input = jsonUtil.serialize(communicationRequest);
        String id = currentUserBT.getCurrentUser().profile.getId();
        logger.info("id - {} sent output request {}", id, input);
    }
}