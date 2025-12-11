import {OrganizationRef} from '@lc-app-models';
import {WorkflowDefinitionRef} from './workflow-definition-ref.model';
import {WorkflowStep} from './workflow-step.model';

export class WorkflowState {
  public currentPosition: number;
  public organizationRef: OrganizationRef;
  public workflowDefinitionRef: WorkflowDefinitionRef;
  public currentStep: WorkflowStep;
  public workflowStepHistories: Array<WorkflowStep>;
  public modifiedMillis: number;
  public stateProperties: Array<string>;

  constructor(obj?: any) {
    this.currentPosition = obj && obj.currentPosition;
    this.organizationRef = obj && obj.organizationRef;
    this.workflowDefinitionRef = obj && obj.workflowDefinitionRef;
    this.currentStep = obj && obj.currentStep;
    this.workflowStepHistories = obj && obj.workflowStepHistories;
    this.modifiedMillis = obj && obj.modifiedMillis;
    this.stateProperties = obj && obj.stateProperties || new Array();
  }
}
