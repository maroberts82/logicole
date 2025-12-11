import {Section} from './section.model';
import {FacilitySystemRef} from '../../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {ComponentSubtypeRef} from '../../reference-data/sections-lookup/models/component-subtype-ref.model';

export class SectionSystemInformationAndClassification {
  public sectionId: string = '';
  public systemRef: FacilitySystemRef;
  public subsystemRef: FacilitySubsystemRef;
  public systemConditionIndex: number;
  public externalSystemGuid: string = '';
  public subsystemConditionIndex: number;
  public systemReplacementCost: number;
  public subsystemReplacementCost: number;
  public externalSubsystemGuid: string = '';
  public assemblyCategoryRef: AssemblyCategoryRef;
  public componentSubtypeRef: ComponentSubtypeRef;

  constructor(obj?: Section) {
    this.sectionId = obj && obj.id || '';
    this.systemRef = obj && obj.systemRef || new FacilitySystemRef();
    this.subsystemRef = obj && obj.subsystemRef || new FacilitySubsystemRef();
    this.systemConditionIndex = obj && obj.systemConditionIndex || 0;
    this.subsystemConditionIndex = obj && obj.subsystemConditionIndex || 0;
    this.systemReplacementCost = obj && obj.systemReplacementCost || 0;
    this.subsystemReplacementCost = obj && obj.subsystemReplacementCost || 0;
    this.externalSystemGuid = obj && obj.externalSystemGuid || '';
    this.externalSubsystemGuid = obj && obj.externalSubsystemGuid || '';
    this.assemblyCategoryRef = obj && obj.assemblyCategoryRef || new AssemblyCategoryRef();
    this.componentSubtypeRef = obj && obj.componentSubtypeRef || new ComponentSubtypeRef();
  }
}
