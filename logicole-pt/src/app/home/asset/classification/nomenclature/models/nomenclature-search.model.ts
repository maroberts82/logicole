'use strict';

import {FacilitySystemRef} from '../../../maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../../maintenance-procedures/models/assembly-category-ref.model';
import {OrganizationRef} from '@lc-app-models';
import {NomenclatureClassNameRef} from './nomenclature-class-name-ref.model';
import {SpecialtyRef} from '../../../classification-request/models/specialtyRef.model';
import {ModalityRef} from '../../../modality/models/modality-ref.model';

export class NomenclatureSearch {
  public isActive: boolean = false;
  public activeStatusText: string = '';
  public isCentrallyManaged: boolean = false;
  public isMaintenanceRequired: boolean = false;
  public selected: boolean = false;

  public updatedDateTime: Date = new Date();

  public lifeExpectancyYearsQty: number = 0;
  public riskLevelCode: number = 0;

  public accountabilityCode: string = '';
  public applicationCode: string = '';
  public assetType: string = '';
  public deviceDefinition: string = '';
  public id: string;
  public isActiveFormatted: string = '';
  public isCentrallyManagedFormatted: string = '';
  public isMaintenanceRequiredFormatted: string = '';
  public nomenclatureCode: string = '';
  public nomenclatureText: string = '';
  public updatedBy: string = '';
  public updatedDateTimeFormatForCsv: string = '';

  // public commonModelRefs: Array<any> = [];
  public manufacturerRefs: Array<any> = [];
  public riskLevelCodes: Array<string> = [];

  public specialtyRefs: Array<SpecialtyRef> = [];

  public assemblyCategoryRef: AssemblyCategoryRef;
  public facilitySubsystemRef: FacilitySubsystemRef;
  public facilitySystemRef: FacilitySystemRef;
  public managedByNodeRef: OrganizationRef;

  public nomenclatureClassNameRef: NomenclatureClassNameRef;
  public modalityRef: ModalityRef;

  // PT only:
  public nomenclatureClassNameFormatted: string = '';

  constructor(obj?: any) {
  }
}
