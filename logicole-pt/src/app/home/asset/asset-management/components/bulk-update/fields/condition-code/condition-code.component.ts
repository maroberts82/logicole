import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-condition-code',
  templateUrl: './condition-code.component.html',
  styles: []
})
export class ConditionCodeComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public conditionCodeOptions: Array<string> = [];
  public isLoadingConditionCodeOptions: boolean;

  constructor(private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadConditionCodeOptions();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadConditionCodeOptions(): void {
    this.isLoadingConditionCodeOptions = true;
    this.assetService.getConditionCodes().pipe(
      tap(_ => this.isLoadingConditionCodeOptions = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.conditionCodeOptions = results.map(result => result.visibleName).sort();
    });

  }

}
