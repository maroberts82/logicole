import {AddressCountry} from './address-country.model';
import {AddressCity} from './address-city.model';
import {AddressState} from './address-state.model';
import {AddressCounty} from './address-county.model';

export class RealPropertyAddress {
  public streetName: string;
  public streetNumber: string;
  public directionCode: string;
  public streetTypeCode: string;
  public addressTypeCode: string;
  public unitNumber: string;
  public addresseeTitleName: string;
  public locationDirections: string;
  public postalCode: string;
  public primarySubdivisionCode: string;
  public city: AddressCity;
  public state: AddressState;
  public county: AddressCounty;
  public country: AddressCountry;

  constructor(obj?: RealPropertyAddress) {
    this.streetName = obj && obj.streetName || '';
    this.streetNumber = obj && obj.streetNumber || '';
    this.directionCode = obj && obj.directionCode || '';
    this.streetTypeCode = obj && obj.streetTypeCode || '';
    this.addressTypeCode = obj && obj.addressTypeCode || '';
    this.unitNumber = obj && obj.unitNumber || '';
    this.addresseeTitleName = obj && obj.addresseeTitleName || '';
    this.locationDirections = obj && obj.locationDirections || '';
    this.postalCode = obj && obj.postalCode || '';
    this.primarySubdivisionCode = obj && obj.primarySubdivisionCode || '';
    this.city = obj && obj.city || new AddressCity();
    this.state = obj && obj.state || new AddressState();
    this.county = obj && obj.county || new AddressCounty();
    this.country = obj && obj.country || new AddressCountry();
  }
}
