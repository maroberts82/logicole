export class RequirementAudit {
  public id: string;
  public lastAuditDate: Date;
  public lastAuditBy: string;

  constructor(obj?: RequirementAudit) {
    this.id = obj && obj.id || '';
    this.lastAuditDate = obj && obj.lastAuditDate || null;
    this.lastAuditBy = obj && obj.lastAuditBy || '';
  }
}
