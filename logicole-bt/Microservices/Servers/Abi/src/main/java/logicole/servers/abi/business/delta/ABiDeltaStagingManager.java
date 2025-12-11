package logicole.servers.abi.business.delta;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.delta.DeltaStagingRecord;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.dao.delta.ABiDeltaStagingRecordDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ABiDeltaStagingManager extends BaseManager {

    @Inject
    private ABiDeltaStagingRecordDao abiDeltaStagingRecordDao;
    @Inject
    private PostProcessManager postProcessManager;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  abiDeltaStagingRecordDao;
    }

    public DeltaStagingRecord processImportedDeltaRecord(DeltaStagingRecord recordToUpdate) throws ApplicationException {
        recordToUpdate = (DeltaStagingRecord) postProcessManager.postProcessImport((AbiCatalogBase) recordToUpdate);
        abiDeltaStagingRecordDao.update(recordToUpdate);

        return recordToUpdate;
    }
}
