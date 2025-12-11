import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {Transition} from '@uirouter/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {FacilitySummary} from '../../../models/facility-summary.model';
import {FacilityService} from '../../../services/facility.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-facility-reports',
  templateUrl: './facility-reports.component.html'
})
export class FacilityReportsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public reportSelection: string = '';
  public reportFacilitySummaries: Array<FacilitySummary> = [];
  public isLoading: boolean = false;

  @ViewChild('facilityReportsDataWrapper', {static: true}) public facilityReportsDataWrapper: LcDataWrapperComponent;
  public facilityReportsDataSettings: LcDataWrapperSettings = {
    id: 'facilityReportsDataWrapper',
    title: 'Facility Information',
    dataFields: [
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'siteRef.name', label: 'Site Name', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      generateHeaders: true,
      fileName: 'facilities',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 100
    },
    isInnerObject: true
  };

  public facilityReportsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(private transition: Transition,
              private permissionService: PermissionService,
              private facilityService: FacilityService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_VIEW)
      || this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_MANAGEMENT)) {
      if (this.transition.params() && this.transition.params().reportSelection) {
        this.reportSelection = this.transition.params().reportSelection;
      } else {
        this.reportSelection = this.facilityService.dashboardReportSelection || 'Active';
      }
      this.facilityService.dashboardReportSelection = this.reportSelection;
      this.loadReport(this.facilityService.dashboardReportSelection);
    } else {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadReport(reportSelection: string) {
    this.isLoading = true;
    this.reportFacilitySummaries = [];

    switch (reportSelection) {
      case 'Active':
        this.facilityService.getActiveFacilities()
          .pipe(
            takeUntil(this.destroy$),
            finalize(() => this.isLoading = false)
          )
          .subscribe(facilities => {
          this.reportFacilitySummaries = facilities;
          this.facilityReportsDataWrapper.populateDataList(this.reportFacilitySummaries);
        });
        break;
      case 'Historic Evaluation':
        this.facilityService.getFacilitiesRequiringHistoricEvaluation()
          .pipe(
            takeUntil(this.destroy$),
            finalize(() => this.isLoading = false)
          )
          .subscribe(facilities => {
            this.reportFacilitySummaries = facilities;
            this.facilityReportsDataWrapper.populateDataList(this.reportFacilitySummaries);
        });
        break;
      case 'Permit Expiring':
        this.facilityService.getFacilitiesWithExpiringPermits()
          .pipe(
            takeUntil(this.destroy$),
            finalize(() => this.isLoading = false)
          )
          .subscribe(facilities => {
            this.reportFacilitySummaries = facilities;
            this.facilityReportsDataWrapper.populateDataList(this.reportFacilitySummaries);
        });
        break;
      case 'Permit Expired':
        this.facilityService.getFacilitiesWithExpiredPermits()
          .pipe(
            takeUntil(this.destroy$),
            finalize(() => this.isLoading = false)
          )
          .subscribe(facilities => {
            this.reportFacilitySummaries = facilities;
            this.facilityReportsDataWrapper.populateDataList(this.reportFacilitySummaries);
        });
        break;
    }
  }

  public dataDisplayUpdated(data: FacilitySummary[]) {
    if (data && data.length > 0) {
      this.reportFacilitySummaries = data || [];
    }
  }

  public onRefresh() {
    this.loadReport(this.reportSelection);
  }

  public onGoToFacility(facilitySummary: FacilitySummary) {
    this.facilityService.retrieveFacility(facilitySummary, true);
  }

  public goBack() {
    this.navigationService.back();
  }
}
