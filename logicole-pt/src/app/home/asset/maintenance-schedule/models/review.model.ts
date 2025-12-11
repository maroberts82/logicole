export class Review {
  // TODO create common class (this is duplicative of maintenance-procedures version of Review class)
  public auditedBy: string;
  public auditDate: Date;

  constructor(obj?: any) {
    this.auditedBy = obj && obj.auditedBy;
    this.auditDate = obj && obj.auditDate;
  }
}
