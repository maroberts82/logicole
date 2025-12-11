import {RequirementRef} from '../../requirements/models/requirement-ref.model';

export class ProjectBulkUpdate {
  public id: string;
  public projectNumber: string;
  public projectTitle: string;
  public projectType: string;
  public projectCode: string;
  public designFiscalYear: string;
  public constructionFiscalYear: string;
  public isProjectActive: boolean;
  public siteName: string;
  public lastCompletedMilestoneCode: string;
  public requirementRefList: RequirementRef[] = [];

  // PT only
  public isProjectActiveFormatted: string = '';

  constructor(obj?: ProjectBulkUpdate) {
    this.id = obj && obj.id || '';
    this.projectNumber = obj && obj.projectNumber || '';
    this.projectTitle = obj && obj.projectTitle || '';
    this.projectType = obj && obj.projectType || '';
    this.projectCode = obj && obj.projectCode || '';
    this.designFiscalYear = obj && obj.designFiscalYear || '';
    this.constructionFiscalYear = obj && obj.constructionFiscalYear || '';
    this.isProjectActive = obj && obj.isProjectActive || false;
    this.siteName = obj && obj.siteName || '';
    this.lastCompletedMilestoneCode = obj && obj.lastCompletedMilestoneCode || '';

    if (obj && obj.requirementRefList) {
      obj.requirementRefList.forEach(requirementRef => {
        this.requirementRefList.push(new RequirementRef(requirementRef));
      });
    }

    this.isProjectActiveFormatted = obj && obj.isProjectActiveFormatted || '';
  }
}
