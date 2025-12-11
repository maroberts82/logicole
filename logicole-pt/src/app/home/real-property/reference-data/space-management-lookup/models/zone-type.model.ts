import {OrganizationRef} from '@lc-app-models';

export class ZoneType {
  public id: string;
  public name: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;
  public modifiedDate: Date = new Date();

  constructor(obj?: ZoneType) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
    this.modifiedDate = obj && obj.modifiedDate || new Date();
  }
}
