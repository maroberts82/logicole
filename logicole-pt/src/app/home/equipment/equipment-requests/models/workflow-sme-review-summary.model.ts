export class WorkflowSmeReviewSummary {
  public date: Date;
  public smeAreaName: string;
  public reviewStatus: string;
  public userName: string;

  constructor(obj?: any) {
    this.date = obj && obj.date || null;
    this.smeAreaName = obj && obj.smeAreaName || '';
    this.reviewStatus = obj && obj.reviewStatus || '';
    this.userName = obj && obj.userName || '';
  }
}
