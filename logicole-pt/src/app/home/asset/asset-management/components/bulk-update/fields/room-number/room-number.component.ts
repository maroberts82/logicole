import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../../services/util.service';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {SpaceRef} from '../../../../../../real-property/space/models/space-ref.model';
import {TextValue} from '../../../../../../../models/text-value.model';

@Component({
  selector: 'equipment-record-bulk-update-room-number',
  templateUrl: './room-number.component.html',
  styles: []
})
export class RoomNumberComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoadingRooms: boolean = false;
  public isAllSameFacility: boolean = false;

  private spaceRefs: Array<SpaceRef>;
  public roomOptions: Array<TextValue>;
  public selectedRoom: TextValue = null;

  constructor(private utilService: UtilService,
              private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.isAllSameFacility = this.getAllSameFacility();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getRooms(facilityId: string): void {
    this.assetManagementBulkUpdateService.locationUpdatedValue.spaceRef = null;
    if (facilityId) {
      this.isLoadingRooms = true;
      this.assetService.getRoomsByFacilityId(facilityId).pipe(
        tap(() => this.isLoadingRooms = false),
        takeUntil(this.destroy$)
      ).subscribe(results => {
        const activeResults = results.filter(room => room.isRecordActive);
        this.spaceRefs = this.utilService.sortByName(activeResults, 'identifier');
        this.roomOptions = this.spaceRefs.map(room => {
          return {
            text: `${room.identifier} - ${room.localName}`,
            value: room.id
          };
        });
      });
    } else {
      this.roomOptions = [];
    }
  }

  public initializeRoomNumberField(): void {
    this.loadRooms();
    this.spaceRefs = null;
    this.assetManagementBulkUpdateService.refreshTypeSelections();
  }

  public getAllSameFacility(): boolean {
    return this.assetManagementBulkUpdateService.selectedAssets
      .map(asset => asset.locationInformation.facilityRef.id)
      .every((id, index, array) => id === array[0]);
  }

  private loadRooms(): void {
    if (this.getAllSameFacility()) {
      const facilityId = this.assetManagementBulkUpdateService.selectedAssets[0].locationInformation.facilityRef.id;
      this.getRooms(facilityId);
    }
  }

  public onRoomChange(event): void {
    const spaceId = event && event.value || null;
    this.assetManagementBulkUpdateService.roomNumberName = this.selectedRoom.text;
    this.assetManagementBulkUpdateService.spaceRefIdUpdatedValue = spaceId;
  }

}
