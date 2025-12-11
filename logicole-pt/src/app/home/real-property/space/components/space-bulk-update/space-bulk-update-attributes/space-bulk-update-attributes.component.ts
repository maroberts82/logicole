import {Component, OnDestroy, OnInit} from '@angular/core';
import {TextValue} from '../../../../../../models/text-value.model';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {RoomAttributeUpdate} from '../../../models/room-attribute-update.model';
import {takeUntil} from 'rxjs/operators';
import {SpaceLookupService} from '../../../../services/space-lookup.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-space-bulk-update-attributes',
  templateUrl: './space-bulk-update-attributes.component.html',
  styles: []
})
export class SpaceBulkUpdateAttributesComponent implements OnInit, OnDestroy {

  public attributeTypeList: string[] = [];
  public attributeNameList:  { [key: string]: Array<TextValue>[] }[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public utilService: UtilService,
              public spaceService: SpaceService,
              public spaceLookupService: SpaceLookupService,
              public spaceBulkUpdateService: SpaceBulkUpdateService) {
  }

  public ngOnInit() {
    this.getAttributeTypeList();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addAttributeUpdate(): void {
    if (!this.spaceBulkUpdateService.roomAttributeUpdates) {
      this.spaceBulkUpdateService.roomAttributeUpdates = [];
    }
    const roomAttributeUpdate: RoomAttributeUpdate = new RoomAttributeUpdate();
    roomAttributeUpdate.updateAction = 'ADD';
    this.spaceBulkUpdateService.roomAttributeUpdates.push(roomAttributeUpdate);
  }

  private getAttributeTypeList() {
    this.attributeTypeList = [];
    this.spaceLookupService.getAttributeTypeList().pipe(takeUntil(this.destroy$)).subscribe(list => {
      for (let i = 0; i < list.length; i++) {
        this.attributeTypeList.push(list[i]);
      }
    });
  }

  public getAttributeNameList(type: string): TextValue[] {
    const attributeNameList: Array<TextValue> = [];
    attributeNameList.push({text: null, value: null});
    this.spaceService.attributeTypes.filter(option => option.type === type).map(option => {
      const list = {text: option.name, value: option.id, sortBy: option.name};
      attributeNameList.push(list);
    });
    return attributeNameList;
  }

  public removeAttribute(index: number) {
    if (!this.utilService.isNullOrEmpty(this.spaceBulkUpdateService.roomAttributeUpdates[index])) {
      this.spaceBulkUpdateService.roomAttributeUpdates.splice(index, 1);
    }
  }

  public setRoomAttributeUpdateName(id: string, index: number) {
    for (let i = 0; i < this.spaceService.attributeTypes.length; i++) {
      if (this.spaceService.attributeTypes[i].id === id) {
        this.spaceBulkUpdateService.roomAttributeUpdates[index].type = this.spaceService.attributeTypes[i].type;
        this.spaceBulkUpdateService.roomAttributeUpdates[index].name = this.spaceService.attributeTypes[i].name;
        break;
      }
    }
  }

  public onAttributeTypeChange(attributeType: string, index: number) {
    this.attributeNameList[index.toString()] = this.getAttributeNameList(attributeType);
  }
}
