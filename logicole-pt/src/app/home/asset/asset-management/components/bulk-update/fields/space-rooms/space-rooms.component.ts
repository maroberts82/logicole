import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {Subject} from 'rxjs';
import {RoomSummary} from '../../../../../../real-property/space/models/room-summary.model';
import {SpaceRef} from '../../../../../../real-property/space/models/space-ref.model';
import {takeUntil, tap} from 'rxjs/operators';
import {SpaceService} from '../../../../../../real-property/services/space.service';
import {SpaceBulkUpdate} from '../../../../models/space-bulk-update';

@Component({
  selector: 'equipment-record-bulk-update-space-rooms',
  templateUrl: './space-rooms.component.html',
  styles: []
})
export class SpaceRoomsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public allSameFacilityId: string = null;

  public allAvailableRooms: RoomSummary[] = [];
  public rooms: RoomSummary[] = [];
  public selectedRooms: RoomSummary[] = [];
  public spaceRefs: SpaceRef[] = [];
  public availableSpaceRefs: SpaceRef[] = [];

  public loadingRooms: boolean = false;

  constructor(private spaceService: SpaceService,
              private utilService: UtilService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.allSameFacilityId = this.assetManagementBulkUpdateService.getAllSameFacilityId();
    this.subscribeToRefreshRooms();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToRefreshRooms() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.assetManagementBulkUpdateService.refreshSpaceRoomsList$,
      this.loadRooms.bind(this));
  }

  public loadRooms(): void {
    this.allAvailableRooms = [];
    if (this.allSameFacilityId) {
      this.loadingRooms = true;
      this.spaceService.getRoomSummariesByFacilityIds(Array.of(this.allSameFacilityId))
        .pipe(
          takeUntil(this.destroy$),
          tap(_ => this.loadingRooms = false)
        ).subscribe(rooms => {
          this.allAvailableRooms = this.utilService.sortByName(rooms, 'roomNumber');
          this.spaceRefs = this.allAvailableRooms.map(room => {
            return {
              id: room.id,
              identifier: room.roomNumber,
              localName: room.roomName,
              hashValue: 0,
              roomNameNumber: `${room.roomNumber} - ${room.roomName}`
            };
          });
          this.getAvailableSpaceRooms();
        });
    }
  }

  public addSpaceRoomUpdate(): void {
    const spaceRoomUpdate: SpaceBulkUpdate = new SpaceBulkUpdate({updateAction: 'ADD'});
    this.assetManagementBulkUpdateService.spaceRoomsUpdatedValue.push(spaceRoomUpdate);
    this.getAvailableSpaceRooms();
  }

  public removeSpaceUpdate(index: number): void {
    if (!this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.spaceRoomsUpdatedValue[index])) {
      this.assetManagementBulkUpdateService.spaceRoomsUpdatedValue.splice(index, 1);
    }
    this.getAvailableSpaceRooms();
  }

  public getAvailableSpaceRooms(): void {
    const unavailableRooms = this.assetManagementBulkUpdateService.spaceRoomsUpdatedValue.map(value => value.spaceRef.id);
    this.availableSpaceRefs = this.spaceRefs.filter(spaceRef => unavailableRooms.indexOf(spaceRef.id) === -1);
  }
}
