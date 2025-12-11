import {Component, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {DashboardService} from '../../services/dashboard.service';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {AbiCatalogStatistics} from '../../../jmlfdc-admin/abi-management/models/abi-catalog-statistics.model';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';

@Component({
  selector: 'lc-abi-management-dashboard',
  templateUrl: './abi-management-dashboard.component.html'
})
export class AbiManagementDashboardComponent implements OnInit {

  public abiManagementElement: string = ElementConstants.MANAGE_ABI_STAGING;
  public abiManagementRoute: RouteInfo = RouteConstants.ABI_VIEW_STAGING_RECORDS;
  public abiCatalogStatistics: AbiCatalogStatistics = new AbiCatalogStatistics();
  public isAbiStatsLoading: boolean = false;
  public flipAbiManagementDiv: boolean = false;

  public view: number[] = [];
  public abiChartColors: any = ChartColorSchemeConstants.backRoadReverse;

  public abiManagementBarChartData: any[] = [
  ];

  public abiManagementBarChartAriaLabel: string;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              public dashboardService: DashboardService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.abiManagementElement)) {
      this.getAbiManagementDashboardStats();
    }
  }

  public getAbiManagementDashboardStats() {
    this.isAbiStatsLoading = true;
    this.dashboardService.getAbiManagementDashboardStats().subscribe(response => {
      this.abiCatalogStatistics = response;
      this.abiManagementBarChartData = [
        {
          data: [this.abiCatalogStatistics.incompleteCount, this.abiCatalogStatistics.mergingCount, this.abiCatalogStatistics.pendingApprovalCount,
            this.abiCatalogStatistics.approvedCount, this.abiCatalogStatistics.publishedCount, this.abiCatalogStatistics.stagingRecordCount,
            this.abiCatalogStatistics.inUseCount, this.abiCatalogStatistics.mergedRecordsCount], label: 'Records'
        }
      ];

      this.abiManagementBarChartAriaLabel = 'ABi Management bar chart, showing that there are '
        + this.abiCatalogStatistics.incompleteCount + 'Incomplete, '
        + this.abiCatalogStatistics.mergingCount + ' Merging, '
        + this.abiCatalogStatistics.pendingApprovalCount + ' Pending Approval, '
        + this.abiCatalogStatistics.approvedCount + ' Approved, '
        + this.abiCatalogStatistics.publishedCount + ' Published, '
        + this.abiCatalogStatistics.stagingRecordCount + ' Total Staging Records, '
        + this.abiCatalogStatistics.inUseCount + ' Total In Use Records, '
        + this.abiCatalogStatistics.mergedRecordsCount + ' Total Merged Records';

        this.abiManagementBarChartData = [
          {
            'name': 'Incomplete',
            'value': this.abiCatalogStatistics.incompleteCount

          },
          {
            'name': 'Merging',
            'value': this.abiCatalogStatistics.mergingCount
          },
          {
            'name': 'Pending Approval',
            'value': this.abiCatalogStatistics.pendingApprovalCount
          },
          {
            'name': 'Approved',
            'value': this.abiCatalogStatistics.approvedCount
          },
          {
            'name': 'Published',
            'value': this.abiCatalogStatistics.publishedCount
          },
          {
            'name': 'Staging',
            'value': this.abiCatalogStatistics.stagingRecordCount
          },
          {
            'name': 'In Use',
            'value': this.abiCatalogStatistics.inUseCount
          },
          {
            'name': 'Merged',
            'value': this.abiCatalogStatistics.mergedRecordsCount
          }
        ];

    });
    this.isAbiStatsLoading = false;
  }

  public onAbiManagementFlipClick() {
    this.flipAbiManagementDiv = !this.flipAbiManagementDiv;
  }

  public onRefreshAbiManagement() {
    this.getAbiManagementDashboardStats();
  }

  public goTo(route: RouteInfo) {
    this.navigationService.navigateToState(route);
  }


}
