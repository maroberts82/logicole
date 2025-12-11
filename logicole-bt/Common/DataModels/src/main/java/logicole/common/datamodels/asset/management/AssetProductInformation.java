package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;

public class AssetProductInformation {
    public String catalogNumber;
    public String modelNumber;
    public Integer lifeExpectancyInYears;
//    public RiskFactor riskFactor;
    public ManufacturerRef manufacturerRef;
    public NomenclatureRef nomenclatureRef;  // Also in Asset
//    public CommodityClass commodityClass;
}
