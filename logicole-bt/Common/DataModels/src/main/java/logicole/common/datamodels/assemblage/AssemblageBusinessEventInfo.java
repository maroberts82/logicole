package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.inventory.InventoryRecord;


@JsonIgnoreProperties(ignoreUnknown = true)
public class AssemblageBusinessEventInfo {
    public Assemblage assemblage;
    public InventoryRecord inventoryRecord;
    public String businessEventType;
    public int quantity;
    public String reasonCode;
    public String reasonText;
    public String stratificationName;
    public String legacyCode;
}
