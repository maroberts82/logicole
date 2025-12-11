export class OrderRef {
  public id: string;
  public name: string;
  public orderIdentifier: string;
  public orderTotal: number;
  public orderStatus: string;

  constructor(obj?: OrderRef) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.orderIdentifier = obj && obj.orderIdentifier;
    this.orderTotal = obj && obj.orderTotal;
    this.orderStatus = obj && obj.orderStatus;
  }
}
