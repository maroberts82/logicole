package logicole.servers.abi.business.referencedata;

import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.UnspscCriticalItemCategoryMap;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.UnspscCriticalItemCategoryMapDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ReferenceDataManager extends BaseManager {

    @Inject
    private UnspscCriticalItemCategoryMapDao unspscCriticalItemCategoryMapDao;

    public CriticalItemCategoryRef getCriticalItemCategoryByUnspscCode(Integer unspscCode) {
        UnspscCriticalItemCategoryMap ucicm = unspscCriticalItemCategoryMapDao.findByUnspscCode(unspscCode);
        if (ucicm != null){
            return ucicm.criticalItemCategoryRef;
        } else {
            return null;
        }
    }
}