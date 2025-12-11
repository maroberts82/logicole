import {WorkflowStepDefinition} from './workflow-step-definition.model';
import {CurrentUserBtRef} from './current-user-bt-ref.model';
import {WorkflowStepDuration} from './workflow-step-duration.model';

export class WorkflowStep {
  public name: string;
  public stepEntryDate: Date;
  public actionDate: Date;
  public workflowActionName: string;
  public previousActionName: string;
  public workflowStepDefinition: WorkflowStepDefinition;
  public message: string;
  public currentUserBtRef: CurrentUserBtRef;
  public workflowStepDuration: WorkflowStepDuration;

  constructor(obj?: any) {
    this.name = obj && obj.name;
    this.stepEntryDate = obj && obj.stepEntryDate;
    this.actionDate = obj && obj.actionDate;
    this.workflowActionName = obj && obj.workflowActionName;
    this.previousActionName = obj && obj.previousActionName;
    this.workflowStepDefinition = obj && obj.workflowStepDefinition;
    this.message = obj && obj.message;
    this.currentUserBtRef = obj && obj.currentUserBtRef || new CurrentUserBtRef();
    this.workflowStepDuration = obj && obj.workflowStepDuration || new WorkflowStepDuration();
  }
}
