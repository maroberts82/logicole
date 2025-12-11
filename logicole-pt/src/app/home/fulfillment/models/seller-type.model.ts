export class SellerType {
  public id: string;
  public sellerType: string;
  public sellerTypeDescription: string;
  public isExternal: boolean;

  constructor(obj: SellerType){
    this.id = obj && obj.id || null;
    this.sellerType = obj && obj.sellerType || null;
    this.sellerTypeDescription = obj && obj.sellerTypeDescription || '';
    this.isExternal = obj && obj.isExternal || null;
  }
}
