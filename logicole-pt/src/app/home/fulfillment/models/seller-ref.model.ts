export class SellerRef {
  public id: string;
  public sellerName: string;
  public sellerType: string;
  public externalIndicator: boolean;
  public currentNodeId: string;

  constructor(obj?: SellerRef) {
    this.id = obj && obj.id || '';
    this.sellerName = obj && obj.sellerName || '';
    this.sellerType = obj && obj.sellerType || '';
    this.externalIndicator = obj && obj.externalIndicator || false;
    this.currentNodeId = obj && obj.currentNodeId || '';
  }
}
