import { Component, OnInit } from '@angular/core';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {DashboardService} from '../../services/dashboard.service';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';

@Component({
  selector: 'lc-equipment-request-dashboard',
  templateUrl: './equipment-request-dashboard.component.html'
})
export class EquipmentRequestDashboardComponent implements OnInit {

  public equipRequestElement: string = ElementConstants.EQUIP_REQUESTS_DASH;
  public equipRequestRoute: RouteInfo = RouteConstants.EQUIPMENT_REQUESTS;
  public isLoadingEquipRequestData: boolean = false;
  public equipReqPieChartAriaLabel: string;

  public pieChartData = [];

  public equipmentColorScheme: any = ChartColorSchemeConstants.freeway;

  public view: number[] = [];

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) { }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.equipRequestElement)) {
      this.getEquipmentRequestStats();
    }
  }

  private getEquipmentRequestStats() {
    this.isLoadingEquipRequestData = true;
    const equipReqStatsSubscription = this.dashboardService.getEquipRequestDashboardStats().subscribe(t => {

      this.pieChartData = [
        {
          'name': 'Action Required',
          'value': this.dashboardService.equipReqStats.actionRequiredQty
        },
        {
          'name': 'My Requests',
          'value': this.dashboardService.equipReqStats.myRequestsQty
        },
        {
          'name': 'My Organization',
          'value': this.dashboardService.equipReqStats.myOrganizationQty
        },
        {
          'name': 'Under Review',
          'value': this.dashboardService.equipReqStats.underReviewQty
        },


      ];

      this.equipReqPieChartAriaLabel = 'Equipment requests pie chart, showing that there are '
        + this.dashboardService.equipReqStats.actionRequiredQty + ' Requests with Action Required, '
        + this.dashboardService.equipReqStats.myRequestsQty +  ' My Active requests, '
        + this.dashboardService.equipReqStats.myOrganizationQty + ' My Organization\'s Active Requests and '
        + this.dashboardService.equipReqStats.underReviewQty + ' Under Review by my Organization.';

    });
    equipReqStatsSubscription.add(() => this.isLoadingEquipRequestData = false);

  }

  public onRefreshEquipmentRequest(){
    this.getEquipmentRequestStats();
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }

}
