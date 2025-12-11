import {OrganizationRef} from '@lc-app-models';

export class MedicalEquipmentTransferRequest {
  public ids: Array<string> = [];
  public organizationRef: OrganizationRef;
  public customerRef: OrganizationRef;

  constructor(obj?: Partial<MedicalEquipmentTransferRequest>) {
    this.ids = (obj && obj.hasOwnProperty('ids')) ? obj.ids.slice() : [];
    this.organizationRef = (obj && obj.hasOwnProperty('organizationRef')) ? obj.organizationRef : null;
    this.customerRef = (obj && obj.hasOwnProperty('customerRef')) ? obj.customerRef : null;
  }

}
