import {OrganizationRef} from '@lc-app-models';

export class PaintType {
  public id: string;
  public type: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: PaintType) {
    this.id = obj && obj.id || null;
    this.type = obj && obj.type || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
