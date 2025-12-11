import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {PermissionService} from '../../../../services/permission.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SidePanelService} from '../../../../services/side-panel.service';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {SearchInput} from '../../../../models/search-input.model';
import {WorkOrder} from '../../models/work-order.model';
import {takeUntil} from 'rxjs/operators';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent} from '@lc-common-components';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {CoreWorkOrderApiService} from '../../core-work-orders/services/core-work-order-api.service';
import {Subject} from 'rxjs';
import {SearchCategoryModel} from '../../../../models/search-category.model';
import {LcDataWrapperHelperService} from '../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {NotificationService} from '@lc-services/*';
import {CoreWorkOrderService} from '../../core-work-orders/services/core-work-order.service';

@Component({
  selector: 'lc-core-search',
  templateUrl: './core-search.component.html'
})
export class CoreSearchComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;
  @ViewChild('workOrdersDataWrapper', {static: true})
  public workOrdersDataWrapper: LcDataWrapperComponent;
  public workOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workOrdersDataWrapper',
    title: 'Work Orders',
    sortSettings: {
      defaultSortField: 'workOrderNumber',
      sortDirection: '-'
    },
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order #', sortable: true, filterable: true, exportable: true, clickCallback: (workOrder) => this.viewWorkOrder(workOrder)},
      {name: 'workOrderDomain', label: 'Domain', sortable: true, filterable: true, exportable: true},
      {name: 'priority', label: 'Priority', sortable: true, filterable: true, exportable: true},
      {name: 'requesterName', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'classification', label: 'Classification', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'lastAction', label: 'Last Action', sortable: true, filterable: true, exportable: true},
    ],
    headerButtons: [],
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 200
    },
    exportSettings: {
      fileName: 'work-orders',
      exportAsExcelCsv: true
    }
  };

  public isSearchLoading: boolean = false;
  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Domain',
        aggregationIdentifier: 'workOrderDomain',
        elasticSearchFieldName: 'workOrderDomain',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Business Name',
        aggregationIdentifier: 'businessContactName',
        elasticSearchFieldName: 'businessContactName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Classification',
        aggregationIdentifier: 'classificationName',
        elasticSearchFieldName: 'classificationName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Close Out Reason',
        aggregationIdentifier: 'closeOutReason',
        elasticSearchFieldName: 'closeOutReason',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'External Identifier',
        aggregationIdentifier: 'externalWorkOrderId',
        elasticSearchFieldName: 'externalWorkOrderId',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility',
        aggregationIdentifier: 'facility',
        elasticSearchFieldName: 'facility',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility System',
        aggregationIdentifier: 'facilitySystem',
        elasticSearchFieldName: 'facilitySystem',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Facility Subsystem',
        aggregationIdentifier: 'facilitySubsystem',
        elasticSearchFieldName: 'facilitySubsystem',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Funding Fiscal Year',
        aggregationIdentifier: 'fundingFiscalYear',
        elasticSearchFieldName: 'fundingFiscalYear',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Legacy Identifier',
        aggregationIdentifier: 'dmlssWorkRequestNumber',
        elasticSearchFieldName: 'dmlssWorkRequestNumber',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Maintenance Procedure Frequency',
        aggregationIdentifier: 'procedureFrequency',
        elasticSearchFieldName: 'procedureFrequency',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Maintenance Procedure Type',
        aggregationIdentifier: 'procedureType',
        elasticSearchFieldName: 'procedureType',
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
        displayLabel: 'Other Location',
        aggregationIdentifier: 'otherLocation',
        elasticSearchFieldName: 'otherLocation',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Priority Group',
        aggregationIdentifier: 'priorityGroupName',
        elasticSearchFieldName: 'priorityGroupName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Real Property Equipment Group',
        aggregationIdentifier: 'assetGroupName',
        elasticSearchFieldName: 'assetGroupName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Real Property Equipment Identifier',
        aggregationIdentifier: 'assetIdentifiers',
        elasticSearchFieldName: 'assetIdentifiers',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Requester',
        aggregationIdentifier: 'requesterName',
        elasticSearchFieldName: 'requesterName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Risk Factor',
        aggregationIdentifier: 'riskFactor',
        elasticSearchFieldName: 'riskFactor',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Site',
        aggregationIdentifier: 'site',
        elasticSearchFieldName: 'site',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Shop Contact',
        aggregationIdentifier: 'skillPOC',
        elasticSearchFieldName: 'skillPOC',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Shop Name',
        aggregationIdentifier: 'skillType',
        elasticSearchFieldName: 'skillType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Space (Room Name)',
        aggregationIdentifier: 'roomName',
        elasticSearchFieldName: 'roomName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Space (Room Number)',
        aggregationIdentifier: 'roomNumber',
        elasticSearchFieldName: 'roomNumber',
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
        displayLabel: 'Work Order Type',
        aggregationIdentifier: 'workOrderType',
        elasticSearchFieldName: 'workOrderType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Schedule Type',
        aggregationIdentifier: 'scheduleType',
        elasticSearchFieldName: 'scheduleType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];
  public searchInput: SearchInput = new SearchInput();
  public searchButtonClicked: boolean;
  public displayWorkOrders: WorkOrder[];

  public isMultiSelectEnabled: boolean;
  private multiSelectHeaderButton: LcHeaderButton = {
    actionId: 'multiSelect',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show/Hide Multi-Select',
      placement: 'right',
      ariaLabel: 'Show or Hide Multi-Select'
    },
    callback: () => this.onMultiSelect()
  };
  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times',
    callback: () => this.onCancelMultiSelect()
  };
  private multiViewHeaderButton: LcHeaderButton = {
    actionId: 'multiView',
    text: 'View Selected',
    icon: 'fas fa-eye',
    callback: () => this.onMultiView()
  };
  public maxRecordInfoMessage: string = '';

  constructor(private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService,
              private workOrdersApiService: CoreWorkOrderApiService,
              private workOrdersService: CoreWorkOrderService) {
  }

  public ngOnInit(): void {
    const viewMeWo = this.permissionService.checkElements(ElementConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_VIEW);
    const viewRpeWo = this.permissionService.checkElements(ElementConstants.WORK_ORDERS);
    if (!(viewMeWo && viewRpeWo)) {
      const options = {location: 'replace'};
      if (viewRpeWo) {
        this.navigationService.navigateToStateWithOptions(RouteConstants.WORK_ORDER_SEARCH, options);
      } else if (viewMeWo) {
        this.navigationService.navigateToStateWithOptions(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_SEARCH, options);
      }
    }

    this.lcDataWrapperHelperService.addHeaderButton(this.workOrdersDataWrapperSettings, this.multiSelectHeaderButton);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onSearchFilterChange(): void {
    if (this.searchButtonClicked) {
      this.onSearch();
    }
  }

  public onSearch(): void {
    if (!this.searchInput.searchText || this.searchInput.searchText.length < 3) {
      this.notificationService.warningMsg('Enter at least 3 characters in the search text box');
      return;
    }

    this.executeWorkOrderSearch();
  }

  private executeWorkOrderSearch(): void {
    this.searchButtonClicked = true;
    this.isSearchLoading = true;
    this.searchInput.searchCriteria = this.buildSearchCriteria();
    this.workOrdersApiService.getWorkOrders(this.searchInput)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        this.searchUtilityService.collapseFacet(response.aggregations, 'status', ['Closed', ''], 'Closed');
        this.workOrdersDataWrapper.populateDataList(this.mapExtraFieldsForExport(response.results));
        this.evaluateRecordLimits(response.total, response.limit);
        this.updateSearchFilters(response.aggregations);
        this.isSearchLoading = false;
      });
  }

  public mapExtraFieldsForExport(workOrders: WorkOrder[]) {
    return workOrders.map(workOrder => {
      return {
        ...workOrder,
        priority: workOrder.priorityGroupRef.name,
        classification: workOrder.classificationTypeRef.name,
        status: (workOrder.workflowState?.currentStep?.name || 'Closed'),
        lastAction: (workOrder.workflowState?.currentStep?.previousActionName || '')
      };
    });
  }

  private buildSearchCriteria(): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];
    const lcSearchFilters = this.searchFiltersComponent.buildFilters();

    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    this.searchUtilityService.expandFacet(searchCriteria, 'status', ['Closed', '']);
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

  private updateSearchFilters(aggregations: Array<SearchCategoryModel<WorkOrder>>): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public onClearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = new SearchInput();
    this.searchFiltersComponent.clear();
  }

  private viewWorkOrder(workOrder: WorkOrder) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_CORE_DETAILS, {id: workOrder.id});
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

  private onMultiView(): void {
    const workOrderIds: string[] = this.displayWorkOrders.filter(workOrder => workOrder['selected']).map(workOrder => workOrder.id);
    if (workOrderIds.length > 0) {
      this.workOrdersService.currentPage = 1;
      this.workOrdersService.pagedWorkOrderIds = workOrderIds;
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_CORE_DETAILS, {id: 'multi'});
    } else {
      this.notificationService.warningMsg('Please select one or more work orders');
    }
  }

  private unSelectAll(): void {
    this.displayWorkOrders.forEach(workOrder => workOrder['selected'] = false);
  }
}
