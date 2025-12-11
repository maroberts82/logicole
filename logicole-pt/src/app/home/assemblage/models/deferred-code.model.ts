import {OrganizationRef} from '@lc-app-models';

export class DeferredCode {
  public id: string;
  public code: string;
  public description: string;
  public managedByNodeRef: OrganizationRef = new OrganizationRef();

  constructor(obj?: any);

  constructor(obj: DeferredCode) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
