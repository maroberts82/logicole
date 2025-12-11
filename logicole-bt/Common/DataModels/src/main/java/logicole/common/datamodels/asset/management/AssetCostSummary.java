package logicole.common.datamodels.asset.management;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AssetCostSummary {
    public MonetaryValue currentYearMaintenanceCost = new MonetaryValue(0.00);
    public Float currentYearMaintenanceHours = (float) 0;
    public MonetaryValue currentYearRepairCost = new MonetaryValue(0.00);
    public Float currentYearRepairHours = (float) 0;
    public MonetaryValue allYearsMaintenanceCost = new MonetaryValue(0.00);
    public Float allYearsMaintenanceHours = (float) 0;
    public MonetaryValue allYearsRepairCost = new MonetaryValue(0.00);
    public Float allYearsRepairHours = (float) 0;
}
