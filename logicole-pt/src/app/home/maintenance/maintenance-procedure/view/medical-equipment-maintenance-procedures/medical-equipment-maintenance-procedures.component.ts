import {Component, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchInput} from '../../../../../models/search-input.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent, LcStatusFilterComponent, LcYesNoFilterComponent} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {Subject} from 'rxjs';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {DmlesTrueFalsePipe} from '../../../../../pipes/dmles-true-false.pipe';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {LcDateRangeFilterComponent} from '../../../../../common-components/lc-search/lc-date-range-filter/lc-date-range-filter.component';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {SearchCategoryModel} from '../../../../../models/search-category.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';

@Component({
  selector: 'lc-medical-equipment-maintenance-procedures',
  templateUrl: './medical-equipment-maintenance-procedures.component.html'
})
export class MedicalEquipmentMaintenanceProceduresComponent implements OnInit {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public readonly MAINTENANCE_PROCEDURE_CREATE: string = ElementConstants.MAINTENANCE_PROCEDURE_CREATE;
  public readonly MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES = ElementConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURES;

  public searchOptionsCollapsed: boolean = false;

  public searchInput: SearchInput = new SearchInput();
  public searchButtonClicked: boolean;
  public isSearchLoading: boolean;
  public maxRecordInfoMessage: string = '';

  @ViewChild('versionDateFilter')
  public versionDateFilter: LcDateRangeFilterComponent;
  @ViewChild('statusFilter')
  public statusFilter: LcStatusFilterComponent;
  @ViewChild('draftFilter')
  public draftFilter: LcYesNoFilterComponent;
  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;
  @ViewChild('maintenanceProcedureDataWrapper')
  public maintenanceProcedureDataWrapper: LcDataWrapperComponent;
  public maintenanceProcedureDataWrapperSettings: LcDataWrapperSettings = {
    id: 'maintenanceProcedureDataWrapper',
    title: 'Maintenance Procedures',
    showRefresh: true,
    sortSettings: {
      defaultSortField: 'procedureTitle',
      sortDirection: ''
    },
    dataFields: [
      {
        name: 'procedureTitle', label: 'Procedure Title', filterable: true, sortable: true,
        clickCallback: (maintenanceProcedure: MaintenanceProcedure) => this.viewMaintenanceProcedure(maintenanceProcedure.id)
      },
      {name: 'procedureIdentifier', label: 'Procedure Number', filterable: true, sortable: true},
      {name: 'versionNumber', label: 'Version Number', filterable: true, sortable: true},
      {name: 'versionDate', label: 'Version Date', filterable: true, sortable: true},
      {name: 'isDraftDisplay', label: 'Draft', filterable: true, sortable: true},
      {name: 'isActiveDisplay', label: 'Active', filterable: true, sortable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Procedure Title',
        aggregationIdentifier: 'procedureTitle',
        elasticSearchFieldName: 'procedureTitle',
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
        displayLabel: 'Author',
        aggregationIdentifier: 'author',
        elasticSearchFieldName: 'author',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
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
    }
  ];

  constructor(private dmlesTrueFalsePipe: DmlesTrueFalsePipe,
              private dmlesDatePipe: DmlesDatePipe,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private maintenanceProcedureService: MaintenanceProcedureService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public sidePanelService: SidePanelService,
              private searchUtilityService: SearchUtilityService,
              private utilService: UtilService) {
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public ngOnInit(): void {
    this.subscribeToRefresh();
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshMaintenanceProcedures$,
      this.executeMaintenanceProcedureSearch.bind(this));
  }

  public onNewMaintenanceProcedure(): void {
    this.navigationService.navigateToState(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_NEW);
  }

  public onSearch(): void {
    if ((!this.searchInput.searchText || this.searchInput.searchText.length < 3) && this.utilService.isArrayNullOrEmpty(this.versionDateFilter.dateRange)) {
      this.notificationService.warningMsg('Enter at least 3 characters in the search text box or enter a Version Date in the Search Options');
      return;
    }
    this.executeMaintenanceProcedureSearch();
  }

  private executeMaintenanceProcedureSearch(): void {
    this.searchButtonClicked = true;
    this.isSearchLoading = true;
    this.searchInput.searchCriteria = this.buildSearchCriteria();

    this.maintenanceProcedureApiService.getMaintenanceProcedureSearchResults(this.searchInput).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSearchLoading = false)
    ).subscribe(response => {
      this.maintenanceProcedureDataWrapper.populateDataList(this.mapExtraFields(response.results));
      this.updateSearchFilters(response.aggregations);
      this.evaluateRecordLimits(response.total, response.limit);
    });
  }

  private buildSearchCriteria(): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];
    searchCriteria.push(this.createDomainSearchCriteria());

    if (this.versionDateFilter.isFilterRequired()) {
      searchCriteria.push(this.versionDateFilter.buildFilter());
    }

    if (this.statusFilter.isFilterRequired()) {
      searchCriteria.push(this.statusFilter.buildFilter());
    }

    if (this.draftFilter.isFilterRequired()) {
      searchCriteria.push(this.draftFilter.buildFilter());
    }

    const lcSearchFilters = this.searchFiltersComponent.buildFilters();
    return searchCriteria.concat(this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters));
  }

  private createDomainSearchCriteria(): SearchCriterion {
    const domainFilter: SearchCriterion = new SearchCriterion();
    domainFilter.propName = 'maintenanceProcedureDomain';
    domainFilter.propValues = ['MEDICAL_EQUIPMENT'];
    domainFilter.method = 'in';
    return domainFilter;
  }

  private mapExtraFields(maintenanceProcedures: MaintenanceProcedure[]): MaintenanceProcedure[] {
    return maintenanceProcedures.map(maintenanceProcedure => {
      return {
        ...maintenanceProcedure,
        versionDate: this.dmlesDatePipe.transform(maintenanceProcedure._metadata.modifiedDate),
        isDraftDisplay: this.dmlesTrueFalsePipe.transform(maintenanceProcedure.isDraft),
        isActiveDisplay: this.dmlesTrueFalsePipe.transform(maintenanceProcedure.isActive)
      };
    });
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  private updateSearchFilters(aggregations: Array<SearchCategoryModel<MaintenanceProcedure>>): void {
    const formattedAggregations = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(formattedAggregations, 0);
  }

  public viewMaintenanceProcedure(id: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id});
  }

  public onClearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = new SearchInput();
    this.versionDateFilter.reset();
    this.maintenanceProcedureDataWrapper.populateDataList([]);
    this.searchFiltersComponent.reset();
  }
}
