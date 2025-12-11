package logicole.common.datamodels.abi.staging;

public class ABiManagerBuilder {

    public AbiCatalogStaging existingRecord;
    public AbiCatalogStaging recordToUpdate;

    public ABiManagerBuilder() {
    }

    public ABiManagerBuilder(AbiCatalogStaging existingRecord, AbiCatalogStaging recordToUpdate) {
        this.existingRecord = existingRecord;
        this.recordToUpdate = recordToUpdate;
    }
}
