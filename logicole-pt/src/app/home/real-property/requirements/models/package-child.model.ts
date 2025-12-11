import {RequirementRef} from './requirement-ref.model';
import {FacilityRef} from '../../models/facility-ref.model';

export class PackageChild {
  public requirementRef: RequirementRef;
  public facilityRef: FacilityRef;

  constructor(obj?: PackageChild) {
    this.requirementRef = (obj && obj.requirementRef) ? new RequirementRef(obj.requirementRef) : null;
    this.facilityRef = (obj && obj.facilityRef) ? new FacilityRef(obj.facilityRef) : null;
  }
}
