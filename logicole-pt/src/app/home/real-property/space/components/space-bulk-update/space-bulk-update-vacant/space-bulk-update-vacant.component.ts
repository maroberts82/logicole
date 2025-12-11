import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';

@Component({
  selector: 'lc-space-bulk-update-vacant',
  templateUrl: './space-bulk-update-vacant.component.html',
  styles: []
})
export class SpaceBulkUpdateVacantComponent implements OnInit, OnDestroy {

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
}
