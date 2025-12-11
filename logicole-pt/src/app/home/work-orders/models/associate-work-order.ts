export class AssociateWorkOrder {
  public workOrderNumber: string;

  constructor(obj?: any) {
    this.workOrderNumber = obj && obj.workOrderNumber;
  }
}
