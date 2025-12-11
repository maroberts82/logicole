import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {AuthoritativeAssemblage} from '../../models/authoritative-assemblage.model';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../models/search-filter.model';
import {AssemblageService} from '../../services/assemblage.service';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {AssociatedOrganization} from '../../models/associated-organization.model';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-authoritative-assemblages',
  templateUrl: './authoritative-assemblages.component.html'
})
export class AuthoritativeAssemblagesComponent implements OnInit, OnDestroy {

  public searchOptionsCollapsed: boolean = false;
  public searchButtonClicked: boolean = false;
  public searchInput: string = '';
  public areResultsLoading: boolean = false;
  public isAllSelected: boolean = false;
  public associatedOrganizationsLookupMap: Map<String, String> = new Map<String, String>();
  public newAuthoritativeAssemblageIndicatorDate: Date;

  @ViewChild('assemblageSearchWrapper')
  public assemblageSearchWrapperComponent: LcDataWrapperComponent;
  public assemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageSearchWrapper',
    title: 'Authoritative Assemblage',
    titleIcon: 'fas fa-syringe',
    dataFields: [
      {name: 'identifier', label: 'Identifier', filterable: true, sortable: true, exportable: true},
      {name: 'increment', label: 'Increment', filterable: true, sortable: true, exportable: true},
      {name: 'subAssemblage', label: 'Sub Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'stockNumber', label: 'Stock Number', filterable: true, sortable: true, exportable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'publishedDate', label: 'Published Date', filterable: true, sortable: true, exportable: true},
      {name: 'updateDate', label: 'Update Date', filterable: true, sortable: true, exportable: true}
    ],

    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Identifier',
          fieldName: 'identifier'
        },
        {
          header: 'Increment',
          fieldName: 'increment'
        },
        {
          header: 'Sub Assemblage',
          fieldName: 'subAssemblage'
        },
        {
          header: 'Associated Organization',
          fieldName: 'displayAssociatedOrganization'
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
          header: 'Published Date',
          fieldName: 'publishedDate'
        },
        {
          header: 'Update Date',
          fieldName: 'updateDate'
        }
      ],
      generateHeaders: true,
      fileName: 'authoritativeAssemblages',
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
        aggregationIdentifier: 'associatedOrganization',
        elasticSearchFieldName: 'associatedOrganization',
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
    }
  ];

  constructor(public assemblageService: AssemblageService,
              private assemblageApiService: AssemblageApiService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              private utilService: UtilService,
              public sidePanelService: SidePanelService,
              private navigationService: StateNavigationService,
              public searchUtilityService: SearchUtilityService) {
  }

  public ngOnInit() {
    this.loadAssociatedOrganizationDescriptions();
    this.getNewAuthoritativeAssemblageIndicatorDays();
  }

  private getNewAuthoritativeAssemblageIndicatorDays() {
    this.assemblageApiService.getNewAuthoritativeAssemblageIndicatorDays()
      .pipe(takeUntil(this.destroy$))
      .subscribe((days: number) => {
      this.newAuthoritativeAssemblageIndicatorDate = new Date();
      this.newAuthoritativeAssemblageIndicatorDate.setDate(this.newAuthoritativeAssemblageIndicatorDate.getDate() - days);
    });
  }

  public loadAssociatedOrganizationDescriptions() {
    this.assemblageLookupApiService.getAssociatedOrganizationRefs()
      .pipe(takeUntil(this.destroy$))
      .subscribe((associatedOrganizations: Array<AssociatedOrganization>) => {
        associatedOrganizations.map(type => {
          this.associatedOrganizationsLookupMap.set(type.code, type.code + ' - ' + type.name);
        });
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public searchFacetsUpdated(): void {
    this.getSearchResultsAndAggregations();
  }

  public executeSearch(search?: string): void {
    this.searchInput = search;
    this.searchButtonClicked = true;
    this.resetSearchFilters();
    this.getSearchResultsAndAggregations();
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public getSearchResultsAndAggregations(): void {
    this.areResultsLoading = true;
    this.assemblageService.allAuthoritativeAssemblageSearchSummaries = [];
    this.assemblageApiService.getSearchResultsAndAggregations(
      this.searchInput,
      this.buildSearchCriteria())
      .pipe(
        finalize(() => {
          this.areResultsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  private processSearchResponse(response) {
    const authoritativeAssemblages = response.results;
    for (let i = 0; i < authoritativeAssemblages.length; i++) {
      authoritativeAssemblages[i].displayAssociatedOrganization = this.associatedOrganizationsLookupMap.get(authoritativeAssemblages[i].associatedOrganization);
      this.assemblageService.allAuthoritativeAssemblageSearchSummaries[i] = new AuthoritativeAssemblage(authoritativeAssemblages[i]);
    }
    this.assemblageSearchWrapperComponent.populateDataList(this.assemblageService.allAuthoritativeAssemblageSearchSummaries);

    if (response.aggregations) {
      this.updateSearchFilters(response.aggregations);
    }
    this.areResultsLoading = false;
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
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

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = '';
    this.resetSearchFilters();
  }

  public assemblageSearchAllDataUpdated(data: any): void {
    this.assemblageService.allAuthoritativeAssemblageSearchSummaries = data.length ? data : [];
  }

  public assemblageSearchDataDisplayUpdated(data: any): void {
    this.assemblageService.displayedAssemblageSearchSummaries = data.length ? data : [];
  }


  public trackActiveSectionSummary(index: number, assemblage: AuthoritativeAssemblage) {
    return assemblage.id;
  }

  public onAssemblageSummaryClick(assemblage: AuthoritativeAssemblage): void {
    this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_DETAILS, {
      'id': null,
      'assemblage': assemblage
    });
  }
}
