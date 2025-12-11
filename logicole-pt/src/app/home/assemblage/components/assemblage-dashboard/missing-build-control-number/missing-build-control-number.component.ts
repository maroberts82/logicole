import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {AssemblageService} from '../../../services/assemblage.service';
import {Assemblage} from '../../../models/assemblage.model';
import {RouteAssemblageConstants} from '../../../constants/route-assemblage.constants';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {AssemblageDashboardService} from '../../../services/assemblage-dashboard.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-missing-build-control-number',
  templateUrl: './missing-build-control-number.component.html'
})
export class MissingBuildControlNumberComponent implements OnInit, OnDestroy {

  public areResultsLoading: boolean = false;

  public dirtyRows: number[] = [];

  @ViewChild('assemblageSearchWrapper')
  public assemblageSearchWrapperComponent: LcDataWrapperComponent;
  public assemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageSearchWrapper',
    title: 'Assemblages Missing Build Control Number',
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

  constructor(public assemblageService: AssemblageService,
              public assemblageDashboardService: AssemblageDashboardService,
              public sidePanelService: SidePanelService,
              private assemblageApiService: AssemblageApiService,
              private stateNavigationService: StateNavigationService,
              private searchUtilityService: SearchUtilityService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit(): void {
    this.executeSearch();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public searchFacetsUpdated(): void {
    this.getSearchResultsAndAggregations();
  }

  public executeSearch(): void {
    this.resetDirtyRows();
    this.resetSearchFilters();
    this.getSearchResultsAndAggregations();
  }

  public resetSearchFilters(): void {
    if (this.searchFiltersComponent) {
      this.searchFiltersComponent.reset();
    }
  }

  public getSearchResultsAndAggregations(): void {
    this.areResultsLoading = true;
    this.assemblageDashboardService.allMissingBuildControlNumberSearchSummaries = [];
    this.assemblageApiService.getAssemblageSearchResultsAndAggregations('', this.buildSearchCriteria(), false, '')
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.areResultsLoading = false; }))
      .subscribe(response => {
        if (response) {
          this.processSearchResponse(response);
        }
      });
  }

  public onAssemblageSummaryClick(assemblage: Assemblage): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
      'assemblage': assemblage,
      'newAssemblage': false
    });
  }

  public allDataUpdated(data: any): void {
    this.assemblageDashboardService.allMissingBuildControlNumberSearchSummaries = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.assemblageDashboardService.displayMissingBuildControlNumberSearchSummaries = data.length ? data : [];
  }

  public goBack() {
    this.stateNavigationService.back();
  }

  public setDirtyRow(row: number) {
    if (!this.dirtyRows.includes(row)) {
      this.dirtyRows.push(row);
    }
  }

  public applyChanges() {

    const assemblagesToUpdate: Assemblage[] = [];
    for (const dirtyRow of this.dirtyRows) {
      assemblagesToUpdate.push(this.assemblageDashboardService.displayMissingBuildControlNumberSearchSummaries[dirtyRow]);
    }

    if (this.isValid(assemblagesToUpdate)) {
      this.assemblageApiService.updateAssemblages(assemblagesToUpdate)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => { this.getSearchResultsAndAggregations(); }))
        .subscribe(
          () => {
            this.notificationService.successMsg('Update Successful');
            this.dirtyRows = [];
          },
          () => { this.notificationService.errorMsg('Update Not Successful'); }
        );
    }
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
        this.assemblageDashboardService.allMissingBuildControlNumberSearchSummaries[i] = new Assemblage(assemblages[i]);
      }
      this.assemblageSearchWrapperComponent.populateDataList(this.assemblageDashboardService.allMissingBuildControlNumberSearchSummaries);
    }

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

    const missingBcn: SearchCriterion = {
      propName: 'buildControlNumber',
      propValues: [''],
      method: 'in'
    };
    searchCriteria.push(missingBcn);

    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {

    const searchFilters = [];

    if (this.searchFiltersComponent) {
      const filters = this.searchFiltersComponent.buildFilters();
      filters.forEach(filter => searchFilters.push(filter));
    }

    return searchFilters;
  }

  private resetDirtyRows() {
    this.dirtyRows = [];
  }

  private isValid(assemblagesToUpdate: Assemblage[]): boolean {

    let validValue = true;

    for (const assemblage of assemblagesToUpdate) {
      if (!this.utilService.isAlphaNumeric(assemblage.buildControlNumber)) {
        this.notificationService.errorMsg('Correct error(s) before applying changes');
        validValue = false;
        break;
      }
    }

    return validValue;
  }
}
