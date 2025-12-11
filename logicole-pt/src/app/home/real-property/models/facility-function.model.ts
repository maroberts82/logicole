import {FacilityRef} from './facility-ref.model';
import {CategoryCode} from './category-code.model';

export class FacilityFunction {
  public id: string = '';
  public facilityRef: FacilityRef;
  public categoryCodeId: string = '';
  public functionalGrossAreaValue: number = 0.0;
  public functionalGrossAreaUomCode: string = '';
  public primaryLocation: string = '';

  public retrievedCategoryCode: CategoryCode;

  constructor(obj?: FacilityFunction) {
    this.id = obj && obj.id || '';
    if (obj && obj.facilityRef) {
      this.facilityRef = new FacilityRef(obj.facilityRef);
    } else {
      this.facilityRef = new FacilityRef();
    }
    this.categoryCodeId = obj && obj.categoryCodeId || '';
    this.functionalGrossAreaValue = obj && obj.functionalGrossAreaValue || 0.0;
    this.functionalGrossAreaUomCode = obj && obj.functionalGrossAreaUomCode || '';
    this.primaryLocation = obj && obj.primaryLocation || '';
  }
}
