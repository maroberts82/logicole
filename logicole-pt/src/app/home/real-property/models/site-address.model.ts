import {AddressCountry} from './address-country.model';
import {AddressCity} from './address-city.model';
import {AddressState} from './address-state.model';
import {AddressCounty} from './address-county.model';

export class SiteAddress {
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

  constructor(obj?: SiteAddress) {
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
    this.city = (obj && obj.city ? new AddressCity(obj.city) : this.emptyAddressCity());
    this.state = (obj && obj.state ? new AddressState(obj.state) : this.emptyAddressState());
    this.county = (obj && obj.county ? new AddressCounty(obj.county) : this.emptyAddressCounty());
    this.country = (obj && obj.country ? new AddressCountry(obj.country) : this.emptyAddressCountry());
  }

  private emptyAddressCity() {
    const city: AddressCity = new AddressCity();
    city.code = '';
    city.name = '';
    return city;
  }

  private emptyAddressState() {
    const state: AddressState = new AddressState();
    state.code = '';
    state.name = '';
    return state;
  }

  private emptyAddressCounty() {
    const county: AddressCounty = new AddressCounty();
    county.code = '';
    county.name = '';
    return county;
  }

  private emptyAddressCountry() {
    const country: AddressCountry = new AddressCountry();
    country.code = '';
    country.name = '';
    return country;
  }
}
