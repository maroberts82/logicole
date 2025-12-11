import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {AssemblageService} from '../../../services/assemblage.service';
import {AssemblageDashboardService} from '../../../services/assemblage-dashboard.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {NotificationService} from '@lc-services/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {Assemblage} from '../../../models/assemblage.model';
import {RouteAssemblageConstants} from '../../../constants/route-assemblage.constants';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {AssemblageFinanceData} from '../../../models/assemblage-finance-data.model';
import {AssemblageFundsService} from '../../../services/assemblage-funds.service';
import {ElementAssemblageConstants} from '../../../constants/element-assemblage.constants';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-missing-fund',
  templateUrl: './missing-fund.component.html'
})
export class MissingFundComponent implements OnInit, OnDestroy {

  public loadingResults: boolean = false;
  public loadingFunding: boolean = false;
  public isEditing: boolean = false;
  public canEdit: boolean = false;

  public selectedFunding: string;

  public fundingOptions: FundingNodeRef[] = [];
  public financeData: AssemblageFinanceData[];

  private selectedFund: FundingNodeRef;

  @ViewChild('assemblageSearchWrapper')
  public assemblageSearchWrapperComponent: LcDataWrapperComponent;
  public assemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageSearchWrapper',
    title: 'Assemblages Missing Fund',
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'stockNumber', label: 'Stock Number', filterable: true, sortable: true, exportable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'type', label: 'Type', filterable: true, sortable: true, exportable: true},
      {name: 'scope', label: 'Owner', filterable: true, sortable: true, exportable: true},
      {name: 'managed', label: 'Managed By', filterable: true, sortable: true, exportable: true},
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblage'
        },
        {
          header: 'Associated Organization',
          fieldName: 'displayAssociatedOrganization'
        },
        {
          header: 'Build Control Number',
          fieldName: 'buildControlNumber'
        },
        {
          header: 'Stock Number',
          fieldName: 'stockNumber'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Type',
          fieldName: 'type'
        },
        {
          header: 'Owner',
          fieldName: 'scope'
        },
        {
          header: 'Managed By',
          fieldName: 'managed'
        }
      ],
      generateHeaders: true,
      fileName: 'assemblages',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  public assemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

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
        displayLabel: 'Instance',
        aggregationIdentifier: 'instance',
        elasticSearchFieldName: 'instance',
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
    }
  ];

  constructor(public assemblageDashboardService: AssemblageDashboardService,
              public assemblageService: AssemblageService,
              public sidePanelService: SidePanelService,
              private assemblageApiService: AssemblageApiService,
              private assemblageFundsService: AssemblageFundsService,
              private notificationService: NotificationService,
              private searchUtilityService: SearchUtilityService,
              private stateNavigationService: StateNavigationService,
              private permissionService: PermissionService) { }

  public ngOnInit(): void {
    this.executeSearch();

    if (this.permissionService.checkElements(ElementAssemblageConstants.ASSEMBLAGE_FUNDS_ASSOCIATION_MANAGEMENT)){
      this.canEdit = true;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public executeSearch(): void {
    this.resetSearchFilters();
    this.getSearchResultsAndAggregations();
  }

  public resetSearchFilters(): void {
    if (this.searchFiltersComponent) {
      this.searchFiltersComponent.reset();
    }
  }

  public getSearchResultsAndAggregations(): void {
    this.loadingResults = true;
    this.assemblageDashboardService.allMissingFundSearchSummaries = [];
    this.assemblageApiService.getAssemblageSearchResultsAndAggregations('', this.buildSearchCriteria(), false, '')
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.loadingResults = false; }))
      .subscribe(response => {
        if (response) {
          this.processSearchResponse(response);
        }
      });
  }

  public searchFacetsUpdated(): void {
    this.getSearchResultsAndAggregations();
  }

  public onAssemblageSummaryClick(assemblage: Assemblage): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
      'assemblage': assemblage,
      'newAssemblage': false
    });
  }

  public setFundValuesOnSelect(i: number, selectedFund: FundingNodeRef): void {
    this.selectedFund = selectedFund;
    this.setFinanceData(i);
  }

  public edit(i: number) {
    this.isEditing = true;
    this.assemblageDashboardService.displayFundSearchSummaries[i].isEditing = true;
    this.selectedFunding = this.assemblageDashboardService.displayFundSearchSummaries[i].expenseCenter.name;
    this.loadFunding(this.assemblageDashboardService.displayFundSearchSummaries[i]);
  }

  public save(i: number, assemblage: Assemblage) {

    assemblage.expenseCenter = this.selectedFund;

    this.assemblageService.updateAssemblage(assemblage, false)
      .pipe(
        finalize(() => {
          this.isEditing = false;
          this.assemblageDashboardService.displayFundSearchSummaries[i].isEditing = false;
          this.selectedFunding = '';
        }),
        takeUntil(this.destroy$))
      .subscribe( () => {
        this.notificationService.successMsg('Fund has been saved.');
        this.getSearchResultsAndAggregations();
      }, () => {
        this.notificationService.errorMsg('Fund could not be saved.');
      });
  }

  public cancel(i: number) {
    this.isEditing = false;
    this.assemblageDashboardService.displayFundSearchSummaries[i].isEditing = false;
    this.selectedFunding = '';
    this.getSearchResultsAndAggregations();
  }

  public goBack() {
    this.stateNavigationService.back();
  }

  public allDataUpdated(data: any): void {
    this.assemblageDashboardService.allMissingFundSearchSummaries = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.assemblageDashboardService.displayFundSearchSummaries = data.length ? data : [];
  }

  public trackActiveSectionSummary(index: number, assemblage: Assemblage) {
    return assemblage.id;
  }

  private processSearchResponse(response) {

    if (response.results) {
      const assemblages = response.results;
      for (let i = 0; i < assemblages.length; i++) {
        assemblages[i].assemblage = this.assemblageService.getAssemblageForDisplay(assemblages[i]);
        assemblages[i].displayAssociatedOrganization = this.assemblageService.getAssociatedOrganizationForDisplay(assemblages[i]);
        this.assemblageDashboardService.allMissingFundSearchSummaries[i] = new Assemblage(assemblages[i]);
      }
      this.assemblageSearchWrapperComponent.populateDataList(this.assemblageDashboardService.allMissingFundSearchSummaries);
    }

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }

    this.loadingResults = false;
  }

  private setFinanceData(i: number) {
    const assemblage = this.assemblageDashboardService.displayFundSearchSummaries[i];
    if (assemblage.scope === 'LOG') {
      for (let j = 0; j < this.financeData.length; j++) {
        if (this.financeData[j].direct.id === this.selectedFund.id) {
          this.assemblageDashboardService.displayFundSearchSummaries[i].financeData = this.financeData[j];
        }
      }
    }
  }

  private loadFunding(assemblage: Assemblage) {
    this.loadingFunding = true;

    this.assemblageApiService.getAssemblageFinanceData(assemblage.customer, assemblage.scope === 'LOG')
      .pipe(
        finalize(() => { this.loadingFunding = false; }),
        takeUntil(this.destroy$))
      .subscribe(financeData => {
        if (financeData) {
          this.populateFundingDropdown(financeData);
        }
      }, () => {
        this.notificationService.errorMsg('An error occurred while retrieving funding information for the selected assemblage.');
      });
  }

  private populateFundingDropdown(financeData: AssemblageFinanceData[]) {
    this.fundingOptions = [];
    for (let i = 0; i < financeData.length; i++) {
      this.fundingOptions.push(financeData[i].direct);
    }
    this.fundingOptions = this.fundingOptions.map(ref => this.assemblageFundsService.mapExpenseCentersDisplayText(ref));
    this.financeData = financeData;
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

      const missingFund: SearchCriterion = {
        propName: 'fundName',
        propValues: ['', null],
        method: 'in'
      };
      searchCriteria.push(missingFund);

    const logOnly: SearchCriterion = {
      propName: 'scope',
      propValues: ['LOG'],
      method: 'eq'
    };
    searchCriteria.push(logOnly);

    return searchCriteria;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  private getLcSearchFilters(): Array<SearchFilter> {

    const searchFilters = [];

    if (this.searchFiltersComponent) {
      const filters = this.searchFiltersComponent.buildFilters();
      filters.forEach(filter => searchFilters.push(filter));
    }

    return searchFilters;
  }
}
