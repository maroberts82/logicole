import {FacilityRef} from './facility-ref.model';

export class FacilityConfiguration {
  public id: string = '';
  public facilityRef: FacilityRef;
  public designCategoryCodeId: string = '';
  public designSizeQty: number = 0;
  public designSizeUom: string = '';
  public dmlssConfigSerial: number = 0;

  constructor(obj?: FacilityConfiguration) {
    this.id = obj && obj.id || '';
    if (obj && obj.facilityRef) {
      this.facilityRef = new FacilityRef(obj.facilityRef);
    } else {
      this.facilityRef = new FacilityRef();
    }
    this.designCategoryCodeId = obj && obj.designCategoryCodeId || '';
    this.designSizeQty = obj && obj.designSizeQty || 0;
    this.designSizeUom = obj && obj.designSizeUom || '';
    this.dmlssConfigSerial = obj && obj.dmlssConfigSerial || 0;
  }
}
