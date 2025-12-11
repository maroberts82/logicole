import {Component, OnDestroy, OnInit} from '@angular/core';
import {ChartColorSchemeConstants} from '../../../../common-components/charts/chart-color-scheme.constants';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../services/permission.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {AssetInventoryStats} from '../../models/asset-inventory-stats';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {AssetApiService} from '../../../asset/asset-management/services/asset-api.service';
import {AssetWarrantyService} from '../../../asset/asset-warranty-info/services/asset-warranty.service';
import {AssetWarrantyType} from '../../../asset/asset-warranty-info/enums/asset-warranty-type.enum';

@Component({
  selector: 'lc-asset-management-inventory-dashboard',
  templateUrl: './asset-management-inventory-dashboard.component.html'
})
export class AssetManagementInventoryDashboardComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public flipDiv: boolean = false;
  public isLoading: boolean = false;
  public view: number[] = [];
  public colorScheme = ChartColorSchemeConstants.metro;
  public barChartData: any[] = [];
  public barChartAriaLabel: string;
  public stats: AssetInventoryStats = new AssetInventoryStats();

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private assetApiService: AssetApiService,
              public assetWarrantyService: AssetWarrantyService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_INVENTORY_DASH)) {
      this.getActionStats();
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
    this.getActionStats();
  }

  public onAllWarrantyCheck1() {
    this.assetWarrantyService.warrantyType = AssetWarrantyType.ALL;
    this.assetWarrantyService.daysRemainingCheck = this.stats.partsWarrantyDaysRemainingConfig1;
    this.navigationService.navigateToState(RouteConstants.ASSET_WARRANTY_INFO);
  }

  public onPartsWarrantyCheck1() {
    this.assetWarrantyService.warrantyType = AssetWarrantyType.PARTS;
    this.assetWarrantyService.daysRemainingCheck = this.stats.partsWarrantyDaysRemainingConfig1;
    this.navigationService.navigateToState(RouteConstants.ASSET_WARRANTY_INFO);
  }

  public onPartsWarrantyCheck2() {
    this.assetWarrantyService.warrantyType = AssetWarrantyType.PARTS;
    this.assetWarrantyService.daysRemainingCheck = this.stats.partsWarrantyDaysRemainingConfig2;
    this.navigationService.navigateToState(RouteConstants.ASSET_WARRANTY_INFO);
  }

  public onLaborWarrantyCheck1() {
    this.assetWarrantyService.warrantyType = AssetWarrantyType.LABOR;
    this.assetWarrantyService.daysRemainingCheck = this.stats.partsWarrantyDaysRemainingConfig1;
    this.navigationService.navigateToState(RouteConstants.ASSET_WARRANTY_INFO);
  }

  public onLaborWarrantyCheck2() {
    this.assetWarrantyService.warrantyType = AssetWarrantyType.LABOR;
    this.assetWarrantyService.daysRemainingCheck = this.stats.partsWarrantyDaysRemainingConfig2;
    this.navigationService.navigateToState(RouteConstants.ASSET_WARRANTY_INFO);
  }

  private getActionStats() {
    this.isLoading = true;
    const statsSubscription = this.assetApiService.getAssetInventoryStats().pipe(
      takeUntil(this.destroy$)
    ).subscribe((response: AssetInventoryStats) => {
      this.stats = response;

      const name1 = 'Parts: < ' + this.stats.partsWarrantyDaysRemainingConfig1 + ' Days Remain';
      const name2 = 'Parts: < ' + this.stats.partsWarrantyDaysRemainingConfig2 + ' Days Remain';
      const name3 = 'Labor: < ' + this.stats.laborWarrantyDaysRemainingConfig1 + ' Days Remain';
      const name4 = 'Labor: < ' + this.stats.laborWarrantyDaysRemainingConfig2 + ' Days Remain';

      const value1 = this.stats.partsWarrantyCount1;
      const value2 = this.stats.partsWarrantyCount2;
      const value3 = this.stats.laborWarrantyCount1;
      const value4 = this.stats.laborWarrantyCount2;

      this.barChartData = [
        {
          'name': name1,
          'value': value1
        },
        {
          'name': name2,
          'value': value2
        },
        {
          'name': name3,
          'value': value3
        },
        {
          'name': name4,
          'value': value4
        },
      ];

      this.barChartAriaLabel = 'Equipment Warranty bar chart, showing that there are '
        + this.stats.partsWarrantyCount1 + ' Parts Warranties set to expire in less than ' + this.stats.partsWarrantyDaysRemainingConfig1 + ' days '
        + this.stats.partsWarrantyCount2 + ' Parts set to expire in less than ' + this.stats.partsWarrantyDaysRemainingConfig2 + ' days '
        + this.stats.laborWarrantyCount1 + ' Labor set to expire in less than ' + this.stats.laborWarrantyDaysRemainingConfig1 + ' days '
        + this.stats.laborWarrantyCount2 + ' Labor set to expire in less than ' + this.stats.laborWarrantyDaysRemainingConfig2 + ' days ';

    });
    statsSubscription.add(() => this.isLoading = false);
  }

}
