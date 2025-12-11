export class ProjectAudit {
  public lastAuditDate: Date;
  public lastAuditBy: string = '';

  constructor(obj?: ProjectAudit) {
    this.lastAuditDate = obj && obj.lastAuditDate || null;
    this.lastAuditBy = obj && obj.lastAuditBy || '';
  }
}
