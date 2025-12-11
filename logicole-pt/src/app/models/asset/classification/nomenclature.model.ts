import {OrganizationRef} from '@lc-app-models';
import {FacilitySystemRef} from './facility-system-ref.model';
import {FacilitySubsystemRef} from './facility-subsystem-ref.model';
import {AssemblyCategoryRef} from './assembly-category-ref.model';
import {SpecialtyRef} from './specialty-ref.model';
import {NomenclatureClassNameRef} from '../../../home/asset/classification/nomenclature/models/nomenclature-class-name-ref.model';

export class Nomenclature {
  public id: string;
  public assetType: string;
  public fsiNomenSerial: number;
  public managedByNodeRef: OrganizationRef;
  public nomenclatureCode: string;
  public nomenclatureText: string;
  public accountabilityCode: string;
  public accountabilityDescription: string;
  public isMaintenanceRequired: boolean;
  public lifeExpectancyYearsQty: number;
  public riskLevel: string;
  public isActive: boolean;
  public deviceDefinition: string;
  public facilitySystemRef: FacilitySystemRef;
  public facilitySubsystemRef: FacilitySubsystemRef;
  public assemblyCategoryRef: AssemblyCategoryRef;
  public updatedDateTime: Date;
  public updatedBy: string;
  public specialtyRefs: SpecialtyRef[];
  public nomenclatureClassNameRef: NomenclatureClassNameRef;

  constructor(obj?: Nomenclature) {
    this.id = obj && obj.id;
    this.assetType = obj && obj.assetType;
    this.fsiNomenSerial = obj && obj.fsiNomenSerial;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.nomenclatureCode = obj && obj.nomenclatureCode;
    this.nomenclatureText = obj && obj.nomenclatureText;
    this.accountabilityCode = obj && obj.accountabilityCode;
    this.accountabilityDescription = obj && obj.accountabilityDescription;
    this.isMaintenanceRequired = obj && obj.isMaintenanceRequired;
    this.lifeExpectancyYearsQty = obj && obj.lifeExpectancyYearsQty;
    this.riskLevel = obj && obj.riskLevel;
    this.isActive = obj && obj.isActive;
    this.deviceDefinition = obj && obj.deviceDefinition;
    this.facilitySystemRef = obj && obj.facilitySystemRef;
    this.facilitySubsystemRef = obj && obj.facilitySubsystemRef;
    this.assemblyCategoryRef = obj && obj.assemblyCategoryRef;
    this.updatedDateTime = obj && obj.updatedDateTime;
    this.updatedBy = obj && obj.updatedBy;
    this.specialtyRefs = obj && obj.specialtyRefs || [];
    this.nomenclatureClassNameRef = obj && obj.nomenclatureClassNameRef;
  }
}
