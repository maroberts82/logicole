export class PurchaseOrderStatusLine {
  public orderLineNumber: number;
  public itemId: string = '';
  public packCd: string = '';
  public price: number;
  public orderQty: number;
  public acknowledgedQty: number;
  public shipQty: number;
  public remainingQty: number;
  public orderLineStatus: string = '';
}
