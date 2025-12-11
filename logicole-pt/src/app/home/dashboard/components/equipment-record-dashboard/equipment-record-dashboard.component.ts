import {Component, OnInit} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {DashboardService} from '../../services/dashboard.service';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';

@Component({
  selector: 'lc-equipment-record-dashboard',
  templateUrl: './equipment-record-dashboard.component.html'
})
export class EquipmentRecordDashboardComponent implements OnInit {

  public equipRecordElement: string = ElementConstants.DMLES_EQUIP_RECORDS_VIEW;
  public equipRecordRoute: RouteInfo = RouteConstants.DMLSS_EQUIPMENT_RECORDS;
  public flipEquipmentRecordDiv: boolean = false;
  public isLoadingEquipRecData: boolean = false;

  public view: number[] = [];

  public recordColorScheme = ChartColorSchemeConstants.metro;

  public equipRecBarChartData: any[] = [
  ];

  public equipRecBarChartAriaLabel: string;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.equipRecordElement)) {
      this.getEquipmentRecordStats();
    }
  }

  private getEquipmentRecordStats() {
    this.isLoadingEquipRecData = true;
    const equipRecStatsSubscription = this.dashboardService.getEquipRecDashboardStats().subscribe(t => {

      const accountableRecords = this.dashboardService.equipRecStats.accountableRecords;
      const activeRecords = this.dashboardService.equipRecStats.activeRecords;
      const maintenanceRequiredRecords = this.dashboardService.equipRecStats.maintenanceRequiredRecords;

      this.equipRecBarChartData = [

        {
          'name': 'Active',
              'value': activeRecords
        },
        {
          'name': 'Accountable',
              'value': accountableRecords
        },
        {
          'name': 'Maintenance Required',
              'value': maintenanceRequiredRecords
        },
      ];

      this.equipRecBarChartAriaLabel = 'Equipment Records bar chart, showing that there are '
        + activeRecords + ' Active Records, '
        + accountableRecords + ' Accountable Records, '
        + maintenanceRequiredRecords + ' and Maintenance Required Records';
    });
    equipRecStatsSubscription.add(() => this.isLoadingEquipRecData = false);
  }

  public onRefreshEquipmentRecord() {
    this.getEquipmentRecordStats();
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }

}
