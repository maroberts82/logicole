import { AfterViewChecked, Component, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { LoggerService, LoginService, NotificationService, StateNavigationService } from '@lc-services/*';
import { Subject } from 'rxjs';
import { finalize, takeUntil } from 'rxjs/operators';
import {
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcHeaderButton, LcMessageBoxComponent,
  LcSearchFiltersComponent
} from '@lc-common-components';
import { FacetConfigurationAndOptions } from '../../../models/facet-configuration-and-options.model';
import { SidePanelService } from '../../../services/side-panel.service';
import { CatalogSummary } from './models/catalog-summary.model';
import { SearchCriterion } from '../../../models/search-criterion.model';
import { SearchUtilityService } from '../../../services/search-utility.service';
import { SearchFilter } from '../../../models/search-filter.model';
import { CatalogService } from './services/catalog.service';
import { PermissionService } from '../../../services/permission.service';
import { InventoryService } from '../../inventory/services/inventory.service';
import { ElementConstants, OrganizationConstants, RouteConstants } from '@lc-constants/*';
import { ItemService } from '../item-management/services/item.service';
import { Item } from '../models/item.model';
import { Catalog } from '../models/catalog.model';
import { UtilService } from '../../../services/util.service';
import { CurrentUserProfile, MessageBoxConfiguration, MessageBoxIcon } from '@lc-app-models';

@Component({
  selector: 'catalog-search',
  templateUrl: './catalog-search.component.html',
  styles: []
})
export class CatalogSearchComponent implements OnInit, OnDestroy, AfterViewChecked {

  public searchOptionsCollapsed: boolean = false;
  public searchButtonClicked: boolean = false;
  public areCatalogResultsLoading: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public canShowViewSelectedCatalogRecords: boolean = false;
  public isAllSelected: boolean = false;
  public newButtonElementCheck: string = 'noButton';

  public createElement: string = ElementConstants.CATALOG_CREATE;

  public MY_CATALOG = 'My Catalog';
  public MY_SITE = 'My Site';
  public ENTERPRISE_ITEMS = 'Enterprise Items';
  public scopeTypes: Array<string> = [this.MY_CATALOG, this.MY_SITE, this.ENTERPRISE_ITEMS];
  public selectedScopeType = this.MY_CATALOG;

  public CATALOG_SCOPE = 'Catalog';
  public SITE_SCOPE = 'Site';
  public ITEMS_SCOPE = 'Items';

  @ViewChild('catalogSearchWrapper')
  public catalogSearchWrapperComponent: LcDataWrapperComponent;
  public catalogSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'catalogSearchWrapper',
    title: 'Catalog Records',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {
        name: "sellerRef.sellerName",
        label: "Supplier",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "preferredPurchaseRecord",
        label: "Preferred Purchaser",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "buyerRef.name",
        label: "Customer",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "customerItemIdentifier",
        label: "Customer Item Identifier",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "enterpriseProductIdentifier",
        label: "Enterprise Item Identifier",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "packageQuantity",
        label: "Package Quantity",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "packageUnitDescription",
        label: "Packaging",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "price",
        label: "Price",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "itemSummary.longItemDescription",
        label: "Item Description",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "itemRef.managedByNodeRef.name",
        label: "Managed By",
        filterable: true,
        sortable: true,
        exportable: true,
      },
      {
        name: "source",
        label: "Source",
        filterable: true,
        sortable: true,
        exportable: true,
      },
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Customer Item Identifier',
          fieldName: 'customerItemIdentifier'
        },
        {
          header: 'Enterprise Item Identifier',
          fieldName: 'enterpriseProductIdentifier'
        },
        {
          header: 'Item Description',
          fieldName: 'itemSummary.longItemDescription'
        },
        {
          header: 'Commodity Type',
          fieldName: 'commodityType'
        },
        {
          header: 'Supplier',
          fieldName: 'sellerRef.sellerName'
        },
        {
          header: 'Preferred Purchaser',
          fieldName: 'preferredPurchaseRecord'
        },
        {
          header: 'Customer',
          fieldName: 'buyerRef.name'
        },
        {
          header: 'Package Quantity',
          fieldName: 'packageQuantity'
        },
        {
          header: 'Packaging',
          fieldName: 'packageUnitDescription'
        },
        {
          header: 'Price',
          fieldName: 'price'
        },
        {
          header: 'Source',
          fieldName: 'source'
        },
      ],
      generateHeaders: true,
      fileName: 'catalogSummary',
      exportAsExcelCsv: true,
    },
    sortSettings: {
      defaultSortField: 'catalogSummary.sourceValue',
      sortDirection: ''
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public catalogSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public maxResultsMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    useAnimation: true,
    allowEscapeToClose: true,
    icon: MessageBoxIcon.informationIcon,
  };
  @ViewChild('maxResultsMessageBox', { static: true })
  public maxResultsMessageBox: LcMessageBoxComponent;

  public maxRecordCount: number = 500;
  public totalRecordCount: number;
  public maxRecordInfoMessage: string;

  private showAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'showAdvancedOptions',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private hideAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'hideAdvancedOptions',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private viewSelectedSectionHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  private setActiveHeaderButton: LcHeaderButton = {
    text: 'Set Active',
    actionId: 'setActive',
    icon: 'fas fa-book-open'
  };

  private setInactiveHeaderButton: LcHeaderButton = {
    text: 'Set Inactive',
    actionId: 'setInactive',
    icon: 'fas fa-book'
  };

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Managed BY',
        aggregationIdentifier: 'managedBy',
        elasticSearchFieldName: 'itemRef.managedByNodeRef',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Supplier Name',
        aggregationIdentifier: 'sellerName',
        elasticSearchFieldName: 'sellerRef.sellerName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Price',
        aggregationIdentifier: 'price',
        elasticSearchFieldName: 'price',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Packaging',
        aggregationIdentifier: 'packageUnitDescription',
        elasticSearchFieldName: 'packageUnitDescription',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Commodity Type',
        aggregationIdentifier: 'commodityCode',
        elasticSearchFieldName: 'commodityCodeRef.type',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Manufacturer',
        aggregationIdentifier: 'manufacturer',
        elasticSearchFieldName: 'itemRef.manufacturer',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Product Noun',
        aggregationIdentifier: 'productNoun',
        elasticSearchFieldName: 'enterpriseSourcingRef.itemRef.productNoun',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Product Type',
        aggregationIdentifier: 'productType',
        elasticSearchFieldName: 'enterpriseSourcingRef.itemRef.productType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild(LcSearchFiltersComponent, { static: true })
  public searchFiltersComponent: LcSearchFiltersComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
    private loginService: LoginService,
    public catalogService: CatalogService,
    private notificationService: NotificationService,
    private permissionService: PermissionService,
    private logger: LoggerService,
    private itemService: ItemService,
    public sidePanelService: SidePanelService,
    private inventoryService: InventoryService,
    public searchUtilityService: SearchUtilityService,
    private utilService: UtilService) {

    const currentUserProfile: CurrentUserProfile = this.loginService.getCurrentUser();
    if ((currentUserProfile.profile.currentNodeRef.name === OrganizationConstants.DEV) ||
      (currentUserProfile.profile.currentNodeRef.name === OrganizationConstants.LOGICOLE)) {
      this.newButtonElementCheck = 'this-element-doesnt-exist';
    } else {
      this.newButtonElementCheck = this.createElement;
    }
  }

  public ngOnInit() {
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngAfterViewChecked() {
    if (this.catalogService.isSearchFromNavigation === true) {
      this.searchButtonClicked = true;
      if (!this.utilService.isNullOrEmpty(this.catalogService.allCatalogSearchSummaries)
        && !this.utilService.isNullOrUndefined(this.catalogSearchWrapperComponent)) {
        this.catalogSearchWrapperComponent.populateDataList(this.catalogService.allCatalogSearchSummaries);
        this.catalogService.isSearchFromNavigation = false;
      }
    }
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public searchFacetsUpdated(): void {
    this.getCatalogSearchResultsAndAggregations();
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.catalogService.searchInput = '';
    // this.sectionsWrapperComponent.populateDataList([]);
    this.resetSearchFilters();
  }

  public getCatalogSearchResultsAndAggregations(): void {
    if (this.catalogService.searchInput !== '') {
      this.areCatalogResultsLoading = true;
      this.catalogService.allCatalogSearchSummaries = [];
      const searchScope: string = this.getSearchScope(this.selectedScopeType);
      this.catalogService.getCatalogSearchResultsAndAggregations(searchScope,
        this.catalogService.searchInput,
        this.buildSearchCriteria())
        .pipe(
          finalize(() => {
            this.areCatalogResultsLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
          this.parseSearchResults(response);
          this.processSearchResponse(response);
        }
        );
    }
  }

  private parseSearchResults(SearchResults): void {
    if (SearchResults && SearchResults.total) {
      this.totalRecordCount = SearchResults.total;
      if (this.totalRecordCount > this.maxRecordCount) {
        this.maxRecordInfoMessage = `${this.totalRecordCount} catalog records found. Only ${this.maxRecordCount} catalog records have been returned. Please refine your search.`;
        this.maxResultsMessageBox.showDialog();
      }
    }
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public addItemToInventory(catalogSummary: CatalogSummary) {
    if (catalogSummary !== null && catalogSummary.id !== null) {
      this.inventoryService.createInventoryRecord(catalogSummary.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((result) => {
          if (result) {
            this.notificationService.successMsg(result.itemRef.shortItemDescription +
              ' has been added to the inventory', 'Inventory Update', { positionClass: 'toast-top-center' });
          } else {
            this.notificationService.errorMsg('Error adding this item to inventory.');
          }
        }
        );
    }
  }


  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    // If status is Active or Inactive, add filter
    // If status is All, no need for filter
    // if (this.lcStatusFilterComponent.isFilterRequired()) {
    //   const statusFilter = this.lcStatusFilterComponent.buildFilter();
    //   searchCriteria.push(statusFilter);
    // }

    // if (this.selectedExternalValue !== this.externalAllOption) {
    //   searchCriteria.push(this.buildExternalFilter());
    // }

    // if (this.selectedRatingValue !== this.allRatingOption) {
    //   searchCriteria.push(this.buildRatingFilter());
    // }

    // get the array of search filters that is output from lc-search-filters common component
    const lcSearchFilters = this.getLcSearchFilters();
    // convert the filters from lc-search-filters format to the new PT/BT request API format
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    // this.logger.debug(`buildSearchCriteria() returned searchCriteria: ${JSON.stringify(searchCriteria)}`);
    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];

    // retrieve the category and facet filters from the lc-search-filters common component
    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  private processSearchResponse(response) {
    const catalogSummaries = response.results;
    for (let i = 0; i < catalogSummaries.length; i++) {
      this.catalogService.allCatalogSearchSummaries[i] = new CatalogSummary(catalogSummaries[i]);
    }
    // this.sectionService.allSectionSummaries = this.stringArrayCaseInsensitiveSortPipe.transform(this.sectionService.allSectionSummaries, 'sectionName');
    this.catalogSearchWrapperComponent.populateDataList(this.catalogService.allCatalogSearchSummaries);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.catalogService.areCatalogSummariesLoading = false;
    this.areCatalogResultsLoading = false;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public executeSearch(search?: string): void {
    this.catalogService.searchInput = search;
    if (!this.utilService.isStringNullOrEmpty(this.catalogService.searchInput)) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.catalogService.resetStates();
      this.getCatalogSearchResultsAndAggregations();
    } else {
      this.notificationService.warningMsg('Please enter a valid search');
    }
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public catalogSearchAllDataUpdated(data: any): void {
    this.catalogService.allCatalogSearchSummaries = data.length ? data : [];
  }

  public catalogSearchDataDisplayUpdated(data: any): void {
    this.catalogService.displayedCatalogSearchSummaries = data.length ? data : [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'viewSelected':
        this.goToViewSelectedCatalogRecord();
        break;
      // case 'setActive':
      //   this.goToSetRecordStatus('ACTIVE');
      //   break;
      // case 'setInactive':
      //   this.goToSetRecordStatus('INACTIVE');
      //   break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    if (this.canShowViewSelectedCatalogRecords) {
      this.addHeaderButton(this.viewSelectedSectionHeaderButton);
    }

    // if (this.canSetActive) {
    //   this.addHeaderButton(this.setActiveHeaderButton);
    // }
    // if (this.canSetInactive) {
    //   this.addHeaderButton(this.setInactiveHeaderButton);
    // }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedSectionHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.catalogSearchWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.catalogSearchWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public onCatalogClick(id: string): void {
    this.notificationService.warningMsg('cat search: ' + id);
    this.catalogService.selectedCatalogSummary.id = id;
    this.catalogService.resetStates();
    this.itemService.isNewCatalogItemSearch = false;
    this.stateNavigationService.navigateTo(RouteConstants.CATALOG_DETAILS);
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.catalogService.allCatalogSearchSummaries.length; i++) {
      this.catalogService.allCatalogSearchSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.catalogSearchWrapperComponent.populateDataList(this.catalogService.allCatalogSearchSummaries);
  }

  public goToViewSelectedCatalogRecord() {
    //   this.catalogService.addingNewCustomerItemSourcingLikeSelectedCustomerItemSourcing = false;
    //   this.catalogService.selectedCustomerItemSourcingSearchSummaries = [];
    //   for (let i: number = 0; i < this.catalogService.allCustomerItemSourcingSearchSummaries.length; i++) {
    //     const catalogSummary: CustomerItemSourcingSummary = this.catalogService.allCustomerItemSourcingSearchSummaries[i];
    //     if (catalogSummary.selected) {
    //       this.catalogService.selectedCustomerItemSourcingSearchSummaries.push(catalogSummary);
    //     }
    //   }
    //   if (this.catalogService.selectedCustomerItemSourcingSearchSummaries.length > 0) {
    //     this.catalogService.currentCustomerItemSourcingPosition = 0;

    //     this.catalogService.retrieveCustomerItemSourcing(this.catalogService.selectedCustomerItemSourcingSearchSummaries
    //     [this.catalogService.currentCustomerItemSourcingPosition], true);
    //   } else {
    //     this.notificationService.errorMsg('Please select at least one customer item source.');
    //   }
  }

  public trackActiveCatalogSummary(index: number, catalogSummary: CatalogSummary) {
    return catalogSummary.catalogItemIdentifier;
  }

  public onCatalogSummaryClick(catalogSummary: CatalogSummary): void {
    this.catalogService.selectedCatalogSummary = catalogSummary;
    this.catalogService.resetStates();
    this.catalogService.displaySingleItem(catalogSummary);
  }

  public onCatalogDetailClick(catalogSummary: CatalogSummary): void {
    this.catalogService.selectedCatalogSummary = catalogSummary;
    this.catalogService.resetStates();
    this.catalogService.addingCatalogRecordToCatalog = false;
    this.itemService.isNewCatalogItemSearch = false;
    this.itemService.isItemInfoFormEnabled = false;
    this.stateNavigationService.navigateTo(RouteConstants.CATALOG_DETAILS);
  }

  public createNewCatalog() {
    this.catalogService.selectedCatalogSummary = new CatalogSummary();
    this.catalogService.setNewCatalogState();

    this.itemService.isNewCatalogItemSearch = true;
    this.itemService.addingItemToCatalog = true;
    this.itemService.selectedItem = new Item();
    this.itemService.suggestedSearchItem = new Item();
    this.itemService.suggestedItems = [];
    // this.itemService.setNewItemState();
    this.stateNavigationService.navigateTo(RouteConstants.NEW_CATALOG_ITEM_SEARCH_VIEW);
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.catalogService.catalogData$,
      this.getCatalogSearchResultsAndAggregations.bind(this));
  }

  public onScopeTypeChange(scopeType): void {
    this.catalogService.displayedCatalogSearchSummaries = [];
  }

  public getSearchScope(scopeText: string): string {
    let searchScope: string = this.CATALOG_SCOPE;
    switch (scopeText) {
      case this.MY_CATALOG:
        searchScope = this.CATALOG_SCOPE;
        break;
      case this.MY_SITE:
        searchScope = this.SITE_SCOPE;
        break;
      case this.ENTERPRISE_ITEMS:
        searchScope = this.ITEMS_SCOPE;
        break;
      default:
        searchScope = this.CATALOG_SCOPE;
        break;
    }
    return searchScope;
  }
}
