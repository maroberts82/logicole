import {OrganizationRef} from '@lc-app-models';

export class MinimumEssentialCharacteristics {
  public id: string;
  public jsn: string;
  public deviceCodes: string[];
  public nomenclature: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;

  // PT only
  public deviceCodesCsvFormat: string;
  public isEditAndDeleteAllowed: boolean;

  constructor(obj?: MinimumEssentialCharacteristics) {
    this.id = obj && obj.id;
    this.jsn = obj && obj.jsn;
    this.deviceCodes = obj && obj.deviceCodes || [];
    this.nomenclature = obj && obj.nomenclature;
    this.description = obj && obj.description;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.deviceCodesCsvFormat = obj && obj.deviceCodesCsvFormat;
    this.isEditAndDeleteAllowed = obj && obj.isEditAndDeleteAllowed || false;
  }
}
