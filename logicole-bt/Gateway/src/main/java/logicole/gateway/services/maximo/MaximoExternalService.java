package logicole.gateway.services.maximo;

import logicole.common.datamodels.communications.maximo.MaximoDocument;
import logicole.common.datamodels.communications.transmitproperty.LogiColeAuthToken;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.datamodels.user.LoginCredential;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.remote.IDefaultRemoteApi;
import logicole.gateway.services.communications.CommunicationsSubmitRequestService;
import logicole.gateway.services.user.UserService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class MaximoExternalService extends BaseGatewayService<IDefaultRemoteApi> {
    @Inject
    CommunicationsSubmitRequestService communicationsSubmitRequestService;

    @Inject
    UserService userService;

    public MaximoExternalService() {
        super("Maximo");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public String acceptMaximoWorkOrder(MaximoDocument workOrder) {
        return communicationsSubmitRequestService.submitMaximoWorkOrderForValidation(workOrder);
    }

    public LogiColeAuthToken getLogicoleAuthToken() {
        LogiColeAuthToken logiColeAuthToken = new LogiColeAuthToken();
        LoginCredential loginCredential;

        loginCredential = userService.logIn();
        logiColeAuthToken.authctoken = loginCredential.getJsonWebToken();

        return logiColeAuthToken;
    }
}
