import {FacilityRef} from '../../models/facility-ref.model';
import {ZoneTypeRef} from './zone-type-ref.model';

export class Zone {
  public id: string = '';
  public facilityRef: FacilityRef;
  public name: string;
  public description: string;
  public zoneTypeRef: ZoneTypeRef;

  // PT only
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;

  constructor(obj?: Zone) {
    this.id = obj && obj.id || '';
    if (obj && obj.facilityRef) {
      this.facilityRef = new FacilityRef(obj.facilityRef);
    } else {
      this.facilityRef = new FacilityRef();
    }
    this.name = obj && obj.name || null;
    this.description = obj && obj.description || null;
    if (obj && obj.zoneTypeRef) {
      this.zoneTypeRef = new ZoneTypeRef(obj.zoneTypeRef);
    } else {
      this.zoneTypeRef = new ZoneTypeRef();
    }

    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.isNewRecord = obj && obj.isNewRecord || false;
  }
}
