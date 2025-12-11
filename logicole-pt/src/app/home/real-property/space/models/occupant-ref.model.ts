export class OccupantRef {
  public id: string;
  public customerId: string = '';
  public customerName: string = '';
  public departmentId: string = '';
  public departmentName: string = '';
  public siteDodaac: string = '';
  public meprsCode: string = '';
  public hashValue: number;

  constructor(obj?: OccupantRef) {
    this.id = obj && obj.id || null;
    this.customerId = obj && obj.customerId || null;
    this.customerName = obj && obj.customerName || null;
    this.departmentId = obj && obj.departmentId || null;
    this.departmentName = obj && obj.departmentName || null;
    this.siteDodaac = obj && obj.siteDodaac || null;
    this.meprsCode = obj && obj.meprsCode || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
