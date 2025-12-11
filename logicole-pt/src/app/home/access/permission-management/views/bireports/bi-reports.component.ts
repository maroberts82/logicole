import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {PermissionApiService} from '../../services/permission-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {FeatureFlag, MessageBoxConfiguration, PermReport} from '@lc-app-models';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {ElementConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-bi-reports',
  templateUrl: './bi-reports.component.html',
})
export class BiReportsComponent implements OnInit, OnDestroy {

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionApiService,
              public systemFeatureFlagService: SystemFeatureFlagService,
              private logger: LoggerService,
              private utilService: UtilService) {
  }

  public reportEdit: PermReport = new PermReport();
  public newReport: boolean;
  public title: string;
  public reportJson: String = '';
  public showReportCard: boolean = false;
  public showJson: Boolean = false;
  private selectedReport: PermReport = null;
  public reports: PermReport[] = [];
  public functionalAreaOptions: string[] = [];
  private reportExist: Boolean = false;
  public reportPermissions: string;
  public featureFlag: FeatureFlag = null;
  private reportToDelete: PermReport = null;
  public featureFlagView = ElementConstants.FEATURE_FLAG_VIEW;

  @ViewChild('newReportForm') public newReportForm: NgForm;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('reportWrapper', {static: true})
  public reportWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'reportWrapper',
    title: 'Reports',
    filterSettings: {
      fields: [
        'name',
        'functionalArea',
        'cuid'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'functionalArea', label: 'Functional Area'},
        {name: 'cuid', label: 'Object Identifier'},

      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public ngOnInit(): void {
    this.loadReports();
    this.loadFunctionalAreaOptions();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public submit(): void {
    const reportCreate: PermReport = Object.assign({}, this.reportEdit);
    if (this.newReportForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newReportForm));
    } else {
      if (this.newReport) {
        reportCreate.id = null;
        this.createReport(reportCreate);
      } else {
        this.selectedReport = reportCreate;
        this.saveReport(reportCreate);
      }
    }
  }

  private createReport(reportCreate: PermReport): void {
    this.permissionService.checkDuplicateReport(reportCreate.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe(reportExist => {
        if (!reportExist) {
          this.permissionService.createReport(reportCreate)
            .pipe(takeUntil(this.destroy$))
            .subscribe(report => {
              this.showReportCard = false;
              this.clearReport();
              this.loadReports();
              this.notificationService.successMsg('Report was successfully created.');
            }, error => {
              this.logger.error(`Error creating report:${JSON.stringify(error)}`);
              this.notificationService.errorMsg('Error creating report.');
            });
        } else {
          this.notificationService.errorMsg('Duplicate report name.', '"Error creating report. ');
        }
      });
  }

  private saveReport(reportSave: PermReport): void {
    this.permissionService.checkDuplicateReport(reportSave.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.reportExist = result.data;
        if (this.reportExist === false || reportSave.name === this.selectedReport.name) {
          this.permissionService.saveReport(reportSave)
            .pipe(takeUntil(this.destroy$))
            .subscribe(report => {
              this.showReportCard = false;
              this.selectedReport = report;
              this.loadReports();
              this.notificationService.successMsg('Report was successfully saved.');
            }, error => {
              this.logger.error(`Error saving changes to report:${JSON.stringify(error)}`);
              this.notificationService.errorMsg('Error saving changes to report.');
            });
        } else {
          this.logger.error('Duplicate report name');
          this.notificationService.errorMsg('Error saving report. Duplicate report name.');
        }
      });
  }

  public setupNewReport(): void {
    this.newReport = true;
    this.title = 'New Report';
    this.reportEdit = new PermReport();
    this.reportJson = null;
    this.showReportCard = true;
  }

  public toggleJson(): void {
    this.showJson = !this.showJson;
  }

  public cancel(): void {
    this.showReportCard = false;
  }

  public goToReportDetails(report: PermReport) {

    this.reportEdit = new PermReport(report);
    this.newReport = false;
    this.title = 'Report';
    this.reportJson = JSON.stringify(this.reportEdit, null, 4);
    this.showReportCard = true;
    this.permissionService.getPermNamesByReport(this.reportEdit.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe(permissions => {
        this.reportPermissions = permissions.toString().split(',').join(', ');
      });

    if (this.reportEdit.featureFlagRef) {
      this.systemFeatureFlagService.getFeatureFlagById(this.reportEdit.featureFlagRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((featureFlag) => {
          this.featureFlag = featureFlag;
          this.showReportCard = true;
        });
    } else {
      this.showReportCard = true;
      this.loadFeatureFlags();
    }
  }

  private loadReports(): void {
    this.permissionService.getReports()
      .pipe(takeUntil(this.destroy$))
      .subscribe(reports => {
        this.reports = reports;
        this.reportWrapperComponent.populateDataList(this.reports);
      });
  }

  private loadFunctionalAreaOptions(): void {
    this.permissionService.loadFunctionalAreaOptions()
      .pipe(takeUntil(this.destroy$))
      .subscribe(area => this.functionalAreaOptions = area);
  }

  private loadFeatureFlags() {
    if (!this.newReport) {
      this.systemFeatureFlagService.getFeatureFlags().toPromise().then((result) => {
        this.systemFeatureFlagService.featureFlagList = result;

        if (this.systemFeatureFlagService.featureFlagList && this.systemFeatureFlagService.featureFlagList.length > 0) {
          this.systemFeatureFlagService.selectedFeatureFlag = this.systemFeatureFlagService.featureFlagList[0];
        }
      });
    }
  }

  private clearReport(): void {
    this.reportEdit = new PermReport();
    this.selectedReport = null;
    this.reportJson = '';
    this.showJson = false;
  }

  public prepareForDelete() {
    this.reportToDelete = this.reportEdit;
    this.messageBox.showDialog();
  }

  public deleteReport(value): void {
    if (value === 'Yes') {
      this.permissionService.deleteReport(this.reportToDelete.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(report => {
          this.showReportCard = false;
          this.loadReports();
          this.notificationService.successMsg('Report was successfully deleted.');
        });
    }
  }

  public reportDataDisplayUpdated(data: PermReport[]): void {
    this.reports = data.length ? data : [];
  }

  public trackReports(index: number, report: PermReport) {
    return report.id;
  }

  public removeFeatureFlag() {
    this.permissionService.removeReportFeatureFlag(this.reportEdit)
      .pipe(takeUntil(this.destroy$))
      .subscribe((data) => {
        this.showReportCard = false;
        this.loadReports();
      });

  }

  public addFeatureFlag() {
    this.reportEdit.featureFlagRef = this.systemFeatureFlagService.getSelectedFeatureFlagRef();
    this.permissionService.addReportFeatureFlag(this.reportEdit)
      .pipe(takeUntil(this.destroy$))
      .subscribe((data) => {
        this.showReportCard = false;
        this.loadReports();
      });
  }

}
