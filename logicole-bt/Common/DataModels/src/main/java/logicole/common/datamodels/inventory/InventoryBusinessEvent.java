package logicole.common.datamodels.inventory;

import logicole.common.datamodels.order.buyer.BuyerRef;

public class InventoryBusinessEvent {
    public String pickListId;
    public PickDetails pickDetails;
    public BuyerRef buyerRef;
    public String sellerId;
}
