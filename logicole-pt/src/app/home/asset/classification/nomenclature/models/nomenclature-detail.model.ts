import {OrganizationRef} from '@lc-app-models';
import {FacilitySystemRef} from '../../../maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../../maintenance-procedures/models/assembly-category-ref.model';
import {SpecialtyRef} from '../../../classification-request/models/specialtyRef.model';
import {NomenclatureClassNameRef} from './nomenclature-class-name-ref.model';

export class NomenclatureDetail {
  // Device unique identifier
  public id: string = '';

  // basic nomenclature detail info - located above tabs
  public applicationCode: string = '';
  public fsiNomenSerial: number = 0;
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
  public nomenclatureCode: string = '';
  public nomenclatureText: string = '';
  public accountabilityCode: string = '';
  public accountabilityDescription: string = '';
  public isMaintenanceRequired: boolean = false;
  public lifeExpectancyYearsQty: number;
  public riskLevelCode: number = 0;
  public isActive: boolean = false;
  public deviceDefinition: string = '';
  public nomenclatureClassNameRef: NomenclatureClassNameRef = new NomenclatureClassNameRef();
  public updatedDateTime: Date = new Date();
  public updatedBy: string = '';
  public assetType: string = '';
  public specialtyRefs: Array<SpecialtyRef> = [];
  public facilitySystemRef: FacilitySystemRef = new FacilitySystemRef();
  public facilitySubsystemRef: FacilitySubsystemRef = new FacilitySubsystemRef();
  public assemblyCategoryRef: AssemblyCategoryRef = new AssemblyCategoryRef();

  // Manufacturers
  // public commonModelRefs: Array<CommonModelRef> = [];

  // Replacement Devices
  public manufacturerRefs: Array<any> = [];
  public errorRecord: boolean = false;
}
