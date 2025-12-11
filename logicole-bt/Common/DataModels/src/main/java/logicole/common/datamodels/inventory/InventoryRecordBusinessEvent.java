package logicole.common.datamodels.inventory;

import logicole.common.datamodels.receipt.Receipt;

public class InventoryRecordBusinessEvent {
    public String action;
    public Receipt receipt;
    public InventoryRecord inventoryRecord;
    public AccountabilityLog accountabilityLog;
}
