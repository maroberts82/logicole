package logicole.common.datamodels.asset.management;

import logicole.common.datamodels.abi.staging.CommodityClass;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.product.Capacity;

import java.util.ArrayList;
import java.util.List;

public class AssetProduct {
    public String catalogNumber;
    public String modelNumber;
    public Capacity capacity;
    public Integer lifeExpectancyInYears;  // Also in Condition Information
    public ERiskFactor riskFactor;
    public List<Specification> specifications = new ArrayList<>();  // Also in Features
    public AssemblyCategoryRef assemblyCategoryRef;
    public ManufacturerRef manufacturerRef;
    public NomenclatureRef nomenclatureRef;  // Also in Asset
    public CommodityClass commodityClass;

}