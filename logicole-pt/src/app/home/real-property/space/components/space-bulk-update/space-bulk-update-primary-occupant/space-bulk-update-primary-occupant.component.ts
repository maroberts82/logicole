import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {RoomOccupancyUpdate} from '../../../models/room-occupancy-update.model';

@Component({
  selector: 'lc-space-bulk-update-primary-occupant',
  templateUrl: './space-bulk-update-primary-occupant.component.html',
  styles: []
})
export class SpaceBulkUpdatePrimaryOccupantComponent implements OnInit, OnDestroy {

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

  public setPrimaryOccupant(event): void {
    if (event instanceof RoomOccupancyUpdate) {
      this.spaceBulkUpdateService.roomPrimaryOccupantUpdate = event;
    }
  }
}
