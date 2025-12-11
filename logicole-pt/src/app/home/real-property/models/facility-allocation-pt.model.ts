import {FacilityAllocation} from './facility-allocation.model';
import {CategoryCode} from './category-code.model';
import {DmisId} from './dmis-id.model';

export class FacilityAllocationPt {
  public facilityAllocation: FacilityAllocation;
  public categoryCode: CategoryCode;
  public facilityCategoryName: string;
  public sharedUseTypeName: string;
  public dmisIdMetadata: DmisId;

  public isMarkedForDelete: boolean = false;

  constructor(obj?: FacilityAllocationPt) {
    if (obj && obj.facilityAllocation) {
      this.facilityAllocation = new FacilityAllocation(obj.facilityAllocation);
    } else {
      this.facilityAllocation = new FacilityAllocation();
    }
    if (obj && obj.categoryCode) {
      this.categoryCode = new CategoryCode(obj.categoryCode);
    } else {
      this.categoryCode = new CategoryCode();
    }
    this.sharedUseTypeName = obj && obj.sharedUseTypeName || '';
    this.facilityCategoryName = obj && obj.facilityCategoryName || '';
    this.dmisIdMetadata = obj && obj.dmisIdMetadata || new DmisId();

    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
