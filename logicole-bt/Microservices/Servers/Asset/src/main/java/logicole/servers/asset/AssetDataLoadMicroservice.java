package logicole.servers.asset;

import logicole.apis.asset.IAssetDataLoadMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.AssetDataLoadManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class AssetDataLoadMicroservice extends Microservice implements IAssetDataLoadMicroserviceApi {

    private static final String FROM = "LogiCole-AutomatedEmail@DoNotReply";
    @Inject
    private AssetDataLoadManager assetDataLoadManager;

    public AssetDataLoadMicroservice() {
        super("Asset Data Load");
    }

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = assetDataLoadManager;
    }

    @Override
    public String getUserName() {
        return assetDataLoadManager.getUserName();
    }

}
