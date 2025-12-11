import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {
  LcDataWrapperComponent,
  LcDataWrapperSettings,
  LcSearchFiltersComponent,
  LcStatusFilterComponent
} from '@lc-common-components';
import {ElementConsultantConstants} from '../constants/element-consultant.constants';
import {Consultant} from '../models/consultant.model';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {UtilService} from '../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {ConsultantService} from '../services/consultant.service';
import {LoggerService} from '@lc-logger-service';
import {SearchInput} from '../../../../models/search-input.model';
import {ConsultantApiService} from '../services/consultant-api.service';
import {NotificationService} from '@lc-services/*';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../models/search-filter.model';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {ConsultantPaginationService} from '../services/consultant-pagination.service';
import {SearchLength} from '../../../real-property/constants/search-length.constants';
import {SearchResult} from '../../../../models/search-result.model';
import {RouteConsultantConstants} from '../constants/route-consultant.constants';

@Component({
  selector: 'lc-consultant-management',
  templateUrl: './consultant-management.component.html'
})
export class ConsultantManagementComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isSearchLoading: boolean = false;
  public canCreateConsultant: boolean = false;
  public searchButtonClicked: boolean = false;
  public searchOptionsCollapsed: boolean = false;

  public createElement: string = ElementConsultantConstants.CONSULTANT_CREATE;
  public maxRecordInfoMessage: string = '';
  public searchInput: string = '';

  public allConsultantsList: Array<Consultant> = [];
  public filteredConsultantsList: Array<Consultant> = [];
  public displayConsultantsList: Array<Consultant> = [];
  public consultantSearchResultsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Modality',
        aggregationIdentifier: 'modality',
        elasticSearchFieldName: 'modality',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild('consultantSearchResultsWrapper', {static: true})
  public consultantSearchResultsWrapperComponent: LcDataWrapperComponent;
  public consultantSearchResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'consultantSearchResultsWrapper',
    title: 'Consultants',
    titleIcon: 'fas fa-users',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 25},
    dataFields: [
      {label: 'Name', name: 'fullName', sortable: true, filterable: true, exportable: true},
      {label: 'Phone', name: 'phoneNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Email', name: 'email', sortable: true, filterable: true, exportable: true},
      {label: 'Managed By', name: 'managedBy', sortable: true, filterable: true, exportable: true},
      {label: 'Active', name: 'activeStatusText', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'fullName'},
        {header: 'Phone', fieldName: 'phoneNumber'},
        {header: 'Email', fieldName: 'email'},
        {header: 'Managed By', fieldName: 'managedBy'},
        {header: 'Active', fieldName: 'activeStatusText'}
      ],
      generateHeaders: true,
      fileName: 'consultantSearchResults',
      exportAsExcelCsv: false,
    }
  };

  @ViewChild(LcSearchFiltersComponent, { static: true }) public lcSearchFiltersComponent: LcSearchFiltersComponent;
  @ViewChild(LcStatusFilterComponent, {static: true}) public lcStatusFilterComponent: LcStatusFilterComponent;

  constructor(public consultantApiService: ConsultantApiService,
              public consultantPaginationService: ConsultantPaginationService,
              public consultantService: ConsultantService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              public utilService: UtilService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.clearSearchInput();
    this.subscribeToConsultantAfterUpdate();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToNewConsultant() {
    this.navigationService.navigateToState(RouteConsultantConstants.NEW_CONSULTANT);
  }

  public allDataUpdated(records: Consultant[]): void {
    this.consultantService.consultantSearchRecords = records.length ? records : [];
  }

  public clearSearchInput(): void {
    this.searchButtonClicked = false;
    this.consultantService.searchInput = new SearchInput();
    this.consultantService.searchInput.searchText = '';

    this.resetSearchFilters();
  }

  public dataDisplayUpdated(records: Consultant[]): void {
    this.consultantService.displayedConsultantSearchResults = records.length ? records : [];
  }

  public executeSearch(search?: string) {
    if (search) {
      this.consultantService.searchInput.searchText = search.trim();
    } else {
      this.consultantService.searchInput.searchText = '';
    }

    if (this.consultantService.searchInput.searchText && this.consultantService.searchInput.searchText.length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) {
      this.consultantService.searchInput.searchText = search;
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.aggregateSearchConsultant();
    } else {
      this.notificationService.warningMsg('Search criteria must be at least ' + SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM.toString() + ' characters');
    }
  }

  public onConsultantClick(consultant: Consultant) {
    const consultantParams: Array<any> = [];
    const consultantParam = {
      id: consultant.id,
    };

    consultantParams.push(consultantParam);
    this.consultantPaginationService.setConsultantParams(consultantParams);
    this.navigationService.navigateToStateWithDataParameters(RouteConsultantConstants.CONSULTANT_DETAILS, {
      'id': consultant.id,
    });
  }

  public resetSearchFilters(): void {
    if (this.lcSearchFiltersComponent) {
      this.lcSearchFiltersComponent.reset();
    }
  }

  public searchFacetsUpdated(): void {
    this.aggregateSearchConsultant();
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackByRecordId(index: number, record: Consultant) {
    return record.id;
  }

  public subscribeToConsultantAfterUpdate() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.consultantService.refreshConsultantSearch$,
      this.aggregateSearchConsultant.bind(this));
  }

  private aggregateSearchConsultant(): void {
    this.consultantService.displayedConsultantSearchResults = null;
    this.consultantService.searchInput.searchText = (this.consultantService.searchInput.searchText || '').trim();

    if (!this.consultantService.searchInput.searchText || this.consultantService.searchInput.searchText.length < 3) {
      this.searchButtonClicked = false;
      return;
    }

    this.isSearchLoading = true;
    this.consultantService.searchInput.searchCriteria = this.utilService.deepCopy(this.buildSearchCriteria());
    const parsedSearchInputSearchText = new SearchInput(this.consultantService.searchInput);
    parsedSearchInputSearchText.searchText = parsedSearchInputSearchText.searchText.replace(/-/i, ' ');

    this.consultantApiService.aggregateSearchConsultant(
      parsedSearchInputSearchText).pipe(takeUntil(this.destroy$), finalize(() => {
      this.isSearchLoading = false;
    }))
      .subscribe(consultants => {
        if (consultants) {
          this.processConsultantSearchResults(consultants);
        } else {
          this.logger.warn('Consultant Records - Warning: No data returned');
        }
        if (consultants.aggregations) {
          this.updateSearchFilters(consultants.aggregations);
        }
      });
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (this.lcStatusFilterComponent.isFilterRequired()) {
      searchCriteria.push(this.lcStatusFilterComponent.buildFilter());
    }

    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];
    const filters = this.lcSearchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  private processConsultantSearchResults(consultants: SearchResult<Consultant>): void {
    this.consultantService.consultantSearchRecords = [];

    this.evaluateRecordLimits(consultants.total, consultants.limit);

    if (consultants.results) {
       const consultantSearchResults = consultants.results;

      for (let i = 0; i < consultantSearchResults.length; i++) {
        let consultantSearch: Consultant = new Consultant();
        consultantSearch = consultantSearchResults[i];

        consultantSearch.activeStatusText = (consultantSearch.isActive !== false) ? 'Active' : 'Inactive';
        consultantSearch.fullName = consultantSearch.userProfileRef.fullName;
        consultantSearch.managedBy = consultantSearch.managedByNodeRef.name;

        this.consultantService.consultantSearchRecords.push(consultantSearch);
      }

    }

    if (consultants.aggregations) {
      this.updateSearchFilters(consultants.aggregations);
    }

    this.consultantSearchResultsWrapperComponent.populateDataList(this.consultantService.consultantSearchRecords);
  }

  private updateSearchFilters(aggregations) {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.lcSearchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }
}
