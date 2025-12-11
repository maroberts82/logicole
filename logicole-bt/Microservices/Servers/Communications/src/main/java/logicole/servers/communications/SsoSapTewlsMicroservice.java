package logicole.servers.communications;

import logicole.apis.communications.ISsoSapTewlsMicroserviceApi;
import logicole.common.servers.servers.Microservice;
import logicole.servers.communications.business.SsoSapTewlsManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class SsoSapTewlsMicroservice extends Microservice implements ISsoSapTewlsMicroserviceApi {

    @Inject
    private SsoSapTewlsManager ssoSapTewlsManager;

    public SsoSapTewlsMicroservice() {
        super("SsoSapTewls");
    }

    @PostConstruct
    protected void postConstruct(){
        manager = ssoSapTewlsManager;
    }

    @Override
    public String getTewlsUrl() {
        return ssoSapTewlsManager.getTewlsUrl();
    }

    @Override
    public String getSapTewlsToken() {
        return ssoSapTewlsManager.getSapTewlsToken();
    }
}
