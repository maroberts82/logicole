import {WorkflowAction} from './workflow-action.model';
import {WorkflowActionType} from '../constants/workflow-action-type.enum';

export class WorkflowStepSummary {
  public stepName: string;
  public isCurrentStep: boolean;
  public stepActions: Array<WorkflowAction>;
  public message: string;
  public workflowActionName: string;
  public workflowActionType: WorkflowActionType;

  constructor(obj?: any) {
    this.stepName = obj && obj.stepName;
    this.isCurrentStep = obj && obj.isCurrentStep;
    this.stepActions = obj && obj.stepActions;
    this.message = obj && obj.message;
    this.workflowActionName = obj && obj.workflowActionName;
    this.workflowActionType = obj && obj.workflowActionType;
  }
}
