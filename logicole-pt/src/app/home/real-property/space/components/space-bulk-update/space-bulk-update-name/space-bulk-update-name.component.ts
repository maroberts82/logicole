import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-space-bulk-update-name',
  templateUrl: './space-bulk-update-name.component.html',
  styles: []
})
export class SpaceBulkUpdateNameComponent implements OnInit, OnDestroy {

  public roomNameList: Array<string> = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public utilService: UtilService,
              public spaceService: SpaceService,
              public spaceBulkUpdateService: SpaceBulkUpdateService) {
  }

  public ngOnInit() {
    this.initRoomNames();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public initRoomNames(): void {
    this.spaceService.getRoomNames().pipe(takeUntil(this.destroy$)).subscribe(roomNames => {
      this.roomNameList = roomNames;
    });
  }
}
