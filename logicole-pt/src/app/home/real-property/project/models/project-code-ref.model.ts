import {OrganizationRef} from '@lc-app-models';

export class ProjectCodeRef {
  public id: string;
  public code: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;
  public hashValue: number;

  constructor(obj?: ProjectCodeRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
    this.hashValue = obj && obj.hashValue || 0;
  }
}
