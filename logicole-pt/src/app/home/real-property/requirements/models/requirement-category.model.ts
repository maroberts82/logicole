import {OrganizationRef} from '@lc-app-models';

export class RequirementCategory {
  public id: string;
  public code: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: RequirementCategory) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
  }
}
