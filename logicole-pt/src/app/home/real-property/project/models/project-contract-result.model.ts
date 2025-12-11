import {Project} from './project.model';

export class ProjectContractResult {
  public project: Project;
  public financeMessages: string[];

  constructor(obj?: any) {
    this.project = obj?.project ? new Project(obj.project) : null;
    this.financeMessages = obj?.financeMessages || [];
  }
}
