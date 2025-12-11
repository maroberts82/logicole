export class PurchaseCardRegisterRef {
  public id: string;
  public endDate: Date;

  constructor(obj?: PurchaseCardRegisterRef) {
    this.id = obj && obj.id;
    this.endDate = obj && obj.endDate;
  }
}
