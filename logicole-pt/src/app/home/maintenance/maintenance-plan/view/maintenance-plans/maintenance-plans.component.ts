import {Component, OnInit, ViewChild} from '@angular/core';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {SearchInput} from '../../../../../models/search-input.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {MaintenancePlanApiService} from '../../services/maintenance-plan-api.service';
import {Subject} from 'rxjs';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {LcDateRangeFilterComponent} from '../../../../../common-components/lc-search/lc-date-range-filter/lc-date-range-filter.component';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {SearchCategoryModel} from '../../../../../models/search-category.model';
import {UtilService} from '../../../../../services/util.service';
import {MaintenancePlanService} from '../../services/maintenance-plan.service';

@Component({
  selector: 'lc-maintenance-plans',
  templateUrl: './maintenance-plans.component.html'
})
export class MaintenancePlansComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public readonly ASSET_MAINTENANCE_PLANS = ElementConstants.ASSET_MAINTENANCE_PLANS;
  public createElement: string = ElementConstants.ASSET_MAINTENANCE_PLAN_CREATE;

  public searchInput: SearchInput = new SearchInput();
  public searchButtonClicked: boolean;
  public isSearchLoading: boolean;
  public displayMaintenancePlans: MaintenancePlan[];
  public maxRecordInfoMessage: string = '';

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('revisionDateFilter', {static: true})
  public revisionDateFilter: LcDateRangeFilterComponent;

  @ViewChild('maintenancePlanDataWrapper')
  public maintenancePlanDataWrapper: LcDataWrapperComponent;
  public maintenancePlanDataWrapperSettings: LcDataWrapperSettings = {
    id: 'maintenancePlanDataWrapper',
    title: 'Maintenance Plans',
    showRefresh: true,
    sortSettings: {
      defaultSortField: 'nomenclatureRef.nomenclatureText',
      sortDirection: ''
    },
    dataFields: [
      {
        name: 'nomenclatureRef.nomenclatureText',
        label: 'Nomenclature',
        filterable: true,
        sortable: true,
        clickCallback: (maintenancePlan: MaintenancePlan) => this.viewMaintenancePlan(maintenancePlan.id)
      },
      {name: 'itemRef.commonModel', label: 'Product', filterable: true, sortable: true},
      {name: 'assetRef.identifier', label: 'ECN', filterable: true, sortable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Nomenclature',
        aggregationIdentifier: 'nomenclature',
        elasticSearchFieldName: 'nomenclature',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Product',
        aggregationIdentifier: 'product',
        elasticSearchFieldName: 'product',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'ECN',
        aggregationIdentifier: 'ecn',
        elasticSearchFieldName: 'ecn',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Managed By',
        aggregationIdentifier: 'managedBy',
        elasticSearchFieldName: 'managedBy',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Revised By',
        aggregationIdentifier: 'revisedBy',
        elasticSearchFieldName: 'revisedBy',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
  ];

  constructor(private maintenancePlanApiService: MaintenancePlanApiService,
              private maintenancePlanService: MaintenancePlanService,
              public sidePanelService: SidePanelService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private searchUtilityService: SearchUtilityService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.subscribeToRefresh();
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenancePlanService.refreshMaintenancePlans$,
      this.executeMaintenancePlanSearch.bind(this));
  }

  public onCreateNewMaintenancePlan(): void {
    this.navigationService.navigateToState(RouteConstants.NEW_MAINTENANCE_PLAN);
  }

  public onSearch(): void {
    if ((!this.searchInput.searchText || this.searchInput.searchText.length < 3) && this.utilService.isArrayNullOrEmpty(this.revisionDateFilter.dateRange)) {
      this.notificationService.warningMsg('Enter at least 3 characters in the search text box or enter a Revised Date in the Search Options');
      return;
    }
    this.executeMaintenancePlanSearch();
  }

  private executeMaintenancePlanSearch(): void {
    this.searchButtonClicked = true;
    this.isSearchLoading = true;
    this.searchInput.searchCriteria = this.buildSearchCriteria();
    this.maintenancePlanApiService.getMaintenancePlanSearchResults(this.searchInput).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSearchLoading = false)
    ).subscribe(response => {
      this.maintenancePlanDataWrapper.populateDataList(response.results);
      this.updateSearchFilters(response.aggregations);
      this.evaluateRecordLimits(response.total, response.limit);
    });
  }

  private buildSearchCriteria(): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];

    if (this.revisionDateFilter.isFilterRequired()) {
      searchCriteria.push(this.revisionDateFilter.buildFilter());
    }

    const lcSearchFilters = this.searchFiltersComponent.buildFilters();
    return searchCriteria.concat(this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters));
  }

  public onClearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = new SearchInput();
    this.revisionDateFilter.reset();
    this.maintenancePlanDataWrapper.populateDataList([]);
    this.searchFiltersComponent.reset();
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public viewMaintenancePlan(id: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MAINTENANCE_PLAN_DETAILS, {id});
  }

  public onSearchFilterChange(): void {
    this.onSearch();
  }

  private updateSearchFilters(aggregations: Array<SearchCategoryModel<MaintenancePlan>>): void {
    const formattedAggregations = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(formattedAggregations, 0);
  }
}
