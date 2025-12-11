import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {ElementConstants, RouteConstants, RouteInfo} from '../../../../constants';
import {RequirementDashboardInfo} from '../../models/requirement-dashboard-info';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {DashboardService} from '../../services/dashboard.service';

@Component({
  selector: 'lc-requirement-management-dashboard',
  templateUrl: './requirement-management-dashboard.component.html'
})
export class RequirementManagementDashboardComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public flipDiv: boolean = false;
  public isLoading: boolean = false;
  public view: number[] = [];
  public requirementColorScheme: any = ChartColorSchemeConstants.turnpike;
  public requirementBarChartData: any[] = [];
  public requirementBarChartAriaLabel: string;
  public requirementManagementElement: string = ElementConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT;
  public requirementRoute: RouteInfo = RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT;

  public stats: RequirementDashboardInfo = new RequirementDashboardInfo();

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.requirementManagementElement)) {
      this.getRequirementStats();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onFlipClick() {
    this.flipDiv = !this.flipDiv;
  }

  public onRefresh() {
    this.getRequirementStats();
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }

  private getRequirementStats() {

    this.isLoading = true;
    const requirementStatsSubscription = this.dashboardService.getRequirementDashboardStats().subscribe(t => {
      const requirementActionRequiredDue = this.dashboardService.requirementStats.requirementActionRequiredDue;
      const actionRequiredQty = this.dashboardService.requirementStats.actionRequiredQty;
      this.requirementBarChartData = [
        {
          'name': 'Journal',
          'value': requirementActionRequiredDue
        },
        {
          'name': 'Requests',
          'value': actionRequiredQty
        }
      ];

      this.requirementBarChartAriaLabel = 'Requirements Action bar chart, showing that there are '
        + requirementActionRequiredDue + ' Journal Actions Due, '
        + actionRequiredQty + ' Action Required';
    });

    requirementStatsSubscription.add(() => this.isLoading = false);
    this.isLoading = false;

  }

  public onJournalCheck() {
    this.navigationService.navigateToState(RouteConstants.REAL_PROPERTY_REQUIREMENT_JOURNAL_ACTION_INFO);
  }

  public onRequestCheck() {
    this.navigationService.navigateToState(RouteConstants.REAL_PROPERTY_REQUIREMENT_REQUEST_ACTION_INFO);
  }

  public goToPageBySelection(selection: string, chartClickedEvent?: any): void {
   let newSelection: string = selection;
    if (chartClickedEvent != null) {
      if (typeof chartClickedEvent === 'object') {
        newSelection = chartClickedEvent.name;
      } else if (typeof chartClickedEvent === 'string') {
        newSelection = chartClickedEvent;
      }
    }

    if (newSelection === 'Journal') {
      this.navigationService.navigateToState(RouteConstants.REAL_PROPERTY_REQUIREMENT_JOURNAL_ACTION_INFO);
    }
    if (newSelection === 'Requests') {
      this.navigationService.navigateToState(RouteConstants.REAL_PROPERTY_REQUIREMENT_REQUEST_ACTION_INFO);
    }
  }
}


