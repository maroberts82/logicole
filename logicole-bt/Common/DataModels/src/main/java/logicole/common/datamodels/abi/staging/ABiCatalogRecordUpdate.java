package logicole.common.datamodels.abi.staging;

import java.util.Set;

public class ABiCatalogRecordUpdate {
    public Set<String> epiSet;
    public AbiCatalogRecord abiCatalogRecord;
    public Boolean syncProduct = false;

    public ABiCatalogRecordUpdate() {
    }

    public ABiCatalogRecordUpdate(Set<String> epiSet, AbiCatalogRecord abiCatalogRecord, Boolean syncProduct ) {
        this.epiSet = epiSet;
        this.abiCatalogRecord = abiCatalogRecord;
        this.syncProduct = syncProduct;
    }
}
