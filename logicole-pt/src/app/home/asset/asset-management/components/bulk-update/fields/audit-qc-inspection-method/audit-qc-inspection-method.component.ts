import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';
import {takeUntil, tap} from 'rxjs/operators';

@Component({
  selector: 'equipment-record-bulk-update-audit-qc-inspection-method',
  templateUrl: './audit-qc-inspection-method.component.html',
  styles: []
})
export class AuditQcInspectionMethodComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public qaQcInspectionMethodOptions: Array<string> = [];
  public isLoadingQaQcInspectionMethods: boolean;

  constructor(private assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    this.loadQaQcInspectionMethods();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadQaQcInspectionMethods(): void {
    this.isLoadingQaQcInspectionMethods = true;
    this.assetService.getQaQcInspectionMethods().pipe(
      tap(() => this.isLoadingQaQcInspectionMethods = false),
      takeUntil(this.destroy$)
    ).subscribe(results => {
      this.qaQcInspectionMethodOptions = results.sort();
    });
  }

}
