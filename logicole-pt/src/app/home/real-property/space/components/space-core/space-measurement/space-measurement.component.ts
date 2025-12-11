import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {SpaceService} from '../../../../services/space.service';
import {RoomMeasurement} from '../../../models/room-measurement.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Room} from '../../../models/space.model';
import {NgForm} from '@angular/forms';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-space-measurement',
  templateUrl: './space-measurement.component.html',
  styles: []
})
export class SpaceMeasurementComponent implements OnInit, OnDestroy {

  @ViewChild('editRoomClassificationForm') public editRoomMeasurementForm: NgForm;
  @Input() public newRoom: boolean = false;
  public collapsed: boolean = false;
  public spaceRoomMeasurementEdit: RoomMeasurement;
  public editingMeasurement: boolean = false;

  public minMeasurementValue: number = 0;
  public maxMeasurementValue: number = 999999.999999;
  public maxDecimalPlaces: number = 6;

  public canUpdate: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public spaceService: SpaceService,
              public utilService: UtilService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_MEASUREMENT_UPDATE)){
      this.canUpdate = true;
    }
    if (this.newRoom) { // if this component is being displayed on the New Room view
      this.spaceRoomMeasurementEdit = new RoomMeasurement();
      this.spaceRoomMeasurementEdit.sizeUnit = this.spaceService.SQUARE_FEET_UNIT;
      this.spaceRoomMeasurementEdit.perimeterUnit = this.spaceService.FEET_UNIT;
      if (this.spaceService.addingNewSpaceLikeSelectedSpace) {
        // if this component is being displayed on the New Space/Room view when doing a "clone"
        this.editRoomMeasurementInfo();
      }
    }
    this.spaceService.loadSpaceMeasurementUnits();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editRoomMeasurementInfo(): void {
    this.collapsed = false;
    this.spaceRoomMeasurementEdit = new RoomMeasurement(this.spaceService.selectedRoom.measurement);
    this.spaceRoomMeasurementEdit.roomId = this.spaceService.selectedRoom.id;
    this.setEditing(true);
  }

  public cancelEditRoomMeasurementInfo(): void {
    this.setEditing(false);
  }

  public removeCodeFromUnitString(unit: string): string {
    const delimiterPos = unit.lastIndexOf(' - ');
    return unit.substring(delimiterPos + 3);
  }

  public save(): void {
    if (this.isValid()) {
      this.spaceService.updateRoomMeasurement(this.spaceRoomMeasurementEdit).pipe(takeUntil(this.destroy$)).subscribe(room => {
        this.setRoomMeasurement(room);
        this.notificationService.successMsg('Space Management Measurement has been saved');
        this.setEditing(false);
        this.spaceService.refreshSpaceManagementDataRequired$.next(true);
      });
    }
  }

  private setRoomMeasurement(room: Room) {
    this.spaceService.selectedRoom = new Room(room);
    this.spaceService.displayCategoryValues(room);
  }

  public isValid(): boolean {
    let valid: boolean = true;

    if (typeof this.spaceRoomMeasurementEdit.size !== 'number') {
      this.notificationService.errorMsg('Size must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.spaceRoomMeasurementEdit.size) {
      if (this.spaceRoomMeasurementEdit.size < this.minMeasurementValue || this.spaceRoomMeasurementEdit.size > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Size must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.spaceRoomMeasurementEdit.sizeUnit)) {
        this.notificationService.errorMsg('If a Size is specified then a Size unit must be specified.');
        valid = false;
      }
    }

    if (typeof this.spaceRoomMeasurementEdit.perimeter !== 'number') {
      this.notificationService.errorMsg('Perimeter must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.spaceRoomMeasurementEdit.perimeter) {
      if (this.spaceRoomMeasurementEdit.perimeter < this.minMeasurementValue || this.spaceRoomMeasurementEdit.perimeter > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Perimeter must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.spaceRoomMeasurementEdit.perimeterUnit)) {
        this.notificationService.errorMsg('If a Perimeter is specified then a Perimeter unit must be specified.');
        valid = false;
      }
    }

    if (typeof this.spaceRoomMeasurementEdit.ceilingHeight !== 'number') {
      this.notificationService.errorMsg('Ceiling Height must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.spaceRoomMeasurementEdit.ceilingHeight) {
      if (this.spaceRoomMeasurementEdit.ceilingHeight < this.minMeasurementValue || this.spaceRoomMeasurementEdit.ceilingHeight > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Ceiling Height must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.spaceRoomMeasurementEdit.ceilingHeightUnit)) {
        this.notificationService.errorMsg('If a Ceiling Height is specified then a Ceiling Height unit must be specified.');
        valid = false;
      }
    }

    if (typeof this.spaceRoomMeasurementEdit.length !== 'number') {
      this.notificationService.errorMsg('Length must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.spaceRoomMeasurementEdit.length) {
      if (this.spaceRoomMeasurementEdit.length < this.minMeasurementValue || this.spaceRoomMeasurementEdit.length > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Length must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.spaceRoomMeasurementEdit.lengthUnit)) {
        this.notificationService.errorMsg('If a Length is specified then a Length unit must be specified.');
        valid = false;
      }
    }

    if (typeof this.spaceRoomMeasurementEdit.width !== 'number') {
      this.notificationService.errorMsg('Width must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.spaceRoomMeasurementEdit.width) {
      if (this.spaceRoomMeasurementEdit.width < this.minMeasurementValue || this.spaceRoomMeasurementEdit.width > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Width must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.spaceRoomMeasurementEdit.widthUnit)) {
        this.notificationService.errorMsg('If a Width is specified then a Width unit must be specified.');
        valid = false;
      }
    }

    if (typeof this.spaceRoomMeasurementEdit.usableHeight !== 'number') {
      this.notificationService.errorMsg('Usable Height must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.spaceRoomMeasurementEdit.usableHeight) {
      if (this.spaceRoomMeasurementEdit.usableHeight < this.minMeasurementValue || this.spaceRoomMeasurementEdit.usableHeight > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Usable Height must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.spaceRoomMeasurementEdit.usableHeightUnit)) {
        this.notificationService.errorMsg('If a Usable Height is specified then a Usable Height unit must be specified.');
        valid = false;
      }
    }

    if (typeof this.spaceRoomMeasurementEdit.exteriorGrossArea !== 'number') {
      this.notificationService.errorMsg('Exterior Gross Area must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.spaceRoomMeasurementEdit.exteriorGrossArea) {
      if (this.spaceRoomMeasurementEdit.exteriorGrossArea < this.minMeasurementValue || this.spaceRoomMeasurementEdit.exteriorGrossArea > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Exterior Gross Area must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.spaceRoomMeasurementEdit.exteriorGrossAreaUnit)) {
        this.notificationService.errorMsg('If an Exterior Gross Area is specified then an Exterior Gross Area unit must be specified.');
        valid = false;
      }
    }

    if (typeof this.spaceRoomMeasurementEdit.interiorGrossArea !== 'number') {
      this.notificationService.errorMsg('Interior Gross Area must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.spaceRoomMeasurementEdit.interiorGrossArea) {
      if (this.spaceRoomMeasurementEdit.interiorGrossArea < this.minMeasurementValue || this.spaceRoomMeasurementEdit.interiorGrossArea > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Interior Gross Area must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.spaceRoomMeasurementEdit.interiorGrossAreaUnit)) {
        this.notificationService.errorMsg('If an Interior Gross Area is specified then an Interior Gross Area unit must be specified.');
        valid = false;
      }
    }

    if (typeof this.spaceRoomMeasurementEdit.netArea !== 'number') {
      this.notificationService.errorMsg('Net Area must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.spaceRoomMeasurementEdit.netArea) {
      if (this.spaceRoomMeasurementEdit.netArea < this.minMeasurementValue || this.spaceRoomMeasurementEdit.netArea > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Net Area must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.spaceRoomMeasurementEdit.netAreaUnit)) {
        this.notificationService.errorMsg('If a Net Area is specified then a Net Area unit must be specified.');
        valid = false;
      }
    }

    return valid;
  }

  private setEditing(value: boolean) {
    this.editingMeasurement = value;
    this.spaceService.editingAnyRoomComponent = value;
  }
}

