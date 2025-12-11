package logicole.common.datamodels.abi.staging;

public class ABiCatalogStagingRecordSummary {
    public String id;
    public String enterpriseProductIdentifier;
    public String manufacturer;
    public String manufacturerCatalogNumber;
    public String ndc;
    public String commonModel;
    public String shortItemDescription;
    public String productStatus;
    public String catalogSource;
    public String recordStatus;

    public ABiCatalogStagingRecordSummary(AbiCatalogStaging record) {
        this.id = record.getId();
        this.enterpriseProductIdentifier = record.enterpriseProductIdentifier;
        this.manufacturer = record.manufacturer;
        this.manufacturerCatalogNumber = record.manufacturerCatalogNumber;
        this.ndc = record.ndc;
        this.commonModel = record.commonModel;
        this.shortItemDescription = record.shortItemDescription;
        this.productStatus = record.productStatus;
        this.catalogSource = record.catalogSource;
        this.recordStatus = record.recordStatus;
    }

    public ABiCatalogStagingRecordSummary() {
    }
}
