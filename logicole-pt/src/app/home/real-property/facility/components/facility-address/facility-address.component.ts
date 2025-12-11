import {Component, OnInit} from '@angular/core';
import {FacilityService} from '../../../services/facility.service';
import {DatePipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {FacilityAddress} from '../../../models/facility-address.model';
import {AddressStreetTypeCode} from '../../../models/address-street-type-code.model';
import {AddressTypeCode} from '../../../models/address-type-code.model';
import {AddressCity} from '../../../models/address-city.model';
import {AddressState} from '../../../models/address-state.model';
import {AddressCounty} from '../../../models/address-county.model';
import {AddressCountry} from '../../../models/address-country.model';
import {AddressStreetPostDirectionCode} from '../../../models/address-street-post-direction-code.model';
import {FacilityGeoLocation} from '../../../models/facility-geo-location.model';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-facility-address',
  templateUrl: './facility-address.component.html',
  styles: []
})
export class FacilityAddressComponent implements OnInit {

  public collapsed: boolean = false;
  public editingAddress: boolean = false;

  public facilityAddressEdit: FacilityAddress;
  public addressCityEdit: AddressCity;
  public addressCountyEdit: AddressCounty;
  public addressStateEdit: AddressState;
  public addressCountryEdit: AddressCountry;
  public facilityGeoLocationEdit: FacilityGeoLocation;

  public addressStreetType: Array<AddressStreetTypeCode>;
  public addressType: Array<AddressTypeCode>;
  public addressStreetPostDirection: Array<AddressStreetPostDirectionCode>;
  public loadingAddressStreetType: boolean = false;
  public loadingAddressType: boolean = false;
  public loadingAddressStreetPostDirection: boolean = false;
  private isLatitudeValid: boolean = true;
  private isLongitudeValid: boolean = true;
  private MAX_DECIMAL_DIGITS: number = 5;
  private MAX_DECIMAL_DIGITS_STRING: string = 'five';
  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService, private datePipe: DatePipe,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_ADDRESS_EDIT);
    this.loadAddressStreetType();
    this.loadAddressType();
    this.loadAddressStreetPostDirection();
  }

  private loadAddressStreetType(): void {
    this.loadingAddressStreetType = true;
    this.realPropertyLookupService.getAddressStreetTypeCodes().subscribe(codes => {
      this.addressStreetType = codes;
      this.loadingAddressStreetType = false;
    }, error => {
      this.loadingAddressStreetType = false;
      this.notificationService.errorMsg('The list of Address Street Type could not be loaded');
    });
  }

  private loadAddressType(): void {
    this.loadingAddressType = true;
    this.realPropertyLookupService.getAddressTypeCodes().subscribe(codes => {
      this.addressType = codes;
      this.loadingAddressType = false;
    }, error => {
      this.loadingAddressType = false;
      this.notificationService.errorMsg('The list of Address Type could not be loaded');
    });
  }

  private loadAddressStreetPostDirection(): void {
    this.loadingAddressStreetPostDirection = true;
    this.realPropertyLookupService.getAddressStreetPostDirectionCodes().subscribe(codes => {
      this.addressStreetPostDirection = codes;
      this.loadingAddressStreetPostDirection = false;
    }, error => {
      this.loadingAddressStreetPostDirection = false;
      this.notificationService.errorMsg('The list of Address Street Direction could not be loaded');
    });
  }

  public editFacilityAddressInfo(): void {
    this.facilityAddressEdit = new FacilityAddress(this.facilityService.selectedFacility);
    this.facilityGeoLocationEdit = new FacilityGeoLocation(this.facilityService.selectedFacility);
    this.addressCityEdit = new AddressCity(this.facilityService.selectedFacility.facilityAddress.city);
    this.addressCountyEdit = new AddressCounty(this.facilityService.selectedFacility.facilityAddress.county);
    this.addressStateEdit = new AddressState(this.facilityService.selectedFacility.facilityAddress.state);
    this.addressCountryEdit = new AddressCountry(this.facilityService.selectedFacility.facilityAddress.country);
    this.isLatitudeValid = true;
    this.isLongitudeValid = true;

    this.setEditing(true);
  }

  public saveFacilityAddressInfo(): void {
    if (this.isValid()) {
      if (this.addressCityEdit.name !== this.facilityService.selectedFacility.facilityAddress.city.name) {
        this.facilityAddressEdit.facilityAddress.city.name = this.addressCityEdit.name;
        this.facilityAddressEdit.facilityAddress.city.code = '';
      }
      if (this.addressCountyEdit.name !== this.facilityService.selectedFacility.facilityAddress.county.name) {
        this.facilityAddressEdit.facilityAddress.county.name = this.addressCountyEdit.name;
        this.facilityAddressEdit.facilityAddress.county.code = '';
      }
      if (this.addressStateEdit.name !== this.facilityService.selectedFacility.facilityAddress.state.name) {
        this.facilityAddressEdit.facilityAddress.state.name = this.addressStateEdit.name;
        this.facilityAddressEdit.facilityAddress.state.code = '';
      }
      if (this.addressStateEdit.code !== this.facilityService.selectedFacility.facilityAddress.state.code) {
        this.facilityAddressEdit.facilityAddress.state.name = this.addressStateEdit.name;
        this.facilityAddressEdit.facilityAddress.state.code = this.addressStateEdit.code;
      }
      if (this.addressCountryEdit.name !== this.facilityService.selectedFacility.facilityAddress.country.name) {
        this.facilityAddressEdit.facilityAddress.country.name = this.addressCountryEdit.name;
        this.facilityAddressEdit.facilityAddress.country.code = '';
      }

      // Update Facility Address
      this.facilityService.updateFacilityAddress(this.facilityAddressEdit).subscribe(updateFacilityAddress => {
        this.setFacilityAddress(updateFacilityAddress);

        // Update Facility GeoLocation
        this.facilityService.updateFacilityGeoLocation(this.facilityGeoLocationEdit).subscribe(updateFacilityGeoLocation => {
          this.setFacilityGeoLocation(updateFacilityGeoLocation);
          this.notificationService.successMsg('Address information has been updated');
        }, error => {
          this.notificationService.errorMsg('GeoLocation information could not be saved');
        });

        this.setEditing(false);
      }, error => {
        this.setEditing(true);
        this.notificationService.errorMsg('Address information could not be saved');
      });
    }
  }

  private setFacilityAddress(facilityAddress: FacilityAddress): void {
    this.facilityService.selectedFacility.facilityAddress.streetNumber = facilityAddress.facilityAddress.streetNumber;
    this.facilityService.selectedFacility.facilityAddress.streetName = facilityAddress.facilityAddress.streetName;
    this.facilityService.selectedFacility.facilityAddress.streetTypeCode = facilityAddress.facilityAddress.streetTypeCode;
    this.facilityService.selectedFacility.facilityAddress.directionCode = facilityAddress.facilityAddress.directionCode;
    this.facilityService.selectedFacility.facilityAddress.unitNumber = facilityAddress.facilityAddress.unitNumber;
    this.facilityService.selectedFacility.facilityAddress.addresseeTitleName = facilityAddress.facilityAddress.addresseeTitleName;
    this.facilityService.selectedFacility.facilityAddress.addressTypeCode = facilityAddress.facilityAddress.addressTypeCode;
    this.facilityService.selectedFacility.facilityAddress.city.code = facilityAddress.facilityAddress.city.code;
    this.facilityService.selectedFacility.facilityAddress.city.name = facilityAddress.facilityAddress.city.name;
    this.facilityService.selectedFacility.facilityAddress.county.code = facilityAddress.facilityAddress.county.code;
    this.facilityService.selectedFacility.facilityAddress.county.name = facilityAddress.facilityAddress.county.name;
    this.facilityService.selectedFacility.facilityAddress.state.code = facilityAddress.facilityAddress.state.code;
    this.facilityService.selectedFacility.facilityAddress.state.name = facilityAddress.facilityAddress.state.name;
    this.facilityService.selectedFacility.facilityAddress.country.code = facilityAddress.facilityAddress.country.code;
    this.facilityService.selectedFacility.facilityAddress.country.name = facilityAddress.facilityAddress.country.name;
    this.facilityService.selectedFacility.facilityAddress.postalCode = facilityAddress.facilityAddress.postalCode;
    this.facilityService.selectedFacility.facilityAddress.locationDirections = facilityAddress.facilityAddress.locationDirections;
    this.facilityService.selectedFacility.facilityAddress.primarySubdivisionCode = facilityAddress.facilityAddress.primarySubdivisionCode;
  }

  private setFacilityGeoLocation(facilityGeoLocation: FacilityGeoLocation): void {
    this.facilityService.selectedFacility.geoLocation.coordinates[0] = facilityGeoLocation.geoLocation.coordinates[0];
    this.facilityService.selectedFacility.geoLocation.coordinates[1] = facilityGeoLocation.geoLocation.coordinates[1];
  }

  public cancelEditFacilityAddressInfo() {
    this.setEditing(false);
  }

  private isValid(): boolean {
    let valid: boolean = false;
    if (!this.isLatitudeValid) {
      this.notificationService.errorMsg('Latitude Coordinate must be in the range -90 to 90');
    } else if (this.hasMoreThanGivenDecimalPlaces(this.MAX_DECIMAL_DIGITS, this.facilityGeoLocationEdit.geoLocation.coordinates[0])) {
      this.notificationService.errorMsg('Latitude Coordinate must contain ' + this.MAX_DECIMAL_DIGITS_STRING + ' or fewer decimal places');
    } else if (!this.isLongitudeValid) {
      this.notificationService.errorMsg('Longitude Coordinate must be in the range -180 to 180');
    } else if (this.hasMoreThanGivenDecimalPlaces(this.MAX_DECIMAL_DIGITS, this.facilityGeoLocationEdit.geoLocation.coordinates[1])) {
      this.notificationService.errorMsg('Longitude Coordinate must contain ' + this.MAX_DECIMAL_DIGITS_STRING + ' or fewer decimal places');
    } else {
      valid = true;
    }
    return valid;
  }

  private hasMoreThanGivenDecimalPlaces(maxDecimalPlaces: number, value: string) {
    let hasMoreThanMax: boolean = false;
    if (value !== null && value !== undefined && value.indexOf('.') > -1) {
      const decimals = value.split('.');
      if (decimals[1].length > maxDecimalPlaces) {
        hasMoreThanMax = true;
      }
    }
    return hasMoreThanMax;
  }

  public getAddressStreetTypeCode(code: string) {
    let title: string = '';
    if (this.addressStreetType) {
      for (const typeCode of this.addressStreetType) {
        if (typeCode.code === code) {
          title = typeCode.title;
          break;
        }
      }
    }
    return title;
  }

  public getAddressStreetDirectionCode(code: string) {
    let title: string = '';
    if (this.addressStreetPostDirection) {
      for (const typeCode of this.addressStreetPostDirection) {
        if (typeCode.code === code) {
          title = typeCode.title;
          break;
        }
      }
    }
    return title;
  }

  public getAddressTypeDescription(code: string) {
    let description: string = '';
    if (this.addressType) {
      for (const typeCode of this.addressType) {
        if (typeCode.code === code) {
          description = typeCode.description;
          break;
        }
      }
    }
    return description;
  }

  // RPIM Data
  public isDifferencesWithRpim(facilityToCompare) {
    let isDifference = false;
    if (this.facilityService.rpimAsset && facilityToCompare.facilityAddress) {
      if (this.isDifferenceWithRpimAddresseeTitleName(facilityToCompare.facilityAddress.addresseeTitleName)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimAddressStreetNumber(facilityToCompare.facilityAddress.streetNumber)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimAddressStreetName(facilityToCompare.facilityAddress.streetName)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimAddressStreetTypeCode(facilityToCompare.facilityAddress.streetTypeCode)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimAddressStreetPostdirectionCode(facilityToCompare.facilityAddress.directionCode)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimAddressUnitNumber(facilityToCompare.facilityAddress.unitNumber)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimStateOrCountryPrimarySubdivisionCode(facilityToCompare.facilityAddress.primarySubdivisionCode)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimAddressTypeCode(facilityToCompare.facilityAddress.addressTypeCode)) {
        isDifference = true;
      }
      // if (facilityToCompare.facilityAddress.city && this.isDifferenceWithRpimCityCode(facilityToCompare.facilityAddress.city.code)) {
      //   isDifference = true;
      // }
      // if (facilityToCompare.facilityAddress.county && this.isDifferenceWithRpimCountyCode(facilityToCompare.facilityAddress.county.code)) {
      //   isDifference = true;
      // }
      // if (facilityToCompare.facilityAddress.country && this.isDifferenceWithRpimCountryCode(facilityToCompare.facilityAddress.country.code)) {
      //   isDifference = true;
      // }
      if (this.isDifferenceWithRpimPostalCode(facilityToCompare.facilityAddress.postalCode)) {
        isDifference = true;
      }
      if (this.isDifferenceWithRpimLocationDirectionsText(facilityToCompare.facilityAddress.locationDirections)) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimAddressStreetNumber(number) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.addressStreetNumber, number);
    }
    return isDifference;
  }

  public isDifferenceWithRpimAddressStreetName(name) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.addressStreetName, name);
    }
    return isDifference;
  }

  public isDifferenceWithRpimAddressStreetTypeCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.addressStreetTypeCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimAddressStreetPostdirectionCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.addressStreetPostdirectionCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimAddressUnitNumber(number) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.addressUnitNumber, number);
    }
    return isDifference;
  }

  public isDifferenceWithRpimAddresseeTitleName(name) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.addresseeTitleName, name);
    }
    return isDifference;
  }

  public isDifferenceWithRpimAddressTypeCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.addressTypeCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimCityCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.cityCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimCountyCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.countyCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimStateOrCountryPrimarySubdivisionCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.stateOrCountryPrimarySubdivisionCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimCountryCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.countryCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimPostalCode(code) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.postalCode, code);
    }
    return isDifference;
  }

  public isDifferenceWithRpimLocationDirectionsText(text) {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      isDifference = this.facilityService.isDifferenceWithRpimValueString(this.facilityService.rpimAsset.locationDirectionsText, text);
    }
    return isDifference;
  }

  public setStreetTypeByCode(code) {
    if (code !== undefined && code !== null) {
      this.facilityAddressEdit.facilityAddress.streetTypeCode = '';
      for (let i: number = 0; i < this.addressStreetType.length; i++) {
        if (this.addressStreetType[i].code === code) {
          this.facilityAddressEdit.facilityAddress.streetTypeCode = this.addressStreetType[i].code;
          break;
        }
      }
    }
  }

  public setStreetDirectionByCode(code) {
    if (code !== undefined && code !== null) {
      this.facilityAddressEdit.facilityAddress.directionCode = '';
      for (let i: number = 0; i < this.addressStreetPostDirection.length; i++) {
        if (this.addressStreetPostDirection[i].code === code) {
          this.facilityAddressEdit.facilityAddress.directionCode = this.addressStreetPostDirection[i].code;
          break;
        }
      }
    }
  }

  public setAddressTypeCodeByCode(code) {
    if (code !== undefined && code !== null) {
      this.facilityAddressEdit.facilityAddress.addressTypeCode = '';
      for (let i: number = 0; i < this.addressType.length; i++) {
        if (this.addressType[i].code === code) {
          this.facilityAddressEdit.facilityAddress.addressTypeCode = this.addressType[i].code;
          break;
        }
      }
    }
  }

  public setLatitudeValid(valid: boolean) {
    this.isLatitudeValid = valid;
  }

  public setLongitudeValid(valid: boolean) {
    this.isLongitudeValid = valid;
  }

  public convertToString(value: any) {
    if (value !== null && value !== undefined) {
      return value.toString();
    } else {
      return '';
    }
  }

  private setEditing(isEditing: boolean): void {
    this.editingAddress = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
