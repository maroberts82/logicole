import {OrganizationRef} from '@lc-app-models';

export class MiscellaneousSupplyRef {
  public id: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: MiscellaneousSupplyRef) {
    this.id = obj && obj.id;
    this.description = obj && obj.description;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
