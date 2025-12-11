export class ProjectProgramPlans {
  public id: string;
  public designFiscalYear: string = '';
  public workFiscalYear: string = '';
  public estimatedStartDate: Date;
  public estimatedEndDate: Date;
  public projectCompleteDate: Date;
  public projectCancelDate: Date;

  constructor(obj?: ProjectProgramPlans) {
    this.id = obj && obj.id || '';
    this.designFiscalYear = obj && obj.designFiscalYear || '';
    this.workFiscalYear = obj && obj.workFiscalYear || '';
    this.estimatedStartDate = obj && obj.estimatedStartDate || null;
    this.estimatedEndDate = obj && obj.estimatedEndDate || null;
    this.projectCompleteDate = obj && obj.projectCompleteDate || null;
    this.projectCancelDate = obj && obj.projectCancelDate || null;
  }
}
