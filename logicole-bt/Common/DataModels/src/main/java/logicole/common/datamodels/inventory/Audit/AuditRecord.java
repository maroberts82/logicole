package logicole.common.datamodels.inventory.Audit;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuditRecord  {
    public String id;
    public InventoryAuditRef invAuditRef;
    public String inventoryRecordId;
    public String itemLocationId;
    public String itemStorageId;
}

