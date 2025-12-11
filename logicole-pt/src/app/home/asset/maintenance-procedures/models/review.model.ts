export class Review {
  public auditedBy: string;
  public auditDate: Date;

  constructor(obj?: any) {
    this.auditedBy = obj && obj.auditedBy;
    this.auditDate = obj && obj.auditDate;
  }
}
