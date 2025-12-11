import {OrganizationRef} from '@lc-app-models';

export class AttributeType {
  public id: string;
  public name: string;
  public type: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: AttributeType) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.type = obj && obj.type || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
  }
}
