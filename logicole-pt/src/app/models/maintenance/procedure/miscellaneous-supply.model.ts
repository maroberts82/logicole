import {OrganizationRef} from '@lc-app-models';

export class MiscellaneousSupply {
  public id: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: MiscellaneousSupply) {
    this.id = obj && obj.id;
    this.description = obj && obj.description;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
