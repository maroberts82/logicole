import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {SpaceService} from '../../../../services/space.service';
import {UtilService} from '../../../../../../services/util.service';
import {RoomDataDrop} from '../../../models/room-data-drop.model';
import {Room} from '../../../models/space.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-space-data-drops',
  templateUrl: './space-data-drops.component.html',
  styles: []
})

export class SpaceDataDropsComponent implements OnInit, OnDestroy {
  public collapsed: boolean = false;
  public roomDataDropEdit: Array<RoomDataDrop> = [];
  public editingDataDrops: boolean = false;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public canAdd: boolean;
  public canEdit: boolean;

  constructor(public spaceService: SpaceService,
              public utilService: UtilService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_DATA_DROP_CREATE)){
      this.canAdd = true;
    }
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_DATA_DROP_EDIT)){
      this.canEdit = true;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addRoomDataDrop(): void {
    this.collapsed = false;

    if (!this.roomDataDropEdit) {
      this.roomDataDropEdit = [];
    }

    const dataDrop: RoomDataDrop = new RoomDataDrop();
    dataDrop.isNewRecord = true;
    this.roomDataDropEdit.splice(0, 0, dataDrop);
  }

  public markForDelete(index: number) {
    if (!this.utilService.isNullOrEmpty(this.roomDataDropEdit[index])) {
      if (this.roomDataDropEdit[index].isNewRecord) {
        this.deleteRoomDataDrop(index);
      } else {
        this.roomDataDropEdit[index].isMarkedForDelete = true;
      }
    }
  }

  private deleteRoomDataDrop(index: number) {
    if (!this.utilService.isNullOrEmpty(this.roomDataDropEdit[index])) {
      this.roomDataDropEdit.splice(index, 1);
    }
  }

  public editRoomDataDrops(): void {
    this.collapsed = false;
    this.roomDataDropEdit = [];
    for (const dataDrop of this.spaceService.selectedRoom.dataDrops) {
      this.roomDataDropEdit.push(new RoomDataDrop(dataDrop));
    }
    this.setEditing(true);
  }

  public cancelEditRoomDataDrops(): void {
    this.setEditing(false);
  }

  private deleteAnyMarkedForDelete() {
    for (let i = this.roomDataDropEdit.length - 1; i >= 0; i--) {
      if (this.roomDataDropEdit[i].isMarkedForDelete) {
        this.deleteRoomDataDrop(i);
      }
    }
  }

  private checkForDuplicates(): boolean {
    const existingIds: Array<string> = [];
    let duplicateExists: boolean = false;
    for (let i = 0; i < this.roomDataDropEdit.length; i++) {
      const indexedId: string = this.roomDataDropEdit[i].dataDropId;
      if (existingIds.indexOf(indexedId) === -1) {
        existingIds.push(indexedId);
      } else {
        duplicateExists = true;
        break;
      }
    }

    return duplicateExists;
  }

  public save() {
    this.deleteAnyMarkedForDelete();
    this.saveRoomDataDrops();
  }

  public saveRoomDataDrops(): void {
    if (this.isValid()) {
      this.spaceService.updateRoomDataDrops(this.spaceService.selectedRoom.id, this.roomDataDropEdit).pipe(takeUntil(this.destroy$)).subscribe(room => {
        this.notificationService.successMsg('Room Data Drops have been updated');
        this.spaceService.selectedRoom = new Room(room);
        this.spaceService.displayCategoryValues(room);
        this.setEditing(false);
      });
    }
  }

  public isValid(): boolean {
    let valid: boolean = false;
    const fieldName: string = this.checkAllRequiredFields();

    if (fieldName !== '') {
      this.notificationService.errorMsg(fieldName + ' is required');
    } else if (this.checkForDuplicates()) {
      this.notificationService.errorMsg('Duplicate Data Drop cannot be saved');
    } else {
      valid = true;
    }
    return valid;
  }

  private checkAllRequiredFields(): string {
    let fieldName: string = '';
    if (!this.utilService.isNullOrEmpty(this.roomDataDropEdit)) {
      for (let i = 0; i < this.roomDataDropEdit.length; i++) {
        if (this.roomDataDropEdit[i].dataDropId === null || this.roomDataDropEdit[i].dataDropId === '') {
          fieldName = 'Data Drop ID';
          break;
        }
      }
    }
    return fieldName;
  }

  private setEditing(value: boolean) {
    this.editingDataDrops = value;
    this.spaceService.editingAnyRoomComponent = value;
  }
}
