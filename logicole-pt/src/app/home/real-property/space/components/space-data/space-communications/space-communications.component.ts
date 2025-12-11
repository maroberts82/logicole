import {Component, OnDestroy, OnInit} from '@angular/core';
import {SpaceService} from '../../../../services/space.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {RoomPhone} from '../../../models/room-phone.model';
import {RoomCommunication} from '../../../models/room-communication.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Room} from '../../../models/space.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-space-communications',
  templateUrl: './space-communications.component.html',
  styles: []
})
export class SpaceCommunicationsComponent implements OnInit, OnDestroy {

  public collapsed: boolean = false;
  public classOfServiceList: Array<any> = [];
  public roomCommunicationEdit: Array<RoomPhone> = [];
  public editingCommunications: boolean = false;

  public canAdd: boolean;
  public canEdit: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public spaceService: SpaceService,
              public utilService: UtilService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_COMMS_CREATE)){
      this.canAdd = true;
    }
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_COMMS_UPDATE)){
      this.canEdit = true;
    }
    this.spaceService.loadPhoneClass();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private populateClassOfServiceDropdownList() {
    this.classOfServiceList = [];
    for (let i = 0; i < this.spaceService.phoneClass.length; i++) {
      const list = {
        text: this.spaceService.phoneClass[i],
        value: this.spaceService.phoneClass[i],
        sortBy: this.spaceService.phoneClass[i]
      };
      this.classOfServiceList.push(list);
    }
  }

  public addRoomCommunication(): void {
    this.collapsed = false;

    if (!this.roomCommunicationEdit) {
      this.roomCommunicationEdit = [];
    }
    const roomPhone: RoomPhone = new RoomPhone();
    roomPhone.isNewRecord = true;
    this.roomCommunicationEdit.splice(0, 0, roomPhone);
  }

  public cancelRoomCommunicationEdit(): void {
    this.setEditing(false);
    this.roomCommunicationEdit = [];
  }

  public compareRefById(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }

  public createRoomCommunication(roomCommunication: RoomPhone) {
    delete roomCommunication.isMarkedForDelete;
  }

  public editRoomCommunications(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;
    this.populateClassOfServiceDropdownList();

    this.roomCommunicationEdit = [];
    for (const phone of this.spaceService.selectedRoom.phones) {
      this.roomCommunicationEdit.push(new RoomPhone(phone));
    }
    this.setEditing(true);
  }


  public getRoomCommunicationEdit() {
    return this.roomCommunicationEdit;
  }

  public isValid(): boolean {
    const valid: boolean = true;

    for (let i: number = 0; i < this.roomCommunicationEdit.length; i++) {
      const roomPhone: RoomPhone = this.roomCommunicationEdit[i];
      if (this.utilService.isNullOrEmpty(roomPhone.phoneExtension) && this.utilService.isNullOrEmpty(roomPhone.phoneClass) && this.utilService.isNullOrEmpty(roomPhone.jackId)) {
        this.notificationService.errorMsg('At least one field is required on each communication record.');
        return false;
      }
    }

    return valid;
  }

  public markForDelete(index: number) {
    if (!this.utilService.isNullOrEmpty(this.roomCommunicationEdit[index])) {
      if (this.roomCommunicationEdit[index].isNewRecord) {
        this.deleteRoomCommunication(index);
      } else {
        this.roomCommunicationEdit[index].isMarkedForDelete = true;
      }
    }
  }

  private deleteRoomCommunication(index: number) {
    if (!this.utilService.isNullOrEmpty(this.roomCommunicationEdit[index])) {
      this.roomCommunicationEdit.splice(index, 1);
    }
  }

  private deleteAnyMarkedForDelete() {
    for (let i = this.roomCommunicationEdit.length - 1; i >= 0; i--) {
      if (this.roomCommunicationEdit[i].isMarkedForDelete) {
        this.deleteRoomCommunication(i);
      }
    }
  }

  public save() {
    if (this.isValid()) {
      this.deleteAnyMarkedForDelete();
      this.updateRoomCommunication(this.spaceService.selectedRoom.id, this.roomCommunicationEdit);
    }
  }

  private updateRoomCommunication(roomId: string, roomPhone: RoomPhone[]) {
    const newRoomCommunication: RoomCommunication = new RoomCommunication();
    newRoomCommunication.roomId = roomId;
    for (let i = 0; i < roomPhone.length; i++) {
      const newRoomPhone: RoomPhone = new RoomPhone();
      newRoomPhone.phoneExtension = roomPhone[i].phoneExtension;
      newRoomPhone.phoneClass = roomPhone[i].phoneClass;
      newRoomPhone.jackId = roomPhone[i].jackId;
      if (roomPhone[i].isMarkedForDelete != null) {
        newRoomPhone.isMarkedForDelete = roomPhone[i].isMarkedForDelete;
      } else {
        newRoomPhone.isMarkedForDelete = false;
      }
      newRoomCommunication.phones.push(newRoomPhone);
    }

    this.spaceService.updateRoomCommunication(newRoomCommunication).pipe(takeUntil(this.destroy$)).subscribe(room => {
      this.notificationService.successMsg('Room Communications saved');
      this.spaceService.selectedRoom = new Room(room);
      this.spaceService.displayCategoryValues(room);
      this.populateClassOfServiceDropdownList();
      this.setEditing(false);
    });
  }

  private setEditing(value: boolean) {
    this.editingCommunications = value;
    this.spaceService.editingAnyRoomComponent = value;
  }
}
