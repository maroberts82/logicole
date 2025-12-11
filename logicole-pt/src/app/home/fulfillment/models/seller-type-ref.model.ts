export class SellerTypeRef {
  public id: string;
  public sellerType: string;
  public sellerTypeDescription: string;
  public isExternal: boolean;

  constructor(obj?: SellerTypeRef) {
    this.id = obj && obj.id || '';
    this.sellerType = obj && obj.sellerType || '';
    this.sellerTypeDescription = obj && obj.sellerTypeDescription || '';
    this.isExternal = obj && obj.isExternal || false;
  }
}
