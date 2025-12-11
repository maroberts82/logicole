import { Component, OnDestroy, OnInit } from '@angular/core';
import {Subject} from 'rxjs';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants, RouteInfo} from '../../../../constants';
import {DashboardService} from '../../services/dashboard.service';
import {ProjectDashboardInfo} from '../../models/project-dashboard-info';

@Component({
  selector: 'lc-project-management-dashboard',
  templateUrl: './project-management-dashboard.component.html'
})
export class ProjectManagementDashboardComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public flipDiv: boolean = false;
  public isLoading: boolean = false;
  public view: number[] = [];
  public projectColorScheme: any = ChartColorSchemeConstants.turnpike;
  public projectBarChartData: any[] = [];
  public projectBarChartAriaLabel: string;
  public projectManagementElement: string = ElementConstants.REAL_PROPERTY_PROJECT_MANAGEMENT;
  public projectRoute: RouteInfo = RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT;

  public stats: ProjectDashboardInfo = new ProjectDashboardInfo();

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.projectManagementElement)) {
      this.getProjectStats();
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
    this.getProjectStats();
  }

  private getProjectStats() {

    this.isLoading = true;
    const projectStatsSubscription = this.dashboardService.getProjectDashboardStats().subscribe(t => {
      const projectActionRequiredDue = this.dashboardService.projectStats.projectActionRequiredDue;
      const projectProjectedMilestoneDue = this.dashboardService.projectStats.projectProjectedMilestoneDue;

      this.projectBarChartData = [
        {
          'name': 'Journal Actions Required Due',
          'value': projectActionRequiredDue
        },
        {
          'name': 'Projected Milestone',
          'value': projectProjectedMilestoneDue
        }
      ];

      this.projectBarChartAriaLabel = 'Projects Action bar chart, showing that there are '
        + projectActionRequiredDue + ' Journal Actions Required Due, '
        + projectProjectedMilestoneDue + ' Projects with Projected Milestone Actions Due ';
    });

    projectStatsSubscription.add(() => this.isLoading = false);
    this.isLoading = false;
  }

  public onJournalCheck() {
    this.navigationService.navigateToState(RouteConstants.REAL_PROPERTY_PROJECT_JOURNAL_ACTION_INFO);
  }

  public onMilestoneCheck(){
    this.navigationService.navigateToState(RouteConstants.REAL_PROPERTY_PROJECT_MILESTONE_DUE_INFO);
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
         this.navigationService.navigateToState(RouteConstants.REAL_PROPERTY_PROJECT_JOURNAL_ACTION_INFO);
       } else {
         if (newSelection === 'Projected Milestone') {
           this.navigationService.navigateToState(RouteConstants.REAL_PROPERTY_PROJECT_MILESTONE_DUE_INFO);
         }
       }

  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }

}

