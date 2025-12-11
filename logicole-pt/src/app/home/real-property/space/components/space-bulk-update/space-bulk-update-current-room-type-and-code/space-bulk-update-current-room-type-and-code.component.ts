import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {RoomCodeDropdown} from '../../../models/room-code-dropdown.model';
import {SpaceType} from '../../../models/space-type.model';
import {SpaceCode} from '../../../models/space-code.model';

@Component({
  selector: 'lc-space-bulk-update-current-room-type-and-code',
  templateUrl: './space-bulk-update-current-room-type-and-code.component.html',
  styles: []
})
export class SpaceBulkUpdateCurrentRoomTypeAndCodeComponent implements OnInit, OnDestroy {

  public noCodesForSelectedTypeMsg: string = 'There are no Current Codes associated with this Current Type.';
  public currentCodeList: Array<RoomCodeDropdown> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public utilService: UtilService,
              public spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setCurrentRoomType(currentRoomType: SpaceType): void {
    this.logger.debug(`setCurrentRoomType() currentRoomType: ${JSON.stringify(currentRoomType)}`);
    if (!this.utilService.isNullOrEmpty(currentRoomType)) {
      this.spaceBulkUpdateService.roomCurrentRoomTypeUpdate = currentRoomType;
      this.spaceBulkUpdateService.roomCurrentCodeUpdate = new RoomCodeDropdown();
      this.spaceBulkUpdateService.roomCurrentCodeUpdate.code = '';
      this.initCurrentCodes(currentRoomType);
    }
  }

  public initCurrentCodes(roomType: SpaceType): void {
    this.currentCodeList = [];
    if (!this.utilService.isNullOrEmpty(roomType)) {
      if (this.utilService.isNullOrEmpty(roomType.subtypes)) {
        roomType.subtypes = [];
      }
      for (let i: number = 0; i < roomType.subtypes.length; i++) {
        this.currentCodeList.push({
          optionValue: roomType.subtypes[i].code + ' - ' + roomType.subtypes[i].description,
          code: roomType.subtypes[i].code,
          roomType: roomType
        });
      }
    } else {
      this.currentCodeList = this.getAllRoomCodes();
    }
  }

  private getAllRoomCodes(): Array<any> {
    const roomCodes: Array<any> = [];
    if (!this.utilService.isNullOrEmpty(this.spaceService.spaceTypes)) {
      for (let i: number = 0; i < this.spaceService.spaceTypes.length; i++) {
        const roomType: SpaceType = this.spaceService.spaceTypes[i];

        if (!this.utilService.isNullOrEmpty(roomType.subtypes)) {
          for (let j: number = 0; j < roomType.subtypes.length; j++) {
            const roomCode: SpaceCode = roomType.subtypes[j];
            roomCodes.push({
              optionValue: roomCode.code + ' - ' + roomCode.description,
              code: roomCode.code,
              roomType: roomType
            });
          }
        }
      }
    }
    return roomCodes;
  }

  public setCurrentCode(currentCode: RoomCodeDropdown): void {
    this.logger.debug(`setCurrentCode() currentCode: ${JSON.stringify(currentCode)}`);
    if (!this.utilService.isNullOrEmpty(currentCode)) {
      this.spaceBulkUpdateService.roomCurrentCodeUpdate = currentCode;

      // Back-fill Current Room Type
      if (currentCode.roomType) {
        this.spaceBulkUpdateService.roomCurrentRoomTypeUpdate = currentCode.roomType;
        this.initCurrentCodes(currentCode.roomType);
      }
    }
  }
}
