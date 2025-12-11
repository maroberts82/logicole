package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.staging.*;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.persistence.UpdateInformation;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class AbiUpdateRecordManager extends BaseManager {

    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private PostProcessManager postProcessManager;

    public AbiCatalogStaging updateRecord(List<String> fieldsToIgnore, ABiManagerBuilder aBiManagerBuilder) {
        postProcessManager.postProcessRecord(aBiManagerBuilder.recordToUpdate);
        logger.info("*** AbiUpdateRecordManager.updateRecord: " + aBiManagerBuilder.recordToUpdate.enterpriseProductIdentifier);
        abiCatalogStagingDao.updateRecord(aBiManagerBuilder.existingRecord, aBiManagerBuilder.recordToUpdate, fieldsToIgnore, true);
        return abiCatalogStagingDao.findById(aBiManagerBuilder.recordToUpdate.getId());
    }

    public List<ChangedField> updateRecordIgnoreFields(AbiCatalogStagingRecordWrapper wrapper) {
        // postProcessManager.postProcessRecord(wrapper.updatedRecord);
        logger.info("AbiUpdateRecordManager.updateRecordIgnoreFields" + wrapper.updatedRecord.enterpriseProductIdentifier);
        UpdateInformation<AbiCatalogStaging> updateInfo =
                abiCatalogStagingDao.updateRecord(wrapper.sourceRecord, wrapper.updatedRecord, wrapper.fieldsToIgnore, true);
        return updateInfo.changedFields;
    }
}