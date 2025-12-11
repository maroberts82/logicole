import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {SpecialtyRef} from './specialtyRef.model';
import {Note, OrganizationRef} from '@lc-app-models';
import {NomenclatureClassNameRef} from '../../classification/nomenclature/models/nomenclature-class-name-ref.model';
import {Specialty} from '../../classification/nomenclature/models/specialty.model';

export class NomenclatureRequest {
  public isActive: boolean;
  public isMaintenanceRequired: boolean;

  public enteredDateTime: Date;
  public reviewedDateTime: Date;
  public updatedDateTime: Date;

  public lifeExpectancyYearsQty: number;

  public accountabilityCode: string = '';
  public accountabilityDescription: string = '';
  public cancelReason: string = '';
  public deviceDefinition: string = '';
  public id: string = '';
  public nomenclatureCode: string = '';
  public nomenclatureText: string = '';
  public rejectReason: string = '';
  public riskLevel: string;
  public status: string;
  public updatedBy: string;

  public enteredBy: UserProfileRef;
  public managedByNodeRef: OrganizationRef;
  public nomenclatureClassNameRef: NomenclatureClassNameRef;
  public notes: Note[];
  public reviewedBy: UserProfileRef;
  public specialtyRefs: Array<SpecialtyRef> = [];

  // PT Display fields
  public enteredDateTimeFormatForCsv: string = '';
  public nomenclatureClassNameFormatted: string = '';
  public isMaintenanceRequiredDisplay: string = '';
  public reviewedDateTimeFormatForCsv: string = '';

  constructor(obj?: Partial<NomenclatureRequest>) {
    this.id = obj?.id ?? '';
    this.managedByNodeRef = obj?.managedByNodeRef ?? new OrganizationRef();
    this.nomenclatureCode = obj?.nomenclatureCode ?? '';
    this.nomenclatureText = obj?.nomenclatureText ?? '';
    this.accountabilityCode = obj?.accountabilityCode ?? '';
    this.accountabilityDescription = obj?.accountabilityDescription ?? '';
    this.isMaintenanceRequired = obj?.isMaintenanceRequired ?? false;
    this.lifeExpectancyYearsQty = obj?.lifeExpectancyYearsQty ?? null;
    this.riskLevel = obj?.riskLevel ?? null;
    this.isActive = obj?.isActive ?? true;
    this.deviceDefinition = obj?.deviceDefinition ?? '';
    this.updatedDateTime = obj?.updatedDateTime ?? new Date();
    this.updatedBy = obj?.updatedBy ?? '';
    this.nomenclatureClassNameRef = (obj?.nomenclatureClassNameRef !== undefined)
      ? new NomenclatureClassNameRef(obj.nomenclatureClassNameRef)
      : new NomenclatureClassNameRef();
    this.specialtyRefs = (obj?.specialtyRefs !== undefined)
      ? obj.specialtyRefs.map(s => new Specialty(s))
      : [];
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
    this.notes = (obj?.notes !== undefined)
      ? obj.notes.map(n => new Note(n))
      : [];
  }
}
