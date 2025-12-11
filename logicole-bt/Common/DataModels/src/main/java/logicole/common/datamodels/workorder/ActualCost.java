package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ActualCost {
    public String actualCostId;
    public AssetRef assetRef;
    public CostSummary costSummary;
    public Float laborHours;
    @LcJsonFormatDate
    public Date servicePerformedDate;
    public EWorkOrderCostType costType;
    public boolean isProrated;
    public boolean isLaborCostOverride;
}
