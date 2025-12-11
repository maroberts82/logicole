import {FacilityRef} from '../../models/facility-ref.model';
import {FacilitySystemRef} from '../../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {ComponentSubtypeRef} from '../../reference-data/sections-lookup/models/component-subtype-ref.model';
import {FloorRef} from '../../space/models/floor-ref.model';

export class SectionSummary {
  public id: string = ``;
  public sectionName: string = '';
  public installYear: string = '';
  public facilityRef: FacilityRef;
  public systemRef: FacilitySystemRef;
  public subsystemRef: FacilitySubsystemRef;
  public assemblyCategoryRef: AssemblyCategoryRef;
  public componentSubtypeRef: ComponentSubtypeRef;
  public floorRef: FloorRef;
  public isRecordActive: boolean = false;
  public facility: string = '';
  public system: string = '';
  public subsystem: string = '';
  public assemblyCategory: string = '';
  public rpieCount: number;
  public sectionConditionIndex: number;
  public siteName: string = '';
  public sectionRating: string = '';

  // PT only
  public isRecordActiveFormatted: string = '';
  public selected: boolean = false;

  constructor(obj?: SectionSummary) {
    this.id = obj && obj.id || '';
    this.sectionName = obj && obj.sectionName || '';
    this.installYear = obj && obj.installYear || '';
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.systemRef = obj && obj.systemRef || new FacilitySystemRef();
    this.subsystemRef = obj && obj.subsystemRef || new FacilitySubsystemRef();
    this.assemblyCategoryRef = obj && obj.assemblyCategoryRef || new AssemblyCategoryRef();
    this.componentSubtypeRef = obj && obj.componentSubtypeRef || new ComponentSubtypeRef();
    this.floorRef = obj && obj.floorRef || new FloorRef();
    this.isRecordActive = obj && obj.isRecordActive || false;
    this.facility = obj && obj.facility || '';
    this.system = obj && obj.system || '';
    this.subsystem = obj && obj.subsystem || '';
    this.assemblyCategory = obj && obj.assemblyCategory || '';
    this.siteName = obj && obj.siteName || '';
    this.sectionConditionIndex = obj && obj.sectionConditionIndex || 0;
    this.rpieCount = obj && obj.rpieCount || 0;
    this.sectionRating = obj && obj.sectionRating || '';

    // PT only
    this.isRecordActiveFormatted = obj && obj.isRecordActiveFormatted || '';
    this.selected = obj && obj.selected || false;
  }
}
