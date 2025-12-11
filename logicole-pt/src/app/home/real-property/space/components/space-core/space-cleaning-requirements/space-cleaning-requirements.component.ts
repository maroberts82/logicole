import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {CleaningRequirementRef} from '../../../models/cleaning-requirement-ref.model';
import {RoomCleaningRequirement} from '../../../models/room-cleaning-requirement.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Room} from '../../../models/space.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-space-cleaning-requirements',
  templateUrl: './space-cleaning-requirements.component.html',
  styles: []
})
export class SpaceCleaningRequirementsComponent implements OnInit, OnDestroy {

  @Input() public newRoom: boolean = false;
  public collapsed: boolean = false;
  public roomCleaningRequirementEdit: RoomCleaningRequirement;
  public editingCleaningRequirement: boolean = false;

  public minMeasurementValue: number = 0;
  public maxMeasurementValue: number = 999999.999999;
  public maxDecimalPlaces: number = 6;

  public canUpdate: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public spaceService: SpaceService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_CLEANING_REQ_UPDATE)){
      this.canUpdate = true;
    }
    if (this.newRoom) { // if this component is being displayed on the New Room view
      if (this.spaceService.addingNewSpaceLikeSelectedSpace) {
        // if this component is being displayed on the New Space/Room view when doing a "clone"
        this.roomCleaningRequirementEdit = new RoomCleaningRequirement(this.spaceService.selectedRoom.cleaningReq);
        this.roomCleaningRequirementEdit.areaCleanedUom = this.spaceService.SQUARE_FEET_UNIT;
        this.setCleaningRequirementRef();
      } else {
        this.roomCleaningRequirementEdit = new RoomCleaningRequirement();
        this.roomCleaningRequirementEdit.areaCleanedUom = this.spaceService.SQUARE_FEET_UNIT;
        // when creating a new room/space, we explicitly set these required fields to null
        // so that their associated select validations work
        this.roomCleaningRequirementEdit.cleaningReqmtRef = null;
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getRoomCleaningRequirementEdit() {
    return this.roomCleaningRequirementEdit;
  }

  public editRoomCleaningRequirementInfo(): void {
    this.collapsed = false;
    this.roomCleaningRequirementEdit = new RoomCleaningRequirement(this.spaceService.selectedRoom.cleaningReq);
    this.setCleaningRequirementRef();
    this.setEditing(true);
  }

  private setCleaningRequirementRef() {
    this.logger.debug(`setCleaningRequirementRef() returned cleaningReqmtRef: ${JSON.stringify(this.roomCleaningRequirementEdit.cleaningReqmtRef)}`);
    // convert the selected cleaningReqmt to a cleaningReqmtRef - BT checks that the fields are correct per the BT model
    if (this.utilService.isNullOrEmpty(this.roomCleaningRequirementEdit.cleaningReqmtRef)) {
      this.roomCleaningRequirementEdit.cleaningReqmtRef = new CleaningRequirementRef();
    } else {
      this.roomCleaningRequirementEdit.cleaningReqmtRef = new CleaningRequirementRef(this.roomCleaningRequirementEdit.cleaningReqmtRef);
    }
    if (this.roomCleaningRequirementEdit.cleaningReqmtRef.code) {
      this.roomCleaningRequirementEdit.cleaningReqmtRef.codeDashDescription =
        this.roomCleaningRequirementEdit.cleaningReqmtRef.code + ' - ' + this.roomCleaningRequirementEdit.cleaningReqmtRef.description;
    }
  }

  public cancelEditRoomCleaningRequirementInfo(): void {
    this.setEditing(false);
  }

  public save(): void {
    this.saveRoomCleaningRequirementInfo();
  }

  public saveRoomCleaningRequirementInfo(): void {
    if (this.isValid()) {
      this.setCleaningRequirementRef();
      this.spaceService.updateRoomCleaningRequirement(this.roomCleaningRequirementEdit).pipe(takeUntil(this.destroy$)).subscribe(room => {
        this.setRoomCleaningRequirement(room);
        this.notificationService.successMsg('Room Cleaning Requirement Information has been updated');
        this.setEditing(false);
      });
    }
  }

  private setRoomCleaningRequirement(room: Room): void {
    this.spaceService.selectedRoom = new Room(room);
    this.spaceService.displayCategoryValues(room);
  }

  public cleaningRequirementChanged(): void {
    if (this.utilService.isNullOrEmpty(this.roomCleaningRequirementEdit.cleaningReqmtRef)) {
      this.roomCleaningRequirementEdit.cleaningReqmtRef = new CleaningRequirementRef();
    }
  }

  public isValid(): boolean {
    let valid: boolean = true;

    if (typeof this.roomCleaningRequirementEdit.areaCleaned !== 'number') {
      this.notificationService.errorMsg('Area Cleaned must be a number and the value must be between '
        + this.minMeasurementValue + ' - ' + this.maxMeasurementValue + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.');
      valid = false;
    }
    if (this.roomCleaningRequirementEdit.areaCleaned) {
      if (this.roomCleaningRequirementEdit.areaCleaned < this.minMeasurementValue || this.roomCleaningRequirementEdit.areaCleaned > this.maxMeasurementValue) {
        this.notificationService.errorMsg('Area Cleaned must be between ' + this.minMeasurementValue + ' and ' + this.maxMeasurementValue);
        valid = false;
      } else if (this.utilService.isNullOrEmpty(this.roomCleaningRequirementEdit.areaCleanedUom)) {
        this.notificationService.errorMsg('If a Area Cleaned is specified then a Area Cleaned unit must be specified.');
        valid = false;
      }
    }

    return valid;
  }

  private setEditing(value: boolean) {
    this.editingCleaningRequirement = value;
    this.spaceService.editingAnyRoomComponent = value;
  }
}
