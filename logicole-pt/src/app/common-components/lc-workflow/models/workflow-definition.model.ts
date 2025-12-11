import {OrganizationRef} from '@lc-app-models';
import {WorkflowStepDefinition} from './workflow-step-definition.model';

export class WorkflowDefinition {
  public name: string;
  public microservice: string;
  public isCurrent: boolean;
  public organizationRefs: Array<OrganizationRef>;
  public version: string;
  public steps: Array<WorkflowStepDefinition>;

  constructor(obj?: any) {
    this.name = obj && obj.name;
    this.microservice = obj && obj.microservice;
    this.isCurrent = obj && obj.isCurrent;
    this.organizationRefs = obj && obj.organizationRefs;
    this.version = obj && obj.version;
    this.steps = obj && obj.steps;
  }
}
