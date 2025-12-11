import {OrganizationRef} from '@lc-app-models';

export class CapitalImprovementReasonRef {
  public id: string;
  public code: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: CapitalImprovementReasonRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
