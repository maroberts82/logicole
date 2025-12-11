import {MilestoneRef} from './milestone-ref.model';

export class ProjectMilestoneDue {
  public id: string = '';
  public projectNumber: string = '';
  public title: string = '';
  public siteName: string = '';
  public milestoneRef: MilestoneRef = new MilestoneRef();
  public startDate: Date;
  public projectedCompletionDate: Date;
  public percentComplete: number;
  public actualCompletionDate: Date;
  public constructionFiscalYear: string = '';
  public isRecordActive: boolean = false;

  constructor(obj?: ProjectMilestoneDue) {
    this.id = obj && obj.id || '';
    this.projectNumber = obj && obj.projectNumber || '';
    this.title = obj && obj.title || '';
    this.siteName = obj && obj.siteName || '';
    this.milestoneRef = obj && obj.milestoneRef || new MilestoneRef();
    this.startDate = obj && obj.startDate || null;
    this.projectedCompletionDate = obj && obj.projectedCompletionDate || null;
    this.percentComplete = obj && obj.percentComplete || 0;
    this.actualCompletionDate = obj && obj.actualCompletionDate || null;
    this.constructionFiscalYear = obj && obj.constructionFiscalYear || '';
    this.isRecordActive = obj && obj.isRecordActive || false;
  }
}
