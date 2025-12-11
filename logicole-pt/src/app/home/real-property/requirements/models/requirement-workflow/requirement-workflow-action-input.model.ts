import {RequirementWorkflowActions} from './requirement-workflow-actions.enum';

export class RequirementWorkflowActionInput {
  public requirementId: string;
  public action: RequirementWorkflowActions;
  public comments?: string;

  constructor(obj?: RequirementWorkflowActionInput) {
    this.requirementId = obj && obj.requirementId || null;
    this.action = obj && obj.action || null;
    this.comments = obj && obj.comments || null;
  }
}
