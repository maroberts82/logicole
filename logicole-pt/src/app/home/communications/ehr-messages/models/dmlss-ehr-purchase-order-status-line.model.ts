export class DmlssEhrPurchaseOrderStatusLine {
  public OrderLineNumber: number;
  public ItemId: string = '';
  public PackCd: string = '';
  public Price: number;
  public OrderQty: number;
  public AcknowledgedQty: number;
  public ShipQty: number;
  public RemainingQty: number;
  public OrderLineStatus: string = '';
}
