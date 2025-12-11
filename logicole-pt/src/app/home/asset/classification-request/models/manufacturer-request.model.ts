import {Address} from './address.model';
import {CurrentUserBtRef} from './current-user-bt-ref.model';
import {AssetClassificationReview} from './asset-classification-review';
import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {Note, OrganizationRef} from '@lc-app-models';
import {ManufacturerRef} from '../../classification/manufacturer/models/manufacturer-ref.model';
import {NomenclatureClassNameRef} from '../../classification/nomenclature/models/nomenclature-class-name-ref.model';
import {Specialty} from '../../classification/nomenclature/models/specialty.model';

export class ManufacturerRequest {
  public id: string = '';
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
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
  public address: Address;
  public previousManufacturerRef: ManufacturerRef;
  public notes: Note[];

  public status: string;
  public reviewedDateTime: Date;
  public enteredDateTime: Date;
  public reviewedBy: UserProfileRef;
  public enteredBy: UserProfileRef;
  public cancelReason: string = '';
  public rejectReason: string = '';

  // PT Display fields
  public enteredDateTimFormatForCsv: string = '';
  public reviewedDateTimeFormatForCsv: string = '';

  constructor(obj?: ManufacturerRequest) {
    this.id = obj?.id ?? '';
    this.managedByNodeRef = obj?.managedByNodeRef ?? new OrganizationRef();
    this.manufacturerName = obj?.manufacturerName ?? '';
    this.isActive = obj?.isActive ?? true;
    this.isActiveInEcri = obj?.isActiveInEcri ?? false;
    this.phoneNumber = obj?.phoneNumber ?? '';
    this.secondaryPhoneNumber = obj?.secondaryPhoneNumber ?? '';
    this.faxNumber = obj?.faxNumber ?? '';
    this.emailAddress = obj?.emailAddress ?? '';
    this.website = obj?.website ?? '';
    this.manufacturerCode = obj?.manufacturerCode ?? '';
    this.dunsCode = obj?.dunsCode ?? '';
    this.dunsPlus4Code = obj?.dunsPlus4Code ?? '';
    this.cageCode = obj?.cageCode ?? '';
    this.updatedDateTime = obj?.updatedDateTime ?? new Date();
    this.updatedBy = obj?.updatedBy ?? '';
    this.status = obj?.status ?? null;
    this.reviewedDateTime = obj?.reviewedDateTime ?? null;
    this.reviewedBy = (obj?.reviewedBy !== undefined)
      ? new UserProfileRef(obj.reviewedBy)
      : new UserProfileRef();
    this.enteredBy = (obj?.enteredBy !== undefined)
      ? new UserProfileRef(obj.enteredBy)
      : new UserProfileRef();
    this.cancelReason = obj?.cancelReason ?? '';
    this.rejectReason = obj?.rejectReason ?? '';
    this.enteredDateTime = obj?.enteredDateTime ?? null;
    this.address = (obj?.address !== undefined)
      ? obj.address
      : new Address();
    this.notes = (obj?.notes !== undefined)
      ? obj.notes.map(n => new Note(n))
      : [];
    this.previousManufacturerRef = obj && obj.previousManufacturerRef || null;
  }
}
