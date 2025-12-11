import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcStatusFilterComponent, LcYesNoFilterComponent} from '@lc-common-components';
import {MaintenanceProceduresApiService} from '../../services/maintenance-procedures-api.service';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {MaintenanceScheduleService} from '../../../maintenance-schedule/services/maintenance-schedule.service';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';
import {FacetConfigurationAndOptions} from '../../../../../models/facet-configuration-and-options.model';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchCategoryModel} from '../../../../../models/search-category.model';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchInput} from '../../../../../models/search-input.model';
import {MaintenanceProcedureSummary} from '../../models/maintenance-procedure-summary.model';
import {PermissionService} from '../../../../../services/permission.service';
import {MaintenanceProcedureBulkUpdateService} from '../../services/maintenance-procedure-bulk-update.service';
import {SearchLength} from '../../../../real-property/constants/search-length.constants';

@Component({
  selector: 'lc-maintenance-procedures',
  templateUrl: './maintenance-procedures.component.html'
})
export class MaintenanceProceduresComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public searchButtonClicked: boolean;
  public createProcedureElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_CREATE;
  public createRpssProcedureElement: string = ElementConstants.ASSET_MAINTENANCE_RPSS_PROC_UPDATE;
  public bulkUpdateElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_BULK_UPDATE;
  public canCreateProc: boolean = false;
  public canCreateRpssProc: boolean = false;

  @ViewChild('proceduresDataWrapper', {static: true})
  public proceduresDataWrapper: LcDataWrapperComponent;
  public proceduresDataWrapperSettings: LcDataWrapperSettings = {
    id: 'proceduresDataWrapper',
    title: 'Maintenance Procedures',
    headerButtons: [],
    dataFields: [
      {label: 'Nomenclature', name: 'nomenclature', sortable: true, filterable: true, exportable: true},
      {label: 'Frequency', name: 'frequency', sortable: true, filterable: true, exportable: true},
      {label: 'Procedure Identifier', name: 'procedureIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Shop', name: 'skill', sortable: true, filterable: true, exportable: true},
      {label: 'Facility System', name: 'facilitySystem', sortable: true, filterable: true, exportable: true},
      {label: 'Facility Subsystem', name: 'facilitySubsystem', sortable: true, filterable: true, exportable: true},
      {label: 'Assembly Category', name: 'assemblyCategory', sortable: true, filterable: true, exportable: true},
      {label: 'Managed By', name: 'managedBy', sortable: true, filterable: true, exportable: true},
      {label: 'Status', name: 'isActive', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      generateHeaders: true,
      fileName: 'maintenanceProcedures',
      columns: [
        {fieldName: 'nomenclature', header: 'Nomenclature'},
        {fieldName: 'frequency', header: 'Frequency'},
        {fieldName: 'procedureIdentifier', header: 'Procedure Identifier'},
        {fieldName: 'skill', header: 'Shop'},
        {fieldName: 'facilitySystem', header: 'Facility System'},
        {fieldName: 'facilitySubsystem', header: 'Facility Subsystem'},
        {fieldName: 'assemblyCategory', header: 'Assembly Category'},
        {fieldName: 'managedBy', header: 'Managed By'},
        {fieldName: 'isActive', header: 'Status', dataType: 'boolean', booleanFalse: 'Inactive', booleanTrue: 'Active'},
      ]
    },
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: true
  };
  public isSearching = false;
  public maintenancePagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public searchOptionsCollapsed: boolean = false;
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
        displayLabel: 'Procedure Type',
        aggregationIdentifier: 'procedureType',
        elasticSearchFieldName: 'procedureType',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Frequency',
        aggregationIdentifier: 'frequency',
        elasticSearchFieldName: 'frequency',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    },
    {
      config: {
        displayLabel: 'Shop',
        aggregationIdentifier: 'skill',
        elasticSearchFieldName: 'skill',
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
        displayLabel: 'Assembly Category',
        aggregationIdentifier: 'assemblyCategory',
        elasticSearchFieldName: 'assemblyCategory',
        initializeAsCollapsed: false,
        isDisplayed: true
      },
      options: []
    }
  ];

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFilter: LcSearchFiltersComponent;
  @ViewChild(LcStatusFilterComponent, {static: true})
  public statusFilter: LcStatusFilterComponent;
  @ViewChild(LcYesNoFilterComponent, {static: true})
  public authoritativeFilter: LcYesNoFilterComponent;

  public isMultiSelectEnabled: boolean = false;
  public isAllSelected: boolean;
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
      ariaLabel: 'View Selected Maintenance Procedures'
    }
  };

  private setActiveHeaderButton: LcHeaderButton = {
    text: 'Set Active',
    actionId: 'setActive',
    icon: 'fas fa-book-open'
  };

  private setInactiveHeaderButton: LcHeaderButton = {
    text: 'Set Inactive',
    actionId: 'setInactive',
    icon: 'fas fa-book'
  };

  public readonly ASSET_MAINTENANCE_PROCEDURES = ElementConstants.ASSET_MAINTENANCE_PROCEDURES;

  constructor(
    private stateNavigationService: StateNavigationService,
    private notificationService: NotificationService,
    public maintenanceProcedureService: MaintenanceProcedureService,
    private maintenanceScheduleService: MaintenanceScheduleService,
    private maintenanceProcedureApiService: MaintenanceProceduresApiService,
    private utilService: UtilService,
    private permissionService: PermissionService,
    public sidePanelService: SidePanelService,
    private searchUtilityService: SearchUtilityService,
    private loginService: LoginService,
    private maintenanceProcedureBulkUpdateService: MaintenanceProcedureBulkUpdateService) {
  }

  public ngOnInit(): void {
    if (this.permissionService.checkElements(this.createProcedureElement)) {
      this.canCreateProc = true;
    }
    if (this.permissionService.checkElements(this.createRpssProcedureElement)) {
      this.canCreateRpssProc = true;
    }
    this.maintenanceProcedureService.selectedMaintenanceProcedures = [];
    this.maintenanceProcedureService.searchInput = new SearchInput();
    this.addHeaderButton(this.multiSelectHeaderButton);
    this.setShowRPFuncRelatedButtons();
    this.subscribeToRefresh();
  }

  public setShowRPFuncRelatedButtons(): void {
    this.maintenanceProcedureApiService.isManagedByNodeRPFuncEnabled().subscribe(enabled => {
      if (this.canCreateProc){
        this.canCreateProc = enabled;
        this.maintenanceProcedureService.isManagedByNodeRPFuncEnabled = enabled;
      }
    });
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshMaintenanceProcedures$,
      this.refreshSummaryTableAndRestoreCompleteState.bind(this));
  }

  private refreshSummaryTableAndRestoreCompleteState(): void {
    if (this.maintenanceProcedureService.searchInput.searchText  && this.maintenanceProcedureService.searchInput.searchText.trim().length >= SearchLength.SEARCH_TEXT_DEFAULT_MINIMUM){
      this.onSearch();
    }
  }

  public onSearch(search?: string): void {
    if (search) {
      this.maintenanceProcedureService.searchInput.searchText = search;
    }

    if (!this.maintenanceProcedureService.searchInput.searchText) {
      this.notificationService.warningMsg('Please enter search criteria');
      return;
    }

    if (this.maintenanceProcedureService.searchInput.searchText.length < 3) {
      this.notificationService.warningMsg('Please enter 3 or more characters');
      return;
    }

    this.searchButtonClicked = true;
    this.isSearching = true;

    this.maintenanceProcedureService.getMaintenanceProcedures(this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
        response.results = this.mapExtraFields(response.results);
        this.reSelectValues(response.results);
        this.maintenanceProcedureService.displayData = response.results;
        this.proceduresDataWrapper.populateDataList(response.results);
        this.updateSearchFilters(response.aggregations);
        this.isSearching = false;
      });
  }

  private mapExtraFields(maintenanceProcedures: MaintenanceProcedureSummary[]) {
    return maintenanceProcedures.map(maintenanceProcedure => {
      return {
        ...maintenanceProcedure,
        nomenclature: this.getNomenclature(maintenanceProcedure),
        assemblyCategory: this.getAssemblyCategory(maintenanceProcedure),
        facilitySystem: this.getFacilitySystem(maintenanceProcedure),
        facilitySubsystem: this.getFacilitySubsystem(maintenanceProcedure),
        frequency: this.getFrequency(maintenanceProcedure),
        skill: this.getSkill(maintenanceProcedure),
        managedBy: this.getManagedBy(maintenanceProcedure)
      };
    });
  }

  private getNomenclature(maintenanceProcedure: MaintenanceProcedureSummary): string {
    if (!this.utilService.isNullOrUndefined(maintenanceProcedure.nomenclatureRef) &&
      !this.utilService.isNullOrEmpty(maintenanceProcedure.nomenclatureRef.nomenclatureText)) {
      return maintenanceProcedure.nomenclatureRef.nomenclatureText;
    } else {
      return '';
    }
  }

  private getAssemblyCategory(maintenanceProcedure: MaintenanceProcedureSummary): string {
    if (!this.utilService.isNullOrUndefined(maintenanceProcedure.assemblyCategoryRef) &&
      !this.utilService.isNullOrEmpty(maintenanceProcedure.assemblyCategoryRef.description)) {
      return maintenanceProcedure.assemblyCategoryRef.description;
    } else {
      return '';
    }
  }

  private getFacilitySystem(maintenanceProcedure: MaintenanceProcedureSummary): string {
    if (!this.utilService.isNullOrUndefined(maintenanceProcedure.assemblyCategoryRef) &&
      !this.utilService.isNullOrEmpty(maintenanceProcedure.facilitySubsystemRef.description)) {
      return maintenanceProcedure.facilitySystemRef.description;
    } else {
      return '';
    }
  }

  private getFacilitySubsystem(maintenanceProcedure: MaintenanceProcedureSummary): string {
    if (!this.utilService.isNullOrUndefined(maintenanceProcedure.assemblyCategoryRef) &&
      !this.utilService.isNullOrEmpty(maintenanceProcedure.facilitySubsystemRef.description)) {
      return maintenanceProcedure.facilitySubsystemRef.description;
    } else {
      return '';
    }
  }

  private getFrequency(maintenanceProcedure: MaintenanceProcedureSummary): string {
    if (!this.utilService.isNullOrUndefined(maintenanceProcedure.frequencyRef) &&
      !this.utilService.isNullOrEmpty(maintenanceProcedure.frequencyRef.name)) {
      return maintenanceProcedure.frequencyRef.name;
    } else {
      return '';
    }
  }

  private getSkill(maintenanceProcedure: MaintenanceProcedureSummary): string {
    if (!this.utilService.isNullOrUndefined(maintenanceProcedure.skillRef) &&
      !this.utilService.isNullOrEmpty(maintenanceProcedure.skillRef.name)) {
      return maintenanceProcedure.skillRef.name;
    } else {
      return '';
    }
  }

  private getManagedBy(maintenanceProcedure: MaintenanceProcedureSummary): string {
    if (!this.utilService.isNullOrUndefined(maintenanceProcedure.authoritativeSourceRef)) {
      return maintenanceProcedure.authoritativeSourceRef.code;
    } else if (!this.utilService.isNullOrUndefined(maintenanceProcedure.owningOrganizationRef)) {
      return maintenanceProcedure.owningOrganizationRef.name;
    } else {
      return '';
    }
  }

  public onSearchFilterChange(): void {
    if (this.searchButtonClicked) {
      this.onSearch();
    }
  }

  private buildSearchCriteria(): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];

    if (this.statusFilter.isFilterRequired()) {
      searchCriteria.push(this.statusFilter.buildFilter());
    }

    searchCriteria.push(this.buildAuthoritativeFilter());
    const lcSearchFilters = this.searchFilter.buildFilters();
    return searchCriteria.concat(this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters));
  }

  private buildAuthoritativeFilter(): SearchCriterion {
    const propertyValues: string[] = [];
    if (this.authoritativeFilter.isYesSelected()) {
      propertyValues.push('Yes');
    } else if (this.authoritativeFilter.isNoSelected()) {
      propertyValues.push('No');
    } else {
      propertyValues.push('All');
    }

    return {
      propName: this.authoritativeFilter.configuredFieldName,
      propValues: propertyValues,
      method: 'in'
    };
  }

  private updateSearchFilters(aggregations: Array<SearchCategoryModel<MaintenanceProcedureSummary>>): void {
    const aggregationsElasticsearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFilter.updateSearchFilters(aggregationsElasticsearch, 0);
  }

  public onClearSearchInput(): void {
    this.maintenanceProcedureService.searchInput = new SearchInput();
    this.searchButtonClicked = false;
    this.statusFilter.reset();
    this.authoritativeFilter.reset();
    this.searchFilter.clear();
    this.proceduresDataWrapper.populateDataList([]);
  }

  public trackByProcedureIdentifier(index: number, summary: MaintenanceProcedureSummary): string {
    return summary.procedureIdentifier;
  }

  public updateDisplayData(data: MaintenanceProcedureSummary[]): void {
    this.maintenanceProcedureService.displayData = data || [];
  }

  public displaySelectedProcedures(procedureIds: string[]) {
    if (procedureIds.length > 0) {
      this.maintenanceProcedureService.populateSelectedMaintenanceProcedures(procedureIds).pipe(
        takeUntil(this.destroy$)
      ).subscribe(() => {
        this.stateNavigationService.navigateTo(RouteConstants.ASSET_MAINTENANCE_PROCEDURE_DETAIL);
      });
    } else {
      this.notificationService.warningMsg('Please select one or more procedures');
    }
  }

  public onNewProcedure() {
    this.maintenanceProcedureService.startNewMaintenanceProcedure(false).subscribe(() => {
      this.stateNavigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_PROCEDURE_DETAIL);
    });
  }

  public onNewRpssProcedure() {
    this.maintenanceProcedureService.startNewMaintenanceProcedure(true).subscribe(() => {
      this.stateNavigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_PROCEDURE_DETAIL);
    });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.proceduresDataWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.proceduresDataWrapperSettings.headerButtons;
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
    } else if (actionId === 'multiView') {
      this.onMultiView();
    } else if (actionId === 'setActive') {
      this.onBulkUpdate(true);
    } else if (actionId === 'setInactive') {
      this.onBulkUpdate(false);
    }
  }

  private onMultiView(): void {
    const procedureIds: string[] = this.maintenanceProcedureService.getSelectedMaintenanceProcedureIds(this.maintenanceProcedureService.displayData);
    this.displaySelectedProcedures(procedureIds);
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.addHeaderButton(this.multiViewHeaderButton);

    if (this.permissionService.checkElements(this.bulkUpdateElement)) {
      this.addHeaderButton(this.setActiveHeaderButton);
      this.addHeaderButton(this.setInactiveHeaderButton);
    }

    this.addHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.multiSelectHeaderButton);
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.removeHeaderButton(this.multiViewHeaderButton);
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
    this.unSelectAll();
  }

  public onProcedureClicked($event, maintenanceProcedure: MaintenanceProcedureSummary): void {
    $event.preventDefault();
    const ids: string[] = [];
    ids.push(maintenanceProcedure.id);
    this.displaySelectedProcedures(ids);
  }

  public onSelectAllSwitchClick(): void {
    this.maintenanceProcedureService.displayData.forEach(proc => proc['selected'] = this.isAllSelected);
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.onSelectAllSwitchClick();
  }

  private reSelectValues(results: MaintenanceProcedureSummary[]) {
    results.forEach(result => {
      const record = this.maintenanceProcedureService.displayData.find((displayRecord: MaintenanceProcedureSummary) => displayRecord.id === result.id);
      if (record) {
        result['selected'] = record['selected'];
      }
    });
    return results;
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public onClearSearchClick(): void {
    this.maintenanceProcedureService.searchInput.searchText = null;
  }

  public onBulkUpdate(isActive: boolean): void {
    this.maintenanceProcedureBulkUpdateService.maintenanceProcedures = this.maintenanceProcedureService.displayData.filter(maintenanceProcedure => maintenanceProcedure['selected']);
    this.maintenanceProcedureBulkUpdateService.isActive = isActive;
    this.stateNavigationService.navigateToState(RouteConstants.ASSET_MAINTENANCE_PROCEDURES_BULK_UPDATE_CONFIRM);
  }
}
