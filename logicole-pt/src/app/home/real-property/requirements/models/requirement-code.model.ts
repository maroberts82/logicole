import {OrganizationRef} from '@lc-app-models';

export class RequirementCode {
  public id: string;
  public code: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: RequirementCode) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
  }
}
