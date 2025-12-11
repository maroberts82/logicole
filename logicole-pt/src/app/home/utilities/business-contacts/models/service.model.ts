import {Personnel} from './personnel.model';
import {SkillRef} from '../../../asset/maintenance-procedures/models/skill-ref.model';

export class Service {
  public skillRef: SkillRef;
  public defaultLaborRate: number;
  public personnel: Array<Personnel>;

  // UI only
  public isFiltered: boolean = false;
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;

  constructor(obj?: Service) {
    this.skillRef = (obj && obj.skillRef ? new SkillRef(obj.skillRef) : new SkillRef());
    this.defaultLaborRate = obj && obj.defaultLaborRate || null;
    this.personnel = (obj && obj.personnel ? this.copyPersonnel(obj.personnel) : []);
  }

  private copyPersonnel(personnel: Array<Personnel>) {
    const returnPersonnel: Array<Personnel> = [];
    for (const person of personnel) {
      returnPersonnel.push(new Personnel(person));
    }
    return returnPersonnel;
  }
}
