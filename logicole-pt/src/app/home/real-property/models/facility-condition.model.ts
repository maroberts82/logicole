import {FacilityRef} from './facility-ref.model';
import {ConditionCodeRef} from './condition-code-ref.model';

export class FacilityCondition {
  public facilityId: string;
  public conditionCodeRef: ConditionCodeRef;
  public bciIndexValue: number = 0;
  public bfiIndexValue: number = 0;
  public bpiIndexValue: number = 0;
  public fciIndexValue: number = 0;
  public isRequiredInSMS: boolean = false;
  public isLinkedToSMS: boolean = false;

  constructor(obj?: FacilityCondition) {
    this.facilityId = obj && obj.facilityId || '';
    this.conditionCodeRef = obj && obj.conditionCodeRef || new ConditionCodeRef();
    this.bciIndexValue = obj && obj.bciIndexValue || 0;
    this.bfiIndexValue = obj && obj.bfiIndexValue || 0;
    this.bpiIndexValue = obj && obj.bpiIndexValue || 0;
    this.fciIndexValue = obj && obj.fciIndexValue || 0;
    this.isRequiredInSMS = obj && obj.isRequiredInSMS || false;
    this.isLinkedToSMS = obj && obj.isLinkedToSMS || false;
  }
}
