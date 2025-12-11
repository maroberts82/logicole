import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent} from '@lc-common-components';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {SearchInput} from '../../../../../models/search-input.model';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {SearchCategoryModel} from '../../../../../models/search-category.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {LcDataWrapperHelperService} from '../../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {DmlesDateTimePipe} from '../../../../../pipes/dmles-date-time.pipe';
import {Transition} from '@uirouter/core';
import {WorkOrderDomain} from '../../../models/work-order-domain.enum';
import {WorkOrder} from '../../../models/work-order.model';
import {LcDateRangeFilterComponent} from '../../../../../common-components/lc-search/lc-date-range-filter/lc-date-range-filter.component';

@Component({
  selector: 'lc-medical-equipment-work-order-search',
  templateUrl: './medical-equipment-work-order-search.component.html'
})
export class MedicalEquipmentWorkOrderSearchComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('workOrdersDataWrapper', {static: true})
  public workOrdersDataWrapper: LcDataWrapperComponent;
  public workOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workOrdersDataWrapper',
    title: 'Work Orders',
    isInnerObject: false,
    sortSettings: {
      defaultSortField: 'creationDate',
      sortDirection: '-'
    },
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order #', sortable: true, filterable: true, exportable: true, clickCallback: (record: WorkOrder) => this.viewWorkOrder(record.id)},
      {name: 'creationDate', label: 'Creation Date', sortable: true, filterable: true, exportable: true},
      {name: 'ecn', label: 'ECN', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclature', label: 'Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', sortable: true, filterable: true, exportable: true},
      {name: 'commonModel', label: 'Common Model', sortable: true, filterable: true, exportable: true},
      {name: 'classificationType', label: 'Category', sortable: true, filterable: true, exportable: true},
      {name: 'workOrderType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'workLocation', label: 'Work Location', sortable: true, filterable: true, exportable: true},
      {name: 'priority', label: 'Priority', sortable: true, filterable: true, exportable: true},
      {name: 'technician', label: 'Technician', sortable: true, filterable: true, exportable: true},
      {name: 'customer', label: 'Customer', sortable: true, filterable: true, exportable: true},
      {name: 'risk', label: 'Risk', sortable: true, filterable: true, exportable: true},
    ],
    headerButtons: [],
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      fileName: 'medical-equipment-work-orders',
      exportAsExcelCsv: true
    }
  };
  public isSearchLoading: boolean;
  public isMultiSelectEnabled: boolean;
  public isAllSelected: boolean;
  public maxRecordInfoMessage: string = '';
  public workOrdersPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private multiSelectHeaderButton: LcHeaderButton = {
    actionId: 'multiSelect',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show/Hide Multi-Select',
      placement: 'right',
      ariaLabel: 'Show or Hide Multi-Select'
    }
  };
  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times'
  };
  private multiViewHeaderButton: LcHeaderButton = {
    actionId: 'multiView',
    text: 'View Selected',
    icon: 'fas fa-eye'
  };

  public searchFacets: Array<FacetConfigurationAndOptions> = [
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
        displayLabel: 'Risk',
        aggregationIdentifier: 'risk',
        elasticSearchFieldName: 'risk',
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
        displayLabel: 'Manufacturer',
        aggregationIdentifier: 'manufacturer',
        elasticSearchFieldName: 'manufacturer',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Common Model',
        aggregationIdentifier: 'commonModel',
        elasticSearchFieldName: 'commonModel',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Category',
        aggregationIdentifier: 'classificationType',
        elasticSearchFieldName: 'classificationType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Type',
        aggregationIdentifier: 'workOrderType',
        elasticSearchFieldName: 'workOrderType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Status',
        aggregationIdentifier: 'status',
        elasticSearchFieldName: 'status',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Work Location',
        aggregationIdentifier: 'workLocation',
        elasticSearchFieldName: 'workLocation',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Priority',
        aggregationIdentifier: 'priority',
        elasticSearchFieldName: 'priority',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;
  @ViewChild('creationDateFilter')
  public creationDateFilter: LcDateRangeFilterComponent;

  public searchPlaceholderText: string = `Enter search text by Work Order #, ECN, Nomenclature, Status, Manufacturer, Common Model, Category, Type,
  Work Location, Priority or Customer`;
  public searchInput: SearchInput = new SearchInput();
  public searchButtonClicked: boolean;
  public displayWorkOrders: WorkOrder[];

  public preDefinedSearchType: number;
  public preDefinedSearchLabel: string;
  public otherFilters: SearchCriterion[];

  public readonly MEDICAL_EQUIPMENT: string = WorkOrderDomain.MEDICAL_EQUIPMENT;
  public createElement: string = ElementConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_CREATE;

  constructor(private dateTimePipe: DmlesDateTimePipe,
              private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private logger: LoggerService,
              private workOrderService: MedicalEquipmentWorkOrderService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              private transition: Transition,
              public medicalEquipmentWorkOrderService: MedicalEquipmentWorkOrderService,
              private utilService: UtilService) {
  }

  private mapExtraFields(workOrder: WorkOrder) {
    return {
      ...workOrder,
      ecn: workOrder.assetRef ? workOrder.assetRef.identifier : '',
      nomenclature: workOrder.assetRef?.nomenclatureRef?.nomenclatureText,
      classificationType: workOrder.classificationTypeRef.name,
      workOrderType: workOrder.workOrderTypeRef.name,
      manufacturer: workOrder.medicalEquipmentWrapper.generalInformation.nameplateManufacturer,
      commonModel: workOrder.medicalEquipmentWrapper.commonModel,
      risk: workOrder.medicalEquipmentWrapper.risk,
      status: (workOrder.workflowState?.currentStep?.name || 'Closed'),
      priority: workOrder.priorityGroupRef.name,
      customer: workOrder.medicalEquipmentWrapper.customerRef ? workOrder.medicalEquipmentWrapper.customerRef.name : '',
      creationDate: this.dateTimePipe.transform(workOrder['_metadata']['createdDate']),
    };
  }

  public ngOnInit(): void {
    this.lcDataWrapperHelperService.addHeaderButton(this.workOrdersDataWrapperSettings, this.multiSelectHeaderButton);

    if (this.transition.params()) {
      if (this.transition.params().preDefinedSearch) {
        this.medicalEquipmentWorkOrderService.isComingFromDashboard = true;
        this.usePreDefinedSearch(this.transition.params());
      }
    }
    this.subscribeToRefresh();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.refreshWorkOrders$,
      this.executeWorkOrderSearch.bind(this));
  }

  public onSearch(): void {
    if ((!this.searchInput.searchText || this.searchInput.searchText.length < 3) && !this.preDefinedSearchLabel && this.utilService.isArrayNullOrEmpty(this.creationDateFilter.dateRange)) {
      this.notificationService.warningMsg('Enter at least 3 characters in the search text box or enter a Creation Date in the Search Options');
      return;
    }

    this.executeWorkOrderSearch();
  }

  private executeWorkOrderSearch(): void {
    this.searchButtonClicked = true;
    this.isSearchLoading = true;
    this.searchInput.searchCriteria = this.buildSearchCriteria();
    this.workOrderService.getWorkOrders(this.searchInput).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSearchLoading = false)
    ).subscribe(response => {
      const results = response.results.map(workOrder => this.mapExtraFields(workOrder));
      this.workOrdersDataWrapper.populateDataList(results);
      this.evaluateRecordLimits(response.total, response.limit);
      this.updateSearchFilters(response.aggregations, response.total);
    });
  }

  public onSearchFilterChange(): void {
    this.executeWorkOrderSearch();
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  private updateSearchFilters(aggregations: Array<SearchCategoryModel<WorkOrder>>, searchResultLength: number): void {
    const aggregationsFilters = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsFilters, searchResultLength);
  }

  public onClearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = new SearchInput();
    this.searchFiltersComponent.clear();
    this.workOrdersDataWrapper.populateDataList([]);
    this.creationDateFilter.reset();
    this.clearPreDefinedSearch();
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.displayWorkOrders.forEach(workOrder => workOrder['selected'] = false);
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = true;
    this.lcDataWrapperHelperService.addHeaderButton(this.workOrdersDataWrapperSettings, this.multiViewHeaderButton);
    this.lcDataWrapperHelperService.addHeaderButton(this.workOrdersDataWrapperSettings, this.cancelMultiSelectHeaderButton);
    this.lcDataWrapperHelperService.removeHeaderButton(this.workOrdersDataWrapperSettings, this.multiSelectHeaderButton);
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = false;
    this.lcDataWrapperHelperService.addHeaderButton(this.workOrdersDataWrapperSettings, this.multiSelectHeaderButton);
    this.lcDataWrapperHelperService.removeHeaderButton(this.workOrdersDataWrapperSettings, this.multiViewHeaderButton);
    this.lcDataWrapperHelperService.removeHeaderButton(this.workOrdersDataWrapperSettings, this.cancelMultiSelectHeaderButton);
    this.unSelectAll();
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'multiView') {
      this.onMultiView();
    }
  }

  private onMultiView(): void {
    const workOrderIds: string[] = this.displayWorkOrders.filter(workOrder => workOrder['selected']).map(workOrder => workOrder.id);
    if (workOrderIds.length > 0) {
      this.workOrderService.pagedWorkOrderIds = workOrderIds;
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS, {id: 'multi'});
    } else {
      this.notificationService.warningMsg('Please select one or more work orders');
    }
  }

  private viewWorkOrder(workOrderId: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_DETAILS, {id: workOrderId});
  }

  private buildSearchCriteria(): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];

    if (this.creationDateFilter.isFilterRequired()) {
      searchCriteria.push(this.creationDateFilter.buildFilter());
    }

    if (this.otherFilters && this.otherFilters.length) {
      this.otherFilters.forEach(filter => searchCriteria.push(filter));
    }

    const lcSearchFilters = this.searchFiltersComponent.buildFilters();

    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  public onCreationDateRangeChange(): void {
    this.onSearch();
  }

  private usePreDefinedSearch(params: any) {
    this.medicalEquipmentWorkOrderService.isComingFromDashboard = true;

    const searchType = params.preDefinedSearch;
    this.preDefinedSearchType = searchType;
    switch (searchType) {
      case 1:
        this.acceptanceWorkOrderSearch();
        break;
      default:
        this.logger.error('Unknown predefined search');
    }
  }

  private acceptanceWorkOrderSearch(): void {
    this.clearPreDefinedSearch();
    this.preDefinedSearchLabel = `Acceptance Medical Equipment Work Orders`;
    this.otherFilters = [{
      propName: 'workOrderType',
      propValues: ['Acceptance Inspection'],
      method: 'in'
    }];
    this.onSearch();
  }

  private clearPreDefinedSearch(): void {
    this.medicalEquipmentWorkOrderService.isComingFromDashboard = false;
    this.otherFilters = null;
    this.preDefinedSearchLabel = null;
  }

  public onCreateWorkOrder(): void {
    this.navigationService.navigateToState(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_NEW);
  }
}
