export class ProductNoun {
  public id: string;
  public productNoun: string;


  constructor(obj?: ProductNoun) {
    this.id = obj && obj.id;
    this.productNoun = obj && obj.productNoun;
  }
}
