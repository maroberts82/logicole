import {Facility} from './facility.model';
import {FacilityTypeRef} from './facility-type-ref.model';
import {RpaTypeRef} from './rpa-type-ref.model';

export class FacilityClassification {
  public facilityId: string = '';
  public facilityTypeRef: FacilityTypeRef;
  public rpaTypeRef: RpaTypeRef;
  public categoryCodeId: string = '';
  public rpaDesignCategoryId: string = '';

  constructor(obj?: Facility) {
    this.facilityId = obj && obj.id || '';
    this.facilityTypeRef = obj && obj.facilityTypeRef || new FacilityTypeRef();
    this.rpaTypeRef = obj && obj.rpaTypeRef || new RpaTypeRef();
    this.categoryCodeId = obj && obj.categoryCodeId || '';
    this.rpaDesignCategoryId = obj && obj.rpaDesignCategoryId || '';
  }
}
