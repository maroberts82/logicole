package logicole.servers.abi;

import logicole.apis.abi.IAbiToSiteRecordLinkMicroserviceApi;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.ABiToSiteRecordLinkManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class AbiToSiteRecordLinkMicroservice extends Microservice implements IAbiToSiteRecordLinkMicroserviceApi {
    @Inject
    private ABiToSiteRecordLinkManager abiToSiteRecordLinkManager;

    public AbiToSiteRecordLinkMicroservice() {
        super("ABi To Site Record Link");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiToSiteRecordLinkManager;
    }

    @Override
    public Integer updateSiteCountForEnterpriseProductIdentifier(String enterpriseProductIdentifier, Integer siteCount) {
        return abiToSiteRecordLinkManager.updateSiteCountForEnterpriseProductIdentifier(enterpriseProductIdentifier, siteCount);
    }

    @Override
    public Integer updateStagingSiteCountForEnterpriseProductIdentifier(String enterpriseProductIdentifier, Integer siteCount) {
        return abiToSiteRecordLinkManager.updateStagingSiteCountForEnterpriseProductIdentifier(enterpriseProductIdentifier, siteCount);
    }

}
