import {SiteRef} from '../../models/site-ref.model';

export class ProjectJournalAction {
  public id: string = '';
  public projectNumber: string = '';
  public title: string = '';
  public siteRef: SiteRef;
  public journalSubject: string = '';
  public actionRequired: string = '';
  public actionRequiredDate: Date;
  public constructionFiscalYear: string = '';
  public journalDate: Date;
  public projectStatus: string = '';

  constructor(obj?: ProjectJournalAction) {
    this.id = obj && obj.id || '';
    this.projectNumber = obj && obj.projectNumber || '';
    this.title = obj && obj.title || '';
    this.siteRef = obj && obj.siteRef || null;
    this.journalSubject = obj && obj.journalSubject || '';
    this.actionRequired = obj && obj.actionRequired || '';
    this.actionRequiredDate = obj && obj.actionRequiredDate || null;
    this.constructionFiscalYear = obj && obj.constructionFiscalYear || '';
    this.journalDate = obj && obj.journalDate || null;
    this.projectStatus = obj && obj.projectStatus || '';
  }
}
