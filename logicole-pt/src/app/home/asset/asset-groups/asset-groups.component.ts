import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {AssetGroupSearchResults} from '../asset-management/models/asset-group-search-results.model';
import {FacetConfigurationAndOptions} from '../../../models/facet-configuration-and-options.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {SidePanelService} from '../../../services/side-panel.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchFilter} from '../../../models/search-filter.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {AssetGroup} from '../asset-management/models/asset-group.model';
import {AssetGroupService} from './services/asset-group.service';
import {UtilService} from '../../../services/util.service';
import {PermissionApiService} from '../../access/permission-management/services/permission-api.service';
import {PermissionService} from '../../../services/permission.service';
import {AssetManagementBulkUpdateService} from '../asset-management/services/asset-management-bulk-update.service';

@Component({
  selector: 'lc-asset-groups',
  templateUrl: './asset-groups.component.html'
})
export class AssetGroupsComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isAllSelected: boolean;
  public isMultiSelectEnabled: boolean;
  public isSearchingAssetGroupsRecord: boolean = false;
  public searchButtonClicked: boolean = false;
  public searchOptionsCollapsed: boolean = false;

  public assetGroupsPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public searchInput: string = '';
  public maxRecordInfoMessage: string = '';

  public createElement: string = ElementConstants.ASSET_GROUPS_CREATE;

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Site',
        aggregationIdentifier: 'site',
        elasticSearchFieldName: 'site',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility',
        aggregationIdentifier: 'facility',
        elasticSearchFieldName: 'facility',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  public aggregations = [];

  private multiSelectHeaderButton: LcHeaderButton = {
    actionId: 'multiSelect',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private viewSelectedHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('assetGroupSearchResultsWrapper')
  public assetGroupSearchResultsWrapperComponent: LcDataWrapperComponent;
  public assetGroupSearchResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'assetGroupSearchResultsWrapper',
    title: 'Search Results',
    titleIcon: 'fas fa-search',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 200},
    headerButtons: [],
    dataFields: [
      {name: 'assetGroupName', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'installationSiteRef.name', label: 'Site', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureRef.nomenclatureText', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'riskFactor', label: 'Risk Factor', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'assetGroupName'},
        {header: 'Site', fieldName: 'installationSiteRef.name'},
        {header: 'Facility', fieldName: 'facilityRef.name'},
        {header: 'Nomenclature', fieldName: 'nomenclatureRef.nomenclatureText'},
        {header: 'Risk Factor', fieldName: 'riskFactor'}
      ],
      fileName: 'assetGroupsSearchResults',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  constructor(private permissionApi: PermissionApiService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              public assetGroupService: AssetGroupService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService) { }

  public ngOnInit() {
    this.subscribeToRefresh();
    this.addMultiSelectActionButtons();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public assetGroupsRecordDataUpdated(records: Array<AssetGroupSearchResults>): void {
    this.assetGroupService.assetGroupSearchResults = records.length ? records : [];
  }

  public clearSearchInput(): void {
    this.searchInput = '';
    this.resetSearchFilters();
  }

  public createNewAssetGroup() {
    this.assetGroupService.selectedAssetGroup = new AssetGroup();
    this.assetGroupService.selectedAssetGroup.id = null;
    this.assetGroupService.assetGroupNew = true;
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_GROUPS_DETAIL);
  }

  public executeSearch(search?: string): void {
    if (search){
      this.searchInput = search;
    }

    if (this.isSearchAllowed()) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getAssetGroupSearchResultsAndAggregations();
    }
  }

  public getAssetGroupSearchResultsAndAggregations(): void {
    this.isSearchingAssetGroupsRecord = true;
    this.assetGroupService.assetGroupSearchResults = [];
    this.assetGroupService.getAssetGroupSearchResults(
      this.searchInput,
      this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        this.assetGroupService.assetGroupSearchResults = response.results;
        this.assetGroupSearchResultsWrapperComponent.populateDataList(this.assetGroupService.assetGroupSearchResults);

        this.evaluateRecordLimits(response.total, response.limit);

        if (response.aggregations) {
          this.updateSearchFilters(response.aggregations);
        }
        this.isSearchingAssetGroupsRecord = false;
      }, error => {
        this.isSearchingAssetGroupsRecord = false;
      });
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'viewSelected') {
      this.onClickViewSelected();
    }
  }

  public onSelectAllSwitchClick(): void {
    this.assetGroupService.assetGroupSearchResults.forEach(group => group['selected'] = this.isAllSelected);
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public searchFacetsUpdated(): void {
    this.getAssetGroupSearchResultsAndAggregations();
  }

  public trackAssetGroupsRecords(index: number, assetGroupRecord: AssetGroup) {
    return assetGroupRecord.id;
  }

  public viewAssetGroupsRecordDetails(assetGroupsRecord: AssetGroupSearchResults): void {
    this.assetGroupService.assetGroupNew = false;
    this.assetGroupService.getAssetGroupById(assetGroupsRecord.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(assetGroup => {
        this.assetGroupService.selectedAssetGroup = assetGroup;
        this.navigationService.navigateTo(RouteConstants.EQUIPMENT_GROUPS_DETAIL);
      });
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.assetGroupSearchResultsWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private addMultiSelectActionButtons(){
    if (this.isMultiSelectEnabled) {
      this.addHeaderButton((this.viewSelectedHeaderButton));
      this.addHeaderButton(this.cancelMultiSelectHeaderButton);
      this.removeHeaderButton(this.multiSelectHeaderButton);
    } else {
      this.addHeaderButton(this.multiSelectHeaderButton);
    }
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];
    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];
    const filters = this.searchFiltersComponent.buildFilters();

    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  private isSearchAllowed(): boolean {
    let canSearch = true;
    if (!this.searchInput) {
      canSearch = false;
    }
    return canSearch;
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.unSelectAll();
    this.removeActionHeaderButtons();
  }

  private onClickViewSelected() {
    this.assetManagementBulkUpdateService.selectedEquipmentGroups = this.assetGroupService.assetGroupSearchResults.filter(assetGroup => assetGroup['selected']);
    if (this.assetManagementBulkUpdateService.selectedEquipmentGroups.length > 0) {
      const position = this.assetGroupService.currentGroupPosition = 0;
      this.assetGroupService.gotoEquipmentGroupDetails(this.assetManagementBulkUpdateService.selectedEquipmentGroups[position].id);
    } else {
      this.notificationService.errorMsg('At least one Equipment Group must be selected.');
    }
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.addMultiSelectActionButtons();
  }

  private removeActionHeaderButtons(){
    this.removeHeaderButton((this.viewSelectedHeaderButton));
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.assetGroupSearchResultsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetGroupService.refreshGroupData$,
      this.executeSearch.bind(this));
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.assetGroupService.assetGroupSearchResults.forEach(asset => asset['selected'] = false);
    this.assetManagementBulkUpdateService.selectedEquipmentGroups = [];
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticSearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticSearch, 0);
  }

}
