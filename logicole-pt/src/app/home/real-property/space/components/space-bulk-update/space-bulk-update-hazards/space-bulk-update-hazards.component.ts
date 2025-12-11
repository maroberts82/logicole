import {Component, OnInit} from '@angular/core';
import {TextValue} from '../../../../../../models/text-value.model';
import {RoomHazardUpdate} from '../../../models/room-hazard-update.model';
import {LoggerService} from '@lc-logger-service';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';

@Component({
  selector: 'lc-space-bulk-update-hazards',
  templateUrl: './space-bulk-update-hazards.component.html',
  styles: []
})

export class SpaceBulkUpdateHazardsComponent implements OnInit {

  public hazardTypeList: Array<TextValue> = [];

  constructor(private logger: LoggerService,
              private arraySortPipe: ArraySortPipePipe,
              public utilService: UtilService,
              public spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService) {
  }

  public ngOnInit() {
    this.populateHazardTypeDropdownList();
  }

  public addHazardUpdate(): void {
    if (!this.spaceBulkUpdateService.roomHazardUpdates) {
      this.spaceBulkUpdateService.roomHazardUpdates = [];
    }
    const roomHazardUpdate: RoomHazardUpdate = new RoomHazardUpdate();
    roomHazardUpdate.updateAction = 'ADD';
    this.spaceBulkUpdateService.roomHazardUpdates.push(roomHazardUpdate);
  }

  public onPaste($event: ClipboardEvent, index: number) {
    if ($event.clipboardData) {
      // prevent paste operation, then manually get the data and make the change.  If not, then data is applied twice
      $event.preventDefault();

      // we don't know where the user's cursor is when they paste into the text area,
      // so we add a space and add pasted text to the end
      this.spaceBulkUpdateService.roomHazardUpdates[index].comments += ' ' + $event.clipboardData.getData('text');
    }
  }

  private populateHazardTypeDropdownList() {
    this.hazardTypeList = [];
    for (let i = 0; i < this.spaceService.hazardTypes.length; i++) {
      const newHazardType = new TextValue();
      newHazardType.text = this.spaceService.hazardTypes[i].name;
      newHazardType.value = this.spaceService.hazardTypes[i].id;
      this.hazardTypeList.push(newHazardType);
      this.hazardTypeList = this.arraySortPipe.transform(this.hazardTypeList, 'text');
    }
    // this.logger.debug(`populateHazardTypeDropdownList this.hazardTypeList: ${JSON.stringify(this.hazardTypeList)}`);
  }

  public removeHazard(index: number) {
    if (!this.utilService.isNullOrEmpty(this.spaceBulkUpdateService.roomHazardUpdates[index])) {
      this.spaceBulkUpdateService.roomHazardUpdates.splice(index, 1);
    }
  }

  public setRoomHazardUpdateName(id: string, index: number) {
    for (let i = 0; i < this.spaceService.hazardTypes.length; i++) {
      if (this.spaceService.hazardTypes[i].id === id) {
        this.spaceBulkUpdateService.roomHazardUpdates[index].name = this.spaceService.hazardTypes[i].name;
        break;
      }
    }
  }
}
