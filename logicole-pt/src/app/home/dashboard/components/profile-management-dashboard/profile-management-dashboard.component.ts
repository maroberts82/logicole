import { Component, OnInit } from '@angular/core';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {DashboardService} from '../../services/dashboard.service';
import {PermissionService} from '../../../../services/permission.service';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {ProfileManagementService} from '../../../access/profile-management/services/profile-management.service';

@Component({
  selector: 'lc-profile-management-dashboard',
  templateUrl: './profile-management-dashboard.component.html'
})
export class ProfileManagementDashboardComponent implements OnInit {

  public userProfileManagementElement: string = ElementConstants.USER_PROFILE_MANAGEMENT;
  public accessManagementRoute: RouteInfo = RouteConstants.ACCESS_PROFILE_MANAGEMENT;
  public isLoadingProfileData: boolean = false;
  public managedByList: Array<string> = ['All', 'Here', 'Above', 'Below'];
  public managedBy: string = 'Here';

  public userProfileBarChartData = [];

  public view: number[] = [];

  public profileColorScheme: any = ChartColorSchemeConstants.busStop;

  public userProfileBarChartAriaLabel: string;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService,
              public userProfileManagementService: ProfileManagementService) { }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.userProfileManagementElement)){
      this.getProfileManagementStats();
    }
  }

  private getProfileManagementStats(){
    this.isLoadingProfileData = true;
    const profileStatsSubscription = this.dashboardService.getUserDashboardStats(this.managedBy.toUpperCase()).subscribe( t => {

      const pendingUsers = this.dashboardService.profileStats.pendingUsers;
      const activeUsers = this.dashboardService.profileStats.activeUsers;
      const inactiveUsers = this.dashboardService.profileStats.inactiveUsers;
      const expiredUsers = this.dashboardService.profileStats.expiredUsers;
      const lockedUsers = this.dashboardService.profileStats.lockedUsers;
      const relockedUsers = this.dashboardService.profileStats.relockedUsers;
      const almostExpiringUsers = this.dashboardService.profileStats.almostExpiringUsers;

      this.userProfileBarChartData = [
        {
          'name': 'Active',
          'value': activeUsers
        },
        {
          'name': 'Inactive',
          'value': inactiveUsers
        },
        {
          'name': 'Expired',
          'value': expiredUsers
        },
        {
          'name': 'Locked',
          'value': lockedUsers
        },
        {
          'name': 'Relocked',
          'value': relockedUsers
        },
        {
          'name': 'Profiles Expiring Within ' + this.userProfileManagementService.DAYS_TO_PROFILE_EXPIRATION + ' Days',
          'value': almostExpiringUsers
        }
      ];

      this.userProfileBarChartAriaLabel = 'User Profile bar chart, showing that there are '
        + pendingUsers + 'Active Invitations, '
        + activeUsers +  ' Active Profiles, '
        + inactiveUsers + ' Inactive Profiles, '
        + expiredUsers + ' Expired Profiles, '
        + lockedUsers + ' Locked Profiles, '
        + relockedUsers + ' and Relocked Profiles, '
        + relockedUsers + ' and Profiles Expiring Within ' + this.userProfileManagementService.DAYS_TO_PROFILE_EXPIRATION + ' Days.';

    });
    profileStatsSubscription.add(() => this.isLoadingProfileData = false);
  }

  public onRefreshProfileManagement(){
    this.getProfileManagementStats();
  }

  public goTo(route: RouteInfo){
    this.navigationService.navigateToState(route);
  }

  public goToUserProfileTableByStatus(status: string, chartClickedEvent?: any): void {
    let newStatus: string = status;
    if (chartClickedEvent != null) {
      if (typeof chartClickedEvent === 'object') {
        newStatus = chartClickedEvent.name === 'Profiles Expiring Within ' + this.userProfileManagementService.DAYS_TO_PROFILE_EXPIRATION + ' Days'
          ? 'Expiring Within ' + this.userProfileManagementService.DAYS_TO_PROFILE_EXPIRATION + ' Days' : chartClickedEvent.name;
      } else if (typeof chartClickedEvent === 'string') {
        newStatus = chartClickedEvent === 'Profiles Expiring Within ' + this.userProfileManagementService.DAYS_TO_PROFILE_EXPIRATION + ' Days'
          ? 'Expiring Within ' + this.userProfileManagementService.DAYS_TO_PROFILE_EXPIRATION + ' Days' : chartClickedEvent;
      }
    }
    this.userProfileManagementService.scrollToUserProfilesTable = true;
    this.userProfileManagementService.scrollToUserProfilesTableStatus = newStatus || null;
    this.userProfileManagementService.scrollToUserProfilesTableManagedBy = this.managedBy || null;
    this.navigationService.navigateToState(RouteConstants.ACCESS_PROFILE_MANAGEMENT);
  }
}
