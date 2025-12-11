import {Component, OnDestroy, OnInit} from '@angular/core';
import {ElementConstants, RouteInfo, RouteConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {DashboardService} from '../../services/dashboard.service';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {UserRequestManagementService} from '../../../access/user-request-management/services/user-request-management.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-user-request-management-dashboard',
  templateUrl: './user-request-management-dashboard.component.html'
})
export class UserRequestManagementDashboardComponent implements OnInit, OnDestroy {

  public view: number[] = [];

  public userRequestColorScheme: ChartColorSchemeConstants = ChartColorSchemeConstants.turnpike;

  public userRequestManagementElement: string = ElementConstants.USER_REQUEST_VIEW;
  public userRequestManagementRoute: RouteInfo = RouteConstants.ACCESS_USER_REQUEST_MANAGEMENT;
  public isLoadingUserRequestData: boolean = false;
  public userRequestBarChartData: any[] = [];
  public userRequestBarChartAriaLabel: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService,
              public userRequestManagementService: UserRequestManagementService) { }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.userRequestManagementElement)){
      this.getUserRequestManagementStats();
    }
  }

  private getUserRequestManagementStats(): void {
    this.isLoadingUserRequestData = true;

    const userRequestStatsSubscription = this.dashboardService.getUserRequestDashboardStats()
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        const preSubmittalRequests = this.dashboardService.userRequestStats.preSubmittalRequests;
        const sentToSupervisorForReworkRequests = this.dashboardService.userRequestStats.sentToSupervisorForReworkRequests;
        const withdrawnFromAccessManagerRequests = this.dashboardService.userRequestStats.withdrawnFromAccessManagerRequests;
        const sentToAccessManagerForReviewRequests = this.dashboardService.userRequestStats.sentToAccessManagerForReviewRequests;
        const withdrawnFromCandidateRequests = this.dashboardService.userRequestStats.withdrawnFromCandidateRequests;
        const sentToCandidateForCompletionRequests = this.dashboardService.userRequestStats.sentToCandidateForCompletionRequests;
        const requirementVerificationRequests = this.dashboardService.userRequestStats.requirementVerificationRequests;
        const approvedRequests = this.dashboardService.userRequestStats.approvedRequests;
        const rejectedRequests = this.dashboardService.userRequestStats.rejectedRequests;
        const activatedRequests = this.dashboardService.userRequestStats.activatedRequests;
        const cancelledRequests = this.dashboardService.userRequestStats.cancelledRequests;
        const userDeclinedRequests = this.dashboardService.userRequestStats.userDeclinedRequests;
        const totalRequests = this.dashboardService.userRequestStats.totalRequests;

        this.userRequestBarChartData = [
          {
            'name': this.userRequestManagementService.PRESUBMITTAL_LABEL,
            'value': preSubmittalRequests
          },
          {
            'name': this.userRequestManagementService.SUPERVISOR_FOR_REWORK_LABEL,
            'value': sentToSupervisorForReworkRequests
          },
          {
            'name': this.userRequestManagementService.WITHDRAWN_FROM_ACCESS_MANAGER_LABEL,
            'value': withdrawnFromAccessManagerRequests
          },
          {
            'name': this.userRequestManagementService.ACCESS_MANAGER_REVIEW_LABEL,
            'value': sentToAccessManagerForReviewRequests
          },
          {
            'name': this.userRequestManagementService.WITHDRAWN_FROM_CANDIDATE_LABEL,
            'value': withdrawnFromCandidateRequests
          },
          {
            'name': this.userRequestManagementService.SENT_TO_CANDIDATE_LABEL,
            'value': sentToCandidateForCompletionRequests
          },
          {
            'name': this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL,
            'value': requirementVerificationRequests
          },
          {
            'name': this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL,
            'value': approvedRequests
          },
          {
            'name': this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL,
            'value': rejectedRequests
          },
          {
            'name': this.userRequestManagementService.ACTIVATED_LABEL,
            'value': activatedRequests
          },
          {
            'name': this.userRequestManagementService.CANCELLED_LABEL,
            'value': cancelledRequests
          },
          {
            'name': this.userRequestManagementService.USER_DECLINED_LABEL,
            'value': userDeclinedRequests
          },
          {
            'name': 'Total',
            'value': totalRequests
          }

        ];

        this.userRequestBarChartAriaLabel = 'User Request bar chart, showing that there are '
          + preSubmittalRequests + ' ' + this.userRequestManagementService.PRESUBMITTAL_LABEL + ' Requests, '
          + sentToSupervisorForReworkRequests + ' ' + this.userRequestManagementService.SUPERVISOR_FOR_REWORK_LABEL + ' Requests, '
          + withdrawnFromAccessManagerRequests + ' ' + this.userRequestManagementService.WITHDRAWN_FROM_ACCESS_MANAGER_LABEL + ' Requests, '
          + sentToAccessManagerForReviewRequests + ' ' + this.userRequestManagementService.ACCESS_MANAGER_REVIEW_LABEL + ' Requests, '
          + withdrawnFromCandidateRequests + ' ' + this.userRequestManagementService.WITHDRAWN_FROM_CANDIDATE_LABEL + ' Requests, '
          + sentToCandidateForCompletionRequests + ' ' + this.userRequestManagementService.SENT_TO_CANDIDATE_LABEL + ' Requests, '
          + requirementVerificationRequests + ' ' + this.userRequestManagementService.REQUIREMENT_VERIFICATION_LABEL + ' Requests, '
          + approvedRequests + ' ' + this.userRequestManagementService.APPROVED_BY_ACCESS_MANAGER_LABEL + ' Requests, '
          + rejectedRequests + ' ' + this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL + ' Requests, '
          + activatedRequests + ' ' + this.userRequestManagementService.ACTIVATED_LABEL + ' Requests, '
          + cancelledRequests + ' ' + this.userRequestManagementService.CANCELLED_LABEL + ' Requests, '
          + userDeclinedRequests + ' ' + this.userRequestManagementService.USER_DECLINED_LABEL + ' Requests, '
          + totalRequests + ' Total Requests';
      });
    userRequestStatsSubscription.add(() => this.isLoadingUserRequestData = false);
    this.isLoadingUserRequestData = false;
  }

  public onRefreshUserRequestManagement(): void {
    this.getUserRequestManagementStats();
  }

  public goTo(route: RouteInfo): void {
    this.navigationService.navigateToState(route);
  }

  public goToUserRequestTableByState(state: string, chartClickedEvent?: any): void {
    let newState: string = state;
    if (chartClickedEvent != null) {
      if (typeof chartClickedEvent === 'object') {
        newState = chartClickedEvent.name === 'Total' ? 'All' : chartClickedEvent.name;
      } else if (typeof chartClickedEvent === 'string') {
        newState = chartClickedEvent === 'Total' ? 'All' : chartClickedEvent;
      }
    }
    this.userRequestManagementService.clickedOnDashboardStat = true;
    this.userRequestManagementService.clickedOnDashboardStatStatus = newState || 'All';
    this.navigationService.navigateToState(RouteConstants.ACCESS_USER_REQUEST_MANAGEMENT);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
