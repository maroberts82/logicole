package logicole.gateway.services.communications;

import logicole.common.datamodels.communications.transmitproperty.LogiColeAuthToken;
import logicole.common.datamodels.user.LoginCredential;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.remote.IDefaultRemoteApi;
import logicole.gateway.services.user.UserService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class TokenManagerService extends BaseGatewayService<IDefaultRemoteApi> {
    @Inject
    private UserService userService;

    public TokenManagerService() { super("TokenManager"); }

    public LogiColeAuthToken getLogiColeAuthToken() {
        LogiColeAuthToken logiColeAuthToken = new LogiColeAuthToken();
        LoginCredential loginCredential;

        loginCredential = userService.logIn();
        logiColeAuthToken.authctoken = loginCredential.getJsonWebToken();

        return logiColeAuthToken;
    }
}
