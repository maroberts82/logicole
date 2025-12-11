import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-audit-risk-factor',
  templateUrl: './audit-risk-factor.component.html',
  styles: []
})
export class AuditRiskFactorComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public riskFactorOptions: Array<string> = [];
  public isLoadingRiskFactors: boolean;

  constructor(private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadRiskFactors();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadRiskFactors(): void {
    this.isLoadingRiskFactors = true;
    this.assetService.getRiskFactors().pipe(
      tap(() => this.isLoadingRiskFactors = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.riskFactorOptions = results.sort();
    });
  }

}
