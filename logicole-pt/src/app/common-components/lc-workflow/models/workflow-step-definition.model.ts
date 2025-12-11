import {WorkflowAction} from './workflow-action.model';

export class WorkflowStepDefinition {
  public name: string;
  public position: number;
  public isEndOfWorkflow: boolean;
  public workflowActions: Array<WorkflowAction>;
  public stepExitValidatorCdiName: string;

  constructor(obj?: any) {
    this.name = obj && obj.name;
    this.position = obj && obj.position;
    this.isEndOfWorkflow = obj && obj.isEndOfWorkflow;
    this.workflowActions = obj && obj.workflowActions;
    this.stepExitValidatorCdiName = obj && obj.stepExitValidatorCdiName;
  }
}
