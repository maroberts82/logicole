import {SiteRef} from '../../models/site-ref.model';
import {Journal} from '../../../../models/journal.model';

export class RequirementJournalAction {
  public id: string;
  public requirementNumber: string = '';
  public title: string = '';
  public siteName: string = '';
  public journalSubject: string = '';
  public journalAction: string = '';
  public requiredDate: Date;
  public journalDate: Date;
  public isRecordActive: boolean = false;

  constructor(obj?: RequirementJournalAction) {
    this.id = obj && obj.id || '';
    this.requirementNumber = obj && obj.requirementNumber || '';
    this.title = obj && obj.title || '';
    this.siteName = obj && obj.siteName || '';
    this.journalSubject = obj && obj.journalSubject || '';
    this.requiredDate = obj && obj.requiredDate || null;
    this.journalDate = obj && obj.journalDate || null;
    this.isRecordActive = obj && obj.isRecordActive || false;
  }
}
