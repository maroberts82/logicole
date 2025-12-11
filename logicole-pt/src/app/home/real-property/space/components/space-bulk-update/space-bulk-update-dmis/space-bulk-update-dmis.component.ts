import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {takeUntil, tap} from 'rxjs/operators';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {DmisIdRef} from '../../../../models/dmis-id-ref.model';
import {FacilityAllocation} from '../../../../models/facility-allocation.model';

@Component({
  selector: 'lc-space-bulk-update-dmis',
  templateUrl: './space-bulk-update-dmis.component.html',
  styles: []
})
export class SpaceBulkUpdateDmisComponent implements OnInit, OnDestroy {

  public loadingDmisIds: boolean = false;
  public areRoomsInSameFacility: boolean = false;
  public roomsNotInSameFacilityError: string = 'When doing a Dmis Code bulk update, the selected rooms must all be in the same facility.';
  public dmisIdRefs: DmisIdRef[] = [];
  public dmisIdList: Array<any> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private realPropertyLookupApiService: RealPropertyLookupApiService,
              private spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.areRoomsInSameFacility = this.spaceBulkUpdateService.areRoomsInSameFacility();
    this.initDmisIds();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public initDmisIds(): void {
    this.loadingDmisIds = true;
    if (this.spaceService.selectedRoomSummaries[0]) {
      this.spaceService.getRoomById(this.spaceService.selectedRoomSummaries[0].id).subscribe(room => {
        const facId: string = room.facilityRef.id;
        this.spaceService.getFacilityAllocationsById(facId).pipe(tap(() => {
          this.loadingDmisIds = false;
        }), takeUntil(this.destroy$)).subscribe(result => {
          this.dmisIdRefs = [];
          for (let i = 0; i < result.length; i++) {
            this.dmisIdRefs.push(result[i].dmisIdRef);
          }

          this.dmisIdList = [];

          for (let i: number = 0; i < this.dmisIdRefs.length; i++) {
            this.dmisIdList.push({
              optionValue: this.dmisIdRefs[i].dmisId + ' - ' + this.dmisIdRefs[i].facilityName,
              dmisId: this.dmisIdRefs[i].dmisId
            });
          }

          this.dmisIdList = this.spaceService.removeDuplicateDmisIds(this.dmisIdList);
        });
      });
    }
  }

  public setDmisId(dmis: any): void {
    if (!this.utilService.isNullOrEmpty(this.dmisIdRefs)) {
      for (let i: number = 0; i < this.dmisIdRefs.length; i++) {
        if (this.dmisIdRefs[i].dmisId === dmis.dmisId) {
          this.spaceBulkUpdateService.roomDmisUpdate = this.dmisIdRefs[i];
          break;
        }
      }
    }
  }
}
