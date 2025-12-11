import {Component, OnInit} from '@angular/core';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {DashboardService} from '../../services/dashboard.service';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';

@Component({
  selector: 'lc-drawing-management-dashboard',
  templateUrl: './drawing-management-dashboard.component.html'
})
export class DrawingManagementDashboardComponent implements OnInit {

  public drawingElement: string = ElementConstants.REAL_PROPERTY_DRAWING_MANAGEMENT;
  public drawingRoute: RouteInfo = RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT;
  public isLoading: boolean = false;

  public view: number[] = [];
  public drawingColorScheme: any = ChartColorSchemeConstants.turnpike;
  public drawingBarChartData: any[] = [];

  public drawingBarChartAriaLabel: string;

  constructor(public dashboardService: DashboardService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.drawingElement)) {
      this.getDrawingDashboardInfo();
    }
  }

  private getDrawingDashboardInfo(): void {
    this.isLoading = true;
    const drawingStatsSubscription = this.dashboardService.getDrawingDashboardStats().subscribe(t => {
      const activeFloorsWithFloorPlans: number = this.dashboardService.drawingStats.activeFloorsWithFloorPlans;
      const activeFloorsWithoutFloorPlans: number = this.dashboardService.drawingStats.activeFloorsWithoutFloorPlans;
      const activeFloorsWithOutdatedDiscrepancies: number = this.dashboardService.drawingStats.activeFloorsWithOutdatedDiscrepancies;
      const activeFloorsWithDatabaseDiscrepancies: number = this.dashboardService.drawingStats.activeFloorsWithDatabaseDiscrepancies;
      const activeFloorsWithFloorPlanDiscrepancies: number = this.dashboardService.drawingStats.activeFloorsWithFloorPlanDiscrepancies;

      this.drawingBarChartData = [
        {
          'name': 'Active Floors With Floor Plans',
          'value': activeFloorsWithFloorPlans
        },
        {
          'name': 'Active Floors Without Floor Plans',
          'value': activeFloorsWithoutFloorPlans
        },
        {
          'name': 'Run Discrepancies',
          'value': activeFloorsWithOutdatedDiscrepancies
        },
        {
          'name': 'Active Floors With Database Discrepancies',
          'value': activeFloorsWithDatabaseDiscrepancies
        },
        {
          'name': 'Active Floors With Floor Plan Discrepancies',
          'value': activeFloorsWithFloorPlanDiscrepancies
        }
      ];

      this.drawingBarChartAriaLabel = 'Drawings bar chart, showing that there are '
        + activeFloorsWithFloorPlans + 'Active Floors With Floor Plans and'
        + activeFloorsWithoutFloorPlans + ' Active Floors Without Floor Plans'
        + activeFloorsWithOutdatedDiscrepancies + ' Run Discrepancies'
        + activeFloorsWithDatabaseDiscrepancies + ' Active Floors With Database Discrepancies'
        + activeFloorsWithFloorPlanDiscrepancies + ' Active Floors with Floor Plan Discrepancies';
    });

    drawingStatsSubscription.add(() => this.isLoading = false);
    this.isLoading = false;
  }

  public onRefresh(): void {
    this.getDrawingDashboardInfo();
  }

  public onFloorsWithFloorPlans(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD,
      {floorsWithFloorPlans: true});
  }

  public onFloorsWithoutFloorPlans(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD,
      {floorsWithoutFloorPlans: true});
  }

  public onRunDiscrepancies(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD,
      {discrepancyTypes: ['Outdated']});
  }

  public onDatabaseDiscrepancies(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD,
      {discrepancyTypes: ['Not found in database', 'Size different']});
  }

  public onFloorPlanDiscrepancies(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD,
      {discrepancyTypes: ['Not found in floor plan']});
  }

  public goTo(route: RouteInfo): void {
    this.navigationService.navigateToState(route);
  }
}
