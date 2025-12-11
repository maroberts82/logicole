import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../services/util.service';
import {SidePanelService} from '../../../services/side-panel.service';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {EnterpriseSourcingService} from './services/enterprise-sourcing.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent} from '@lc-common-components';
import {FacetConfigurationAndOptions} from '../../../models/facet-configuration-and-options.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchFilter} from '../../../models/search-filter.model';
import {EnterpriseSourceSummary} from './models/enterprise-source-summary.model';
import {PermissionService} from '../../../services/permission.service';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-item-sourcing-search',
  templateUrl: './enterprise-sourcing-search.component.html',
  styles: []
})
export class EnterpriseSourcingSearchComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public searchOptionsCollapsed: boolean = false;
  public searchButtonClicked: boolean = false;
  public searchInput: string = '';
  public areItemResultsLoading: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public canShowViewSelectedSection: boolean = false;
  public isAllSelected: boolean = false;
  public isMultiSelectEnabled: boolean = false;

  @ViewChild('itemSearchWrapper')
  public itemSearchWrapperComponent: LcDataWrapperComponent;
  public itemSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'itemSearchWrapper',
    title: 'Enterprise Sourcing',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'itemRef.shortItemDescription', label: 'Description', filterable: true, sortable: true, exportable: true },
      {name: 'enterpriseProductIdentifier', label: 'Enterprise Item Identifier', filterable: true, sortable: true, exportable: true },
      {name: 'itemRef.ndc', label: 'NDC', filterable: true, sortable: true, exportable: true },
      {name: 'itemRef.manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'itemRef.manufacturerCatalogNumber', label: 'Manufacturer Catalog Number', filterable: true, sortable: true, exportable: true },
      {name: 'packageUnitDescription', label: 'Packaging', filterable: true, sortable: true, exportable: true},
      {name: 'price', label: 'Price', filterable: true, sortable: true, exportable: true},
      {name: 'sellerRef.sellerName', label: 'Seller Name', filterable: true, sortable: true, exportable: true},
      {name: 'sellerRef.sellerType', label: 'Seller Type', filterable: true, sortable: true, exportable: true},
      {name: 'sellerProductIdentifier', label: 'Seller Product Identifier', filterable: true, sortable: true, exportable: true},
    ],

    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Description',
          fieldName: 'itemRef.shortItemDescription'
        },
        {
          header: 'Enterprise Item Identifier',
          fieldName: 'enterpriseProductIdentifier'
        },
        {
          header: 'NDC',
          fieldName: 'itemRef.ndc'
        },
        {
          header: 'Manufacturer',
          fieldName: 'itemRef.manufacturer'
        },
        {
          header: 'Manufacturer Catalog Number',
          fieldName: 'itemRef.manufacturerCatalogNumber'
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
          header: 'Seller Name',
          fieldName: 'sellerRef.sellerName'
        },
        {
          header: 'Seller Type',
          fieldName: 'sellerRef.sellerType'
        },
        {
          header: 'Seller Product Identifier',
          fieldName: 'sellerProductIdentifier'
        }
      ],
      generateHeaders: true,
      fileName: 'catalogItems',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public itemSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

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

  private addToCustomerCatalogHeaderButton: LcHeaderButton = {
    text: 'Add to Catalog',
    actionId: 'addToCustomerCatalog',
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
        displayLabel: 'Facility System',
        aggregationIdentifier: 'system',
        elasticSearchFieldName: 'system',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Subsystem',
        aggregationIdentifier: 'subsystem',
        elasticSearchFieldName: 'subsystem',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Install Year',
        aggregationIdentifier: 'installyear',
        elasticSearchFieldName: 'installyear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Tags',
        aggregationIdentifier: 'tags',
        elasticSearchFieldName: 'tags',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Assembly Category',
        aggregationIdentifier: 'assemblyCategory',
        elasticSearchFieldName: 'assemblyCategory',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Component Subtype',
        aggregationIdentifier: 'componentSubtype',
        elasticSearchFieldName: 'componentSubtype',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(public enterpriseSourcingService: EnterpriseSourcingService, private permissionService: PermissionService,
              private logger: LoggerService, private stateNavigationService: StateNavigationService,
              private notificationService: NotificationService, private utilService: UtilService,
              public sidePanelService: SidePanelService, public searchUtilityService: SearchUtilityService) { }

  public ngOnInit() {
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public searchFacetsUpdated(): void {
//    this.getSectionSearchResultsAndAggregations();
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.onSelectAllSwitchClick();
  }

  public onSelectAllSwitchClick(): void {
    this.enterpriseSourcingService.displayedEnterpriseSourceSearchSummaries.forEach(enterpriseSource => enterpriseSource.selected = this.isAllSelected);
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = '';
    // this.sectionsWrapperComponent.populateDataList([]);
    this.resetSearchFilters();
  }

  public getItemSearchResultsAndAggregations(): void {
    this.areItemResultsLoading = true;
    this.enterpriseSourcingService.allEnterpriseSourceSearchSummaries = [];
    this.enterpriseSourcingService.getEnterpriseSourcingSearchResultsAndAggregations(
      this.searchInput,
      this.buildSearchCriteria())
      .pipe(
        finalize(() => {
          this.areItemResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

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
    const itemSummaries = response.results;
    for (let i = 0; i < itemSummaries.length; i++) {
      this.enterpriseSourcingService.allEnterpriseSourceSearchSummaries[i] = new EnterpriseSourceSummary(itemSummaries[i]);
    }
    // this.sectionService.allSectionSummaries = this.stringArrayCaseInsensitiveSortPipe.transform(this.sectionService.allSectionSummaries, 'sectionName');
    this.itemSearchWrapperComponent.populateDataList(this.enterpriseSourcingService.allEnterpriseSourceSearchSummaries);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.areItemResultsLoading = false;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public executeSearch(search?: string): void {
    if (search) {
      this.searchInput = search;
    }
    this.searchButtonClicked = true;
    this.resetSearchFilters();
    this.getItemSearchResultsAndAggregations();
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public itemSearchAllDataUpdated(data: any): void {
    this.enterpriseSourcingService.allEnterpriseSourceSearchSummaries = data.length ? data : [];
  }

  public itemSearchDataDisplayUpdated(data: any): void {
    this.enterpriseSourcingService.displayedEnterpriseSourceSearchSummaries = data.length ? data : [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'addToCustomerCatalog':
        this.addToCustomerCatalog();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.addHeaderButton(this.addToCustomerCatalogHeaderButton);
    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.addToCustomerCatalogHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.itemSearchWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.itemSearchWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.enterpriseSourcingService.allEnterpriseSourceSearchSummaries.length; i++) {
      this.enterpriseSourcingService.allEnterpriseSourceSearchSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.itemSearchWrapperComponent.populateDataList(this.enterpriseSourcingService.allEnterpriseSourceSearchSummaries);
  }

  public addToCustomerCatalog() {
    const enterpriseSourcingIds: string[] = this.enterpriseSourcingService.getSelectedEnterpriseSourcingsByIds(this.enterpriseSourcingService.displayedEnterpriseSourceSearchSummaries);
    this.displaySelectedEnterpriseSourcings(enterpriseSourcingIds);
  }

  public displaySelectedEnterpriseSourcings(enterpriseSourcingIds: string[]) {
    if (enterpriseSourcingIds.length > 0) {
      this.enterpriseSourcingService.populateSelectedEnterpriseSourcing(enterpriseSourcingIds).pipe(
        takeUntil(this.destroy$)
      ).subscribe(() => {
        this.stateNavigationService.navigateTo(RouteConstants.ADD_TO_CUSTOMER_CATALOG);
      });
    } else {
      this.notificationService.warningMsg('Please select one or more items');
    }
  }

  public trackActiveSectionSummary(index: number, itemSearchSummary: EnterpriseSourceSummary) {
    return itemSearchSummary.enterpriseProductIdentifier;
  }

  public onItemSummaryClick(id: string): void {
    this.enterpriseSourcingService.getEnterpriseSourcingById(id);
    this.stateNavigationService.navigateTo(RouteConstants.ITEM_SOURCING_DETAILS);
  }
}
