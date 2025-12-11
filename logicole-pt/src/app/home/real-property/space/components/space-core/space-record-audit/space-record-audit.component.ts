import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {RoomRecordAudit} from '../../../models/room-record-audit.model';
import {NotificationService} from '@lc-services/*';
import {LoggerService} from '@lc-logger-service';
import {DatePipe} from '@angular/common';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Room} from '../../../models/space.model';
import {NgForm} from '@angular/forms';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-space-record-audit',
  templateUrl: './space-record-audit.component.html',
  styles: []
})
export class SpaceRecordAuditComponent implements OnInit, OnDestroy {

  @ViewChild('editRoomRecordAuditForm') public editRoomRecordAuditForm: NgForm;
  @Input() public newRoom: boolean = false;
  public collapsed: boolean = false;
  public roomRecordAuditEdit: RoomRecordAudit;
  public editingRecordAudit: boolean = false;

  public maxDate: Date = new Date();

  public canUpdate: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private datePipe: DatePipe,
              public spaceService: SpaceService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_AUDIT_UPDATE)){
      this.canUpdate = true;
    }
    if (this.newRoom) { // if this component is being displayed on the New Room view
      this.roomRecordAuditEdit = new RoomRecordAudit();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getFacilityRecordAuditEdit() {
    return this.roomRecordAuditEdit;
  }

  public editRoomRecordAuditInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.roomRecordAuditEdit = new RoomRecordAudit(this.spaceService.selectedRoom);
    // this.logger.debug(`editRoomRecordAuditInfo() this.roomRecordAuditEdit: ${JSON.stringify(this.roomRecordAuditEdit)}`);
    this.setEditing(true);
  }

  public cancelEditRoomRecordAuditInfo(): void {
    this.setEditing(false);
  }

  public save(): void {
    this.saveRoomRecordAuditInfo();
  }

  public saveRoomRecordAuditInfo(): void {
    if (this.isValid()) {
      this.spaceService.updateRoomRecordAudit(this.roomRecordAuditEdit).pipe(takeUntil(this.destroy$)).subscribe(room => {
        this.setRoomRecordAudit(room);
        this.notificationService.successMsg('Record Audit Information has been updated');
        this.setEditing(false);
        this.spaceService.refreshSpaceManagementDataRequired$.next(true);
      });
    }
  }

  private isDateValid(dateValue?): boolean {
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date') {
      return true;
    } else {
      return false;
    }
  }

  public setLastAuditDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.roomRecordAuditEdit.lastAuditDate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.roomRecordAuditEdit.lastAuditDate = null;
    }
  }

  private setRoomRecordAudit(room: Room) {
    this.spaceService.selectedRoom = new Room(room);
    this.spaceService.displayCategoryValues(room);
  }

  public isValid(): boolean {
    let isValid: boolean = true;

    if ((this.roomRecordAuditEdit.lastAuditDate === null && (this.roomRecordAuditEdit.lastAuditBy === '' || this.roomRecordAuditEdit.lastAuditBy === null)) || !this.editRoomRecordAuditForm.invalid) {
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editRoomRecordAuditForm));
      isValid = false;
    }

    return isValid;
  }

  private setEditing(value: boolean) {
    this.editingRecordAudit = value;
    this.spaceService.editingAnyRoomComponent = value;
  }
}
