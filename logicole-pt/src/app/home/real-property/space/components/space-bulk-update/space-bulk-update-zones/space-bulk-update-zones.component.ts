import {Component, OnDestroy, OnInit} from '@angular/core';
import {Zone} from '../../../models/zone.model';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {takeUntil} from 'rxjs/operators';
import {RoomZoneUpdate} from '../../../models/room-zone-update.model';
import {TextValue} from '../../../../../../models/text-value.model';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';

@Component({
  selector: 'lc-space-bulk-update-zones',
  templateUrl: './space-bulk-update-zones.component.html',
  styles: []
})
export class SpaceBulkUpdateZonesComponent implements OnInit, OnDestroy {

  public areRoomsInSameFacility: boolean = false;
  public roomsNotInSameFacilityError: string = 'When doing a zone bulk update, the selected rooms must all be in the same facility.';
  public noZonesInFacilityError: string = 'No zones have been created for the facility associated with the selected rooms. ' +
    'Please create zones before attempting a zone bulk update.';

  public areZonesLoading: boolean = false;
  public currentZones: Zone[] = [];
  public zoneList: Array<TextValue> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private arraySortPipe: ArraySortPipePipe,
              public utilService: UtilService,
              public spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService) {
  }

  public ngOnInit() {
    this.areRoomsInSameFacility = this.spaceBulkUpdateService.areRoomsInSameFacility();
    if (this.areRoomsInSameFacility) {
      this.getFacilityAndLoadZones();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addZoneUpdate(): void {
    if (!this.spaceBulkUpdateService.roomZoneUpdates) {
      this.spaceBulkUpdateService.roomZoneUpdates = [];
    }
    const roomZoneUpdate: RoomZoneUpdate = new RoomZoneUpdate();
    roomZoneUpdate.updateAction = 'ADD';
    this.spaceBulkUpdateService.roomZoneUpdates.push(roomZoneUpdate);
  }

  public getFacilityAndLoadZones(): void {
    // use id to retrieve the complete Room record
    this.areZonesLoading = true;
    this.spaceService.getRoomById(this.spaceService.selectedRoomSummaries[0].id)
      .pipe(takeUntil(this.destroy$)).subscribe(room => {
      this.currentZones = [];
      this.spaceService.getZonesByFacilityId(room.facilityRef.id)
        .pipe(takeUntil(this.destroy$)).subscribe((response: Array<Zone>) => {
        for (let i = 0; i < response.length; i++) {
          const zone: Zone = response[i];
          this.currentZones[i] = new Zone(zone);
        }
        this.areZonesLoading = false;
        this.populateZoneDropdownList();
      }, (error) => {
        this.areZonesLoading = false;
      });
    });
  }

  private populateZoneDropdownList() {
    this.zoneList = [];
    for (let i = 0; i < this.currentZones.length; i++) {
      const newZoneType = new TextValue();
      newZoneType.text = this.currentZones[i].zoneTypeRef.name + ' - ' + this.currentZones[i].name;
      newZoneType.value = this.currentZones[i].id;
      this.zoneList.push(newZoneType);
      this.zoneList = this.arraySortPipe.transform(this.zoneList, 'text');
    }
    // this.logger.debug(`populateZoneDropdownList this.zoneList: ${JSON.stringify(this.zoneList)}`);
  }

  public removeZone(index: number) {
    if (!this.utilService.isNullOrEmpty(this.spaceBulkUpdateService.roomZoneUpdates[index])) {
      this.spaceBulkUpdateService.roomZoneUpdates.splice(index, 1);
    }
  }

  public setRoomZoneUpdateName(id: string, index: number) {
    for (let i = 0; i < this.currentZones.length; i++) {
      if (this.currentZones[i].id === id) {
        this.spaceBulkUpdateService.roomZoneUpdates[index].name = this.currentZones[i].zoneTypeRef.name + ' - ' + this.currentZones[i].name;
        break;
      }
    }
  }
}
