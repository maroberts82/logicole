import {OrganizationRef} from '@lc-app-models';

export class GenericPart {
  public id: string;
  public number: string;
  public description: string;
  public manufacturer: string;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: GenericPart) {
    this.id = obj && obj.id;
    this.number = obj && obj.number;
    this.description = obj && obj.description;
    this.manufacturer = obj && obj.manufacturer;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
  }

}
