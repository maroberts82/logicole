import {Component, Input, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {SpaceService} from '../../../../services/space.service';
import {UtilService} from '../../../../../../services/util.service';

import {AddressStreetTypeCode} from '../../../../models/address-street-type-code.model';
import {AddressTypeCode} from '../../../../models/address-type-code.model';
import {AddressStreetPostDirectionCode} from '../../../../models/address-street-post-direction-code.model';
import {Occupant} from '../../../models/occupant.model';
import {RealPropertyAddress} from '../../../../models/real-property-address.model';

@Component({
  selector: 'lc-space-occupants-address',
  templateUrl: './space-occupants-address.component.html',
  styles: []
})
export class SpaceOccupantsAddressComponent implements OnInit {

  @Input() public newOccupant: boolean = false;
  public collapsed: boolean = false;
  public addressEdit: RealPropertyAddress;
  public editingOccupantAddress: boolean = false;
  public canEditActiveFlag: boolean = false;

  public addressStreetType: Array<AddressStreetTypeCode>;
  public addressType: Array<AddressTypeCode>;
  public addressStreetPostDirection: Array<AddressStreetPostDirectionCode>;

  constructor(public spaceService: SpaceService,
              public utilService: UtilService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService) {
  }

  public ngOnInit() {
    this.addressEdit = new RealPropertyAddress(this.spaceService.selectedOccupant.address);
    this.canEditActiveFlag = this.permissionService.checkElements('real-property-space-occupant-address-update');

    this.loadAddressStreetType();
    this.loadAddressType();
    this.loadAddressStreetPostDirection();

    this.scrollToTop();
  }

  private loadAddressStreetType(): void {
    this.realPropertyLookupService.getAddressStreetTypeCodes().subscribe(codes => {
      this.addressStreetType = codes;
    }, error => {
      this.notificationService.errorMsg('The list of Address Street Type could not be loaded');
    });
  }

  private loadAddressType(): void {
    this.realPropertyLookupService.getAddressTypeCodes().subscribe(codes => {
      this.addressType = codes;
    }, error => {
      this.notificationService.errorMsg('The list of Address Type could not be loaded');
    });
  }

  private loadAddressStreetPostDirection(): void {
    this.realPropertyLookupService.getAddressStreetPostDirectionCodes().subscribe(codes => {
      this.addressStreetPostDirection = codes;
    }, error => {
      this.notificationService.errorMsg('The list of Address Street Direction could not be loaded');
    });
  }

  public cancelOccupantAddressEdit(): void {
    this.setEditing(false);
  }

  public editOccupantAddress(): void {
    this.collapsed = false;
    this.addressEdit = new RealPropertyAddress(this.spaceService.selectedOccupant.address);
    this.setEditing(true);
  }

  public isValid(): boolean {
    const valid: boolean = true;
    return valid;
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public save() {
    if (this.isValid()) {
      this.setOccupantAddress(this.addressEdit);
      this.spaceService.updateOccupant(this.spaceService.selectedOccupant).subscribe(occupant => {
        this.setOccupant(occupant);
        this.notificationService.successMsg('Occupant Address saved');
        this.setEditing(false);
      });
    }
  }

  private setOccupantAddress(occupantAddress: RealPropertyAddress): void {
    this.spaceService.selectedOccupant.address = occupantAddress;
  }

  private setOccupant(occupant: Occupant): void {
    this.spaceService.selectedOccupant = occupant;
  }

  private setEditing(value: boolean) {
    this.editingOccupantAddress = value;
    this.spaceService.editingAnyOccupantComponent = value;
  }
}
