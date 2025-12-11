package logicole.common.datamodels.space.cobie.export;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.management.ECalendarType;
import logicole.common.datamodels.asset.management.Features;
import logicole.common.datamodels.space.SpaceRef;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetCOBieExportDetails extends AssetCOBieExportNomenclature {
    public String assetIdentifier;
    public String manufacturerName;
    public String modelNumber;
    public String warrantyVendor;
    public Integer warrantyPartsDuration;
    public ECalendarType warrantyPartsCalendarType;
    public Integer warrantyLaborDuration;
    public ECalendarType warrantyLaborCalendarType;
    public MonetaryValue replacementCost;
    public Integer lifeExpectancyInYears;
    public List<SpaceRef> spaceRefList;
    public String serialNumber;
    public Date installDate;
    public Date warrantyBeginDate;
    public String catalogNumber;
    public String barCode;
    public String purchaseOrderNumber;
    public MonetaryValue acquisitionCost;
    public Features features;
}
