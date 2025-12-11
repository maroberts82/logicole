import {ChangeDetectorRef, Component, OnInit} from '@angular/core';
import {WorkLoadBulkUpdateService} from '../../services/work-load-bulk-update.service';

@Component({
  selector: 'lc-work-load-summary',
  templateUrl: './work-load-summary.component.html'
})
export class WorkLoadSummaryComponent implements OnInit {

  constructor(private workLoadBulkUpdateService: WorkLoadBulkUpdateService, private cdr: ChangeDetectorRef) {
  }

  public ngOnInit(): void {
    this.workLoadBulkUpdateService.buildWorkLoadFieldOptions();
    this.cdr.detectChanges();
  }
}
