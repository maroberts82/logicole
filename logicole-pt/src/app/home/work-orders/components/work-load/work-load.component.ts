import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkLoadSummary} from '../../models/work-load-summary.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {WorkLoadSearchCriteria} from '../../models/work-load-search-criteria.model';
import {Installation} from '../../../real-property/models/installation.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {takeUntil, tap} from 'rxjs/operators';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {WorkLoadFilters} from '../../models/work-load-filters.model';
import {WorkLoadTotals} from '../../models/work-load-totals.model';
import {Site} from '../../../real-property/models/site.model';
import {FrequencyRef} from '../../../asset/maintenance-procedures/models/frequency-ref.model';
import {BusinessContactSearch} from '../../../utilities/business-contacts/models/business-contact-search.model';
import {WorkOrderBulkUpdateService} from '../../services/work-order-bulk-update.service';
import {NgForm} from '@angular/forms';
import {CurrencyPipe} from '@angular/common';
import {WorkLoadBulkUpdateService} from '../../services/work-load-bulk-update.service';
import {MaintenanceProcedureRef} from '../../../asset/maintenance-procedures/models/maintenance-procedure-ref.model';
import {ScheduleRef} from '../../../asset/asset-management/models/schedule-ref.model';
import {WindowService} from '../../../../services/window.service';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'lc-work-load',
  templateUrl: './work-load.component.html'
})
export class WorkLoadComponent implements OnInit, OnDestroy {

  // Site and Facility are currently not supported for presetSearchCriteria
  @Input()
  public apiEndpoint: string = 'getWorkLoadSummary';
  @Input()
  public presetSearchCriteria: WorkLoadSearchCriteria = new WorkLoadSearchCriteria();
  @Input()
  public availableFilters: WorkLoadFilters;
  @Input()
  public bulkUpdateRoute: RouteInfo = RouteConstants.WORK_LOAD_BULK_UPDATE;

  private defaultAvailableFilters: WorkLoadFilters = {
    dateRange: true,
    installation: true,
    site: true,
    facility: true,
    businessContact: true,
    frequency: true
  };

  @Input()
  public readOnlyFilters: WorkLoadFilters;

  private defaultReadOnlyFilters: WorkLoadFilters = {
    dateRange: false,
    installation: false,
    site: false,
    facility: false,
    businessContact: false,
    frequency: false
  };

  @Input()
  public requiredFilters: WorkLoadFilters;

  private defaultRequiredFilters: WorkLoadFilters = {
    dateRange: true,
    installation: true,
    site: false,
    facility: false,
    businessContact: false,
    frequency: false
  };


  private destroy$: Subject<boolean> = new Subject<boolean>();
  public searchButtonClicked: boolean;

  public displayData: WorkLoadSummary[];
  public filteredSortedData: WorkLoadSummary[];
  public exportDataList: any[] = [];
  public monthYears: WorkLoadTotals[];
  public totals: WorkLoadTotals = new WorkLoadTotals();

  @ViewChild(NgForm, {static: true})
  public workLoadSearchForm: NgForm;
  @ViewChild('workLoadDataWrapper', {static: true})
  public workLoadDataWrapper: LcDataWrapperComponent;
  public workLoadDataWrapperSettings: LcDataWrapperSettings = {
    id: 'workLoadDataWrapper',
    title: 'Work Load Summary',
    dataFields: [
      {
        label: 'Schedule Type',
        name: 'maintenanceProcedureRef.procedureType',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {
        label: 'Procedure Identifier',
        name: 'maintenanceProcedureRef.procedureIdentifier',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Equipment Identifier', name: 'assetDisplay', sortable: true, filterable: true, exportable: true},
      {
        label: 'Business Name',
        name: 'scheduleBusinessContact.businessContactRef.name',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Contact', name: 'contactDisplay', sortable: true, filterable: true, exportable: true},
      {label: 'Shop', name: 'maintenanceProcedureRef.skillRef.name', sortable: true, filterable: true, exportable: true},
      {
        label: 'Frequency',
        name: 'maintenanceProcedureRef.frequencyRef.name',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Scheduled Date', name: 'estimatedStartDateDisplay', sortable: true, filterable: true, exportable: true},
      {
        label: 'Est. Labor Hours',
        name: 'maintenanceProcedureRef.estimatedLaborHours',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Est. Cost', name: 'estimatedCostDisplay', sortable: true, filterable: true, exportable: true},
      {
        label: 'Schedule Identifier',
        name: 'scheduleIdentifierDisplay',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Site', name: 'siteRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Facility Name', name: 'facilityRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Nomenclature', name: 'nomenclatureDisplay', sortable: true, filterable: true, exportable: true},
      {label: 'Defer', name: 'isDeferredDisplay', sortable: true, filterable: true, exportable: true},
      {
        label: 'Section Inspection',
        name: 'isSectionInspectionDisplay',
        sortable: true,
        filterable: true,
        exportable: true
      }
    ],
    headerButtons: [],
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'workLoadSummary',
      columns: [
        {header: 'Schedule Type', fieldName: 'maintenanceProcedureRef.procedureType'},
        {header: 'Procedure Identifier', fieldName: 'maintenanceProcedureRef.procedureIdentifier'},
        {header: 'Equipment Identifier', fieldName: 'assetDisplay'},
        {header: 'Business Name', fieldName: 'scheduleBusinessContact.businessContactRef.name'},
        {header: 'Contact', fieldName: 'contactDisplay'},
        {header: 'Shop', fieldName: 'maintenanceProcedureRef.skillRef.name'},
        {header: 'Frequency', fieldName: 'maintenanceProcedureRef.frequencyRef.name'},
        {header: 'Scheduled Date', fieldName: 'estimatedStartDateDisplay'},
        {header: 'Est. Labor Hours', fieldName: 'maintenanceProcedureRef.estimatedLaborHours'},
        {header: 'Est. Cost', fieldName: 'estimatedCostDisplay'},
        {header: 'Schedule Identifier', fieldName: 'scheduleIdentifierDisplay'},
        {header: 'Site', fieldName: 'siteRef.name'},
        {header: 'Facility Name', fieldName: 'facilityRef.name'},
        {header: 'Nomenclature', fieldName: 'nomenclatureDisplay'},
        {header: 'Defer', fieldName: 'isDeferredDisplay'},
        {header: 'Section Inspection', fieldName: 'isSectionInspectionDisplay'}
        ],
      exportAsExcelCsv: true
    }
  };

  public isSearching: boolean = false;
  public isSitesLoading: boolean = false;
  public isFacilitiesLoading: boolean = false;
  public isInstallationsLoading: boolean = false;
  public isFrequencyRefsLoading: boolean = false;
  public isBusinessContactsLoading: boolean = false;
  public isScheduleIdentifierLoading: boolean = false;
  public isProcedureIdentifierLoading: boolean = false;
  public searchOptionsCollapsed: boolean = false;

  public installations: Array<Installation> = [];
  public sites: Array<Site> = [];
  public facilities: Array<FacilitySummary> = [];
  public frequencyOptions: Array<FrequencyRef> = [];
  public businessContactOptions: Array<BusinessContactSearch> = [];
  public scheduleIdentifierOptions: ScheduleRef[] = [];
  public procedureIdentifierOptions: MaintenanceProcedureRef[] = [];

  public selectedBusinessContact: BusinessContactSearch;
  public selectedFrequency: FrequencyRef;
  public selectedInstallation: Installation;
  public selectedSite: Site;
  public selectedFacility: FacilitySummary;
  public selectedDateRange: Date[];
  public selectedScheduleIdentifier: ScheduleRef;
  public selectedProcedureIdentifier: MaintenanceProcedureRef;

  public canBulkUpdate: boolean = false;
  public isMultiSelectEnabled: boolean = false;
  public isAllSelected: boolean;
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
    icon: 'fas fa-times',
    tooltipSettings: {
      text: 'Cancel Multi Select',
      placement: 'top',
      ariaLabel: 'Cancel Multi Select'
    }
  };
  private bulkUpdateHeaderButton: LcHeaderButton = {
    actionId: 'bulkUpdate',
    text: 'Bulk Update',
    icon: 'fas fa-edit',
    tooltipSettings: {
      text: 'Bulk Update Workload',
      placement: 'top',
      ariaLabel: 'Bulk Update Workload'
    }
  };

  constructor(private stateNavigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public sidePanelService: SidePanelService,
              private searchUtilityService: SearchUtilityService,
              private navigationService: StateNavigationService,
              private workOrdersService: WorkOrdersService,
              private workOrdersApiService: WorkOrdersApiService,
              private workOrderBulkUpdateService: WorkOrderBulkUpdateService,
              private workLoadBulkUpdateService: WorkLoadBulkUpdateService,
              private datePipe: DmlesDatePipe,
              private currencyPipe: CurrencyPipe,
              private permissionService: PermissionService,
              private windowService: WindowService) {
  }

  public ngOnInit(): void {
    if (!this.readOnlyFilters){
      this.readOnlyFilters = this.defaultReadOnlyFilters;
    }

    if (!this.availableFilters){
      this.availableFilters = this.defaultAvailableFilters;
    }

    if (!this.requiredFilters) {
      this.requiredFilters = this.defaultRequiredFilters;
    }

    this.canBulkUpdate = this.permissionService.checkElements(ElementConstants.WORK_LOAD_FOR_NEXT_MONTH_BULK_UPDATE);

    if (this.canBulkUpdate) {
      this.addHeaderButton(this.multiSelectHeaderButton);
    }

    this.loadFrequencyRefs();
    this.loadBusinessContacts();
    this.loadInstallations();
    this.setDateRangeToPreset();

    if (this.isWorkLoadSearchValid()) {
      this.onSearch();
    }

    this.subscribeToRefresh();
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.refreshWorkOrders$,
      this.onSearch.bind(this));
  }

  public onSearch(filterChange?: boolean): void {
    this.searchButtonClicked = true;
    this.isSearching = true;

    if (!this.isWorkLoadSearchValid(!filterChange)) {
      return;
    }

    this.workOrdersApiService.getWorkLoadSummary(this.apiEndpoint, this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe(workOrderSummaries => {
        this.displayData = workOrderSummaries;
        this.calculateTotals();
        this.workLoadDataWrapper.populateDataList(this.mapDisplayFields(workOrderSummaries));
        this.isSearching = false;
      });
  }

  private mapDisplayFields(workOrders: WorkLoadSummary[]) {
    return workOrders.map(workOrder => {
      return {
        ...workOrder,
        assetDisplay: this.createAssetRefsForDisplay(workOrder),
        contactDisplay: workOrder.scheduleBusinessContact.personnel ?
          workOrder.scheduleBusinessContact.personnel.contact.firstName + ' ' + workOrder.scheduleBusinessContact.personnel.contact.lastName : '',
        estimatedStartDateDisplay: this.datePipe.transform(workOrder.estimatedStartDate),
        estimatedCostDisplay: this.currencyPipe.transform(this.determineEstimatedCost(workOrder)),
        scheduleIdentifierDisplay: workOrder.scheduleRef.scheduleIdentifier,
        nomenclatureDisplay: (workOrder.assetRefs !== null && workOrder.assetRefs.length > 0) ?
          workOrder.assetRefs[0].nomenclatureRef.nomenclatureCode + ' - ' + workOrder.assetRefs[0].nomenclatureRef.nomenclatureText : '',
        isDeferredDisplay: workOrder.isDeferred ? 'Yes' : 'No',
        isSectionInspectionDisplay: workOrder.isSectionInspection ? 'Yes' : 'No',
      };
    });
  }

  private determineEstimatedCost(workOrder: WorkLoadSummary): number {
    let costForDisplay = 0;

    if (!workOrder.isDeferred && workOrder.estimatedCostSummary && workOrder.estimatedCostSummary.total) {
      costForDisplay = workOrder.estimatedCostSummary.total;
    }

    return costForDisplay;
  }

  private isWorkLoadSearchValid(showErrors?: boolean): boolean {
    let validForm = true;
    let errorMessages: string = '';

    if (this.availableFilters.dateRange && (this.selectedDateRange == null || this.selectedDateRange.length < 2)) {
      errorMessages += 'A scheduled date range is required.';
      validForm = false;
    } else if (this.workLoadSearchForm.invalid) {
      errorMessages += this.utilService.getFormValidationError(this.workLoadSearchForm);
      validForm = false;
    }

    if (!validForm && showErrors) {
      this.notificationService.errorMsgWithHtml(errorMessages);
    }

    return validForm;
  }

  public onSearchFilterChange(): void {
    if (this.searchButtonClicked) {
      this.onSearch(true);
    }
  }

  private buildSearchCriteria(): WorkLoadSearchCriteria {
    const searchCriteria: WorkLoadSearchCriteria = new WorkLoadSearchCriteria();

    if (this.selectedDateRange) {
      searchCriteria.fromDate = this.selectedDateRange.length > 0 ? this.selectedDateRange[0] : null;
      searchCriteria.toDate = this.selectedDateRange.length > 1 ? this.selectedDateRange[1] : null;
    }

    if (this.selectedFrequency) {
      searchCriteria.frequencyId = this.selectedFrequency.id;
    }

    if (this.selectedBusinessContact) {
      searchCriteria.businessContactId = this.selectedBusinessContact.id;
    }

    if (this.selectedInstallation) {
      searchCriteria.installationId = this.selectedInstallation.id;
    }

    if (this.selectedSite) {
      searchCriteria.siteId = this.selectedSite.id;
    }

    if (this.selectedFacility) {
      searchCriteria.facilityId = this.selectedFacility.id;
    }

    if (this.selectedScheduleIdentifier) {
      searchCriteria.scheduleIdentifier = this.selectedScheduleIdentifier.scheduleIdentifier;
    }

    if (this.selectedProcedureIdentifier) {
      searchCriteria.procedureIdentifier = this.selectedProcedureIdentifier.procedureIdentifier;
    }

    this.workLoadBulkUpdateService.workLoadSearchCriteria = searchCriteria;
    if (this.apiEndpoint === 'getWorkLoadSummaryForNextMonth') {
      this.workLoadBulkUpdateService.workLoadSearchCriteria.nextMonth = true;
    }

    return searchCriteria;
  }

  private createAssetRefsForDisplay(workOrder: WorkLoadSummary): string {
    let assetRefsDisplay: string = '';
    if (!this.utilService.isNullOrEmpty(workOrder.assetGroupRef)) {
      assetRefsDisplay = workOrder.assetGroupRef.assetGroupName;
    } else {
      for (const assetRef of workOrder.assetRefs) {
        assetRefsDisplay += assetRef.identifier;
      }
    }
    return assetRefsDisplay;
  }

  public onClearSearchInput(): void {
    this.loadInstallations();
    this.selectedBusinessContact = null;
    this.selectedFrequency = null;
    this.selectedDateRange = null;
    this.searchButtonClicked = false;
    this.workLoadDataWrapper.populateDataList([]);
    this.displayData = [];

    this.clearTotals();
    this.setPresets();
  }

  private clearTotals(): void {
    this.totals = new WorkLoadTotals();
    this.monthYears = [];
  }

  public trackById(index: number, summary: WorkLoadSummary): string {
    return summary.id;
  }

  private calculateTotals(): void {
    const monthYearSet: Map<string, WorkLoadTotals> = new Map();
    this.monthYears = [];
    this.totals = new WorkLoadTotals();
    this.exportDataList = this.utilService.sortResults(this.exportDataList, 'estimatedStartDate', true);

    for (const workOrder of this.exportDataList) {
      if (!workOrder.estimatedStartDate) {
        continue;
      }

      const month = workOrder.estimatedStartDate.getMonth();
      const year = workOrder.estimatedStartDate.getFullYear();
      const monthYear = '' + month + year;
      let estimatedLaborHours = 0;
      let estimatedCost = 0;

      if (!workOrder.isDeferred && workOrder.estimatedCostSummary && workOrder.estimatedCostSummary.total) {
        estimatedCost = workOrder.estimatedCostSummary.total;
      }

      if (workOrder.maintenanceProcedureRef && workOrder.maintenanceProcedureRef.estimatedLaborHours) {
        estimatedLaborHours = workOrder.maintenanceProcedureRef.estimatedLaborHours;
      }

      let monthYearTotals: WorkLoadTotals = monthYearSet.get(monthYear);

      if (!monthYearTotals) {
        monthYearTotals = new WorkLoadTotals();
        monthYearTotals.startDate = workOrder.estimatedStartDate;
        monthYearSet.set(monthYear, monthYearTotals);
        this.monthYears.push(monthYearTotals);
      }

      monthYearTotals.count++;
      monthYearTotals.cost += estimatedCost;
      monthYearTotals.laborHours += estimatedLaborHours;

      this.totals.count++;
      this.totals.cost += estimatedCost;
      this.totals.laborHours += estimatedLaborHours;
    }

    const workOrderTotalSummary = new WorkLoadSummary();
    workOrderTotalSummary.maintenanceProcedureRef.estimatedLaborHours = this.totals.laborHours;

    if (this.utilService.isNullOrUndefined(this.exportDataList)) {
      this.exportDataList = [];
    }

    this.exportDataList.push({
      ...workOrderTotalSummary,
      ['maintenanceProcedureRef.procedureType']: 'Projected # of WOs / Labor Hours / Cost Grand Total',
      ['maintenanceProcedureRef.procedureIdentifier']: this.totals.count,
      assetDisplay: '',
      ['scheduleBusinessContact.businessContactRef.name']: '',
      contactDisplay: '',
      ['skillRef.name']: '',
      ['frequencyRef.name']: '',
      estimatedStartDateDisplay: '',
      estimatedCostDisplay: this.currencyPipe.transform(this.totals.cost),
      scheduleIdentifierDisplay: '',
      ['siteRef.name']: '',
      ['facilityRef.name']: '',
      nomenclatureDisplay: '',
      isDeferredDisplay: '',
      isSectionInspectionDisplay: ''
    });
  }

  public updateDisplayData(data: WorkLoadSummary[]): void {
    this.displayData = data || [];
    this.exportDataList = [].concat(this.workLoadDataWrapper.workingDataList);
    this.calculateTotals();
  }

  public updateFilteredSortedData(data: WorkLoadSummary[]) {
    this.filteredSortedData = data || [];
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.workLoadDataWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.workLoadDataWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  public onHeaderButtonClicked(actionId: string) {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'bulkUpdate') {
      this.onBulkUpdate();
    }
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;

    if (this.canBulkUpdate) {
      this.addHeaderButton(this.bulkUpdateHeaderButton);
    }

    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;

    if (this.canBulkUpdate) {
      this.removeHeaderButton(this.bulkUpdateHeaderButton);
    }

    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
    this.unSelectAll();
  }

  public onSelectAllSwitchClick(): void {
    this.filteredSortedData.forEach(proc => proc['selected'] = this.isAllSelected);
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.onSelectAllSwitchClick();
  }

  private onBulkUpdate(): void {
    const selectedWorkOrders = this.filteredSortedData.filter(workOrder => workOrder['selected']);

    if (selectedWorkOrders != null && selectedWorkOrders.length > 0) {
      const workOrders: WorkLoadSummary[] = [];

      for (const workOrder of selectedWorkOrders) {
        workOrders.push(Object.assign(new WorkLoadSummary(), workOrder));
      }

      this.workLoadBulkUpdateService.workOrders = workOrders;
      this.navigationService.navigateToStateWithDataParameters(this.bulkUpdateRoute, {});
    } else {
      this.notificationService.errorMsg('At least one work order is required to make a bulk update.');
    }
  }

  private setPresets(): void {
    this.setDateRangeToPreset();
    this.setInstallationToPreset();
    this.setFrequencyToPreset();
    this.setBusinessContactToPreset();
    this.setProcedureIdentifierToPreset();
  }

  private setDateRangeToPreset(): void {
    this.selectedDateRange = [];

    if (this.presetSearchCriteria.fromDate) {
      this.selectedDateRange[0] = this.presetSearchCriteria.fromDate;
    }

    if (this.presetSearchCriteria.toDate){
      this.selectedDateRange[1] = this.presetSearchCriteria.toDate;
    }
  }

  private loadInstallations(): void {
    this.isInstallationsLoading = true;
    this.installations = [];
    this.sites = [];
    this.facilities = [];
    this.scheduleIdentifierOptions = [];
    this.procedureIdentifierOptions = [];
    this.selectedInstallation = null;
    this.selectedSite = null;
    this.selectedFacility = null;
    this.selectedScheduleIdentifier = null;
    this.selectedProcedureIdentifier = null;
    this.workOrdersApiService.getAllInstallations().pipe(
      takeUntil(this.destroy$)
    ).subscribe(installations => {
      this.installations = installations;
      this.readOnlyFilters.site = true;
      this.readOnlyFilters.facility = true;
      this.isInstallationsLoading = false;
      this.setInstallationToPreset();
    });
  }

  private setInstallationToPreset(): void {
    if (this.installations && this.installations.length === 1) {
      this.selectedInstallation = this.installations[0];
    }

    if (this.presetSearchCriteria.installationId && this.installations && this.installations.length > 1) {
      this.selectedInstallation = this.installations
        .find(installation => installation.id === this.presetSearchCriteria.installationId);
    }
    if (this.selectedInstallation) {
      this.loadSites();
    }
  }

  private loadSites(): void {
    this.isSitesLoading = true;
    this.readOnlyFilters.site = false;
    this.sites = [];
    this.selectedSite = null;
    this.workOrdersApiService.getSitesForInstallation(this.selectedInstallation.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(sites => {
      if (!this.utilService.isArrayNullOrEmpty(sites)) {
        this.sites = this.utilService
          .sortResults(sites, 'name', true)
          .map(site => {
            return {
              ...site,
              displayName: site.rpsuid + ' - ' + site.name
            };
        });
      }
      this.isSitesLoading = false;
      this.setSiteToPreset();
    });
  }

  private setSiteToPreset(): void {
    if (this.sites && this.sites.length === 1) {
      this.selectedSite = this.sites[0];
    }
    if (this.presetSearchCriteria.siteId && this.sites && this.sites.length > 1) {
      this.selectedSite = this.sites
        .find(site => site.id === this.presetSearchCriteria.siteId);
    }

    this.loadIdentifiers();

    if (this.selectedSite) {
      this.loadFacilities();
    }
  }

  private loadFacilities(): void {
    this.isFacilitiesLoading = true;
    this.readOnlyFilters.facility = false;
    this.facilities = [];
    this.selectedFacility = null;
    this.workOrdersApiService.getActiveFacilitiesBySiteUid(this.selectedSite.rpsuid).pipe(
      takeUntil(this.destroy$)
    ).subscribe(facilities => {
      this.facilities = this.utilService
        .sortResults(facilities, 'name', true)
        .map( facility => {
          return {
            ...facility,
            displayName: facility.facilityNumber + ' - ' + facility.name
          };
        });
      this.isFacilitiesLoading = false;
      this.setFacilityToPreset();
    });
  }

  private setFacilityToPreset(): void {
    if (this.facilities && this.facilities.length === 1) {
      this.selectedFacility = this.facilities[0];
    }
    if (this.presetSearchCriteria.facilityId && this.facilities && this.facilities.length > 0) {
      this.selectedFacility = this.facilities
        .find(facility => facility.id === this.presetSearchCriteria.facilityId);
    }
  }

  private loadFrequencyRefs(): void {
    this.isFrequencyRefsLoading = true;
    this.workOrdersApiService.getAllFrequencyRefs().pipe(
      takeUntil(this.destroy$))
      .subscribe(frequencyRefs => {
        this.frequencyOptions = frequencyRefs;
        this.isFrequencyRefsLoading = false;
        this.setFrequencyToPreset();
      });
  }

  private setFrequencyToPreset(): void {
    if (this.presetSearchCriteria.frequencyId && this.frequencyOptions) {
      this.selectedFrequency = this.frequencyOptions
        .find(frequencyRef => frequencyRef.id === this.presetSearchCriteria.frequencyId);
    }
  }

  private loadBusinessContacts(): void {
    this.isBusinessContactsLoading = true;
    this.workOrdersApiService.getAllBusinessContacts().pipe(
      takeUntil(this.destroy$))
      .subscribe(businessContacts => {
        this.businessContactOptions = businessContacts;
        this.isBusinessContactsLoading = false;
        this.setBusinessContactToPreset();
      });
  }

  private setBusinessContactToPreset(): void {
    if (this.presetSearchCriteria.businessContactId && this.businessContactOptions) {
      this.selectedBusinessContact = this.businessContactOptions
        .find(businessContact => businessContact.id === this.presetSearchCriteria.businessContactId);
    }
  }

  private loadIdentifiers(): void {
    if (this.selectedSite) {
      this.isScheduleIdentifierLoading = true;
      this.isProcedureIdentifierLoading = true;
      this.scheduleIdentifierOptions = [];
      this.procedureIdentifierOptions = [];
      this.selectedScheduleIdentifier = null;
      this.selectedProcedureIdentifier = null;

      this.workOrdersApiService.getWorkLoadSummary(this.apiEndpoint, this.buildSearchCriteria())
        .pipe(
          tap(() => {
            this.isScheduleIdentifierLoading = false;
            this.isProcedureIdentifierLoading = false;
          }),
          takeUntil(this.destroy$)
        )
        .subscribe(workOrderSummaries => {
          workOrderSummaries.forEach(workOrderSummary => {
            const foundScheduleIdentifier = this.scheduleIdentifierOptions.find(scheduleRef =>
              scheduleRef.id === workOrderSummary.scheduleRef.id);
            if (!foundScheduleIdentifier) {
              this.scheduleIdentifierOptions.push(workOrderSummary.scheduleRef);
            }

            const foundProcedureIdentifier = this.procedureIdentifierOptions.find(maintenanceProcedureRef =>
              maintenanceProcedureRef.id === workOrderSummary.maintenanceProcedureRef.id);
            if (!foundProcedureIdentifier) {
              this.procedureIdentifierOptions.push(workOrderSummary.maintenanceProcedureRef);
            }
          });

          this.sortScheduleAndProcedureOptions();
          this.setScheduleIdentifierToPreset();
          this.setProcedureIdentifierToPreset();
        });
    }
  }

  private sortScheduleAndProcedureOptions(): void {
    this.procedureIdentifierOptions = this.utilService.sortByName(this.procedureIdentifierOptions, 'procedureIdentifier');
    this.scheduleIdentifierOptions = this.utilService.sortByName(this.scheduleIdentifierOptions, 'scheduleIdentifier');
  }

  private setScheduleIdentifierToPreset(): void {
    if (this.presetSearchCriteria.scheduleIdentifier && this.scheduleIdentifierOptions) {
      this.selectedScheduleIdentifier = this.scheduleIdentifierOptions
        .find(scheduleRef => scheduleRef.scheduleIdentifier === this.presetSearchCriteria.scheduleIdentifier);
    }
  }

  private setProcedureIdentifierToPreset(): void {
    if (this.presetSearchCriteria.procedureIdentifier && this.procedureIdentifierOptions) {
      this.selectedProcedureIdentifier = this.procedureIdentifierOptions
        .find(maintenanceProcedureRef => maintenanceProcedureRef.procedureIdentifier === this.presetSearchCriteria.procedureIdentifier);
    }
  }

  public onInstallationSelected(): void {
    if (this.selectedInstallation) {
      this.loadSites();
    }

    this.selectedSite = null;
    this.selectedFacility = null;
    this.onSearchFilterChange();
  }

  public onSiteSelected(): void {
    if (this.selectedSite) {
      this.loadFacilities();
    }

    this.selectedFacility = null;
    this.onSearchFilterChange();
    this.loadIdentifiers();
  }

  public onPrintSummary(): void {
    const ids = [];

    for (const workOrder of this.workLoadDataWrapper.workingDataList) {
      ids.push(workOrder.id);
    }

    if (ids.length === 0) {
      this.notificationService.errorMsg('At least one work order is required to print.');
    } else {
      this.workOrdersApiService.generateWorkLoadSummaryForm(ids).pipe(takeUntil(this.destroy$)).subscribe((data) => {
        const mediaType = 'application/pdf';
        const file = new Blob([data], {type: mediaType});
        const fileURL = URL.createObjectURL(file);
        this.windowService.open((fileURL));
      }, error => {
        this.notificationService.throwError('WorkLoadComponent', 'An error occurred when trying to print the work load summary.', error);
      });
    }
  }
}
