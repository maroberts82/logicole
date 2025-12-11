import {Component, OnInit, ViewChild} from '@angular/core';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {SidePanelService} from '../../../../services/side-panel.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../models/search-filter.model';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {Assemblage} from '../../models/assemblage.model';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {AssemblageFinanceData} from '../../models/assemblage-finance-data.model';
import {FundingNodeRef} from '../../../finance/models/funding-node-ref.model';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {AssemblageFundsService} from '../../services/assemblage-funds.service';

@Component({
  selector: 'lc-assemblage-funds-association-management',
  templateUrl: './assemblage-funds-association-management.component.html'

})
export class AssemblageFundsAssociationManagementComponent implements OnInit {

  public loadingResults: boolean = false;
  public loadingFunding: boolean = false;
  public originalFundingFlag: boolean = false;

  public selectedFunding: string;

  public fundingOptions: FundingNodeRef[] = [];
  public financeData: AssemblageFinanceData[];

  private originalFunding: FundingNodeRef;
  private selectedFund: FundingNodeRef;

  @ViewChild('assemblageSearchWrapper')
  public assemblageSearchWrapperComponent: LcDataWrapperComponent;
  public assemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageSearchWrapper',
    title: 'Funds Association',
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'customer', label: 'Customer', filterable: true, sortable: true, exportable: true},
      {name: 'expenseCenter.name', label: 'Funding', filterable: true, sortable: true, exportable: true},
      {name: 'financeData.fiscalYear', label: 'Fiscal Year', filterable: true, sortable: true, exportable: true},
      {name: 'financeData.fundNumber', label: 'Fund Number', filterable: true, sortable: true, exportable: true},
      {name: 'financeData.fundType', label: 'Funding Type', filterable: true, sortable: true, exportable: true},
      {name: 'buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'stockNumber', label: 'Stock Number', filterable: true, sortable: true, exportable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'type', label: 'Type', filterable: true, sortable: true, exportable: true},
      {name: 'scope', label: 'Owner', filterable: true, sortable: true, exportable: true},
      {name: 'managed', label: 'Managed By', filterable: true, sortable: true, exportable: true},
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblage'
        },
        {
          header: 'Customer',
          fieldName: 'customer'
        },
        {
          header: 'Funding',
          fieldName: 'expenseCenter.name'
        },
        {
          header: 'Fiscal Year',
          fieldName: 'financeData.fiscalYear'
        },
        {
          header: 'Fund Number',
          fieldName: 'financeData.fundNumber'
        },
        {
          header: 'Funding Type',
          fieldName: 'financeData.fundType'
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
      fileName: 'assemblageFundAssociation',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public assemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public sidePanelService: SidePanelService,
              public assemblageService: AssemblageService,
              private assemblageApiService: AssemblageApiService,
              private searchUtilityService: SearchUtilityService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService,
              private assemblageFundsService: AssemblageFundsService) {
  }

  public searchFacets: Array<FacetConfigurationAndOptions> = [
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
    },
    {
      config: {
        displayLabel: 'Customer',
        aggregationIdentifier: 'customer',
        elasticSearchFieldName: 'customer',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Funding',
        aggregationIdentifier: 'funding',
        elasticSearchFieldName: 'funding',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Fiscal Year',
        aggregationIdentifier: 'fiscalYear',
        elasticSearchFieldName: 'fiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Fund Number',
        aggregationIdentifier: 'fundNumber',
        elasticSearchFieldName: 'fundNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Funding Type',
        aggregationIdentifier: 'fundType',
        elasticSearchFieldName: 'fundType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Build Control Number',
        aggregationIdentifier: 'buildControlNumber',
        elasticSearchFieldName: 'buildControlNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Stock Number',
        aggregationIdentifier: 'stockNumber',
        elasticSearchFieldName: 'stockNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Description',
        aggregationIdentifier: 'description',
        elasticSearchFieldName: 'description',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Type',
        aggregationIdentifier: 'type',
        elasticSearchFieldName: 'type',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Owner',
        aggregationIdentifier: 'owner',
        elasticSearchFieldName: 'owner',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Managed By',
        aggregationIdentifier: 'managed',
        elasticSearchFieldName: 'managed',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  public ngOnInit(): void {
    this.getAssemblageSearchResultsAndAggregations();
  }

  public edit(i: number) {
    this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].isEditing = true;
    this.originalFundingFlag = this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].hasFunding;
    this.originalFunding = this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].expenseCenter;
    this.selectedFunding = this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].expenseCenter.name;
    this.loadFunding(this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i]);
  }

  public save(i: number, assemblage: Assemblage) {

    if (assemblage.hasFunding) {
      assemblage.expenseCenter = this.selectedFund;
    }

    if (assemblage.hasFunding && !this.assemblageFundsService.hasFunding(assemblage)) {
      this.notificationService.errorMsg('Funding is required when the Fund Associated checkbox is selected.');
    } else {
      this.assemblageService.updateAssemblage(assemblage, false)
        .pipe(
          finalize(() => {
            this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].isEditing = false;
            this.clearValues();
          }),
          takeUntil(this.destroy$))
        .subscribe( () => {
          this.notificationService.successMsg('Fund Association has been updated.');
        }, () => {
          this.notificationService.errorMsg('Fund Association could not be updated.');
        });
    }
  }

  public setFundValuesOnSelect(i: number, selectedFund: FundingNodeRef): void {
    this.selectedFund = selectedFund;
    this.setFinanceData(i);
  }

  public cancel(i: number) {
    this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].expenseCenter = this.originalFunding;
    this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].hasFunding = this.originalFundingFlag;
    this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].isEditing = false;
    this.clearValues();
    this.getAssemblageSearchResultsAndAggregations();
  }

  public view(assemblage: Assemblage) {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_FUND_VIEW,{'assemblage': assemblage,});
  }

  private clearValues() {
    this.selectedFunding = '';
    this.originalFunding = null;
    this.originalFundingFlag = null;
  }

  public clickFundCheckbox(assemblage) {
    if (!assemblage.hasFunding) {
      this.selectedFunding = '';
      this.selectedFund = new FundingNodeRef();
      assemblage.expenseCenter = new FundingNodeRef();
      assemblage.financeData = new AssemblageFinanceData();
    }
  }

  public loadFunding(assemblage: Assemblage) {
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

  public searchFacetsUpdated(): void {
    this.getAssemblageSearchResultsAndAggregations();
  }

  public assemblageSearchAllDataUpdated(data: any): void {
    this.assemblageService.allAssemblageFundAssociationSearchSummaries = data.length ? data : [];
  }

  public assemblageSearchDataDisplayUpdated(data: any): void {
    this.assemblageService.displayAssemblageFundAssociationSearchSummaries = data.length ? data : [];
  }

  public trackActiveSectionSummary(index: number, assemblage: Assemblage) {
    return assemblage.id;
  }

  private getAssemblageSearchResultsAndAggregations(): void {
    this.loadingResults = true;

    this.assemblageService.allAssemblageFundAssociationSearchSummaries = [];
    this.assemblageService.displayAssemblageFundAssociationSearchSummaries = [];

    this.assemblageApiService.getAssemblageFundSearchResultsAndAggregations(this.buildSearchCriteria())
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.loadingResults = false; }))
      .subscribe(response => {
        if(this.assemblageSearchWrapperComponent) {
          this.processSearchResponse(response);
        }
      });
  }

  private processSearchResponse(response) {
    let assemblage;
    const assemblages = response.results;

    for (let i = 0; i < assemblages.length; i++) {
      assemblage = new Assemblage(assemblages[i]);
      assemblage.assemblage = this.assemblageService.getAssemblageForDisplay(assemblages[i]);
      assemblage.displayAssociatedOrganization = this.assemblageService.getAssociatedOrganizationForDisplay(assemblages[i]);
      assemblage.hasFunding = this.assemblageFundsService.hasFunding(assemblages[i]);
      assemblage.isEditing = false;
      this.assemblageService.allAssemblageFundAssociationSearchSummaries[i] = assemblage;
    }

    this.assemblageSearchWrapperComponent.populateDataList(this.assemblageService.allAssemblageFundAssociationSearchSummaries);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }

    this.loadingResults = false;
  }

  private populateFundingDropdown(financeData: AssemblageFinanceData[]) {
    this.fundingOptions = [];
    for (let i = 0; i < financeData.length; i++) {
      this.fundingOptions.push(financeData[i].direct);
    }
    this.fundingOptions = this.fundingOptions.map(ref => this.assemblageFundsService.mapExpenseCentersDisplayText(ref));
    this.financeData = financeData;
  }

  private setFinanceData(i: number) {
    const assemblage = this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i];
    if (assemblage.hasFunding && assemblage.scope === 'LOG') {
      for (let j = 0; j < this.financeData.length; j++) {
        if (this.financeData[j].direct.id === this.selectedFund.id) {
          this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].financeData = this.financeData[j];
        }
      }
    } else {
      this.assemblageService.displayAssemblageFundAssociationSearchSummaries[i].financeData = new AssemblageFinanceData();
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

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }
}
