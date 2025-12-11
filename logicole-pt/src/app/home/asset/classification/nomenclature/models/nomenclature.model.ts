import {OrganizationRef} from '@lc-app-models';
import {FacilitySystemRef} from '../../../maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../../maintenance-procedures/models/assembly-category-ref.model';
import {Specialty} from './specialty.model';
import {NomenclatureClassNameRef} from './nomenclature-class-name-ref.model';
import {ModalityRef} from '../../../modality/models/modality-ref.model';

export class Nomenclature {
  public id: string = '';
  public applicationCode: string = '';
  public fsiNomenSerial: number = 0;
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
  public nomenclatureCode: string = '';
  public nomenclatureText: string = '';
  public accountabilityCode: string = '';
  public accountabilityDescription: string = '';
  public isMaintenanceRequired: boolean = false;
  public lifeExpectancyYearsQty: number;
  public riskLevelCode: number = 0; // TODO: Remove this after HTM refactors to use enum
  public riskLevel: string;
  public isActive: boolean = true;
  public deviceDefinition: string = '';
  public updatedDateTime: Date = new Date();
  public updatedBy: string = '';
  public assetType: string = '';
  public nomenclatureClassNameRef: NomenclatureClassNameRef = new NomenclatureClassNameRef();
  public specialtyRefs: Array<Specialty> = [];
  public facilitySystemRef: FacilitySystemRef = new FacilitySystemRef();
  public facilitySubsystemRef: FacilitySubsystemRef = new FacilitySubsystemRef();
  public assemblyCategoryRef: AssemblyCategoryRef = new AssemblyCategoryRef();
  public modalityRef: ModalityRef = new ModalityRef();

  // PT Only
  public nomenclatureCodeAndText: string = '';

  constructor(obj?: Partial<Nomenclature>) {
    this.id = obj?.id ?? '';
    this.applicationCode = obj?.applicationCode ?? '';
    this.fsiNomenSerial = obj?.fsiNomenSerial ?? 0;
    this.managedByNodeRef = obj?.managedByNodeRef ?? new OrganizationRef();
    this.nomenclatureCode = obj?.nomenclatureCode ?? '';
    this.nomenclatureText = obj?.nomenclatureText ?? '';
    this.accountabilityCode = obj?.accountabilityCode ?? '';
    this.accountabilityDescription = obj?.accountabilityDescription ?? '';
    this.isMaintenanceRequired = obj?.isMaintenanceRequired ?? false;
    this.lifeExpectancyYearsQty = obj?.lifeExpectancyYearsQty ?? null;
    this.riskLevelCode = obj?.riskLevelCode ?? 0;
    this.riskLevel = obj?.riskLevel ?? null;
    this.isActive = obj?.isActive ?? true;
    this.deviceDefinition = obj?.deviceDefinition ?? '';
    this.updatedDateTime = obj?.updatedDateTime ?? new Date();
    this.updatedBy = obj?.updatedBy ?? '';
    this.assetType = obj?.assetType ?? '';
    this.nomenclatureClassNameRef = (obj?.nomenclatureClassNameRef !== undefined)
      ? new NomenclatureClassNameRef(obj.nomenclatureClassNameRef)
      : new NomenclatureClassNameRef();
    this.specialtyRefs = (obj?.specialtyRefs)
      ? obj.specialtyRefs.map(s => new Specialty(s))
      : [];
    this.facilitySystemRef = (obj?.facilitySystemRef !== undefined)
      ? new FacilitySystemRef(obj.facilitySystemRef)
      : new FacilitySystemRef();
    this.facilitySubsystemRef = (obj?.facilitySubsystemRef !== undefined)
      ? new FacilitySubsystemRef(obj.facilitySubsystemRef)
      : new FacilitySubsystemRef();
    this.assemblyCategoryRef = (obj?.assemblyCategoryRef !== undefined)
      ? new AssemblyCategoryRef(obj.assemblyCategoryRef)
      : new AssemblyCategoryRef();
    this.modalityRef = (obj?.modalityRef !== undefined)
      ? new ModalityRef(obj.modalityRef)
      : new ModalityRef();
    this.nomenclatureCodeAndText = (obj)
      ? [this.nomenclatureCode, this.nomenclatureText].filter(Boolean).join(' - ')
      : '';
  }
}
