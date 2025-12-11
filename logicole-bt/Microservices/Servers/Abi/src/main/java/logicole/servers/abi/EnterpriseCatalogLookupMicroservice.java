package logicole.servers.abi;

import logicole.apis.abi.IEnterpriseCatalogLookupMicroserviceApi;
import logicole.common.datamodels.abi.Business;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.EnterpriseCatalogLookupDataManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EnterpriseCatalogLookupMicroservice extends Microservice implements IEnterpriseCatalogLookupMicroserviceApi {

    @Inject
    private EnterpriseCatalogLookupDataManager  enterpriseCatalogLookupDataManager;

    public EnterpriseCatalogLookupMicroservice() {
        super("Enterprise Catalog Lookup");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = enterpriseCatalogLookupDataManager;
    }


    @Override
    public Business getBusinessByName(String manufacturerName) {
        return enterpriseCatalogLookupDataManager.getBusinessByName(manufacturerName);
    }

    @Override
    public String getProvisionalEPI(String manufacturerName, String manufacturerCatalogNumber) {

        return enterpriseCatalogLookupDataManager.getProvisionalEPI(manufacturerName, manufacturerCatalogNumber) ;
    }
}
