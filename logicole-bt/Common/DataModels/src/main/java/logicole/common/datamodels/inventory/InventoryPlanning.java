package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.annotations.LcJsonFormatDate;
import logicole.common.datamodels.PersistedEntity;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryPlanning extends PersistedEntity  {
    public ELevelingMethod levelingMethod;
    public ELevelingType currentLevelType;
    public ELevelingType recommendedLevelType;
    public ELevelingType priorLevelType;

    public int currentLevel;
    public int recommendedLevel;
    public int priorLevel;

    public int currentReorder;
    public int recommendedReorder;
    public int priorReorder;

    public List<InventoryDemand> inventoryDemand;
    public List<InventoryPipeline> inventoryPipeline;

    public InventoryRecordRef inventoryRecordRef;
    public List<String> itemLocationIdentifiersList;

    @LcJsonFormatDate
    public Date recommendedDate;
    @LcJsonFormatDate
    public Date historyBeginDate;

    public int totalUsage;
    public int annualUsage;
    public double dailyDemandRate;
    public MonetaryValue annualSales;

    public InventoryPlanning() {

    }


}
