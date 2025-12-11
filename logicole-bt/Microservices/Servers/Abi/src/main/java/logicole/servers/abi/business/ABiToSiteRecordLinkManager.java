package logicole.servers.abi.business;

import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiCatalogRecordDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ABiToSiteRecordLinkManager extends BaseManager {

    @Inject
    private AbiCatalogRecordDao abiCatalogRecordDao;
    @Inject
    private AbiCatalogStagingDao abiStagingCatalogRecordDao;

    public Integer updateSiteCountForEnterpriseProductIdentifier(String enterpriseProductIdentifier, Integer siteCount) {
        return abiCatalogRecordDao.updateSiteCountForEnterpriseProductIdentifier(enterpriseProductIdentifier, siteCount);
    }

    public Integer updateStagingSiteCountForEnterpriseProductIdentifier(String enterpriseProductIdentifier, Integer siteCount) {
        return abiStagingCatalogRecordDao.updateSiteCountForEnterpriseProductIdentifier(enterpriseProductIdentifier, siteCount);
    }
}