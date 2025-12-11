import {ProjectWorkflowActions} from './project-workflow-actions.enum';

export class ProjectWorkflowActionInput {
  public projectId: string;
  public action: ProjectWorkflowActions;
  public comments?: string;

  constructor(obj?: ProjectWorkflowActionInput) {
    this.projectId = obj && obj.projectId || null;
    this.action = obj && obj.action || null;
    this.comments = obj && obj.comments || null;
  }
}
