import {RoleRef} from '@lc-app-models';
import {WorkflowActionType} from '../constants/workflow-action-type.enum';

export class WorkflowAction {
  public name: string;
  public roles: Array<RoleRef>;
  public apiEndpointName: string;
  public nextStepPosition: number;
  public icon: string;
  public type: WorkflowActionType;
  public element: string;
  public message: string;

  // PT Only
  public isAllowed: boolean;

  constructor(obj?: any) {
    this.name = obj && obj.name;
    this.roles = obj && obj.roles;
    this.apiEndpointName = obj && obj.apiEndpointName;
    this.nextStepPosition = obj && obj.nextStepPosition;
    this.icon = obj && obj.icon;
    this.type = obj && obj.type;
    this.element = obj && obj.element;
    this.message = obj && obj.message;
  }
}
