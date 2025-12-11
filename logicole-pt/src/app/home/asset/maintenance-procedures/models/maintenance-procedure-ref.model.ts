import {FrequencyRef} from './frequency-ref.model';
import {SkillRef} from './skill-ref.model';

export class MaintenanceProcedureRef {

  public id: string;
  public procedureIdentifier: string;
  public procedureType: string;
  public estimatedLaborHours: number;
  public estimatedMaterialCost: number;
  public frequencyRef: FrequencyRef = new FrequencyRef();
  public skillRef: SkillRef = new SkillRef();

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.procedureIdentifier = obj && obj.procedureIdentifier;
    this.procedureType = obj && obj.procedureType;
    this.frequencyRef = obj && obj.frequencyRef;
    this.skillRef = obj && obj.skillRef || new SkillRef();
  }
}
