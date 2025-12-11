import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssetWarrantyService} from './services/asset-warranty.service';
import {AssetWarrantyInfo} from './models/asset-warranty-info';
import {Subject} from 'rxjs';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../services/permission.service';
import {takeUntil} from 'rxjs/operators';
import {AssetApiService} from '../asset-management/services/asset-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AssetWarrantyType} from './enums/asset-warranty-type.enum';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {Asset} from '../asset-management/models/asset.model';
import {AssetService} from '../asset-management/services/asset.service';
import {UtilService} from '../../../services/util.service';

@Component({
  selector: 'lc-asset-warranty-info',
  templateUrl: './asset-warranty-info.component.html'
})
export class AssetWarrantyInfoComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public assetWarrantyInfoList: Array<AssetWarrantyInfo> = [];
  public isLoading: boolean = false;
  public warrantyTypeMessage: string;
  public daysRemainingMessage: string;

  @ViewChild('assetWarrantyDataWrapper', {static: true})
  public assetWarrantyDataWrapper: LcDataWrapperComponent;
  public assetWarrantyDataSettings: LcDataWrapperSettings = {
    id: 'assetWarrantyDataWrapper',
    title: 'Equipment Warranty Info',
    headerButtons: [],
    dataFields: [
      {name: 'identifier', label: 'Identifier', sortable: true, filterable: true, exportable: true},
      {name: 'assetType', label: 'Equipment Type', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'acquisitionInformation.warranty.warrantyPoc', label: 'Warranty PoC', sortable: true, filterable: true, exportable: true},
      {name: 'acquisitionInformation.warranty.warrantyBeginDate', label: 'Warranty Begin Date', sortable: true, filterable: true, exportable: true},
      {name: 'acquisitionInformation.warranty.warrantyLaborEndDate', label: 'Warranty Labor End Date', sortable: true, filterable: true, exportable: true},
      {name: 'acquisitionInformation.warranty.warrantyPartsEndDate', label: 'Warranty Parts End Date', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'identifier', label: 'Identifier'},
        {name: 'assetType', label: 'Equipment Type'},
        {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature'},
        {name: 'acquisitionInformation.warranty.warrantyPoc', label: 'Warranty PoC'},
        {name: 'acquisitionInformation.warranty.warrantyBeginDate', label: 'Warranty Begin Date'},
        {name: 'acquisitionInformation.warranty.warrantyLaborEndDate', label: 'Warranty Labor End Date'},
        {name: 'acquisitionInformation.warranty.warrantyPartsEndDate', label: 'Warranty Parts End Date'}
      ],
      sortDirection: '',
      defaultSortField: 'acquisitionInformation.warranty.warrantyPartsEndDate'
    },
    exportSettings: {
      columns: [
        {header: 'Identifier', fieldName: 'identifier'},
        {header: 'Equipment Type', fieldName: 'assetType'},
        {header: 'Nomenclature', fieldName: 'nomenclatureRef.nomenclatureText'},
        {header: 'Warranty PoC', fieldName: 'acquisitionInformation.warranty.warrantyPoc'},
        {header: 'Warranty Begin Date', fieldName: 'acquisitionInformation.warranty.warrantyBeginDate'},
        {header: 'Warranty Labor End Date', fieldName: 'acquisitionInformation.warranty.warrantyLaborEndDate'},
        {header: 'Warranty Parts End Date', fieldName: 'acquisitionInformation.warranty.warrantyPartsEndDate'}
      ],
      generateHeaders: true,
      fileName: 'equipmentWarrantyInfo',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true,
    isInnerObject: true
  };

  constructor(public assetWarrantyService: AssetWarrantyService,
              private assetService: AssetService,
              private assetApiService: AssetApiService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_INVENTORY_DASH)) {
      this.setDefaultSort();
      this.buildMessage();
      this.loadData();
      this.subscribeToRefresh();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public dataDisplayUpdated(data: AssetWarrantyInfo[]): void {
    if (data && data.length > 0) {
      this.assetWarrantyInfoList = data || [];
    }
  }

  public populateDataWrapper() {
    this.assetWarrantyDataWrapper.populateDataList(this.assetWarrantyInfoList);
  }

  public onAssetClick(asset: AssetWarrantyInfo) {
    this.assetApiService.getAssetRecordById(asset.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response: Asset) => {
      this.assetService.selectedAsset = response;
      this.assetService.isAcquisitionTabActive = true;
      this.navigationService.navigateTo(RouteConstants.ASSET_WARRANTY_INFO_DETAILS);
    });
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public onRefresh() {
    this.loadData();
  }

  public trackAssets(index: number, record: AssetWarrantyInfo) {
    return record.id;
  }

  private loadData() {
    this.isLoading = true;
    const warrantyType: string = this.assetWarrantyService.warrantyType;
    const daysRemainingCheck: number = this.assetWarrantyService.daysRemainingCheck;

    const statsSubscription = this.assetApiService.getAssetsByWarrantyInfo(warrantyType, daysRemainingCheck).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response: Array<AssetWarrantyInfo>) => {
      this.assetWarrantyInfoList = response;
      this.populateDataWrapper();
    });
    statsSubscription.add(() => this.isLoading = false);
  }

  private buildMessage() {
    this.warrantyTypeMessage = 'Unknown ';
    if (this.assetWarrantyService.warrantyType === 'PARTS') {
      this.warrantyTypeMessage = 'Parts ';
    } else if (this.assetWarrantyService.warrantyType === AssetWarrantyType.LABOR) {
      this.warrantyTypeMessage = 'Labor ';
    } else if (this.assetWarrantyService.warrantyType === AssetWarrantyType.ALL) {
      this.warrantyTypeMessage = 'Parts and Labor ';
    }

    this.daysRemainingMessage = `Expires in less than: ${this.assetWarrantyService.daysRemainingCheck} days`;
  }

  private setDefaultSort() {
    if (this.assetWarrantyService.warrantyType === AssetWarrantyType.LABOR) {
      this.assetWarrantyDataSettings.sortSettings.defaultSortField = 'acquisitionInformation.warranty.warrantyLaborEndDate';
    }
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetService.refreshWarrantyStats$,
      this.loadData.bind(this));
  }
}
