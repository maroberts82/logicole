export class AuditSearch {
  public startDate: Date;
  public endDate: Date;

  constructor(obj?: AuditSearch) {
    this.startDate = obj && obj.startDate || null;
    this.endDate = obj && obj.endDate || null;
  }
}
