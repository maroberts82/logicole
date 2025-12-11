export class SlepCustomer {

  public customerId: string;
  public isDod: boolean;
  public updatedDate: string;
  public updatedBy: string;

  constructor(obj?: SlepCustomer) {
    this.customerId = obj && obj.customerId || '';
    this.isDod = obj && obj.isDod || false;
    this.updatedDate = obj && obj.updatedDate || '';
    this.updatedBy = obj && obj.updatedBy || '';
  }
}
