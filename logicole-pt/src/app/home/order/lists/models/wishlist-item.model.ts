export class WishlistItem {
  public addedDate: Date;
  public customerItemSourcingId: string;
  public enterpriseProductIdentifier: string;
  public price: number;
  public packageUnitDescription: string;
  public productDescription: string;
  public quantity: number;
  public sellerName: string;

  constructor(obj?: WishlistItem) {
    this.addedDate = obj && obj.addedDate || new Date();
    this.customerItemSourcingId = obj && obj.customerItemSourcingId || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.price = obj && obj.price || 0;
    this.packageUnitDescription = obj && obj.packageUnitDescription || '';
    this.productDescription = obj && obj.productDescription || '';
    this.quantity = obj && obj.quantity || 0;
    this.sellerName = obj && obj.sellerName || '';
  }
}

