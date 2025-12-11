package logicole.gateway.services.dmlss;

import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceSystemType;
import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceType;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.user.CurrentUser;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.remote.IDefaultRemoteApi;
import logicole.gateway.services.communications.CommunicationsSubmitRequestService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class DmlssExternalService extends BaseGatewayService<IDefaultRemoteApi> {
    @Inject
    CommunicationsSubmitRequestService communicationsSubmitRequestService;

    public DmlssExternalService()  {
        super("DmlssExternal");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public String acceptStatusFromDmlss(String name, String file) {
        HttpIncomingWrapper mockWrapper = new HttpIncomingWrapper();
        mockWrapper.trackingId = name;
        mockWrapper.interfaceType = EInterfaceType.XML;
        mockWrapper.interfaceSystem = EInterfaceSystemType.REACHBACK;
        mockWrapper.interfaceTransaction = "";
        mockWrapper.payload = file;
        mockWrapper.forSap = false;

        return communicationsSubmitRequestService.submitDmlssStatusForAcceptance(mockWrapper);
    }
}