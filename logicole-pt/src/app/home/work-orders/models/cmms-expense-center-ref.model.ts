export class CmmsExpenseCenterRef {
  public id: string;
  public expenseCenterId: string;
  public expenseCenterDescription: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.expenseCenterId = obj && obj.expenseCenterId;
    this.expenseCenterDescription = obj && obj.expenseCenterDescription;
  }
}
