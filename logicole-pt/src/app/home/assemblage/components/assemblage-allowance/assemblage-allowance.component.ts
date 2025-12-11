import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {Assemblage} from '../../models/assemblage.model';
import {AssemblageItem} from '../../models/assemblage-item.model';
import {CommingledCode} from '../../models/commingled-code.model';
import {CriticalCode} from '../../models/critical-code.model';
import {DeferredCode} from '../../models/deferred-code.model';
import {AssemblageAllowanceService} from '../../services/assemblage-allowance.service';
import {AssemblageAllowanceApiService} from '../../services/assemblage-allowance-api.service';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../models/search-filter.model';
import {TextValue} from '../../../../models/text-value.model';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {UtilService} from '../../../../services/util.service';
import {DeferredRef} from '../../models/deferred-ref.model';
import {CriticalRef} from '../../models/critical-ref.model';
import {CommingledRef} from '../../models/commingled-ref.model';

@Component({
  selector: 'lc-assemblage-allowance',
  templateUrl: './assemblage-allowance.component.html'
})

export class AssemblageAllowanceComponent implements OnInit, OnDestroy {

  public searchButtonClicked: boolean = false;
  public onAssemblageLoading: boolean = false;
  public notOnAssemblageLoading: boolean = false;
  public isOnAssemblageTabActive: boolean = true;
  public isNotOnAssemblageTabActive: boolean = false;
  public showAssemblages: boolean = false;

  public searchInput: string = '';

  public itemToSearchFor: AssemblageItem;

  public itemsPerPage: number = 5;
  public minQuantityValue: number = 1;
  public maxQuantityValue: number = 9999999999;

  public commingledCode: CommingledCode[];
  public criticalCode: CriticalCode[];
  public deferredCode: DeferredCode[];

  public commingledCodeOptions: TextValue[] = [];
  public criticalCodeOptions: TextValue[] = [];
  public deferredCodeOptions: TextValue[] = [];

  public commingledCodeLookupMap: Map<String, String> = new Map<String, String>();
  public criticalCodeLookupMap: Map<String, String> = new Map<String, String>();
  public deferredCodeLookupMap: Map<String, String> = new Map<String, String>();

  public onAssemblageDirtyRows: number[] = [];
  public notOnAssemblageDirtyRows: number[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('onAssemblageSearchWrapper', {static: false})
  public onAssemblageWrapperComponent: LcDataWrapperComponent;
  public onAssemblageWrapperSettings: LcDataWrapperSettings = {
    id: 'onAssemblageSearchWrapper',
    title: 'Assemblages',
    dataFields: [
      {name: 'assemblageRef.assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageRef.displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageRef.description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageRef.buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'catalogRef.catalogItemIdentifier', label: 'Customer Item Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'minimumQuantityAllowance', label: 'Allowance Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'criticalRef.criticalCode', label: 'Critical Code', filterable: true, sortable: true, exportable: true},
      {name: 'criticalQuantity', label: 'Critical Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'deferredRef.deferredCode', label: 'Deferred Code', filterable: true, sortable: true, exportable: true},
      {name: 'deferredQuantity', label: 'Deferred Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'commingledRef.commingleCode', label: 'Commingled Code', filterable: true, sortable: true, exportable: true},
      {name: 'commingledQuantity', label: 'Commingled Quantity', filterable: true, sortable: true, exportable: true}
    ],
    showRefresh: false,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblageRef.assemblage'
        },
        {
          header: 'Associated Organization',
          fieldName: 'assemblageRef.displayAssociatedOrganization'
        },
        {
          header: 'Description',
          fieldName: 'assemblageRef.description'
        },
        {
          header: 'Build Control Number',
          fieldName: 'assemblageRef.buildControlNumber'
        },
        {
          header: 'Customer Item Identifier',
          fieldName: 'catalogRef.catalogItemIdentifier'
        },
        {
          header: 'Allowance Quantity',
          fieldName: 'minimumQuantityAllowance'
        },
        {
          header: 'Critical Code',
          fieldName: 'criticalRef.criticalCode'
        },
        {
          header: 'Critical Quantity',
          fieldName: 'criticalQuantity'
        },
        {
          header: 'Deferred Code',
          fieldName: 'deferredRef.deferredCode'
        },
        {
          header: 'Deferred Quantity',
          fieldName: 'deferredQuantity'
        },
        {
          header: 'Commingled Code',
          fieldName: 'commingledRef.commingledCode'
        },
        {
          header: 'Commingled Quantity',
          fieldName: 'commingledQuantity'
        }
      ],
      generateHeaders: true,
      fileName: 'allowancesWithItem',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  @ViewChild('notOnAssemblageSearchWrapper', {static: false})
  public notOnAssemblageWrapperComponent: LcDataWrapperComponent;
  public notOnAssemblageWrapperSettings: LcDataWrapperSettings = {
    id: 'notOnAssemblageSearchWrapper',
    title: 'Assemblages',
    dataFields: [
      {name: 'assemblageRef.assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageRef.displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageRef.description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'assemblageRef.buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'catalogRef.catalogItemIdentifier', label: 'Customer Item Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'minimumQuantityAllowance', label: 'Allowance Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'criticalRef.criticalCode', label: 'Critical Code', filterable: true, sortable: true, exportable: true},
      {name: 'criticalQuantity', label: 'Critical Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'deferredRef.deferredCode', label: 'Deferred Code', filterable: true, sortable: true, exportable: true},
      {name: 'deferredQuantity', label: 'Deferred Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'commingledRef.commingleCode', label: 'Commingled Code', filterable: true, sortable: true, exportable: true},
      {name: 'commingledQuantity', label: 'Commingled Quantity', filterable: true, sortable: true, exportable: true}
    ],
    showRefresh: false,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblageRef.assemblage'
        },
        {
          header: 'Associated Organization',
          fieldName: 'assemblageRef.displayAssociatedOrganization'
        },
        {
          header: 'Description',
          fieldName: 'assemblageRef.description'
        },
        {
          header: 'Build Control Number',
          fieldName: 'assemblageRef.buildControlNumber'
        },
        {
          header: 'Customer Item Identifier',
          fieldName: 'catalogRef.catalogItemIdentifier'
        },
        {
          header: 'Allowance Quantity',
          fieldName: 'minimumQuantityAllowance'
        },
        {
          header: 'Critical Code',
          fieldName: 'criticalRef.criticalCode'
        },
        {
          header: 'Critical Quantity',
          fieldName: 'criticalQuantity'
        },
        {
          header: 'Deferred Code',
          fieldName: 'deferredRef.deferredCode'
        },
        {
          header: 'Deferred Quantity',
          fieldName: 'deferredQuantity'
        },
        {
          header: 'Commingled Code',
          fieldName: 'commingledRef.commingledCode'
        },
        {
          header: 'Commingled Quantity',
          fieldName: 'commingledQuantity'
        }
      ],
      generateHeaders: true,
      fileName: 'allowancesWithoutItem',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  public pagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Associated Organization',
        aggregationIdentifier: 'associatedOrganizationCode',
        elasticSearchFieldName: 'associatedOrganizationCode',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Identifier',
        aggregationIdentifier: 'identifier',
        elasticSearchFieldName: 'identifier',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Increment',
        aggregationIdentifier: 'increment',
        elasticSearchFieldName: 'increment',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Sub Assemblage',
        aggregationIdentifier: 'subAssemblage',
        elasticSearchFieldName: 'subAssemblage',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Instance',
        aggregationIdentifier: 'instance',
        elasticSearchFieldName: 'instance',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  constructor(public assemblageAllowanceService: AssemblageAllowanceService,
              public assemblageAllowanceApiService: AssemblageAllowanceApiService,
              public assemblageLookupApiService: AssemblageLookupApiService,
              public sidePanelService: SidePanelService,
              private utilService: UtilService,
              private searchUtilityService: SearchUtilityService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService) { }

  private static getAssemblage(assemblageItem): string {
    return assemblageItem.assemblageRef.identifier.concat(' ').concat(
           assemblageItem.assemblageRef.increment).concat(' ').concat(
           assemblageItem.assemblageRef.instance).concat(' ').concat(
           assemblageItem.assemblageRef.subAssemblage);
  }

  private static getAssociatedOrg(assemblageItem): string {
    return assemblageItem.assemblageRef.associatedOrganizationRef.code.concat(' - ').concat(
           assemblageItem.assemblageRef.associatedOrganizationRef.name);
  }

  private static hasDeferredCode(assemblageItem: AssemblageItem) {
    let hasCode: boolean = true;

    if (assemblageItem == null ||
        assemblageItem.deferredRef === null ||
        assemblageItem.deferredRef.deferredCode === null ||
        assemblageItem.deferredRef.deferredCode.length === 0) {
      hasCode = false;
    }

    return hasCode;
  }

  private static hasDeferredQuantityGreaterThanZero(assemblageItem: AssemblageItem) {
    let hasQty: boolean = true;

    if (assemblageItem.deferredQuantity === null || +assemblageItem.deferredQuantity <= 0) {
      hasQty = false;
    }

    return hasQty;
  }

  private static hasCriticalCode(assemblageItem: AssemblageItem) {
    let hasCode: boolean = true;

    if (assemblageItem.criticalRef === null || assemblageItem.criticalRef.criticalCode === null || assemblageItem.criticalRef.criticalCode.length === 0) {
      hasCode = false;
    }

    return hasCode;
  }

  private static hasCriticalQuantityGreaterThanZero(assemblageItem: AssemblageItem) {
    let hasQty: boolean = true;

    if (assemblageItem.criticalQuantity === null || +assemblageItem.criticalQuantity <= 0) {
      hasQty = false;
    }

    return hasQty;
  }

  private static hasCommingledCode(assemblageItem: AssemblageItem) {
    let hasCode: boolean = true;

    if (assemblageItem.commingledRef === null || assemblageItem.commingledRef.commingledCode === null || assemblageItem.commingledRef.commingledCode.length === 0) {
      hasCode = false;
    }

    return hasCode;
  }

  private static hasCommingledQuantityGreaterThanZero(assemblageItem: AssemblageItem) {
    let hasQty: boolean = true;

    if (assemblageItem.commingledQuantity === null || +assemblageItem.commingledQuantity <= 0) {
      hasQty = false;
    }

    return hasQty;
  }

  public ngOnInit() {
    this.loadCommingledCodes();
    this.loadCriticalCodes();
    this.loadDeferredCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public searchFacetsUpdated(): void {
    this.getSearchResultsAndAggregations();
  }

  public getItems(search?: string): void {

    this.clearSearchInput();

    if (!search) {
      this.notificationService.warningMsg('Please enter search criteria');
      return;
    }

    if (search.length < 3) {
      this.notificationService.warningMsg('Please enter 3 or more characters');
      return;
    }

    this.searchInput = search;
    this.searchButtonClicked = true;
  }

  public getAssemblages(itemToSearchFor?: AssemblageItem): void {

    this.isOnAssemblageTabActive = true;
    this.isNotOnAssemblageTabActive = false;

    this.searchFiltersComponent.reset();

    this.onAssemblageDirtyRows = [];
    this.notOnAssemblageDirtyRows = [];

    this.assemblageAllowanceService.allSearchSummariesOnAssemblage = [];
    this.assemblageAllowanceService.displaySearchSummariesOnAssemblage = [];

    this.assemblageAllowanceService.allSearchSummariesNotOnAssemblage = [];
    this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage = [];

    this.showAssemblages = true;
    this.itemToSearchFor = itemToSearchFor;
    this.getSearchResultsAndAggregations();
  }

  public getSearchResultsAndAggregations(): void {

    if (this.isOnAssemblageTabActive) {
      this.getOnAssemblageSearchResultsAndAggregations();
    } else if (this.isNotOnAssemblageTabActive) {
      this.getNotOnAssemblageSearchResultsAndAggregations();
    }
  }

  private getOnAssemblageSearchResultsAndAggregations(): void {

    this.onAssemblageLoading = true;
    this.assemblageAllowanceService.allSearchSummariesOnAssemblage = [];
    this.assemblageAllowanceApiService.getAssemblagesWithItem(
        this.itemToSearchFor.catalogRef.catalogItemIdentifier,
        this.buildOnAssemblageSearchCriteria())
        .pipe(
            takeUntil(this.destroy$),
            finalize(() => { this.onAssemblageLoading = false; }))
        .subscribe(response => { this.processOnAssemblageSearchResponse(response); });
  }

  private getNotOnAssemblageSearchResultsAndAggregations(): void {

    this.notOnAssemblageLoading = true;
    this.assemblageAllowanceService.allSearchSummariesOnAssemblage = [];
    this.assemblageAllowanceApiService.getAssemblagesWithItem(
        this.itemToSearchFor.catalogRef.catalogItemIdentifier,
        this.buildOnAssemblageSearchCriteria())
        .pipe(
            takeUntil(this.destroy$),
            finalize(() => {
              this.assemblageAllowanceService.allSearchSummariesNotOnAssemblage = [];
              this.assemblageAllowanceApiService.getAssemblagesWithoutItem(
                  this.itemToSearchFor.catalogRef.catalogItemIdentifier,
                  this.buildNotOnAssemblageSearchCriteria())
                  .pipe(
                      takeUntil(this.destroy$),
                      finalize(() => { this.notOnAssemblageLoading = false; }))
                  .subscribe(response => { this.processNotOnAssemblageSearchResponse(response); });
            }))
        .subscribe(response => { this.processOnAssemblageSearchResponse(response); });
  }

  private processOnAssemblageSearchResponse(response) {

    const assemblageItems = response.results;

    for (let i = 0; i < assemblageItems.length; i++) {

      assemblageItems[i].assemblageRef.displayAssociatedOrganization = AssemblageAllowanceComponent.getAssociatedOrg(assemblageItems[i]);
      assemblageItems[i].assemblageRef.assemblage = AssemblageAllowanceComponent.getAssemblage(assemblageItems[i]);

      this.assemblageAllowanceService.allSearchSummariesOnAssemblage[i] = new AssemblageItem(assemblageItems[i]);
    }

    this.onAssemblageWrapperComponent.populateDataList(this.assemblageAllowanceService.allSearchSummariesOnAssemblage);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }

    this.onAssemblageLoading = false;
  }

  private processNotOnAssemblageSearchResponse(response) {

    const assemblageItems = response.results;

    for (let i = 0; i < assemblageItems.length; i++) {

      assemblageItems[i].id = null;
      assemblageItems[i].itemRef = this.itemToSearchFor.itemRef;
      assemblageItems[i].catalogRef = this.itemToSearchFor.catalogRef;
      assemblageItems[i].commodityCodeRef = this.itemToSearchFor.commodityCodeRef;
      assemblageItems[i].authoritativeAssemblageProductRef = this.itemToSearchFor.authoritativeAssemblageProductRef;
      assemblageItems[i].assemblageRef.displayAssociatedOrganization = AssemblageAllowanceComponent.getAssociatedOrg(assemblageItems[i]);
      assemblageItems[i].assemblageRef.assemblage = AssemblageAllowanceComponent.getAssemblage(assemblageItems[i]);
      assemblageItems[i].deferredRef = new DeferredRef();
      assemblageItems[i].criticalRef = new CriticalRef();
      assemblageItems[i].commingledRef = new CommingledRef();
      assemblageItems[i].isDeferred = false;
      assemblageItems[i].isCritical = false;
      assemblageItems[i].isCommingled = false;

      this.assemblageAllowanceService.allSearchSummariesNotOnAssemblage[i] = new AssemblageItem(assemblageItems[i]);
    }

    this.notOnAssemblageWrapperComponent.populateDataList(this.assemblageAllowanceService.allSearchSummariesNotOnAssemblage);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }

    this.notOnAssemblageLoading = false;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  private buildOnAssemblageSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];
    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));
    searchCriteria.push({ propName: 'minimumQuantityAllowance', propValues: [0], method: 'gt' });
    return searchCriteria;
  }

  private buildNotOnAssemblageSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];
    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    const excludedAssemblages = [];
    for (let i = 0; i < this.assemblageAllowanceService.allSearchSummariesOnAssemblage.length; i++) {
      excludedAssemblages.push(this.assemblageAllowanceService.allSearchSummariesOnAssemblage[i].assemblageRef.id);
    }
    if (excludedAssemblages.length > 0) {
      searchCriteria.push({ propName: '_id', propValues: excludedAssemblages, method: 'nin' });
    }

    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];
    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));
    return searchFilters;
  }

  public clearSearchInput(): void {

    this.searchButtonClicked = false;
    this.isOnAssemblageTabActive = true;
    this.isNotOnAssemblageTabActive = false;
    this.showAssemblages = false;
    this.searchInput = '';
    this.itemToSearchFor = new AssemblageItem();

    this.searchFiltersComponent.reset();

    this.onAssemblageDirtyRows = [];
    this.notOnAssemblageDirtyRows = [];

    this.assemblageAllowanceService.allSearchSummariesOnAssemblage = [];
    this.assemblageAllowanceService.displaySearchSummariesOnAssemblage = [];

    this.assemblageAllowanceService.allSearchSummariesNotOnAssemblage = [];
    this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage = [];
  }

  public allDataUpdatedOnAssemblage(data: any): void {
    this.assemblageAllowanceService.allSearchSummariesOnAssemblage = data.length ? data : [];
  }

  public dataDisplayUpdatedOnAssemblage(data: any): void {
    this.assemblageAllowanceService.displaySearchSummariesOnAssemblage = data.length ? data : [];
  }

  public allDataUpdatedNotOnAssemblage(data: any): void {
    this.assemblageAllowanceService.allSearchSummariesNotOnAssemblage = data.length ? data : [];
  }

  public dataDisplayUpdatedNotOnAssemblage(data: any): void {
    this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage = data.length ? data : [];
  }

  public updatePreviousAllowanceQuantity(row: number, event) {
    this.assemblageAllowanceService.displaySearchSummariesOnAssemblage[row].previousQuantityAllowance = event;
  }

  public setDeferredIndicator(row: number, onAssemblage: boolean) {
    if (onAssemblage) {
      this.assemblageAllowanceService.displaySearchSummariesOnAssemblage[row].isDeferred =
        AssemblageAllowanceComponent.hasDeferredCode(this.assemblageAllowanceService.displaySearchSummariesOnAssemblage[row]);
    } else {
      this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage[row].isDeferred =
        AssemblageAllowanceComponent.hasDeferredCode(this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage[row]);
    }
  }

  public setCriticalIndicator(row: number, onAssemblage: boolean) {
    if (onAssemblage) {
      this.assemblageAllowanceService.displaySearchSummariesOnAssemblage[row].isCritical =
        AssemblageAllowanceComponent.hasCriticalCode(this.assemblageAllowanceService.displaySearchSummariesOnAssemblage[row]);
    } else {
      this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage[row].isCritical =
        AssemblageAllowanceComponent.hasCriticalCode(this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage[row]);
    }
  }

  public setCommingledIndicator(row: number, onAssemblage: boolean) {
    if (onAssemblage) {
      this.assemblageAllowanceService.displaySearchSummariesOnAssemblage[row].isCommingled =
        AssemblageAllowanceComponent.hasCommingledCode(this.assemblageAllowanceService.displaySearchSummariesOnAssemblage[row]);
    } else {
      this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage[row].isCommingled =
        AssemblageAllowanceComponent.hasCommingledCode(this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage[row]);
    }
  }

  public onAssemblageSetDirtyRow(row: number) {
    if (!this.onAssemblageDirtyRows.includes(row)) {
      this.onAssemblageDirtyRows.push(row);
    }
  }

  public notOnAssemblageSetDirtyRow(row: number) {
    if (!this.notOnAssemblageDirtyRows.includes(row)) {
      this.notOnAssemblageDirtyRows.push(row);
    }
  }

  public applyChanges(): void {

    if (this.isOnAssemblageTabActive) {
      this.applyOnAssemblageChanges();
    } else if (this.isNotOnAssemblageTabActive) {
      this.applyNotOnAssemblageChanges();
    }
  }

  private applyOnAssemblageChanges(): void {

    const itemsToUpdate = [];
    for (const dirtyRow of this.onAssemblageDirtyRows) {
      itemsToUpdate.push(this.assemblageAllowanceService.displaySearchSummariesOnAssemblage[dirtyRow]);
    }

    if (this.isValid(itemsToUpdate)) {
      this.assemblageAllowanceApiService.updateAssemblageItems(itemsToUpdate)
          .pipe(
              takeUntil(this.destroy$),
              finalize(() => { this.getSearchResultsAndAggregations(); }))
          .subscribe(
              () => {
                this.notificationService.successMsg('Update Successful');
                this.onAssemblageDirtyRows = [];
              },
              () => { this.notificationService.errorMsg('Update Not Successful'); }
          );
    }
  }

  private applyNotOnAssemblageChanges(): void {

    const itemsToUpdate = [];
    for (const dirtyRow of this.notOnAssemblageDirtyRows) {
      itemsToUpdate.push(this.assemblageAllowanceService.displaySearchSummariesNotOnAssemblage[dirtyRow]);
    }

    if (this.isValid(itemsToUpdate)) {
      this.assemblageAllowanceApiService.addAssemblageItems(itemsToUpdate)
          .pipe(
              takeUntil(this.destroy$),
              finalize(() => { this.getSearchResultsAndAggregations(); }))
          .subscribe(
              () => {
                this.notificationService.successMsg('Update Successful');
                this.notOnAssemblageDirtyRows = [];
              },
              () => { this.notificationService.errorMsg('Update Not Successful'); }
          );
    }
  }

  private isValid(assemblageItems: AssemblageItem[]) {
    let valid: boolean = true;

    for (const assemblageItem of assemblageItems) {
      if (+assemblageItem.commingledQuantity > +assemblageItem.minimumQuantityAllowance) {
        this.notificationService.errorMsg('Commingled Quantity cannot be greater than Allow Quantity for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
      if (+assemblageItem.criticalQuantity > +assemblageItem.minimumQuantityAllowance) {
        this.notificationService.errorMsg('Critical Quantity cannot be greater than Allow Quantity for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
      if (+assemblageItem.deferredQuantity > +assemblageItem.minimumQuantityAllowance) {
        this.notificationService.errorMsg('Deferred Quantity cannot be greater than Allow Quantity for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
      if ((+assemblageItem.deferredQuantity + +assemblageItem.criticalQuantity) > +assemblageItem.minimumQuantityAllowance) {
        this.notificationService.errorMsg('Sum of Deferred Quantity and Critical Quantity cannot be greater than Allow Quantity for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
      if (AssemblageAllowanceComponent.hasDeferredCode(assemblageItem) && !AssemblageAllowanceComponent.hasDeferredQuantityGreaterThanZero(assemblageItem)) {
        this.notificationService.errorMsg(' Deferred Quantity must be greater than zero if a Deferred Code is selected for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
      if (AssemblageAllowanceComponent.hasCriticalCode(assemblageItem) && !AssemblageAllowanceComponent.hasCriticalQuantityGreaterThanZero(assemblageItem)) {
        this.notificationService.errorMsg(' Critical Quantity must be greater than zero if a Critical Code is selected for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
      if (AssemblageAllowanceComponent.hasCommingledCode(assemblageItem) && !AssemblageAllowanceComponent.hasCommingledQuantityGreaterThanZero(assemblageItem)) {
        this.notificationService.errorMsg(' Commingled Quantity must be greater than zero if a Commingled Code is selected for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
      if (!AssemblageAllowanceComponent.hasDeferredCode(assemblageItem) && AssemblageAllowanceComponent.hasDeferredQuantityGreaterThanZero(assemblageItem)) {
        this.notificationService.errorMsg(' Deferred Code is required if a Deferred Quantity is greater than zero for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
      if (!AssemblageAllowanceComponent.hasCriticalCode(assemblageItem) && AssemblageAllowanceComponent.hasCriticalQuantityGreaterThanZero(assemblageItem)) {
        this.notificationService.errorMsg(' Critical Code is required if a Critical Quantity is greater than zero for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
      if (!AssemblageAllowanceComponent.hasCommingledCode(assemblageItem) && AssemblageAllowanceComponent.hasCommingledQuantityGreaterThanZero(assemblageItem)) {
        this.notificationService.errorMsg(' Commingled Code is required if a Commingled Quantity is greater than zero for Assemblage ' + assemblageItem.assemblageRef.assemblage);
        valid = false;
      }
    }

    return valid;
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public loadCommingledCodes() {
    this.assemblageLookupApiService.getCommingledCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((commingledCode: Array<CommingledCode>) => {
        if (commingledCode) {
          this.commingledCode = this.utilService.sortByName(commingledCode, 'code');
          this.commingledCodeOptions = this.commingledCode.map(cc => {
            this.commingledCodeLookupMap.set(cc.code, cc.description);
            return {
              text: cc.code + ' - ' + cc.description,
              value: cc.code
            };
          });
        }
      });
  }

  public loadCriticalCodes() {
    this.assemblageLookupApiService.getCriticalCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((criticalCode: Array<CriticalCode>) => {
        if (criticalCode) {
          this.criticalCode = this.utilService.sortByName(criticalCode, 'code');
          this.criticalCodeOptions = this.criticalCode.map(cc => {
            this.criticalCodeLookupMap.set(cc.code, cc.description);
            return {
              text: cc.code + ' - ' + cc.description,
              value: cc.code
            };
          });
        }
      });
  }

  public loadDeferredCodes() {
    this.assemblageLookupApiService.getDeferredCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((deferredCode: Array<DeferredCode>) => {
        if (deferredCode) {
          this.deferredCode = this.utilService.sortByName(deferredCode, 'code');
          this.deferredCodeOptions = this.deferredCode.map(dc => {
            this.deferredCodeLookupMap.set(dc.code, dc.description);
            return {
              text: dc.code + ' - ' + dc.description,
              value: dc.code
            };
          });
        }
      });
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public switchTab(tab: string) {

    if (tab === 'OnAssemblage') {
      this.setOnAssemblageTabActive();
    } else if (tab === 'NotOnAssemblage') {
      this.setNotOnAssemblageTabActive();
    }
  }

  private setOnAssemblageTabActive() {
    this.isOnAssemblageTabActive = true;
    this.isNotOnAssemblageTabActive = false;

    this.searchFiltersComponent.reset();
    this.getSearchResultsAndAggregations();
  }

  private setNotOnAssemblageTabActive() {
    this.isOnAssemblageTabActive = false;
    this.isNotOnAssemblageTabActive = true;

    this.searchFiltersComponent.reset();
    this.getSearchResultsAndAggregations();
  }
}
