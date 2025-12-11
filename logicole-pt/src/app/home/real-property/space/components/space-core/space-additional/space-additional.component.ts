import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {RoomAdditional} from '../../../models/room-additional.model';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Room} from '../../../models/space.model';
import {NgForm} from '@angular/forms';
import {TagRef} from '../../../../../../models/tag-ref.model';
import {SpaceApiService} from '../../../../services/space-api.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-space-additional',
  templateUrl: './space-additional.component.html',
  styles: []
})
export class SpaceAdditionalComponent implements OnInit, OnDestroy {

  @ViewChild('editRoomAdditionalForm') public editRoomAdditionalForm: NgForm;

  @Input() public newRoom: boolean = false;

  public collapsed: boolean = false;
  public roomAdditionalEdit: RoomAdditional;
  public roomCopy: RoomAdditional;
  public editingAdditional: boolean = false;
  public spaceTags: Array<TagRef> = [];
  public loadingTags: boolean = false;

  public canUpdate: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private notificationService: NotificationService,
              private spaceApiService: SpaceApiService,
              private permissionService: PermissionService,
              public spaceService: SpaceService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_ADDITIONAL_UPDATE)){
      this.canUpdate = true;
    }
    if (this.newRoom) { // if this component is being displayed on the New Room view
      if (this.spaceService.addingNewSpaceLikeSelectedSpace) {
        // if this component is being displayed on the New Space/Room view when doing a "clone"
        this.roomAdditionalEdit = new RoomAdditional(this.spaceService.selectedRoom);
      } else {
        this.roomAdditionalEdit = new RoomAdditional();
      }
    }
    this.loadSpaceTags();
    this.roomCopy = this.roomAdditionalEdit;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadSpaceTags(): void {
    this.loadingTags = true;
    this.spaceApiService.getSpaceTags()
      .pipe(takeUntil(this.destroy$))
      .subscribe(tags => {
        this.spaceTags = tags;
        this.loadingTags = false;
      });
  }

  public getRoomAdditionalEdit() {
    return this.roomAdditionalEdit;
  }

  public editRoomAdditionalInfo(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.roomAdditionalEdit = new RoomAdditional(this.spaceService.selectedRoom);
    this.setEditing(true);
  }

  public cancelEditRoomAdditionalInfo(): void {
    this.roomAdditionalEdit = this.roomCopy;
    this.setEditing(false);
  }

  public save(): void {
    this.saveRoomAdditionalInfo();
  }

  public saveRoomAdditionalInfo(): void {
    if (this.isValid()) {
      this.spaceService.updateRoomAdditional(this.roomAdditionalEdit).pipe(takeUntil(this.destroy$)).subscribe(room => {
        this.setRoomAdditional(room);
        this.spaceService.displayCategoryValues(room);
        this.notificationService.successMsg('Additional Information has been updated');
        this.setEditing(false);
      });
    }
  }

  private setRoomAdditional(room: Room): void {
    this.spaceService.selectedRoom = new Room(room);
    this.spaceService.displayCategoryValues(room);
  }

  public isValid(): boolean {
    let valid: boolean = true;

    if (this.editRoomAdditionalForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editRoomAdditionalForm));
      valid = false;
    }

    return valid;
  }

  private setEditing(value: boolean) {
    this.editingAdditional = value;
    this.spaceService.editingAnyRoomComponent = value;
  }
}
