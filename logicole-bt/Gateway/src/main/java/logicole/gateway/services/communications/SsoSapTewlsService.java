package logicole.gateway.services.communications;

import logicole.apis.communications.ISsoSapTewlsMicroserviceApi;
import logicole.gateway.common.BaseGatewayService;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class SsoSapTewlsService extends BaseGatewayService<ISsoSapTewlsMicroserviceApi> {

    public SsoSapTewlsService() {
        super("SsoSapTewls");
    }

    public String getTewlsUrl() {
        return microservice.getTewlsUrl();
    }

    public String getSapTewlsToken() {
        return microservice.getSapTewlsToken();
    }

}
