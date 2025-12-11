import { Component, OnInit } from '@angular/core';
import {ElementConstants, RouteInfo, RouteConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {DashboardService} from '../../services/dashboard.service';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';

@Component({
  selector: 'lc-invitation-management-dashboard',
  templateUrl: './invitation-management-dashboard.component.html',
  styles: []
})
export class InvitationManagementDashboardComponent implements OnInit {

  public view: number[] = [275, 190];

  public groupInviteColorScheme: any = ChartColorSchemeConstants.backRoad;
  public singleInviteColorScheme: any = ChartColorSchemeConstants.turnpike;

  public invitationManagementElement: string = ElementConstants.USER_PROFILE_MANAGEMENT;
  public accessManagementRoute: RouteInfo = RouteConstants.ACCESS_PROFILE_MANAGEMENT;
  public flipInvitationManagementDiv: boolean = false;
  public isLoadingInvitationData: boolean = false;

  public singleBarChartData: any[] = [
  ];
  public singleBarChartAriaLabel: string;

  public groupBarChartData: any[] = [
  ];
  public groupBarChartAriaLabel: string;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) { }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.invitationManagementElement)){
      this.getInvitationManagementStats();
    }
  }

  private getInvitationManagementStats(){
    this.isLoadingInvitationData = true;
    const invitationStatsSubscription = this.dashboardService.getInvitationDashboardStats().subscribe( t => {

      const pendingSingleUsers = this.dashboardService.invitationStats.pendingSingleInvitationProfiles;
      const expiredSingleUsers = this.dashboardService.invitationStats.expiredSingleInvitationProfiles;
      const pendingGroupUsers = this.dashboardService.invitationStats.pendingGroupInvitationProfiles;
      const expiredGroupUsers = this.dashboardService.invitationStats.expiredGroupInvitationProfiles;
      const declinedGroupUsers = this.dashboardService.invitationStats.declinedGroupInvitationProfiles;

       this.singleBarChartData = [
         {
           'name': 'Pending Approval',
               'value': pendingSingleUsers
         },
         {
           'name': 'Expired',
               'value': expiredSingleUsers
         },



       ];
      this.singleBarChartAriaLabel = 'Single Invitation bar chart, showing '
          + this.pluralizeUserProfileLabel(pendingSingleUsers) + ' that ' + this.pluralizeVerbForLabel(pendingSingleUsers) + 'Pending User Acceptance and '
          + this.pluralizeUserProfileLabel(expiredSingleUsers) +  ' that ' + this.pluralizeVerbForLabel(expiredSingleUsers) + 'Pending User Acceptance but Expired.';

      this.groupBarChartData = [
        {
          'name': 'Pending',
              'value': pendingGroupUsers
        },
        {
          'name': 'Expired',
              'value': expiredGroupUsers
        },
        {
          'name': 'Declined',
              'value': declinedGroupUsers
        },

      ];
      this.groupBarChartAriaLabel = 'Group Invitation bar chart, showing '
          + this.pluralizeUserProfileLabel(pendingGroupUsers) + ' that ' + this.pluralizeVerbForLabel(pendingGroupUsers) + 'Pending Manager Acceptance, '
          + this.pluralizeUserProfileLabel(expiredGroupUsers) +  ' that ' + this.pluralizeVerbForLabel(expiredGroupUsers) + 'Pending Manager Acceptance but Expired and '
          + this.pluralizeUserProfileLabel(declinedGroupUsers) +  ' that ' + this.pluralizeVerbForLabel(declinedGroupUsers) + 'Declined by the Manager.';


      this.logger.debug('Invitation dashboard stats returned.');
    });
    invitationStatsSubscription.add(() => this.isLoadingInvitationData = false);
  }

  public onInvitationManagementFlipClick() {
    this.flipInvitationManagementDiv = !this.flipInvitationManagementDiv;
  }
  public onRefreshInvitationManagement(){
    this.getInvitationManagementStats();
  }

  public goTo(route: RouteInfo){
    this.navigationService.navigateToState(route);
  }

  private pluralizeUserProfileLabel(count: number) {
    if (count === 1) {
      return count + ' User Profile';
    } else {
      return count + ' User Profiles';
    }
  }

  private pluralizeVerbForLabel(count: number) {
    if (count === 1) {
      return 'is ';
    } else {
      return 'are ';
    }
  }
}
