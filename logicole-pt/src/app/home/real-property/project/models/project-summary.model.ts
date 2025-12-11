export class ProjectSummary {
  public id: string = '';
  public projectNumber: string = '';
  public dmlssProjectNumber: string = '';
  public projectTitle: string = '';
  public projectType: string = '';
  public rpirProjectType: string = '';
  public projectCode: string = '';
  public siteName: string = '';
  public designFiscalYear: string = '';
  public constructionFiscalYear: string = '';
  public lastCompletedMilestoneCode: string = '';
  public isProjectActive: boolean = false;
  public roomIdList: Array<string>;
  public projectCompleteDate: Date;
  public placedInServiceDate: Date;
  public recordedCost: number;
  public projectCancelDate: Date;
  public estimatedUsefulQuantity: number;
  public capitalImprovementCode: string = '';
  public projectActualCompOrCancelDate: Date;
  public workflowCurrentStepName: string = '';
  public workflowPreviousActionName: string = '';

  // PT only
  public isProjectActiveFormatted: string = '';
  public selected: boolean = false;

  constructor(obj?: ProjectSummary) {
    this.id = obj?.id || '';
    this.projectNumber = obj?.projectNumber || '';
    this.dmlssProjectNumber = obj?.dmlssProjectNumber || '';
    this.projectTitle = obj?.projectTitle || '';
    this.projectType = obj?.projectType || '';
    this.rpirProjectType = obj?.rpirProjectType || '';
    this.projectCode = obj?.projectCode || '';
    this.siteName = obj?.siteName || '';
    this.designFiscalYear = obj?.designFiscalYear || '';
    this.constructionFiscalYear = obj?.constructionFiscalYear || '';
    this.lastCompletedMilestoneCode = obj?.lastCompletedMilestoneCode || '';
    this.isProjectActive = obj?.isProjectActive || false;
    this.roomIdList = obj?.roomIdList || [];
    this.projectCompleteDate = obj?.projectCompleteDate || null;
    this.placedInServiceDate = obj?.placedInServiceDate || null;
    this.recordedCost = obj?.recordedCost || 0;
    this.projectCancelDate = obj?.projectCancelDate || null;
    this.estimatedUsefulQuantity = obj?.estimatedUsefulQuantity || 0;
    this.capitalImprovementCode = obj?.capitalImprovementCode || '';
    this.projectActualCompOrCancelDate = obj?.projectActualCompOrCancelDate || null;
    this.workflowCurrentStepName = obj?.workflowCurrentStepName || '';
    this.workflowPreviousActionName = obj?.workflowPreviousActionName || '';

    this.isProjectActiveFormatted = obj?.isProjectActiveFormatted || '';
    this.selected = obj?.selected || false;
  }
}
