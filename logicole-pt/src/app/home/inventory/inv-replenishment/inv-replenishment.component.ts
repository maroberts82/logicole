import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {InvReplenishmentService} from './services/inv-replenishment.service';


import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {SidePanelService} from '../../../services/side-panel.service';
import {FacetConfigurationAndOptions} from '../../../models/facet-configuration-and-options.model';
import {takeUntil} from 'rxjs/operators';
import {LoginService, NotificationService} from '@lc-services/*';
import {CurrentUserProfile} from '@lc-app-models';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchFilter} from '../../../models/search-filter.model';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchResult} from '../../../models/search-result.model';
import {InvReplenishSearchRec} from '../models/inv-replenish-search-rec.model';
import {InvReplenishView} from '../models/inv-replenish-view';
import {InvItemLocation} from '../models/inv-item-location.model';
import {InvPackageUnit} from '../models/inv-package-unit.model';


@Component({
  selector: 'lc-inv-replenishment',
  templateUrl: './inv-replenishment.component.html',
  styleUrls: ['./inv-replenishment-component.scss']
})
export class InvReplenishmentComponent implements OnInit, OnDestroy {

  public LVL_TYPE_SYSTEM: string = 'SYSTEM';
  public LVL_TYPE_NON_STOCKED: string = 'NON-STOCKED';
  public LVL_TYPE_MANUAL: string = 'MANUAL';
  public LVL_TYPE_STOCKED: string = 'STOCKED';
  public LVL_TYPE_ALL: string = 'ALL';
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public searchButtonClicked: boolean = false;
  public gettingItemRecords: boolean = false;
  public searchPagingSelections: Array<number> = [5, 10, 25, 50, 100];
  public standardPlaceHolder: string = 'Enter search text for Enterprise Product Identifier, Item Description, Customer Item Identifier, or Location';
  public inputSearchString: string = '';
  public selectedLevelingType: string = 'ALL';
  public searchOptionsCollapsed: boolean = false;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Item Id',
        aggregationIdentifier: 'itemId',
        elasticSearchFieldName: 'itemId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Enterprise Product Identifier',
        aggregationIdentifier: 'enterpriseProductIdentifier',
        elasticSearchFieldName: 'enterpriseProductIdentifier',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Description',
        aggregationIdentifier: 'shortItemDescription',
        elasticSearchFieldName: 'shortItemDescription',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Locations',
        aggregationIdentifier: 'locations',
        elasticSearchFieldName: 'locations',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild('replenishSearchWrapper')
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'replenishSearchWrapper',
    title: 'Replenishment Search Results',
    titleIcon: 'fas fa-boxes',
    sortSettings: {
      sortFields: [
        {name: 'itemDescription', label: 'Item Description'},
        {name: 'enterpriseProductIdentifier', label: 'Enterprise Product ID'},
        {name: 'customerItemIdentifier', label: 'Item ID'},
        {name: 'unitPrice', label: 'Price'},
        {name: 'packageUnitDescription', label: 'Package Description'},
        {name: 'inventoryMethod', label: 'Inventory Method'},
        {name: 'locationRef.name', label: 'Location'},
        {name: 'level', label: 'Level'},
        {name: 'replenishmentQuantity', label: 'Quantity'},
        {name: 'replenishmentAmount', label: 'Replenishment Amount'}
      ],
      defaultSortField: 'itemDescription',
      sortDirection: ''
    },
    dataFields: [
      {label: 'Item Description', name: 'itemDescription', sortable: true, filterable: true, exportable: true},
      {label: 'Enterprise Product ID', name: 'enterpriseProductIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Item ID', name: 'customerItemIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Price', name: 'unitPrice', sortable: true, filterable: true, exportable: true},
      {label: 'Package Description', name: 'packageUnitDescription', sortable: true, filterable: true, exportable: true},
      {label: 'Inventory Method', name: 'inventoryMethod', sortable: true, filterable: true, exportable: true},
      {label: 'Location', name: 'locationRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Level', name: 'level', sortable: true, filterable: true, exportable: true},
      {label: 'Quantity', name: 'replenishmentQuantity', sortable: true, filterable: true, exportable: true},
      {label: 'Replenishment Amount', name: 'replenishmentAmount', sortable: true, filterable: true, exportable: true},
    ],
    showRefresh: true,
    exportSettings: {
      columns: [
        {
          header: 'Item Description',
          fieldName: 'itemDescription'
        },
        {
          header: 'Enterprise Product ID',
          fieldName: 'enterpriseProductIdentifier'
        },
        {
          header: 'Item ID',
          fieldName: 'customerItemIdentifier'
        },
        {
          header: 'Price',
          fieldName: 'unitPrice'
        },
        {
          header: 'Package Description',
          fieldName: 'packageUnitDescription'
        },
        {
          header: 'Inventory Method',
          fieldName: 'inventoryMethod'
        },
        {
          header: 'Location',
          fieldName: 'locationRef.name'
        },
        {
          header: 'Level',
          fieldName: 'level'
        },
        {
          header: 'Quantity',
          fieldName: 'replenishmentQuantity'
        },
        {
          header: 'Replenishment Amount',
          fieldName: 'replenishmentAmount'
        },
      ],
      exportButtonTooltipExtension: 'with Quantity greater than 0 ',
      exportAsExcelCsv: true,
      filterRowsWithNullValue: true,
      jsonDotNotationPathToNonNullFieldToFilter: 'replenishmentQuantity'
    },
    headerButtons: [{
      text: 'Replenish',
      actionId: 'addToCart',
      icon: 'fa-plus-circle',
      tooltipSettings: {
        text: 'Click to submit manual replenishment entries. This button is disabled if any quantity value is greater than the corresponding Level value, or if no quantities are entered',
        placement: 'right',
        ariaLabel: 'Click to submit manual replenishment entries. This button is disabled if any quantity value is greater than the corresponding Level value, or if no quantities are entered'
      },
      isDisabled: true,
    }],
    paginationSettings: {
      itemsPerPage: 20
    },
    showExport: true
  };


 constructor(public invReplenishmentService: InvReplenishmentService,
             public sidePanelService: SidePanelService,
             private notificationService: NotificationService,
             private loginService: LoginService,
             public searchUtilityService: SearchUtilityService
   ) { }

  public ngOnInit(): void {
   // clear service 'cached values' for cases of navigating back to this page
    this.clearTotals();
    this.invReplenishmentService.stockedSelection = this.invReplenishmentService.STOCKED;
    const currUser: CurrentUserProfile = this.loginService.getCurrentUser();
    this.wrapperSettings.exportSettings.fileName = currUser.profile.currentNodeRef.name + ' ReplenishmentSearch';

    this.invReplenishmentService.disableAddToCartButton$
      .pipe(
        takeUntil(this.destroy$)
     ).subscribe(disableAddToCartButtonBoolean => {
       this.wrapperSettings.headerButtons[0].isDisabled = disableAddToCartButtonBoolean;
   });
  }

  public executeSearch(searchString?: string): void {
    if (searchString) { this.inputSearchString = searchString; }
    this.invReplenishmentService.clearResultsAfterSearchOrRefreshClicked();
    this.invReplenishmentService.returnedSearchResults = null;
    this.gettingItemRecords = true;
    this.searchButtonClicked = true;

    this.invReplenishmentService.getManualReplenishmentSearchResultsAndAggregations(
      this.inputSearchString, this.getOrgNodeIdFromCurrentUserProfile(),
      this.selectedLevelingType, this.buildSearchCriteria()
    )
      .pipe(takeUntil(this.destroy$))
      .subscribe( (response: SearchResult<InvReplenishSearchRec>) => {
        this.transformSearchResultsAndLoadWrapper(response);
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public searchFacetsUpdated(): void {
    this.executeSearch(this.inputSearchString);
  }

  public setStockedFilter(stockFilterSelection: string) {
    this.invReplenishmentService.stockedSelection = stockFilterSelection;
    if (this.inputSearchString?.length) {
      this.executeSearch(this.inputSearchString);
    }
  }

  public clearSearchInput() {
    this.searchButtonClicked = false;
    this.inputSearchString = '';
    this.selectedLevelingType = 'ALL';
    this.resetSearchFilters();
  }

  public toggleSearchOptsPanel() {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  private transformSearchResultsAndLoadWrapper(searchResult: SearchResult<InvReplenishSearchRec>) { // , ptSideAggs: Array<{ name: string, aggs: Array<any> }>) {
    this.invReplenishmentService.returnedSearchResults = [];
    if (searchResult.aggregations) {
      this.updateSearchFilters(searchResult.aggregations);
    }
    searchResult.results?.forEach(rec => {
      const viewScreenRec: InvReplenishView = this.createViewScreenRec(rec);
      this.invReplenishmentService.returnedSearchResults.push(viewScreenRec);
    });
    this.dataWrapper.populateDataList(this.invReplenishmentService.returnedSearchResults);
    this.gettingItemRecords = false;
  }
    private createViewScreenRec(searchReturnRecord: InvReplenishSearchRec): InvReplenishView {
    const viewScreenRecord: InvReplenishView = new InvReplenishView();
    viewScreenRecord.itemDescription = searchReturnRecord.itemRef.shortItemDescription;
    viewScreenRecord.enterpriseProductIdentifier = searchReturnRecord.itemRef.enterpriseProductIdentifier;
    viewScreenRecord.replenishmentQuantity = null;
    viewScreenRecord.locationRef = searchReturnRecord.locationRef;
    viewScreenRecord.replenishmentAmount = null;
    viewScreenRecord.level = searchReturnRecord.level;
    viewScreenRecord.unitPrice = searchReturnRecord.catalogRef.price;
    viewScreenRecord.inventoryMethod = searchReturnRecord.inventoryMethod;
    viewScreenRecord.barcode = ''; // TODO: this will need to be incorporated once BT side has it
    viewScreenRecord.inventoryRecordId = searchReturnRecord.id;
    viewScreenRecord.inventorySystemRef = searchReturnRecord.inventorySystemRef;
    viewScreenRecord.itemLocationIdentifier = searchReturnRecord.itemLocationIdentifier;
    viewScreenRecord.packaging = this.createPackageUnit(searchReturnRecord);
    viewScreenRecord.packageUnitDescription = searchReturnRecord.catalogRef?.itemPackaging?.packageUnitDescription;
    viewScreenRecord.customerItemIdentifier = searchReturnRecord.catalogRef.catalogItemIdentifier;

    return viewScreenRecord;
  }

  private createPackageUnit(searchReturnRecord: InvReplenishSearchRec): InvPackageUnit {
    return  new InvPackageUnit(searchReturnRecord.catalogRef?.itemPackaging?.packageUnitDescription,
      searchReturnRecord.catalogRef?.itemPackaging?.packageQuantity,
      searchReturnRecord.catalogRef?.itemPackaging?.packageUnit);
  }

  private clearTotals(): void {
    this.invReplenishmentService.clearResultsAfterSearchOrRefreshClicked();
  }

  private resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  // 'data' is slice of the overall results, i.e., #-items-per-page
  public dataDisplayUpdated(data: any): void {
    this.invReplenishmentService.returnedSearchResults = data.length ? data : [];
  }

  public headerButtonClicked(actionId: string): void {
    if (actionId === 'addToCart') {
      this.invReplenishmentService.disableAddToCartButtonSubj.next(true);
      const recsWithQuantitiesAdded = this.invReplenishmentService.returnedSearchResults?.filter(viewRec => !!viewRec.replenishmentQuantity);
      this.invReplenishmentService.createReplenishmentDueOut(recsWithQuantitiesAdded)
        .pipe(takeUntil(this.destroy$))
        .subscribe( (response: Array<InvReplenishView>) => {
          if (null == response) {
            this.notificationService.errorMsg('There was an issue with processing the manual replenishment.  Please try again or contact the system administrator.');
          } else if (response.length === 0 ) {
            this.notificationService.warningMsg('There was an issue with processing the manual replenishment. No replenishment records have been created.  Please ensure you submitted with a replenishment quantity greater than zero. ');
          } else {
            this.notificationService.successMsg('The replenishment request for ' + response.length  + ' item' + (response.length > 1 ? 's' : '') + ' was successfully processed.');
            this.clearTotals();
          }
        });

    }
  }

  private getOrgNodeIdFromCurrentUserProfile() {
    const currUser: CurrentUserProfile = this.loginService.getCurrentUser();
    return currUser.profile.currentNodeRef.id;
  }

  private buildSearchCriteria(): SearchCriterion[] {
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

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public setItemType(type: string): void {
   this.selectedLevelingType = type;
   this.executeSearch(this.inputSearchString);
  }
}
