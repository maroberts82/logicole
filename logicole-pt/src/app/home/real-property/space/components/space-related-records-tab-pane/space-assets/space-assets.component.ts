import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {AssetSpace} from '../../../../../asset/asset-management/models/asset-space.model';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {SpaceService} from '../../../../services/space.service';
import {AssetSummary} from '../../../../../asset/asset-management/models/asset-summary.model';
import {FacilityService} from '../../../../services/facility.service';
import {ElementConstants, RouteConstants} from '../../../../../../constants';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-space-assets',
  templateUrl: './space-assets.component.html'
})
export class SpaceAssetsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  private unsubscribe$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public loadingData: boolean = false;
  public assetsSearchList: Array<AssetSummary> = [];
  public assetsList: Array<AssetSpace> = [];
  public assetsData: Array<AssetSpace> = [];
  public data: any;
  public canViewSelectedAssets: boolean = false;

  @ViewChild('assetsDataWrapper')
  public assetsDataWrapper: LcDataWrapperComponent;
  public assetsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'assetsDataWrapper',
    title: 'Real Property Equipment',
    isInnerObject: true,
    isCollapsible: true,
    dataFields: [
      {label: 'Identifier', name: 'identifier', sortable: true, filterable: true, exportable: true},
      {label: 'System', name: 'facilitySystem', sortable: true, filterable: true, exportable: true},
      {label: 'Subsystem', name: 'facilitySubsystem', sortable: true, filterable: true, exportable: true},
      {label: 'Assembly', name: 'assemblyCategory', sortable: true, filterable: true, exportable: true},
      {label: 'Nomenclature', name: 'nomenclature', sortable: true, filterable: true, exportable: true},
      {label: 'Other Location', name: 'otherLocation', sortable: true, filterable: true, exportable: true},
      {label: 'Record Status', name: 'isAssetActiveFormatted', sortable: true, filterable: true, exportable: true},
    ],
    exportSettings: {
      columns: [
        {
          header: 'Identifier',
          fieldName: 'identifier'
        },
        {
          header: 'System',
          fieldName: 'facilitySystem'
        },
        {
          header: 'Subsystem',
          fieldName: 'facilitySubsystem'
        },
        {
          header: 'Assembly',
          fieldName: 'assemblyCategory'
        },
        {
          header: 'Nomenclature',
          fieldName: 'nomenclature'
        },
        {
          header: 'Other Location',
          fieldName: 'otherLocation'
        },
        {
          header: 'Record Status',
          fieldName: 'isAssetActiveFormatted'
        },
      ],
      generateHeaders: true,
      fileName: 'roomAssets',
      exportAsExcelCsv: false,
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    }
  };
  @ViewChild('assetsTable', {static: true})
  public assetsTable: ElementRef<HTMLTableElement>;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              private logger: LoggerService,
              public spaceService: SpaceService,
              public facilityService: FacilityService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.canViewAssetDetails();
    this.loadAssets();
    this.subscribeToAssetsAfterUpdate();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewAssetDetails() {
    this.canViewSelectedAssets = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT);
  }

  public subscribeToAssetsAfterUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.spaceService.refreshAssetsList$,
      this.populateAssets.bind(this));
  }

  public loadAssets() {
    this.populateAssets();
  }

  public populateAssets(): void {
    this.spaceService.loadingAssetsList = true;
    this.spaceService.getRpieAssetsForSpace(this.spaceService.selectedRoom.facilityRef.id, this.spaceService.selectedRoom.id).pipe(takeUntil(this.destroy$)).subscribe((asset: AssetSummary[]) => {
      this.assetsSearchList = asset;
      const searchList: AssetSpace[] = [];
      this.assetsSearchList.forEach(assets => {
        const search: AssetSpace = new AssetSpace();
        search.id = assets.assetRef.id;
        search.identifier = assets.identifier;
        if (!this.utilService.isNullOrUndefined(assets.assemblyCategoryRef.code)) {
          search.assemblyCategory = assets.assemblyCategoryRef.code + ' - ' + assets.assemblyCategoryRef.description;
        }
        if (!this.utilService.isNullOrUndefined(assets.nomenclatureRef.nomenclatureCode)) {
          search.nomenclature = assets.nomenclatureRef.nomenclatureCode + ' - ' + assets.nomenclatureRef.nomenclatureText;
        }
        if (!this.utilService.isNullOrUndefined(assets.facilitySubsystemRef.code)) {
          search.facilitySubsystem = assets.facilitySubsystemRef.code + ' - ' + assets.facilitySubsystemRef.description;
        }
        if (!this.utilService.isNullOrUndefined(assets.facilitySystemRef.code)) {
          search.facilitySystem = assets.facilitySystemRef.code + ' - ' + assets.facilitySystemRef.description;
        }
        search.isAssetActiveFormatted = this.utilService.getActiveFormatted(assets.isActive);
        search.otherLocation = assets.otherLocation;
        searchList.push(search);
      });
      this.assetsData = searchList;
      if (this.assetsDataWrapper) {
        this.assetsDataWrapper.populateDataList(this.assetsData);
      }
      this.spaceService.loadingAssetsList = false;
    });
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.assetsList = allData || [];
  }

  public allDataUpdated(data: any[]): void {
  }

  public refreshButtonClicked(): void {
    this.populateAssets();
  }

  public selectAssetSummary(assetSearchResult: AssetSpace): void {
    this.navigationService.navigateToStateWithDataParameters(
      RouteConstants.ASSET_DETAILS,
      {'id': assetSearchResult.id}, true);
  }
}

