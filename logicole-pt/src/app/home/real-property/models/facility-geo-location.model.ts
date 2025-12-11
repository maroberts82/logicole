import {Facility} from './facility.model';
import {GeoLocation} from './geo-location.model';

export class FacilityGeoLocation {
  public facilityId: string = '';
  public geoLocation: GeoLocation;

  constructor(obj?: Facility) {
    this.facilityId = obj && obj.id || '';
    this.geoLocation = obj && obj.geoLocation || new GeoLocation();
  }
}
