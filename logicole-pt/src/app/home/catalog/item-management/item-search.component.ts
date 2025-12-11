import {AfterViewChecked, Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {UtilService} from '../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcHeaderButton,
  LcMessageBoxComponent,
  LcSearchFiltersComponent
} from '@lc-common-components';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {FacetConfigurationAndOptions} from '../../../models/facet-configuration-and-options.model';
import {SidePanelService} from '../../../services/side-panel.service';
import {ItemSummary} from './models/item-summary.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchFilter} from '../../../models/search-filter.model';
import {ItemService} from './services/item.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Item} from '../models/item.model';
import {PermissionService} from '../../../services/permission.service';
import {MessageBoxConfiguration, MessageBoxIcon} from '@lc-app-models';

@Component({
  selector: 'item-search',
  templateUrl: './item-search.component.html',
  styles: []
})
export class ItemSearchComponent implements OnInit, OnDestroy, AfterViewChecked {

  public searchOptionsCollapsed: boolean = false;
  public searchButtonClicked: boolean = false;
  public areItemResultsLoading: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public canShowViewSelectedSection: boolean = false;
  public isAllSelected: boolean = false;
  public selectedScopeType: string;
  public canEditItemDetail: boolean = false;

  public ALL_ITEMS = 'All Items';
  public ENTERPRISE_ITEMS = 'Enterprise Items';
  public scopeTypes: Array<string> = [ this.ENTERPRISE_ITEMS ];

  public createElement: string = ElementConstants.ITEM_CREATE;
  public editItemDetail: string = ElementConstants.ITEM_EDIT;

  @ViewChild('itemSearchWrapper')
  public itemSearchWrapperComponent: LcDataWrapperComponent;
  public itemSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'itemSearchWrapper',
    title: 'Items',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'longItemDescription', label: 'Description', filterable: true, sortable: true, exportable: true },
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturerCatalogNumber', label: 'Manufacturer Catalog Number', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'National Drug Code', filterable: true, sortable: true, exportable: true},
      {name: 'productGroup', label: 'Related Products', filterable: true, sortable: true, exportable: true},
      {name: 'productSubstituteGroup', label: 'Equivalent Products', filterable: true, sortable: true, exportable: true},
      {name: 'preferredProductIndicator', label: 'Preferred', filterable: false, sortable: false, exportable: true },
      {name: 'catalogSource', label: 'Source', filterable: true, sortable: true, exportable: true},
      {name: 'totalCatalogRecords', label: 'Catalog Records', filterable: true, sortable: true, exportable: true},
    ],

    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Enterprise Product Identifier',
          fieldName: 'enterpriseProductIdentifier'
        },
        {
          header: 'Description',
          fieldName: 'longItemDescription'
        },
        {
          header: 'Manufacturer',
          fieldName: 'manufacturer'
        },
        {
          header: 'Manufacturer Catalog Number',
          fieldName: 'manufacturerCatalogNumber'
        },
        {
          header: 'National Drug Code',
          fieldName: 'ndc'
        },
        {
          header: 'Related Products',
          fieldName: 'productGroup'
        },
        {
          header: 'Equivalent Products',
          fieldName: 'productSubstituteGroup'
        },
        {
          header: 'Preferred',
          fieldName: 'preferredProductIndicator'
        },
        {
          header: 'Source',
          fieldName: 'catalogSource'
        },

        {
          header: 'Catalog Records',
          fieldName: 'totalCatalogRecords'
        },
      ],
      generateHeaders: true,
      fileName: 'catalogItems',
      exportAsExcelCsv: true,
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
        displayLabel: 'Manufacturer',
        aggregationIdentifier: 'manufacturer',
        elasticSearchFieldName: 'manufacturer',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Manufacturer Catalog Number',
        aggregationIdentifier: 'manufacturerCatalogNumber',
        elasticSearchFieldName: 'manufacturerCatalogNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  public maxResultsMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    useAnimation: true,
    allowEscapeToClose: true,
    icon: MessageBoxIcon.informationIcon,
  };
  @ViewChild('maxResultsMessageBox', { static: true})
  public maxResultsMessageBox: LcMessageBoxComponent;



  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;


  public maxRecordCount: number = 500;
  public totalRecordCount: number;
  public maxRecordInfoMessage: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              public itemService: ItemService,
              private notificationService: NotificationService,
              private logger: LoggerService,
              private utilService: UtilService,
              public sidePanelService: SidePanelService,
              public searchUtilityService: SearchUtilityService,
              private navigationService: StateNavigationService,
              private permissionService:PermissionService) { }

  public ngOnInit() {
    this.subscribeToRefresh();
    this.canEditItemDetail = this.permissionService.checkElements(this.editItemDetail);
  }
  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngAfterViewChecked() {
    if (this.itemService.isSearchFromNavigation === true) {
      if (!this.utilService.isNullOrEmpty(this.itemService.allItemSearchSummaries)
        && !this.utilService.isNullOrUndefined(this.itemSearchWrapperComponent)) {
        this.itemSearchWrapperComponent.populateDataList(this.itemService.allItemSearchSummaries);
      }

      this.itemService.isSearchFromNavigation = false;
    }
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public searchFacetsUpdated(): void {
    this.getItemSearchResultsAndAggregations();
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.itemService.searchInput = '';
    // this.sectionsWrapperComponent.populateDataList([]);
    this.resetSearchFilters();
  }

  public onScopeTypeChange(scopeType): void {
    // this.scopeType = scopeType;
  }

  public getItemSearchResultsAndAggregations(): void {
    if (this.itemService.searchInput !== '') {
      this.areItemResultsLoading = true;
      this.itemService.allItemSearchSummaries = [];
      this.itemService.getItemSearchResultsAndAggregations(
        this.itemService.searchInput,
        this.buildSearchCriteria())
        .pipe(
          finalize(() => {
            this.areItemResultsLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
            console.log('--response---', response);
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
        this.maxRecordInfoMessage = `${this.totalRecordCount} items found. Only ${this.maxRecordCount} items have been returned. Please refine your search.`;
        this.maxResultsMessageBox.showDialog();
      }
    }
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    // // If status is Active or Inactive, add filter
    // // If status is All, no need for filter
    // if (this.lcStatusFilterComponent.isFilterRequired()) {
    //   const statusFilter = this.lcStatusFilterComponent.buildFilter();
    //   searchCriteria.push(statusFilter);
    // }
    //
    // if (this.selectedExternalValue !== this.externalAllOption) {
    //   searchCriteria.push(this.buildExternalFilter());
    // }
    //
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



    const itemSummaries = response.results;
    for (let i = 0; i < itemSummaries.length; i++) {
      this.itemService.allItemSearchSummaries[i] = new ItemSummary(itemSummaries[i]);
    }
    // this.sectionService.allSectionSummaries = this.stringArrayCaseInsensitiveSortPipe.transform(this.sectionService.allSectionSummaries, 'sectionName');
    this.itemSearchWrapperComponent.populateDataList(this.itemService.allItemSearchSummaries);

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
    this.itemService.searchInput = search;
    if (!this.utilService.isStringNullOrEmpty(this.itemService.searchInput)) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      switch(this.selectedScopeType){
        case this.ENTERPRISE_ITEMS:
        default:
          this.getItemSearchResultsAndAggregations();
          break;
      }
    } else {
      this.notificationService.warningMsg('Please enter a valid search');
    }
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public itemSearchAllDataUpdated(data: any): void {
    this.itemService.allItemSearchSummaries = data.length ? data : [];
  }

  public itemSearchDataDisplayUpdated(data: any): void {
    this.itemService.displayedItemSearchSummaries = data.length ? data : [];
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
        this.goToViewSelectedSections();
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
    if (this.canShowViewSelectedSection) {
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
    for (let i = 0; i < this.itemService.allItemSearchSummaries.length; i++) {
      this.itemService.allItemSearchSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.itemSearchWrapperComponent.populateDataList(this.itemService.allItemSearchSummaries);
  }

  public goToViewSelectedSections() {
  //   this.sectionService.addingNewSectionLikeSelectedSection = false;
  //   this.sectionService.selectedSectionSummaries = [];
  //   for (let i: number = 0; i < this.sectionService.allSectionSummaries.length; i++) {
  //     const sectionSummary: SectionSummary = this.sectionService.allSectionSummaries[i];
  //     if (sectionSummary.selected) {
  //       this.sectionService.selectedSectionSummaries.push(sectionSummary);
  //     }
  //   }
  //   if (this.sectionService.selectedSectionSummaries.length > 0) {
  //     this.sectionService.currentSectionPosition = 0;
  //     this.sectionService.retrieveSection(this.sectionService.selectedSectionSummaries[this.sectionService.currentSectionPosition], true);
  //   } else {
  //     this.notificationService.errorMsg('Please select at least one section.');
  //   }
  }

  public trackActiveSectionSummary(index: number, itemSearchSummary: ItemSummary) {
    return itemSearchSummary.enterpriseProductIdentifier;
  }

  public createNewItem() {
    this.itemService.selectedItem = new Item();
    this.itemService.suggestedSearchItem = new Item();
    this.itemService.suggestedItems = [];
    this.itemService.setNewItemState();
    this.stateNavigationService.navigateTo(RouteConstants.NEW_ITEM_SEARCH_VIEW);
  }

  public onItemSummaryClick(itemSummary: ItemSummary): void {
    this.itemService.selectedItemSummary = itemSummary;
    this.itemService.resetStates();
    this.navigationService.navigateTo(RouteConstants.ITEM_DETAILS);
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.itemService.itemData$,
      this.getItemSearchResultsAndAggregations.bind(this));
  }

}
