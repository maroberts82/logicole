package logicole.servers.abi.business;

import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiCatalogRecordDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import logicole.servers.abi.dao.staging.MmcProductIdentifierMapDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class SiteCatalogRequestManager extends BaseManager {

    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;

    @Inject
    private AbiCatalogRecordDao abiCatalogRecordDao;

    @Inject
    private MmcProductIdentifierMapDao mmcProductIdentifierMapDao;

    public AbiCatalogStaging getByMmcProductIdentifier(int mmcProductIdentifier) {
        return abiCatalogStagingDao.getByMmcProductIdentifier(mmcProductIdentifier);
    }

    public AbiCatalogStaging getScriptProStagingRecord(String ndc) {
        return abiCatalogStagingDao.getScriptProStagingRecord(ndc);
    }

    public Integer getNewMmcProductIdentifier(Integer oldMmcProductIdentifier) {
        return mmcProductIdentifierMapDao.getNewMmcProductIdentifier(oldMmcProductIdentifier);
    }

    public AbiCatalogStaging getByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return abiCatalogStagingDao.getByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    public AbiCatalogRecord findByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return abiCatalogRecordDao.findByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

}
