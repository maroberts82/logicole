import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Transition} from '@uirouter/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {Assemblage} from '../../../models/assemblage.model';
import {RouteAssemblageConstants} from '../../../constants/route-assemblage.constants';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {AssemblageService} from '../../../services/assemblage.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {NotificationService} from '@lc-services/*';
import {AssemblageDashboardService} from '../../../services/assemblage-dashboard.service';
import {AssemblageInventoryCycleService} from '../../../services/assemblage-inventory-cycle.service';

@Component({
  selector: 'lc-upcoming-inventories',
  templateUrl: './upcoming-inventories.component.html'
})
export class UpcomingInventoriesComponent implements OnInit, OnDestroy {

  public dueInTime: number;

  public areResultsLoading: boolean = false;

  @ViewChild('assemblageSearchWrapper')
  public assemblageSearchWrapperComponent: LcDataWrapperComponent;
  public assemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageSearchWrapper',
    title: 'Assemblages with Upcoming Inventories',
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'inventory.cycle', label: 'Inventory Cycle', filterable: true, sortable: true, exportable: true},
      {name: 'inventory.lastDate', label: 'Last Inventory Date', filterable: true, sortable: true, exportable: true},
      {name: 'inventory.nextDate', label: 'Next Inventory Date', filterable: true, sortable: true, exportable: true},
      {name: 'daysUntilInventoryDue', label: 'Days Until Past Due', filterable: true, sortable: true, exportable: true},
      {name: 'name', label: 'Customer', filterable: true, sortable: true, exportable: true},
      {name: 'buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true},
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
          header: 'Inventory Cycle',
          fieldName: 'inventory.cycle'
        },
        {
          header: 'Last Inventory Date',
          fieldName: 'inventory.lastDate'
        },
        {
          header: 'Next Inventory Date',
          fieldName: 'inventory.nextDate'
        },
        {
          header: 'Days Until Past Due',
          fieldName: 'daysUntilInventoryDue'
        },
        {
          header: 'Associated Organization',
          fieldName: 'displayAssociatedOrganization'
        },
        {
          header: 'Customer',
          fieldName: 'customerNodeRef.name'
        },
        {
          header: 'Build Control Number',
          fieldName: 'buildControlNumber'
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
      fileName: 'assemblagesWithUpcomingInventories',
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
              public assemblageInventoryCycleService: AssemblageInventoryCycleService,
              public assemblageDashboardService: AssemblageDashboardService,
              public sidePanelService: SidePanelService,
              private assemblageApiService: AssemblageApiService,
              private stateNavigationService: StateNavigationService,
              private searchUtilityService: SearchUtilityService,
              private notificationService: NotificationService,
              private transition: Transition) { }

  public ngOnInit() {
    if (this.transition.params()) {
      this.dueInTime = this.transition.params().dueInTime;
      this.assemblageSearchWrapperSettings.title = this.getTitle();
      this.executeSearch();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public searchFacetsUpdated(): void {
    this.getSearchResultsAndAggregations();
  }

  public executeSearch(): void {
    this.resetSearchFilters();
    this.getSearchResultsAndAggregations();
  }

  public resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  public getSearchResultsAndAggregations(): void {
    this.areResultsLoading = true;
    this.assemblageDashboardService.allUpcomingInventoriesSearchSummaries = [];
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
    this.assemblageDashboardService.allUpcomingInventoriesSearchSummaries = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.assemblageDashboardService.displayUpcomingInventoriesSearchSummaries = data.length ? data : [];
  }

  public goBack() {
    this.stateNavigationService.back();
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
        this.assemblageInventoryCycleService.setDaysUntilInventoryDue(assemblages[i], this.dueInTime);
        this.assemblageDashboardService.allUpcomingInventoriesSearchSummaries[i] = new Assemblage(assemblages[i]);
      }
      this.assemblageSearchWrapperComponent.populateDataList(this.assemblageDashboardService.allUpcomingInventoriesSearchSummaries);

      if (response.aggregations) {
        this.updateSearchFilters(response.aggregations);
      }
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

    const upcomingInventories: SearchCriterion = {
      propName: 'nextInventoryDate',
      propValues: [this.getDateToCheck()],
      method: 'lte'
    };
    searchCriteria.push(upcomingInventories);

    return searchCriteria;
  }

  private getTitle(): string {

    let title = "Assemblages with Inventories Due in ";

    if (this.isPastDueDisplay()) {
      title = "Assemblages with Past Due Inventories";
    } else if (this.isDaysDisplay()) {
      title = title + this.dueInTime + ' Days';
    } else if (this.isMonthsDisplay()) {
      title = title + this.dueInTime + ' Months';
    }

    return title;
  }

  private getDateToCheck(): Date {

    let sysDate: Date = new Date();

    if (this.dueInTime === 0) {
      sysDate.setDate(sysDate.getDate());
    } else if (this.dueInTime === 30) {
      sysDate.setDate(sysDate.getDate() + 30);
    } else if (this.dueInTime === 60) {
      sysDate.setDate(sysDate.getDate() + 60);
    } else if (this.dueInTime === 90) {
      sysDate.setDate(sysDate.getDate() + 90);
    } else if (this.dueInTime === 180) {
      sysDate.setDate(sysDate.getDate() + 180);
    } else if (this.dueInTime === 12) {
      sysDate.setFullYear(sysDate.getFullYear() + 1);
    } else if (this.dueInTime === 24) {
      sysDate.setFullYear(sysDate.getFullYear() + 2);
    }

    return sysDate;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];

    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));

    return searchFilters;
  }

  private isPastDueDisplay(): boolean {
    return this.dueInTime === 0;
  }

  private isDaysDisplay(): boolean {
    return this.dueInTime === 30 || this.dueInTime === 60 || this.dueInTime === 90 || this.dueInTime === 180;
  }

  private isMonthsDisplay(): boolean {
    return this.dueInTime === 12 || this.dueInTime === 24;
  }
}
