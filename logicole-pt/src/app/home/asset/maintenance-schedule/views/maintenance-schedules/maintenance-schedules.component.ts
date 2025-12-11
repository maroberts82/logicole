import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcYesNoFilterComponent} from '@lc-common-components';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '../../../../../services/core';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {UtilService} from '../../../../../services/util.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchCategoryModel} from '../../../../../models/search-category.model';
import {takeUntil} from 'rxjs/operators';
import {ScheduleSummary} from '../../models/schedule-summary.model';
import {ElementConstants, RouteConstants} from '../../../../../constants';
import {MaintenanceProcedureService} from '../../../maintenance-procedures/services/maintenance-procedure.service';
import {SearchInput} from '../../../../../models/search-input.model';
import {LcDateRangeFilterComponent} from '../../../../../common-components/lc-search/lc-date-range-filter/lc-date-range-filter.component';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {MaintenanceScheduleBulkUpdateService} from '../../services/maintenance-schedule-bulk-update.service';
import {RecurrenceType} from '../../../../../models/recurrence/recurrence-type.model';
import {LcDataWrapperHelperService} from '../../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-maintenance-schedules',
  templateUrl: './maintenance-schedules.component.html'
})
export class MaintenanceSchedulesComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public searchButtonClicked: boolean;
  public createScheduleElement: string = ElementConstants.ASSET_MAINTENANCE_NON_ASSET_SCHEDULE_CREATE;
  public maintenanceSchedulesPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public isMultiSelectEnabled: boolean = false;
  public bulkUpdateElement: string = ElementConstants.ASSET_MAINTENANCE_SCHEDULES_BULK_UPDATE;

  @ViewChild('schedulesDataWrapper', {static: true})
  public schedulesDataWrapper: LcDataWrapperComponent;
  public schedulesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'schedulesDataWrapper',
    title: 'Maintenance Schedules',
    headerButtons: [],
    dataFields: [
      {label: 'Schedule Identifier', name: 'scheduleIdentifier', sortable: true, filterable: true, exportable: true},
      {
        label: 'Procedure Identifier',
        name: 'maintenanceProcedureRef.procedureIdentifier',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Equipment/Group Identifier', name: 'assetRefsDisplay', sortable: true, filterable: true, exportable: true},
      {
        label: 'Quality Assurance',
        name: 'isQualityAssuranceDisplay',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Site Name', name: 'siteRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Facility Name', name: 'facilityRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Facility Number', name: 'facilityRef.facilityNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Quality Control', name: 'isQualityControlDisplay', sortable: true, filterable: true, exportable: true},
      {
        label: 'Business Name',
        name: 'scheduleBusinessContact.businessContactRef.name',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Start Date', name: 'startDateDisplay', sortable: true, filterable: true, exportable: true},
      {label: 'End Date', name: 'endDateDisplay', sortable: true, filterable: true, exportable: true},
      {label: 'Recurrence', name: 'recurrenceDisplay', sortable: false, filterable: false, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'maintenance-schedules'
    },
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: true
  };
  public isSearching = false;

  public searchOptionsCollapsed: boolean = false;
  public searchFacets: Array<FacetConfigurationAndOptions> = [
    {
      config: {
        displayLabel: 'Frequency',
        aggregationIdentifier: 'recurrenceType',
        elasticSearchFieldName: 'recurrenceType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Business Name',
        aggregationIdentifier: 'scheduleBusinessName',
        elasticSearchFieldName: 'scheduleBusinessName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Contact Name',
        aggregationIdentifier: 'scheduleBusinessPersonnelFullName',
        elasticSearchFieldName: 'scheduleBusinessPersonnelFullName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Shop',
        aggregationIdentifier: 'skillName',
        elasticSearchFieldName: 'skillName',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Labor/Service Project Center',
        aggregationIdentifier: 'laborFundProgram',
        elasticSearchFieldName: 'laborFundProgram',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Labor/Service Expense Center',
        aggregationIdentifier: 'laborFundExpense',
        elasticSearchFieldName: 'laborFundExpense',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Labor/Service Comm Class/EOR',
        aggregationIdentifier: 'laborFundCommodity',
        elasticSearchFieldName: 'laborFundCommodity',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Material Project Center',
        aggregationIdentifier: 'materialFundProgram',
        elasticSearchFieldName: 'materialFundProgram',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Material Expense Center',
        aggregationIdentifier: 'materialFundExpense',
        elasticSearchFieldName: 'materialFundExpense',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Material Comm Class/EOR',
        aggregationIdentifier: 'materialFundCommodity',
        elasticSearchFieldName: 'materialFundCommodity',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }, {
      config: {
        displayLabel: 'Legacy Identifier',
        aggregationIdentifier: 'legacyRequirementIdentifier',
        elasticSearchFieldName: 'legacyRequirementIdentifier',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFilter: LcSearchFiltersComponent;
  @ViewChild('qaRequiredFilter', {static: true})
  public qaResponseFilter: LcYesNoFilterComponent;
  @ViewChild('qcRequiredFilter', {static: true})
  public qcResponseFilter: LcYesNoFilterComponent;
  @ViewChild('startDateFilter', {static: true})
  public startDateFilter: LcDateRangeFilterComponent;
  @ViewChild('endDateFilter', {static: true})
  public endDateFilter: LcDateRangeFilterComponent;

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
    icon: 'fas fa-times',
    tooltipSettings: {
      text: '',
      placement: 'right',
      ariaLabel: 'Cancel Multi-Select'
    }
  };
  private multiViewHeaderButton: LcHeaderButton = {
    actionId: 'multiView',
    text: 'View Selected',
    icon: 'fas fa-eye',
    tooltipSettings: {
      text: '',
      placement: 'right',
      ariaLabel: 'View Selected Maintenance Schedules'
    }
  };
  private bulkUpdateHeaderButton: LcHeaderButton = {
    actionId: 'bulkUpdate',
    text: 'Bulk Update',
    icon: 'fas fa-edit'
  };

  public readonly ASSET_MAINTENANCE_SCHEDULES = ElementConstants.ASSET_MAINTENANCE_SCHEDULES;

  constructor(private dataWrapperHelperService: LcDataWrapperHelperService,
              private stateNavigationService: StateNavigationService,
              private notificationService: NotificationService,
              public maintenanceScheduleService: MaintenanceScheduleService,
              public maintenanceScheduleBulkUpdateService: MaintenanceScheduleBulkUpdateService,
              private utilService: UtilService,
              public sidePanelService: SidePanelService,
              private searchUtilityService: SearchUtilityService,
              private navigationService: StateNavigationService,
              private maintenanceProcedureService: MaintenanceProcedureService,
              private datePipe: DmlesDatePipe,
              private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.dataWrapperHelperService.addHeaderButton(this.schedulesDataWrapperSettings, this.multiSelectHeaderButton);
    this.subscribeToRefresh();
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceScheduleService.schedulesUpdated$,
      this.onSearch.bind(this));
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceScheduleBulkUpdateService.refreshMaintenanceSchedules$,
      this.onSearch.bind(this));
  }

  public onSearch(search?: string): void {
    const justCreatedOrUpdatedSchedule: boolean =
      (this.maintenanceScheduleService.schedulesUpdated$ && this.maintenanceScheduleService.schedulesUpdated$.getValue() === true);

    const serviceSearchInputTextIsPopulated: boolean =
      (this.maintenanceScheduleService.searchInput && this.maintenanceScheduleService.searchInput.searchText &&
        !this.utilService.isStringNullOrEmpty(this.maintenanceScheduleService.searchInput.searchText));

    let newSearchString: string = null;

    if (!this.utilService.isNullOrUndefined(search)) {
      newSearchString = search;
    } else if (justCreatedOrUpdatedSchedule || serviceSearchInputTextIsPopulated) {
      newSearchString = this.maintenanceScheduleService.searchInput.searchText;
    }

    if (this.utilService.isStringNullOrEmpty(newSearchString)) {
      if (!justCreatedOrUpdatedSchedule) {
        this.notificationService.warningMsg('Please enter search criteria');
      }
      return;
    }

    this.maintenanceScheduleService.searchInput.searchText = newSearchString;
    this.searchButtonClicked = true;
    this.isSearching = true;
    this.maintenanceScheduleService.findSchedules(this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        response.results = this.mapExtraFieldsForExport(response.results);
        this.reSelectValues(response.results);
        this.maintenanceScheduleService.displayData = response.results;
        this.updateSearchFilters(response.aggregations);
        this.loadDataWrapper();
        this.isSearching = false;
      });
  }

  private loadDataWrapper(): void {
    this.schedulesDataWrapper.populateDataList(this.maintenanceScheduleService.displayData);
    this.searchFilter.updateSearchFilters(this.maintenanceScheduleService.searchFilters, 0);
  }

  public onSearchFilterChange(): void {
    if (this.searchButtonClicked) {
      this.onSearch();
    }
  }

  private buildSearchCriteria(): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];

    if (this.qaResponseFilter.isFilterRequired()) {
      searchCriteria.push(this.qaResponseFilter.buildFilter());
    }

    if (this.qcResponseFilter.isFilterRequired()) {
      searchCriteria.push(this.qcResponseFilter.buildFilter());
    }

    if (this.startDateFilter.isFilterRequired()) {
      searchCriteria.push(this.startDateFilter.buildFilter());
    }

    if (this.endDateFilter.isFilterRequired()) {
      searchCriteria.push(this.endDateFilter.buildFilter());
    }

    const lcSearchFilters = this.searchFilter.buildFilters();
    return searchCriteria.concat(this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters));
  }

  private mapExtraFieldsForExport(schedules: ScheduleSummary[]) {
    return schedules.map(schedule => {
      return {
        ...schedule,
        assetRefsDisplay: this.createAssetRefsForDisplay(schedule),
        isQualityAssuranceDisplay: schedule.isQualityAssuranceRequired ? 'Yes' : 'No',
        isQualityControlDisplay: schedule.isQualityControlRequired ? 'Yes' : 'No',
        startDateDisplay: this.utilService.isNullOrEmpty(schedule.startDate) ? '' : this.datePipe.transform(schedule.startDate),
        endDateDisplay: this.utilService.isNullOrEmpty(schedule.endDate) ? '' : this.datePipe.transform(schedule.endDate),
        recurrenceDisplay: this.getRecurrenceDisplay(schedule)
      };
    });
  }

  private createAssetRefsForDisplay(schedule: ScheduleSummary): string {
    let assetRefsDisplay: string = '';

    if (schedule.assetGroupRef && schedule.assetGroupRef.assetGroupName) {
      return schedule.assetGroupRef.assetGroupName;
    }

    if (!this.utilService.isArrayNullOrEmpty(schedule.assetRefs)) {
      for (const assetRef of schedule.assetRefs) {
        assetRefsDisplay += assetRef.identifier;
      }
    }
    return assetRefsDisplay;
  }

  private getRecurrenceDisplay(schedule: ScheduleSummary): string {
    if (this.utilService.isNullOrEmpty(schedule)) {
      return '';
    } else {
      const startDate: Date = new Date(schedule.startDate);
      let recurrenceDisplay: string = '';

      switch (schedule.recurrence.recurrenceType) {
        case RecurrenceType.ANNUALLY:
          recurrenceDisplay = 'Recur every ' + schedule.recurrence.recurEvery + ' year(s) on ' + (startDate.getMonth() + 1) + '/' + startDate.getDate();
          break;

        case RecurrenceType.MONTHLY:
          recurrenceDisplay = 'Recur every ' + schedule.recurrence.recurEvery + ' month(s) on Day ' + startDate.getDate();
          break;

        case RecurrenceType.WEEKLY:
          recurrenceDisplay = 'Recur every  ' + schedule.recurrence.recurEvery + ' week(s) on: ' + this.getDaysList(schedule);
          break;

        case RecurrenceType.DAILY:
          recurrenceDisplay = 'Recur every:  ' + this.getDaysList(schedule);
          break;

        default:
          recurrenceDisplay = '';
          break;
      }
      return recurrenceDisplay;
    }
  }

  private getDaysList(schedule: ScheduleSummary): string {
    let days: string = '';
    if (schedule.recurrence && schedule.recurrence.selectedDaysOfWeek) {
      schedule.recurrence.selectedDaysOfWeek.forEach(day => {
        days += day.charAt(0).toUpperCase() + day.slice(1).toLowerCase() + ', ';
      });
    }
    return (days.length > 2) ? days.substring(0, days.length - 2) : '-';
  }

  private updateSearchFilters(aggregations: Array<SearchCategoryModel<ScheduleSummary>>): void {
    this.maintenanceScheduleService.searchFilters = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
  }

  public onClearSearchInput(): void {
    this.maintenanceScheduleService.searchInput = new SearchInput();
    this.qaResponseFilter.reset();
    this.qcResponseFilter.reset();
    this.startDateFilter.reset();
    this.endDateFilter.reset();
    this.searchButtonClicked = false;
    this.searchFilter.clear();
    this.schedulesDataWrapper.populateDataList([]);
  }

  public trackByScheduleIdentifier(index: number, summary: ScheduleSummary): string {
    return summary.scheduleIdentifier;
  }

  public updateDisplayData(data: ScheduleSummary[]): void {
    this.maintenanceScheduleService.displayData = data || [];
  }

  public ngOnDestroy(): void {
    this.maintenanceScheduleService.searchInput.searchText = null;
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onScheduleClicked($event: Event, scheduleSummary: ScheduleSummary): void {
    $event.preventDefault();
    this.displaySelectedSchedules([scheduleSummary]);
  }

  public onNewNonAssetSchedule(): void {
    this.maintenanceScheduleService.schedules = [];
    this.navigationService.navigateTo(RouteConstants.ASSET_MAINTENANCE_SCHEDULES_NEW_NON_ASSET_SCHEDULE);
  }

  public onHeaderButtonClicked(actionId: string) {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'multiView') {
      this.onMultiView();
    } else if (actionId === 'bulkUpdate') {
      this.onBulkUpdate();
    }
  }

  private onMultiView(): void {
    const schedules: ScheduleSummary[] = this.maintenanceScheduleService.displayData.filter(schedules => schedules['selected']);
    this.displaySelectedSchedules(schedules);
  }

  private displaySelectedSchedules(schedules: ScheduleSummary[]): void {
    if (schedules.length > 0) {
      const ids: string[] = [];
      schedules.forEach(schedule => ids.push(schedule.id));

      this.maintenanceScheduleService.findSchedulesByIds(ids).pipe(
        takeUntil(this.destroy$)
      ).subscribe(schedules => {
        this.maintenanceScheduleService.schedules = schedules;
        this.maintenanceScheduleService.openScheduleDetail(0);
        this.navigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_SCHEDULES_DETAIL);
      });
    } else {
      this.notificationService.warningMsg('Please select one or more procedures');
    }
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.dataWrapperHelperService.addHeaderButton(this.schedulesDataWrapperSettings, this.multiViewHeaderButton);

    if (this.permissionService.checkElements(this.bulkUpdateElement)) {
      this.dataWrapperHelperService.addHeaderButton(this.schedulesDataWrapperSettings, this.bulkUpdateHeaderButton);
    }

    this.dataWrapperHelperService.addHeaderButton(this.schedulesDataWrapperSettings, this.cancelMultiSelectHeaderButton);
    this.dataWrapperHelperService.removeHeaderButton(this.schedulesDataWrapperSettings, this.multiSelectHeaderButton);
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.dataWrapperHelperService.removeHeaderButton(this.schedulesDataWrapperSettings, this.multiViewHeaderButton);
    this.dataWrapperHelperService.removeHeaderButton(this.schedulesDataWrapperSettings, this.bulkUpdateHeaderButton);
    this.dataWrapperHelperService.removeHeaderButton(this.schedulesDataWrapperSettings, this.cancelMultiSelectHeaderButton);
    this.dataWrapperHelperService.addHeaderButton(this.schedulesDataWrapperSettings, this.multiSelectHeaderButton);
    this.unSelectAll();
  }

  public onSelectAllSwitchClick(): void {
    this.maintenanceScheduleService.displayData.forEach(proc => proc['selected'] = this.maintenanceScheduleService.isAllSelected);
  }

  private unSelectAll(): void {
    this.maintenanceScheduleService.isAllSelected = false;
    this.onSelectAllSwitchClick();
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  private onBulkUpdate(): void {
    const schedules: ScheduleSummary[] = this.maintenanceScheduleService.displayData.filter(schedules => schedules['selected']);
    this.maintenanceScheduleBulkUpdateService.resetFields();
    if (schedules.length > 0) {
      this.maintenanceScheduleBulkUpdateService.schedules = schedules;
      this.navigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_SCHEDULES_BULK_UPDATE);
    } else {
      this.notificationService.warningMsg('Please select one or more procedures');
    }
  }

  private reSelectValues(results: ScheduleSummary[]) {
    results.forEach(result => {
      const record = this.maintenanceScheduleService.displayData.find((displayRecord: ScheduleSummary) => displayRecord.id === result.id);
      if (record) {
        result['selected'] = record['selected'];
      }
    });
    return results;
  }
}
