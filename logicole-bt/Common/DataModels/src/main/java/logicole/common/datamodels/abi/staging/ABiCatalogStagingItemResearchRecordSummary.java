package logicole.common.datamodels.abi.staging;

import java.util.ArrayList;
import java.util.List;

public class ABiCatalogStagingItemResearchRecordSummary {
    public String enterpriseProductIdentifier;
    public String manufacturer;
    public String manufacturerCatalogNumber;
    public List<Integer> mmcProductIdentifiers = new ArrayList<>();

    public ABiCatalogStagingItemResearchRecordSummary(AbiCatalogStaging stagingRecord) {
        this.enterpriseProductIdentifier = stagingRecord.enterpriseProductIdentifier;
        this.manufacturer = stagingRecord.manufacturer;
        this.manufacturerCatalogNumber = stagingRecord.manufacturerCatalogNumber;
        this.mmcProductIdentifiers.addAll(stagingRecord.mmcProductIdentifiers);
    }

    public ABiCatalogStagingItemResearchRecordSummary() {
    }
}
