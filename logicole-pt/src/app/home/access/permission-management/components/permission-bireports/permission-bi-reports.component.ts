import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {PermissionApiService} from '../../services/permission-api.service';
import {UtilService} from '../../../../../services/util.service';
import {PermReport} from '../../../../../models/perm-report.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-permission-bi-reports',
  templateUrl: './permission-bi-reports.component.html',
})
export class PermissionBiReportsComponent implements OnInit, OnDestroy {

  @Input() public permission: PermissionDetailed;

  public newPermission: boolean;
  public isShowAllSelected: boolean = false;
  private allWrappedReports: any[] = [];
  public reportFilter: string = '';
  public editReports: boolean = false;
  public noReports: boolean;
  public isReportRefsFound: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionApiService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.newPermission = this.permission.id === null || this.permission.id === '';
    this.loadData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData() {
    this.permissionService.getReports()
      .pipe(takeUntil(this.destroy$))
      .subscribe(reports => {
        if (!this.utilService.isArrayNullOrEmpty(this.permission.reportRefs)) {
          this.isReportRefsFound = true;
        }

        this.allWrappedReports = this.utilService.sortByName(reports, 'name').map(report => {
          return {
            selected: false,
            value: report
          };
        });

        this.showAllReports();
      });
  }

  public showAllReports(): void {
    this.isShowAllSelected = true;
  }


  public showSelectedReports(): void {
    this.isShowAllSelected = false;
  }

  public getReports(): any[] {
    let reports;
    if (this.isShowAllSelected) {
      reports = this.allWrappedReports;
    } else {
      reports = this.allWrappedReports.filter(reportWrapper => reportWrapper.selected);
    }

    if (this.reportFilter) {
      return this.getFilteredReport(reports);
    } else {
      this.noReports = reports.length === 0;
      return reports;
    }
  }

  private getFilteredReport(reports): any[] {
    const filteredReports = reports.filter(reportWrapper => reportWrapper.value.name.toUpperCase().includes(this.reportFilter.toUpperCase()));
    this.noReports = filteredReports.length === 0;
    return filteredReports;
  }

  public trackByReportId(index: number, reportWrapper: any): any {
    return reportWrapper.value.id;
  }

  public getSelectedReports(): PermReport[] {
    return this.allWrappedReports.filter(wrappedReport => wrappedReport.selected)
      .map(wrappedReport => wrappedReport.value);
  }

  public editPermissionReports(): void {
    this.editReports = true;
    if (this.isReportRefsFound) {
      this.permission.reportRefs.forEach(report => {
        this.allWrappedReports.find(wrappedReport => wrappedReport.value.id === report.id).selected = true;
      });
    }
  }


  public submitReports(): void {
    this.editReports = false;
    const permissionUpdate: PermissionDetailed = this.utilService.deepCopy(this.permission);
    permissionUpdate.reportRefs = this.allWrappedReports.filter(report => report.selected).map(editReport => editReport.value);
    this.permissionService.savePermissionReports(permissionUpdate)
      .pipe(takeUntil(this.destroy$))
      .subscribe(permission => {
        this.permission = permission;
        this.editReports = false;
        this.notificationService.successMsg('Reports saved successfully.');
        this.loadData();
      });
  }

  public cancelEditReports(): void {
    this.editReports = false;
  }
}
