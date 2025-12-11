package logicole.common.datamodels.abi.staging;

import java.util.List;

public class AbiCatalogStagingRecordWrapper {

    public AbiCatalogStaging sourceRecord;
    public AbiCatalogStaging updatedRecord;
    public List<String> fieldsToIgnore;

    public AbiCatalogStagingRecordWrapper() {

    }

    public AbiCatalogStagingRecordWrapper(AbiCatalogStaging sourceRecord, AbiCatalogStaging updatedRecord, List<String> fieldsToIgnore) {
        this.sourceRecord = sourceRecord;
        this.updatedRecord = updatedRecord;
        this.fieldsToIgnore = fieldsToIgnore;
    }
}
