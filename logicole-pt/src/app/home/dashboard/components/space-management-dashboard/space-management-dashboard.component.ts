import {Component, ElementRef, HostListener, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {DashboardService} from '../../services/dashboard.service';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {SpaceService} from '../../../real-property/services/space.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-space-management-dashboard',
  templateUrl: './space-management-dashboard.component.html'
})
export class SpaceManagementDashboardComponent implements OnInit, OnDestroy {

  @HostListener('window:resize') onResize(): void { this.setChartSizes() };

  @ViewChild('cardWrapperComponent', {read: ElementRef}) public cardWrapper: ElementRef

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public spaceElement: string = ElementConstants.REAL_PROPERTY_SPACE_VIEW;
  public spaceManagementRoute: RouteInfo = RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT;
  public spaceReportRoute: RouteInfo = RouteConstants.REAL_PROPERTY_SPACE_REPORTS;
  public isLoading: boolean = false;

  public spaceView: number[] = [100, 100];
  public spaceColorScheme: any = ChartColorSchemeConstants.turnpike;
  public spaceBarChartData: any[] = [];
  public spaceBarChartAriaLabel: string;

  public auditView: number[] = [100, 100];
  public auditColorScheme: any = ChartColorSchemeConstants.turnpike;
  public auditBarChartData: any[] = [];
  public auditBarChartAriaLabel: string;

  public chartHeight: number = 490;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService,
              private spaceService: SpaceService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.spaceElement)) {
      this.getSpaceStats();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setChartSizes() {
    const cardBody = this.cardWrapper.nativeElement.getElementsByClassName('card-body');

    if ((cardBody?.length || 0) > 0) {
      const width: number = cardBody[0].clientWidth;
      const height: number = this.chartHeight;
      if (width > 0 && height > 0) {
        this.spaceView = [width - 10, (height * 0.55) - 75];
        this.auditView = [width - 10, (height * 0.45) - 75];
      }
    }
  }

  private getSpaceStats() {

    this.isLoading = true;
    this.dashboardService.getSpaceDashboardStats()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(t => {
        const activeRooms = this.dashboardService.spaceStats.activeRooms;
        const totalSpaceArea = this.dashboardService.spaceStats.totalSpaceArea;
        const vacantSpace = this.dashboardService.spaceStats.vacantSpace;
        const auditsOverdue = this.dashboardService.spaceStats.auditsOverdue;
        const auditsExpiring = this.dashboardService.spaceStats.auditsExpiring;

        this.spaceBarChartData = [
          {
            'name': 'Active Rooms',
            'value': activeRooms
          },
          {
            'name': 'Total Space Area',
            'value': totalSpaceArea
          },
          {
            'name': 'Vacant Space',
            'value': vacantSpace
          }
        ];

        this.spaceBarChartAriaLabel = 'Rooms and Spaces bar chart, showing that there are '
          + activeRooms + ' Active Rooms, '
          + totalSpaceArea + ' Total Space Area, '
          + vacantSpace + ' Vacant Space, ';

        this.auditBarChartData = [
          {
            'name': 'Audits Overdue',
            'value': auditsOverdue
          },
          {
            'name': 'Audits Expiring Soon (3 months)',
            'value': auditsExpiring
          }
        ];

        this.auditBarChartAriaLabel = 'Audits bar chart, showing that there are '
          + auditsOverdue + ' Audits Overdue, '
          + auditsExpiring + ' Audits Expiring (3 months)';
      });
  }

  public onRefresh() {
    this.getSpaceStats();
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }

  public goToSpaceManagementBySelection(selection: string, chartClickedEvent?: any): void {
    let newSelection: string = selection;
    if (chartClickedEvent != null) {
      if (typeof chartClickedEvent === 'object') {
        newSelection = chartClickedEvent.name;
      } else if (typeof chartClickedEvent === 'string') {
        newSelection = chartClickedEvent;
      }
    }

    this.spaceService.dashboardSelection = newSelection === 'Active' ? '' : newSelection;
    this.goTo(this.spaceReportRoute);
  }
}
