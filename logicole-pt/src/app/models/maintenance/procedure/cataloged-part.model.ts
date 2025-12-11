import {OrganizationRef} from '@lc-app-models';

export class CatalogedPart {
  public id: string;
  public manufacturerCatalogNumber: string;
  public description: string;
  public manufacturer: string;
  public managedByNodeRef: OrganizationRef;
  public itemId: string;

  constructor(obj?: CatalogedPart) {
    this.id = obj && obj.id;
    this.manufacturerCatalogNumber = obj && obj.manufacturerCatalogNumber;
    this.description = obj && obj.description;
    this.manufacturer = obj && obj.manufacturer;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.itemId = obj && obj.itemId;
  }

}
