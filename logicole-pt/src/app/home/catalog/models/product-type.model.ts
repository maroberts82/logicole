export class ProductType {
  public id: string;
  public productType: string;


  constructor(obj?: ProductType) {
    this.id = obj && obj.id;
    this.productType = obj && obj.productType;
  }
}
