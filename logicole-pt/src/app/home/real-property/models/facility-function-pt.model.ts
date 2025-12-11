import {CategoryCode} from './category-code.model';
import {FacilityFunction} from './facility-function.model';

export class FacilityFunctionPt {
  public facilityFunction: FacilityFunction;
  public categoryCode: CategoryCode;
  public facilityCategoryName: string;
  public isMarkedForDelete: boolean = false;

  constructor(obj?: FacilityFunctionPt) {
    if (obj && obj.facilityFunction) {
      this.facilityFunction = new FacilityFunction(obj.facilityFunction);
    } else {
      this.facilityFunction = new FacilityFunction();
    }
    if (obj && obj.categoryCode) {
      this.categoryCode = new CategoryCode(obj.categoryCode);
    } else {
      this.categoryCode = new CategoryCode();
    }
    this.facilityCategoryName = obj && obj.facilityCategoryName || '';
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
