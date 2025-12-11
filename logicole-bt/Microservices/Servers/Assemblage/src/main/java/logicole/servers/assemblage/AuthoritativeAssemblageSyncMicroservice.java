package logicole.servers.assemblage;

import logicole.apis.assemblage.IAuthoritativeAssemblageSyncMicroserviceApi;
import logicole.common.servers.servers.Microservice;
import logicole.servers.assemblage.business.AuthoritativeAssemblageSyncManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class AuthoritativeAssemblageSyncMicroservice extends Microservice implements IAuthoritativeAssemblageSyncMicroserviceApi {

    @Inject
    private AuthoritativeAssemblageSyncManager authoritativeAssemblageSyncManager;

    public AuthoritativeAssemblageSyncMicroservice() {
        super("AuthoritativeAssemblageSync");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = authoritativeAssemblageSyncManager;
    }

    @Override
    public void syncAuthoritativeAssemblages() {
        authoritativeAssemblageSyncManager.syncAuthoritativeAssemblages();
    }
}
