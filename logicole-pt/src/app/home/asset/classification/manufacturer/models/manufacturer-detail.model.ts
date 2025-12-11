import {Address} from './address.model';
import {OrganizationRef} from '@lc-app-models';
import {ManufacturerRef} from './manufacturer-ref.model';

export class ManufacturerDetail {
    public id: string = '';

    // basic manufacturer detail info - located above tabs
    public managedByNodeRef: OrganizationRef = new OrganizationRef();
    public applicationCode: string = '';
    public manufacturerName: string = '';
    public isActive: boolean = true;
    public isActiveInEcri: boolean = false;
    public phoneNumber: string = '';
    public secondaryPhoneNumber: string = '';
    public faxNumber: string = '';
    public emailAddress: string = '';
    public website: string = '';
    public manufacturerCode: string = '';
    public dunsCode: string = '';
    public dunsPlus4Code: string = '';
    public cageCode: string = '';
    public updatedDateTime: Date = new Date();
    public updatedBy: string = '';
    public previousManufacturerRef: ManufacturerRef;
    public currentManufacturerRef: ManufacturerRef;
    public address: Address;

    constructor(obj?: ManufacturerDetail) {
      this.id = obj && obj.id || '';
      this.managedByNodeRef = obj && obj.managedByNodeRef || new OrganizationRef();
      this.manufacturerName = obj && obj.manufacturerName || '';
      this.isActive = obj && obj.isActive || true;
      this.isActiveInEcri = obj && obj.isActiveInEcri || true;
      this.phoneNumber = obj && obj.phoneNumber || '';
      this.secondaryPhoneNumber = obj && obj.secondaryPhoneNumber || '';
      this.faxNumber = obj && obj.faxNumber || '';
      this.emailAddress = obj && obj.emailAddress || '';
      this.website = obj && obj.website || '';
      this.manufacturerCode = obj && obj.manufacturerCode || '';
      this.dunsCode = obj && obj.dunsCode || '';
      this.dunsPlus4Code = obj && obj.dunsPlus4Code || '';
      this.cageCode = obj && obj.cageCode || '';
      this.updatedDateTime = obj && obj.updatedDateTime || new Date;
      this.updatedBy = obj && obj.updatedBy || '';
      this.previousManufacturerRef = obj && obj.previousManufacturerRef || null;
      this.currentManufacturerRef = obj && obj.currentManufacturerRef || null;
      this.address = obj && obj.address || new Address();
    }
  public errorRecord: boolean = false;

}
