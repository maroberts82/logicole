import {FacilityRef} from './facility-ref.model';
import {OccupancyTypeRef} from './occupancy-type-ref.model';
import {NfpaConstructionTypeRef} from './nfpa-construction-type-ref.model';

export class FacilityOccupancy {
  public id: string;
  public facilityRef: FacilityRef;
  public occupancyTypeRef: OccupancyTypeRef;
  public nfpaConstructionTypeRef: NfpaConstructionTypeRef;
  public dmlssOccupancySerial: number = 0;

  // PT only
  public isMarkedForDelete: boolean = false;

  constructor(obj?: FacilityOccupancy) {
    this.id = obj && obj.id || '';
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.occupancyTypeRef = obj && obj.occupancyTypeRef || new OccupancyTypeRef();
    this.nfpaConstructionTypeRef = obj && obj.nfpaConstructionTypeRef || new NfpaConstructionTypeRef();
    this.dmlssOccupancySerial = obj && obj.dmlssOccupancySerial || 0;

    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
