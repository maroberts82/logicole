import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcYesNoFilterComponent} from '@lc-common-components';
import {WorkOrder} from '../../models/work-order.model';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {FacetConfigurationAndOptions} from '../../../../models/facet-configuration-and-options.model';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {SearchCategoryModel} from '../../../../models/search-category.model';
import {UtilService} from '../../../../services/util.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {WorkOrderBulkUpdateService} from '../../services/work-order-bulk-update.service';
import {Transition} from '@uirouter/core';
import {WorkflowStepName} from '../../constants/workflow-step-name.enum';
import {PermissionService} from '../../../../services/permission.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkflowActionName} from '../../constants/workflow-action-name.enum';
import {WorkOrderDomain} from '../../models/work-order-domain.enum';
import {SearchLength} from '../../constants/search-length.constants';

@Component({
  selector: 'lc-work-order-search',
  templateUrl: './work-order-search.component.html'
})
export class WorkOrderSearchComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public requestDateFilter: SearchCriterion;
  public estimatedStartDateFilter: SearchCriterion;
  public otherFilters: SearchCriterion[];
  public createElement: string = ElementConstants.WORK_ORDERS_CREATE;
  public bulkUpdateElement: string = ElementConstants.WORK_ORDERS_BULK_UPDATE;
  public graphicalSearchElement: string = ElementConstants.WORK_ORDERS_GRAPHICAL_SEARCH;

  @ViewChild('workOrdersDataWrapper', {static: true})
  public workOrdersDataWrapper: LcDataWrapperComponent;
  public workOrdersDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workOrdersDataWrapper',
    title: 'Work Orders',
    sortSettings: {
      defaultSortField: 'requestDateDisplay',
      sortDirection: '-'
    },
    dataFields: [
      {name: 'workOrderNumber', label: 'Work Order #', sortable: true, filterable: true, exportable: true},
      {name: 'requestDateDisplay', label: 'Request Date', sortable: true, filterable: true, exportable: true},
      {name: 'subject', label: 'Subject', sortable: true, filterable: true, exportable: true},
      {name: 'estimatedDateDisplay', label: 'Est. Start Date', sortable: true, filterable: true, exportable: true},
      {name: 'priorityGroupRef.name', label: 'Priority', sortable: true, filterable: true, exportable: true},
      {name: 'siteRef.name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'requesterName', label: 'Requester', sortable: true, filterable: true, exportable: true},
      {name: 'classificationTypeRef.name', label: 'Classification', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'lastAction', label: 'Last Action', sortable: true, filterable: true, exportable: true},
      {name: 'isSurveyCompletedDisplay', label: 'Survey Completed', sortable: true, filterable: true, exportable: true}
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
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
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

  private graphicalSearchHeaderButton: LcHeaderButton = {
    text: 'Graphical Search',
    actionId: 'graphicalSearch',
    icon: 'fas fa-search'
  };

  private bulkUpdateHeaderButton: LcHeaderButton = {
    text: 'Bulk Update',
    actionId: 'bulkUpdate',
    icon: 'fas fa-edit'
  };

  private formGenerationButton: LcHeaderButton = {
    text: 'Generate Forms',
    actionId: 'generateForms',
    icon: 'fas fa-file-pdf'
  };

  public searchFacets: Array<FacetConfigurationAndOptions> = [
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

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  @ViewChild('qaRequiredFilter', {static: true})
  public qaResponseFilter: LcYesNoFilterComponent;

  @ViewChild('qcRequiredFilter', {static: true})
  public qcResponseFilter: LcYesNoFilterComponent;

  @ViewChild('isScheduledFilter', {static: true})
  public isScheduledFilter: LcYesNoFilterComponent;

  @ViewChild('isClosedFilter', {static: true})
  public isClosedFilter: LcYesNoFilterComponent;

  @ViewChild('reworkFilter', {static: true})
  public reworkFilter: LcYesNoFilterComponent;

  @ViewChild('surveyCompletedFilter', {static: true})
  public surveyCompletedFilter: LcYesNoFilterComponent;

  @ViewChild('isServiceRequestFilter', {static: true})
  public isServiceRequestFilter: LcYesNoFilterComponent;

  public searchInput: SearchInput = new SearchInput();
  public searchButtonClicked: boolean;
  public displayWorkOrders: WorkOrder[];

  private searchRoomId: string;
  private searchRoomNumber: string;
  private searchShowDetail: boolean = false;
  private searchWorkOrder: WorkOrder;

  private statusSearchCriteria: SearchCriterion;
  public preDefinedSearchType: number;
  public preDefinedSearchLabel: string;

  private filterScheduled: boolean = false;

  public readonly REAL_PROPERTY: string = WorkOrderDomain.REAL_PROPERTY;

  constructor(private datePipe: DmlesDatePipe,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private workOrdersService: WorkOrdersService,
              public searchUtilityService: SearchUtilityService,
              private utilService: UtilService,
              private permissionService: PermissionService,
              public sidePanelService: SidePanelService,
              private transition: Transition,
              private workOrdersApiService: WorkOrdersApiService,
              private workOrderBulkUpdateService: WorkOrderBulkUpdateService) {
  }

  public ngOnInit(): void {
    this.addHeaderButton(this.multiSelectHeaderButton);

    if (this.transition.params()) {
      this.searchRoomId = this.transition.params().searchRoomId;
      this.searchRoomNumber = this.transition.params().searchRoomNumber;
      this.searchShowDetail = this.transition.params().searchShowDetail;
      this.searchWorkOrder = this.transition.params().searchWorkOrder;
      this.filterScheduled = this.transition.params().filterScheduled;

      if (this.transition.params().preDefinedSearch) {
        this.workOrdersService.isComingFromDashboard = true;
        this.usePreDefinedSearch(this.transition.params());
      } else if (this.searchShowDetail && this.searchWorkOrder) {
        this.workOrdersService.isComingFromDashboard = false;
        this.viewWorkOrder(this.searchWorkOrder.id);
      } else if (this.searchRoomId && this.searchRoomNumber) {
        this.workOrdersService.isComingFromDashboard = false;
        this.searchInput.searchText = this.searchRoomNumber;
        this.onSearch();
      }

      this.searchRoomId = '';
      this.searchRoomNumber = '';
      this.searchShowDetail = false;
      this.searchWorkOrder = null;
    }
    if (!this.workOrdersService.isComingFromDashboard) {
      this.setDefaultSearchStatus();
    }
    this.subscribeToRefresh();
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.refreshWorkOrders$,
      this.executeWorkOrderSearch.bind(this));
  }

  public onSearch(): void {
    if (!this.searchInput.searchText && !this.preDefinedSearchLabel) {
      if (!this.workOrdersService.newWorkOrderInProgress) {
        this.notificationService.warningMsg('Please enter search criteria');
        return;
      }
    }

    if ((this.searchInput.searchText && this.searchInput.searchText.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM) || this.preDefinedSearchLabel){
      this.executeWorkOrderSearch();
    } else {
      this.notificationService.warningMsg('Search criteria must be at least ' + SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM.toString() + ' characters');
    }
  }

  private executeWorkOrderSearch(workOrderNumbers?: string[]): void {
    this.searchButtonClicked = true;
    this.isSearchLoading = true;
    this.searchInput.searchCriteria = this.buildSearchCriteria(workOrderNumbers);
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

  private buildSearchCriteria(workOrderNumbers?: string[]): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];

    if (this.qaResponseFilter.isFilterRequired()) {
      searchCriteria.push(this.qaResponseFilter.buildFilter());
    }

    if (this.qcResponseFilter.isFilterRequired()) {
      searchCriteria.push(this.qcResponseFilter.buildFilter());
    }

    if (this.isScheduledFilter.isFilterRequired()) {
      searchCriteria.push(this.isScheduledFilter.buildFilter());
    }

    if (this.isClosedFilter.isFilterRequired()) {
      searchCriteria.push(this.isClosedFilter.buildFilter());
    }

    if (this.requestDateFilter) {
      searchCriteria.push(this.requestDateFilter);
    }

    if (this.estimatedStartDateFilter) {
      searchCriteria.push(this.estimatedStartDateFilter);
    }

    if (this.reworkFilter && this.reworkFilter.isFilterRequired()) {
      const reworkSearch: SearchCriterion = new SearchCriterion();
      reworkSearch.propName = 'lastAction';
      reworkSearch.propValues = [WorkflowActionName.REWORK];
      reworkSearch.method = this.reworkFilter.isYesSelected() ? 'in' : 'nin';
      searchCriteria.push(reworkSearch);
    }

    if (this.surveyCompletedFilter.isFilterRequired()) {
      searchCriteria.push(this.surveyCompletedFilter.buildFilter());
    }

    if (this.isServiceRequestFilter.isFilterRequired()) {
      searchCriteria.push(this.isServiceRequestFilter.buildFilter());
    }

    if (this.statusSearchCriteria) {
      searchCriteria.push(this.statusSearchCriteria);
    }

    if (this.searchRoomId) {
      searchCriteria.push({
        propName: 'spaceId',
        propValues: [this.searchRoomId],
        method: 'in'
      });
    }

    if ( this.filterScheduled ) {
      searchCriteria.push({
        propName: 'status',
        propValues: [WorkflowStepName.SCHEDULED],
        method: 'nin'
      });
    }

    if (!this.utilService.isArrayNullOrEmpty(workOrderNumbers)) {
      searchCriteria.push({
        propName: 'workOrderNumber',
        propValues: workOrderNumbers,
        method: 'in'
      });
    }

    if (this.otherFilters && this.otherFilters.length) {
      this.otherFilters.forEach(filter => searchCriteria.push(filter));
    }

    const lcSearchFilters = this.searchFiltersComponent.buildFilters();

    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    this.searchUtilityService.expandFacet(searchCriteria, 'status', ['Closed', ''], 'in');
    return searchCriteria;
  }

  private mapExtraFieldsForExport(workOrders: WorkOrder[]) {
    return workOrders.map(workOrder => {

      if (workOrder.workflowState && workOrder.workflowState.workflowStepHistories
        && workOrder.workflowState.workflowStepHistories.length > 0) {
        workOrder.lastAction = workOrder.workflowState.workflowStepHistories[workOrder.workflowState.workflowStepHistories.length - 1].message;
      } else {
        workOrder.lastAction = '';
      }

      return {
        ...workOrder,
        assetRefsDisplay: this.createAssetRefsForDisplay(workOrder),
        requestDateDisplay: this.utilService.isNullOrEmpty(workOrder.requestDate) ? '' : this.datePipe.transform(workOrder.requestDate),
        estimatedDateDisplay: this.utilService.isNullOrEmpty(workOrder.estimatedStartDate) ? '' : this.datePipe.transform(workOrder.estimatedStartDate),
        isSurveyCompletedDisplay: workOrder.isSurveyCompleted ? 'Yes' : 'No',
        status: (workOrder.workflowState?.currentStep?.name || 'Closed')
      };
    });
  }

  public onSearchFilterChange(): void {
    if (this.searchButtonClicked) {
      this.onSearch();
    }
  }

  public onEstimatedStartDateRangeChange(dateFilter: SearchCriterion): void {
    this.estimatedStartDateFilter = dateFilter;
    this.onSearchFilterChange();
  }

  public onRequestDateRangeChange(dateFilter: SearchCriterion): void {
    this.requestDateFilter = dateFilter;
    this.onSearchFilterChange();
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
    this.requestDateFilter = null;
    this.estimatedStartDateFilter = null;
    this.qcResponseFilter.reset();
    this.qaResponseFilter.reset();
    this.surveyCompletedFilter.reset();
    this.isServiceRequestFilter.reset();
    this.searchFiltersComponent.clear();
    this.clearPreDefinedSearch();
  }

  public trackById(index: number, workOrder: WorkOrder): string {
    return workOrder.id;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onWorkOrderClicked($event, workOrderId: string): void {
    $event.preventDefault();
    this.viewWorkOrder(workOrderId);
  }

  public onSelectAllSwitchClick(): void {
    this.displayWorkOrders.forEach(workOrder => workOrder['selected'] = this.isAllSelected);
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.displayWorkOrders.forEach(workOrder => workOrder['selected'] = false);
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = true;
    this.addHeaderButton(this.multiViewHeaderButton);
    if (this.permissionService.checkElements(this.graphicalSearchElement)) {
      this.addHeaderButton(this.graphicalSearchHeaderButton);
    }
    if (this.permissionService.checkElements(this.bulkUpdateElement)) {
      this.addHeaderButton(this.bulkUpdateHeaderButton);
    }
    this.addHeaderButton(this.formGenerationButton);
    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = false;
    this.removeHeaderButton(this.multiViewHeaderButton);
    this.removeHeaderButton(this.graphicalSearchHeaderButton);
    this.removeHeaderButton(this.bulkUpdateHeaderButton);
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
    this.removeHeaderButton(this.formGenerationButton);
    this.unSelectAll();
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.workOrdersDataWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.workOrdersDataWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'multiView') {
      this.onMultiView();
    } else if (actionId === 'graphicalSearch') {
      this.goToGraphicalSearch();
    } else if (actionId === 'bulkUpdate') {
      this.onBulkUpdate();
    } else if (actionId === 'generateForms') {
      this.onFormGeneration();
    }
  }

  private onMultiView(): void {
    const workOrderIds: string[] = this.displayWorkOrders.filter(workOrder => workOrder['selected']).map(workOrder => workOrder.id);
    if (workOrderIds.length > 0) {
      this.workOrdersService.pagedWorkOrderIds = workOrderIds;
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: 'multi'});
    } else {
      this.notificationService.warningMsg('Please select one or more work orders');
    }
  }

  public onCreateWorkOrder(): void {
    this.workOrdersService.startNewWorkOrder();
    this.navigationService.navigateToState(RouteConstants.NEW_WORK_ORDER);
  }

  private goToGraphicalSearch(): void {
    const workOrders: WorkOrder[] = this.displayWorkOrders.filter(workOrder => workOrder['selected']);
    const roomIds: string[] = this.getSelectedRoomIds(workOrders);

    if (roomIds.length > 0) {
      this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_GRAPHICAL_SEARCH, {roomIds: roomIds});
    } else {
      this.notificationService.errorMsg('Please select a work order with at least one room.');
    }
  }

  private getSelectedRoomIds(workOrders: WorkOrder[]): string[] {
    const roomIds: string[] = [];

    for (const workOrder of workOrders) {
      if (!workOrder.spaceRefs) {
        continue;
      }

      workOrder.spaceRefs.forEach(room => {
        if (room && room.id && room.id.length > 0) {
          roomIds.push(room.id);
        }
      });
    }

    return roomIds;
  }

  private onBulkUpdate(): void {
    this.workOrderBulkUpdateService.workOrderPreDefinedSearch = this.preDefinedSearchType;
    this.workOrderBulkUpdateService.workOrders = this.displayWorkOrders.filter(workOrder => workOrder['selected']);

    if (this.workOrderBulkUpdateService.workOrders != null && this.workOrderBulkUpdateService.workOrders.length > 0) {
      this.navigationService.navigateToState(RouteConstants.WORK_ORDER_BULK_UPDATE);
    } else {
      this.notificationService.errorMsg('At least one work order is required to make a bulk update.');
    }
  }

  private onFormGeneration(): void {
    const ids = this.displayWorkOrders.filter(workOrder => workOrder['selected']).map(workOrder => workOrder.id);
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_FORM_GENERATION, {id: ids});
  }

  private createAssetRefsForDisplay(workOrder: WorkOrder): string {
    let assetRefsDisplay: string = '';

    if (!this.utilService.isArrayNullOrEmpty(workOrder.assetRefs)) {
      for (const assetRef of workOrder.assetRefs) {
        assetRefsDisplay += assetRef.identifier;
      }
      return assetRefsDisplay;
    }
  }

  private usePreDefinedSearch(params: any) {
    this.workOrdersService.isComingFromDashboard = true;

    const searchType = params.preDefinedSearch;
    this.preDefinedSearchType = searchType;
    switch (searchType) {
      case 1:
        this.activeOldWorkOrdersSearch(params.days);
        break;
      case 2:
        this.finalAcceptanceSearch();
        break;
      case 3:
        this.requiringReworkSearch();
        break;
      case 4:
        this.inQualityControlSearch();
        break;
      case 5:
        this.inQualityAssuranceSearch();
        break;
      case 6:
        this.inFollowupSearch();
        break;
      case 7:
        this.awaitingPartsSearch(params.days);
        break;
      case 8:
        this.afterBulkUpdateLoad(params.ids);
        break;
      case 9:
        this.serviceRequestCancellationRequestSearch();
        break;
      case 10:
        this.serviceRequestSubmittedRequestSearch();
        break;
      case 11:
        this.afterWorkLoadBulkUpdateLoad(params.workOrderNumbers);
        break;
      default:
        this.logger.error('Unknown predefined search');
    }
  }

  private finalAcceptanceSearch(): void {
    this.preDefinedSearchLabel = `Work Orders in Final Acceptance`;
    this.statusSearchCriteria = {
      propName: 'status',
      propValues: ['Final Acceptance'],
      method: 'in'
    };
    this.onSearch();
  }

  private inQualityControlSearch(): void {
    this.preDefinedSearchLabel = 'Work Orders in Quality Control';
    this.statusSearchCriteria = {
      propName: 'status',
      propValues: ['Quality Control'],
      method: 'in'
    };
    this.onSearch();
  }

  private inQualityAssuranceSearch(): void {
    this.preDefinedSearchLabel = 'Work Orders in Quality Assurance';
    this.statusSearchCriteria = {
      propName: 'status',
      propValues: ['Quality Assurance'],
      method: 'in'
    };
    this.onSearch();
  }

  private inFollowupSearch(): void {
    this.preDefinedSearchLabel = 'Work Orders with Followup Action';
    this.searchInput.searchText = '';
    this.statusSearchCriteria = {
      propName: 'status',
      propValues: [WorkflowStepName.CLOSED],
      method: 'nin'
    };
    this.otherFilters = [{
      propName: 'commentsDate',
      propValues: [this.utilService.getPastDate(30).toISOString()],
      method: 'gte'
    }, {
      propName: 'commentsDate',
      propValues: [this.utilService.getFutureDate(0, 0, 2).toISOString()],
      method: 'lte'
    }];
    this.onSearch();
  }

  private activeOldWorkOrdersSearch(days: number): void {
    const pastDate = this.utilService.getPastDate(days);
    pastDate.setHours(0, 0, 0, 0);
    this.preDefinedSearchLabel = `Work Orders Older Than ${days} Days`;
    this.statusSearchCriteria = {
      propName: 'status',
      propValues: [WorkflowStepName.SCHEDULED, WorkflowStepName.CLOSED, WorkflowStepName.SUBMITTED],
      method: 'nin'
    };
    this.otherFilters = [{
      propName: 'requestDate',
      propValues: [pastDate.toISOString()],
      method: 'lt'
    }];
    this.onSearch();
  }

  private requiringReworkSearch(): void {
    this.preDefinedSearchLabel = 'Work Orders Requiring Rework';
    this.reworkFilter.selectedValue = 'Yes';
    this.executeWorkOrderSearch();
  }

  private setDefaultSearchStatus() {
    this.statusSearchCriteria = {
      propName: 'status',
      propValues: [WorkflowStepName.SCHEDULED],
      method: 'nin'
    };
  }

  private awaitingPartsSearch(days: number): void {
    this.clearPreDefinedSearch();
    this.preDefinedSearchLabel = `Work Orders Awaiting Parts for ${days} days or more`;
    this.statusSearchCriteria = {
      propName: 'lastAction',
      propValues: [WorkflowActionName.AWAITING_PARTS],
      method: 'in'
    };
    this.otherFilters = [{
      propName: 'currentStepEntryDate',
      propValues: [this.utilService.getPastDate(days).toISOString()],
      method: 'lt'
    }];
    this.onSearch();
  }

  private clearPreDefinedSearch(): void {
    this.workOrdersService.isComingFromDashboard = false;
    this.otherFilters = null;
    this.preDefinedSearchLabel = null;
    this.reworkFilter.selectedValue = 'All';
    this.setDefaultSearchStatus();
  }

  private afterBulkUpdateLoad(workOrderIds: string[]): void {
    this.removeHeaderButton(this.multiSelectHeaderButton);
    this.onMultiSelect();
    if (this.displayWorkOrders) {
      this.displayWorkOrders.filter(workOrder => workOrderIds.includes(workOrder.id)).forEach(workOrder => workOrder['selected'] = true);
    }
  }

  private afterWorkLoadBulkUpdateLoad(workOrderNumbers: string[]): void {
    this.removeHeaderButton(this.multiSelectHeaderButton);
    this.onMultiSelect();
    this.executeWorkOrderSearch(workOrderNumbers);
  }

  private serviceRequestCancellationRequestSearch() {
    this.clearPreDefinedSearch();
    this.preDefinedSearchLabel = `Service Requests: Cancellation Requests`;
    this.statusSearchCriteria = {
      propName: 'lastAction',
      propValues: [WorkflowActionName.REQUEST_CANCEL],
      method: 'in'
    };
    this.onSearch();
  }

  private serviceRequestSubmittedRequestSearch() {
    this.clearPreDefinedSearch();
    this.preDefinedSearchLabel = `Service Requests: Submitted Requests`;
    this.statusSearchCriteria = {
      propName: 'status',
      propValues: [WorkflowStepName.SUBMITTED],
      method: 'in'
    };
    this.onSearch();
  }

  private viewWorkOrder(workOrderId: string) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: workOrderId});
  }

  public onFilterClick(domain: string) {
    if (domain === WorkOrderDomain.MEDICAL_EQUIPMENT) {
      this.navigationService.navigateToState(RouteConstants.MEDICAL_EQUIPMENT_WORK_ORDER_SEARCH);
    } else {
      this.navigationService.navigateToState(RouteConstants.WORK_ORDER_CORE_SEARCH);
    }
  }

  public getSearchTextPlaceholder(): string {
    return this.isClosedFilter.isYesSelected() ? "Enter search text by Work Order #, Legacy Identifier" : "Enter search text by Work Order #, Legacy Identifier, Priority, Site, Facility, Facility #, Requester, Subject, Classification, or Status";
  }
}
