package logicole.servers.abi;

import logicole.apis.abi.ISiteCatalogRequestMicroserviceApi;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.SiteCatalogRequestManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class SiteCatalogRequestMicroservice extends Microservice implements ISiteCatalogRequestMicroserviceApi {
    @Inject
    private SiteCatalogRequestManager siteCatalogRequestManager;

    public SiteCatalogRequestMicroservice() {
        super("ABi Site Catalog Request");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = siteCatalogRequestManager;
    }

    @Override
    public AbiCatalogStaging getByMmcProductIdentifier(int mmcProductIdentifier) {
        return siteCatalogRequestManager.getByMmcProductIdentifier(mmcProductIdentifier);
    }

    @Override
    public AbiCatalogStaging getScriptProStagingRecord(String ndc) {
        return siteCatalogRequestManager.getScriptProStagingRecord(ndc);
    }

    @Override
    public Integer getNewMmcProductIdentifier(Integer oldMmcProductIdentifier) {
        return siteCatalogRequestManager.getNewMmcProductIdentifier(oldMmcProductIdentifier);
    }

    @Override
    public AbiCatalogStaging getByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return siteCatalogRequestManager.getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    @Override
    public AbiCatalogRecord findByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return siteCatalogRequestManager.findByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

}
