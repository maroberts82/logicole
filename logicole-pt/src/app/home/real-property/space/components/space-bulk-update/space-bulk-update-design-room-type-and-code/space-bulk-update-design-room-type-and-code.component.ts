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
  selector: 'lc-space-bulk-update-design-room-type-and-code',
  templateUrl: './space-bulk-update-design-room-type-and-code.component.html',
  styles: []
})
export class SpaceBulkUpdateDesignRoomTypeAndCodeComponent implements OnInit, OnDestroy {

  public noCodesForSelectedTypeMsg: string = 'There are no Design Codes associated with this Design Type.';
  public designCodeList: Array<RoomCodeDropdown> = [];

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

  public setDesignRoomType(designRoomType: SpaceType): void {
    // this.logger.debug(`setDesignRoomType() designRoomType: ${JSON.stringify(designRoomType)}`);
    if (!this.utilService.isNullOrEmpty(designRoomType)) {
      this.spaceBulkUpdateService.roomDesignRoomTypeUpdate = designRoomType;

      this.spaceBulkUpdateService.roomDesignCodeUpdate = new RoomCodeDropdown();
      this.spaceBulkUpdateService.roomDesignCodeUpdate.code = '';
      this.initDesignCodes(designRoomType);
    }
  }

  public initDesignCodes(roomType: SpaceType): void {
    this.designCodeList = [];
    if (!this.utilService.isNullOrEmpty(roomType)) {
      if (this.utilService.isNullOrEmpty(roomType.subtypes)) {
        roomType.subtypes = [];
      }
      for (let i: number = 0; i < roomType.subtypes.length; i++) {
        this.designCodeList.push({
          optionValue: roomType.subtypes[i].code + ' - ' + roomType.subtypes[i].description,
          code: roomType.subtypes[i].code,
          roomType: roomType
        });
      }
    } else {
      this.designCodeList = this.getAllRoomCodes();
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

  public setDesignCode(designCode: RoomCodeDropdown): void {
    // this.logger.debug(`setDesignCode() designCode: ${JSON.stringify(designCode)}`);
    if (!this.utilService.isNullOrEmpty(designCode)) {
      this.spaceBulkUpdateService.roomDesignCodeUpdate = designCode;

      // Back-fill Design Room Type
      if (designCode.roomType) {
        this.spaceBulkUpdateService.roomDesignRoomTypeUpdate = designCode.roomType;
        this.initDesignCodes(designCode.roomType);
      }
    }
  }
}
