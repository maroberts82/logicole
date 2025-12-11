import {Section} from './section.model';

export class SectionAudit {
  public sectionId: string = '';
  public lastAuditDate: Date;
  public lastAuditBy: string;

  constructor(obj?: Section) {
    this.sectionId = obj && obj.id || '';
    this.lastAuditDate = obj && obj.lastAuditDate || null;
    this.lastAuditBy = obj && obj.lastAuditBy || '';
  }
}
