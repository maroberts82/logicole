import {Component, OnDestroy, OnInit} from '@angular/core';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {DashboardService} from '../../services/dashboard.service';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-real-property-dashboard',
  templateUrl: './real-property-dashboard.component.html'
})
export class RealPropertyDashboardComponent implements OnInit, OnDestroy {

  public realPropertyElement: string = ElementConstants.REAL_PROPERTY_FACILITY_MANAGEMENT;
  public realPropertyRoute: RouteInfo = RouteConstants.REAL_PROPERTY_FACILITY_MANAGEMENT;
  public isLoading: boolean = false;

  public view: number[] = [];
  public realPropertyColorScheme: any = ChartColorSchemeConstants.turnpike;
  public realPropertyBarChartData: any[] = [];

  public realPropertyBarChartAriaLabel: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.realPropertyElement)) {
      this.getRealPropertyStats();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getRealPropertyStats() {
    this.isLoading = true;
    this.dashboardService.getRealPropertyDashboardStats()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(t => {
        const activeFacilities = this.dashboardService.realPropertyStats.activeFacilities;
        const historicEvalReq = this.dashboardService.realPropertyStats.historicEvalReq;
        const permitsExpiring = this.dashboardService.realPropertyStats.permitsExpiring;
        const permitsExpired = this.dashboardService.realPropertyStats.permitsExpired;
        const inventoryDue = this.dashboardService.realPropertyStats.inventoryDue;

        this.realPropertyBarChartData = [
          {
            'name': 'Active',
            'value': activeFacilities
          },
          {
            'name': 'Historic Evaluation',
            'value': historicEvalReq
          },
          {
            'name': 'Permit Expiring',
            'value': permitsExpiring
          },
          {
            'name': 'Permit Expired',
            'value': permitsExpired
          }
        ];

        this.realPropertyBarChartAriaLabel = 'Buildings and Structures (Facilities) bar chart, showing that there are '
          + activeFacilities + 'Active Facilities, '
          + historicEvalReq + ' Historic Evaluation Required, '
          + permitsExpiring + ' Permit Expiring (3 Months), '
          + permitsExpired + ' and Permit Expired.';
      });
  }

  public onRefresh() {
    this.getRealPropertyStats();
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }

  public goToFacilityManagementBySelection(selection: string, chartClickedEvent?: any): void {
    let reportSelection: string = selection;
    if (chartClickedEvent != null) {
      if (typeof chartClickedEvent === 'object') {
        reportSelection = chartClickedEvent.name;
      } else if (typeof chartClickedEvent === 'string') {
        reportSelection = chartClickedEvent;
      }
    }

    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_FACILITY_REPORTS, {
      reportSelection: reportSelection
    });
  }
}
