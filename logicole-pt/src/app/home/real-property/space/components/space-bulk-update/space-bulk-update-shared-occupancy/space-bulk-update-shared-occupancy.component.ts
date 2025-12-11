import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {Subject} from 'rxjs';
import {RoomOccupancyUpdate} from '../../../models/room-occupancy-update.model';
import {SpaceService} from '../../../../services/space.service';

@Component({
  selector: 'lc-space-bulk-update-shared-occupancy',
  templateUrl: './space-bulk-update-shared-occupancy.component.html',
  styles: []
})
export class SpaceBulkUpdateSharedOccupancyComponent implements OnInit, OnDestroy {

  public roomsNotInSameSiteError: string = 'When doing an occupancy bulk update, the selected rooms must all be in the same site.';
  public minValue = 1;
  public maxValue = 99;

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

  public addOccupancyUpdate(): void {
    if (!this.spaceBulkUpdateService.roomSharedOccupancyUpdates) {
      this.spaceBulkUpdateService.roomSharedOccupancyUpdates = [];
    }
    const roomOccupancyUpdate: RoomOccupancyUpdate = new RoomOccupancyUpdate();
    roomOccupancyUpdate.updateAction = 'ADD';
    this.spaceBulkUpdateService.roomSharedOccupancyUpdates.push(roomOccupancyUpdate);
  }

  public occupantCustomerName_inputChanged(event, index: number) {
    // when the user selects the typeahead value using a mouse, a single event is sent where the event is an RoomOccupancyUpdate object
    // when the user selects the typeahead value using a keyboard Enter, two events are sent - the first an event that is an RoomOccupancyUpdate object
    // and a second where the event is just the customer name string - we should ignore the second event
    if (event instanceof RoomOccupancyUpdate) {
      if (!this.utilService.isNullOrEmpty(this.spaceBulkUpdateService.roomSharedOccupancyUpdates[index])) {
        this.spaceBulkUpdateService.roomSharedOccupancyUpdates[index].id = event.id;
        this.spaceBulkUpdateService.roomSharedOccupancyUpdates[index].customerIdDashName = event.customerIdDashName;
      }
    }
  }

  public removeSharedOccupancy(index: number) {
    if (!this.utilService.isNullOrEmpty(this.spaceBulkUpdateService.roomSharedOccupancyUpdates[index])) {
      this.spaceBulkUpdateService.roomSharedOccupancyUpdates.splice(index, 1);
    }
  }
}
