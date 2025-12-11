export class InvReturnPrimeVendorRef {
  public id: string;
  public name: string;
  public hashValue: number;
  public externalIndicator: string;
  public sellerName: string;
  public sellerType: string;

  constructor(obj?: InvReturnPrimeVendorRef) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.hashValue = obj && obj.hashValue || 0;
    this.externalIndicator = obj && obj.externalIndicator || '';
    this.sellerName = obj && obj.sellerName || '';
    this.sellerType = obj && obj.sellerType || '';
  }
}
