import {RequirementTypeRef} from './requirement-type-ref.model';
import {RequirementCodeRef} from './requirement-code-ref.model';
import {RequirementCategoryRef} from './requirement-category-ref.model';
import {RequirementWorkMethodRef} from './requirement-work-method-ref.model';
import {FacilitySystemRef} from '../../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../asset/maintenance-procedures/models/facility-subsystem-ref.model';

export class RequirementClassification {
  public id: string;
  public typeRef: RequirementTypeRef;
  public codeRef: RequirementCodeRef;
  public requirementClass: string;
  public priority: string;
  public probability: string;
  public criticality: string;
  public hazardSeverity: string;
  public categoryRef: RequirementCategoryRef;
  public workMethodRef: RequirementWorkMethodRef;
  public primarySystemRef: FacilitySystemRef;
  public primarySubsystemRef: FacilitySubsystemRef;
  public isFciIndicator: boolean;

  constructor(obj?: RequirementClassification) {
    this.id = obj && obj.id || '';
    this.typeRef = obj && obj.typeRef || null;
    this.codeRef = obj && obj.codeRef || null;
    this.requirementClass = obj && obj.requirementClass || null;
    this.priority = obj && obj.priority || null;
    this.probability = obj && obj.probability || null;
    this.criticality = obj && obj.criticality || null;
    this.hazardSeverity = obj && obj.hazardSeverity || null;
    this.categoryRef = obj && obj.categoryRef || null;
    this.workMethodRef = obj && obj.workMethodRef || null;
    this.primarySystemRef = obj && obj.primarySystemRef || null;
    this.primarySubsystemRef = obj && obj.primarySubsystemRef || null;
    this.isFciIndicator = obj && obj.isFciIndicator || null;
  }
}
