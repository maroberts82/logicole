import {OrganizationRef} from '@lc-app-models';

export class TestEquipmentSpecialToolRef {
  public id: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: TestEquipmentSpecialToolRef) {
    this.id = obj && obj.id;
    this.description = obj && obj.description;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }
}
