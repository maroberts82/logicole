import {OrganizationRef} from '@lc-app-models';

export class RequirementExecutionMethod {
  public id: string;
  public code: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: RequirementExecutionMethod) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
  }
}
