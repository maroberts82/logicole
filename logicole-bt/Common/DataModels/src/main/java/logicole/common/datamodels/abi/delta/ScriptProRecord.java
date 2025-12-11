package logicole.common.datamodels.abi.delta;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ScriptProRecord {

    public String SPDrugCode;
    public String productType;
    public String packageCode;
    public Integer genericID;
    public String genericName;
    public String strength;
    public String unit;
    public String dosageForm;
    public String distributorName;
    public String additionalDesc;
    public String category;
    public String deaSchedule;
    public String storageType;
    public String brandType;
    public String offMarket;
    public String labelName;
    public String brandName;
    public String productLine;
    public String packageType;
    public Double innerQty;
    public String gtin;
    public String barcode;
    public String barcode2;
    public String barcode3;
    public String metricUnit;
    public Double metricQty;
    public String status;
    public String productComposition;
    public String productSubstituteGroup;

    public String catalogSource;
    ;

    public ScriptProRecord() {
    }
}
