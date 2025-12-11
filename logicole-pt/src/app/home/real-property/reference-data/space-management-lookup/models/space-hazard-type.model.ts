import {OrganizationRef} from '@lc-app-models';

export class SpaceHazardType {
  public id: string;
  public name: string;
  public managedByNodeRef: OrganizationRef;
  public modifiedDate: Date = new Date();

  constructor(obj?: SpaceHazardType) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
    this.modifiedDate = obj && obj.modifiedDate || new Date();
  }
}
