import {OrganizationRef} from '@lc-app-models';

export class MilestoneRef {
  public id: string;
  public code: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: MilestoneRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
