import {Component, OnDestroy, OnInit} from '@angular/core';
import {SpaceService} from '../../../../services/space.service';
import {RoomAttribute} from '../../../models/room-attribute.model';
import {UtilService} from '../../../../../../services/util.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {AttributeTypeRef} from '../../../models/attribute-type-ref.model';
import {SpaceLookupService} from '../../../../services/space-lookup.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Room} from '../../../models/space.model';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-space-attributes',
  templateUrl: './space-attributes.component.html',
  styles: []
})
export class SpaceAttributesComponent implements OnInit, OnDestroy {

  public collapsed: boolean = false;

  public attributes: RoomAttribute[] = [];

  public roomAttributeEdit: RoomAttribute[] = [];
  public editingAttributes: boolean = false;
  public attributeTypeList: Array<string> = [];

  public canAdd: boolean;
  public canEdit: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public spaceService: SpaceService,
              public spaceLookupService: SpaceLookupService,
              private permissionService: PermissionService,
              private arraySortPipe: ArraySortPipePipe,
              public utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_ATTRIBUTE_CREATE)){
      this.canAdd = true;
    }
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_ATTRIBUTE_UPDATE)){
      this.canEdit = true;
    }
    this.spaceService.selectedRoom.attributes = this.arraySortPipe.transform(this.spaceService.selectedRoom.attributes, 'attributeTypeRef.name');
    this.spaceService.selectedRoom.attributes = this.arraySortPipe.transform(this.spaceService.selectedRoom.attributes, 'attributeTypeRef.type');
    this.getAttributeTypeList();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getAttributeTypeList() {
    this.attributeTypeList = [];
    this.attributeTypeList.push('');

    this.spaceLookupService.getAttributeTypeList().pipe(takeUntil(this.destroy$)).subscribe(list => {
      for (let i = 0; i < list.length; i++) {
        this.attributeTypeList.push(list[i]);
      }
    });
  }

  public getAttributeNameList(type: string): any[] {
    const attributeNameList: Array<{ text: string, value: string }> = [];

    this.spaceService.attributeTypes
      .filter(option => option.type === type || this.utilService.isNullOrEmpty(type))
      .sort((type1, type2) => {
        return type1.name.localeCompare(type2.name) || type1.type.localeCompare(type2.type);
      })
      .forEach((option, i, options) => {
        // if there are duplicates, concatenate group in parens after the name to distinguish them
        let list: { text: string; value: string };
        const previousOptionName = (i === 0 ? '' : options[i - 1].name);
        const nextOptionName = (options.length - 1 === i ? '' : options[i + 1].name);
        if (option.name === previousOptionName || option.name === nextOptionName) {
          list = {text: option.name + ' (' + option.type + ')', value: option.id};
        } else {
          list = {text: option.name, value: option.id};
        }
        attributeNameList.push(list);
      });

    return attributeNameList;
  }

  public addRoomAttribute(): void {
    // DSE-4698 when New is clicked always make sure section is shown
    this.collapsed = false;

    if (!this.roomAttributeEdit) {
      this.roomAttributeEdit = [];
    }

    const roomAttribute: RoomAttribute = new RoomAttribute();
    roomAttribute.isNewRecord = true;
    roomAttribute.attributeNameList = this.getAttributeNameList(null);
    this.roomAttributeEdit.splice(0, 0, roomAttribute);
  }

  public cancelRoomAttributeEdit(): void {
    this.setEditing(false);
    this.roomAttributeEdit = [];
  }

  public editRoomAttributes(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.roomAttributeEdit = [];
    for (const attribute of this.spaceService.selectedRoom.attributes) {
      const newRoomAttribute: RoomAttribute = new RoomAttribute();
      newRoomAttribute.attributeTypeRef = new AttributeTypeRef(attribute.attributeTypeRef);
      if (this.utilService.isNullOrEmpty(attribute.value)) {
        newRoomAttribute.value = '';
      } else {
        newRoomAttribute.value = attribute.value;
      }
      this.setEditAttributeNameList(newRoomAttribute.attributeTypeRef.type, newRoomAttribute);
      this.roomAttributeEdit.push(newRoomAttribute);
    }
    this.setEditing(true);
  }

  public setEditAttributeNameList(type: string, roomAttribute: RoomAttribute) {
    roomAttribute.attributeNameList = [];
    this.getAttributeNameList(type).forEach(attribute => {
      roomAttribute.attributeNameList.push(attribute);
    });
  }

  public isValid(): boolean {
    let valid: boolean = false;
    const fieldName: string = this.checkAllRequiredFields();

    if (fieldName !== '') {
      this.notificationService.errorMsg(fieldName + ' is required');
    } else if (this.roomHasDuplicateAttributes()) {
      this.notificationService.errorMsg('Attributes must be unique and cannot contain duplicates');
    } else {
      valid = true;
    }
    return valid;
  }

  private checkAllRequiredFields(): string {
    let fieldName: string = '';
    if (!this.utilService.isNullOrEmpty(this.roomAttributeEdit)) {
      for (let i = 0; i < this.roomAttributeEdit.length; i++) {
        if (this.roomAttributeEdit[i].attributeTypeRef.type === null || this.roomAttributeEdit[i].attributeTypeRef.type === '') {
          fieldName = 'Group';
          break;
        } else if (this.roomAttributeEdit[i].attributeTypeRef.name === null || this.roomAttributeEdit[i].attributeTypeRef.name === '') {
          fieldName = 'Name';
          break;
        }
      }
    }
    return fieldName;
  }

  private roomHasDuplicateAttributes(): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(this.roomAttributeEdit)) {
      for (let i = 0; i < this.roomAttributeEdit.length; i++) {
        if (!this.roomAttributeEdit[i].isMarkedForDelete) {  // only check row if not marked for delete
          isDuplicate = this.checkDuplicateAttributes(i, this.roomAttributeEdit[i].attributeTypeRef.id, this.roomAttributeEdit[i].value);
          if (isDuplicate) {
            break;
          }
        }
      }
    }
    return isDuplicate;
  }

  private checkDuplicateAttributes(idx: number, id: string = null, value: string): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(id)) {
      for (let i = 0; i < this.roomAttributeEdit.length; i++) {
        if (!this.roomAttributeEdit[i].isMarkedForDelete) {  // only check row if not marked for delete
          if (i !== idx && this.roomAttributeEdit[i].attributeTypeRef.id === id && this.roomAttributeEdit[i].value === value) {
            isDuplicate = true;
            break;
          }
        }
      }
    }
    return isDuplicate;
  }

  public attributeType_valueChanged(type: string, i: number): void {
    if (!this.utilService.isNullOrEmpty(type)) {
      this.roomAttributeEdit[i].attributeTypeRef.type = type;
      this.roomAttributeEdit[i].attributeTypeRef.name = '';
      this.roomAttributeEdit[i].value = '';
    }
    this.setEditAttributeNameList(type, this.roomAttributeEdit[i]);
  }

  public attributeName_valueChanged(id: string, i: number): void {
    if (this.utilService.isNullOrEmpty(id)) {
      const newAttributeTypeRef: AttributeTypeRef = new AttributeTypeRef();
      newAttributeTypeRef.type = this.roomAttributeEdit[i].attributeTypeRef.type;
      this.roomAttributeEdit[i].attributeTypeRef = newAttributeTypeRef;
    } else {
      const attributeTypeRef = this.spaceService.attributeTypes.find(attribute => attribute.id === id);
      if (attributeTypeRef) {
        this.roomAttributeEdit[i].attributeTypeRef = new AttributeTypeRef(attributeTypeRef);
        if (this.roomHasDuplicateAttributes()) {
          this.notificationService.errorMsg('Attributes must be unique and cannot contain duplicates');
        }
      }
    }
  }

  public attributeValue_valueChanged(): void {
    if (this.roomHasDuplicateAttributes()) {
      this.notificationService.errorMsg('Attributes must be unique and cannot contain duplicates');
    }
  }

  public markForDelete(i: number) {
    if (!this.utilService.isNullOrEmpty(this.roomAttributeEdit[i])) {
      if (this.roomAttributeEdit[i].isNewRecord) {
        this.deleteRoomAttributes(i);
      } else {
        this.roomAttributeEdit[i].isMarkedForDelete = true;
      }
    }
  }

  private deleteRoomAttributes(i: number) {
    if (!this.utilService.isNullOrEmpty(this.roomAttributeEdit[i])) {
      this.roomAttributeEdit.splice(i, 1);
    }
  }

  private deleteAnyMarkedForDelete() {
    for (let i = this.roomAttributeEdit.length - 1; i >= 0; i--) {
      if (this.roomAttributeEdit[i].isMarkedForDelete) {
        this.deleteRoomAttributes(i);
      }
    }
  }

  public save() {
    if (this.isValid()) {
      this.deleteAnyMarkedForDelete();
      this.updateRoomAttribute(this.spaceService.selectedRoom.id, this.roomAttributeEdit);
    }
  }

  private updateRoomAttribute(roomId: string, attributes: RoomAttribute[]) {
    this.spaceService.updateRoomAttributes(roomId, attributes.map(attribute => attribute.getServerObject()))
      .pipe(takeUntil(this.destroy$))
      .subscribe(room => {
        this.notificationService.successMsg('Room Attributes saved');
        this.spaceService.selectedRoom = new Room(room);
        this.spaceService.selectedRoom.attributes = this.arraySortPipe.transform(this.spaceService.selectedRoom.attributes, 'attributeTypeRef.name');
        this.spaceService.selectedRoom.attributes = this.arraySortPipe.transform(this.spaceService.selectedRoom.attributes, 'attributeTypeRef.type');
        this.spaceService.displayCategoryValues(room);
        this.setEditing(false);
      });
  }

  private setEditing(value: boolean) {
    this.editingAttributes = value;
    this.spaceService.editingAnyRoomComponent = value;
  }
}
