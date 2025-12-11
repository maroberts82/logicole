import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {takeUntil} from 'rxjs/operators';
import {Floor} from '../../../models/floor.model';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-space-bulk-update-floor',
  templateUrl: './space-bulk-update-floor.component.html',
  styles: []
})
export class SpaceBulkUpdateFloorComponent implements OnInit, OnDestroy {

  public areRoomsInSameFacility: boolean = false;
  public roomsNotInSameFacilityError: string = 'When doing a floor bulk update, the selected rooms must all be in the same facility.';

  public areFloorsLoading: boolean = false;
  public currentFloors: Floor[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public utilService: UtilService,
              public spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService) {
  }

  public ngOnInit() {
    this.areRoomsInSameFacility = this.spaceBulkUpdateService.areRoomsInSameFacility();
    if (this.areRoomsInSameFacility) {
      this.getFacilityAndLoadFloors();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getFacilityAndLoadFloors(): void {
    // use id to retrieve the complete Room record
    this.spaceService.getRoomById(this.spaceService.selectedRoomSummaries[0].id)
      .pipe(takeUntil(this.destroy$)).subscribe(room => {
      this.areFloorsLoading = true;
      this.currentFloors = [];
      this.spaceService.getFloorsByFacilityId(room.facilityRef.id)
        .pipe(takeUntil(this.destroy$)).subscribe((response: Array<Floor>) => {
        for (let i = 0; i < response.length; i++) {
          const floor: Floor = response[i];
          this.currentFloors[i] = new Floor(floor);
        }
        this.areFloorsLoading = false;
      }, (error) => {
        this.areFloorsLoading = false;
      });
      this.areFloorsLoading = false;
    });
  }
}
