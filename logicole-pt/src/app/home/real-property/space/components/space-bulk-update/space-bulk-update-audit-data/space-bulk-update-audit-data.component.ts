import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {DatePipe} from '@angular/common';

@Component({
  selector: 'lc-space-bulk-update-audit-data',
  templateUrl: './space-bulk-update-audit-data.component.html',
  styles: []
})
export class SpaceBulkUpdateAuditDataComponent implements OnInit, OnDestroy {

  public maxDate: Date = new Date();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private datePipe: DatePipe,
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

  private isDateValid(dateValue?): boolean {
    const date = dateValue;
    if (date && date.toString() !== 'Invalid Date') {
      return true;
    } else {
      return false;
    }
  }

  public setLastAuditDate(newValue?): void {
    if (this.isDateValid(newValue)) {
      this.spaceBulkUpdateService.roomLastAuditDateUpdate = new Date(this.datePipe.transform(newValue, 'MM/dd/yyyy'));
    } else {
      this.spaceBulkUpdateService.roomLastAuditDateUpdate = null;
    }
  }
}
