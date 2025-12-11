import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-related-cause',
  templateUrl: './related-cause.component.html',
  styles: []
})
export class RelatedCauseComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public relatedCauseOptions: Array<string> = [];
  public isLoadingRelatedCauses: boolean;

  constructor(private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadRelatedCauseOptions();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadRelatedCauseOptions(): void {
    this.isLoadingRelatedCauses = true;
    this.assetService.getRelatedCauses().pipe(
      tap(() => this.isLoadingRelatedCauses = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.relatedCauseOptions = results ? results.sort() : [];
    });

  }

}
