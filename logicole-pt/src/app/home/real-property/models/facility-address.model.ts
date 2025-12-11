import {Facility} from './facility.model';
import {RealPropertyAddress} from './real-property-address.model';

export class FacilityAddress {
  public facilityId: string = '';
  public facilityAddress: RealPropertyAddress;

  constructor(obj?: Facility) {
    this.facilityId = obj && obj.id || '';
    this.facilityAddress = (obj && obj.facilityAddress) ? new RealPropertyAddress(obj.facilityAddress) : new RealPropertyAddress();
  }
}
