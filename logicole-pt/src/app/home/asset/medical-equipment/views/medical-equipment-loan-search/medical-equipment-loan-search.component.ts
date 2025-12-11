import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {SearchFilter} from '../../../../../models/search-filter.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcSearchFiltersComponent, LcStatusFilterComponent} from '@lc-common-components';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {AssetManagementBulkUpdateService} from '../../../asset-management/services/asset-management-bulk-update.service';
import {RouteMedicalEquipmentConstants} from '../../constants/route-medical-equipment.constants';
import {ElementMedicalEquipmentConstants} from '../../constants/element-medical-equipment.constants';
import {MedicalEquipmentAssetLoan} from '../../models/medical-equipment-asset-loan.model';

@Component({
  selector: 'lc-medical-equipment-loan-search',
  templateUrl: './medical-equipment-loan-search.component.html',
  providers: [
    SidePanelService
  ]
})
export class MedicalEquipmentLoanSearchComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private maxRecordCount: number = 500;
  private totalRecordCount: number;

  public aggregations = [];
  public allRecords: MedicalEquipmentAssetLoan[];
  public createMELoanElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_CREATE;
  public maxRecordInfoMessage: string;
  public searchInput: string = '';

  public isAllSelected: boolean;
  public isMultiSelectEnabled: boolean;
  public isSearchLoading: boolean = false;
  public searchButtonClicked: boolean;
  public searchOptionsCollapsed: boolean = false;

  // TODO: Add more facets.
  public searchFacets: Array<any> = [
    {
      config: {
        displayLabel: 'Contractor Name',
        aggregationIdentifier: 'contractorName',
        elasticSearchFieldName: 'contractorName',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Customer Name',
        aggregationIdentifier: 'loanToCustomerName',
        elasticSearchFieldName: 'loanToCustomerName',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'External Organization Name',
        aggregationIdentifier: 'loanToExternalOrganizationName',
        elasticSearchFieldName: 'loanToExternalOrganizationName',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'First Name',
        aggregationIdentifier: 'firstName',
        elasticSearchFieldName: 'firstName',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Last Name',
        aggregationIdentifier: 'lastName',
        elasticSearchFieldName: 'lastName',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'Loan Type',
        aggregationIdentifier: 'loanToType',
        elasticSearchFieldName: 'loanToType',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    },
    {
      config: {
        displayLabel: 'OrganizationName',
        aggregationIdentifier: 'loanToOrganizationName',
        elasticSearchFieldName: 'loanToOrganizationName',
        initializeAsCollapsed: false,
        isDisplayed: true
      }
    }
  ];

  private cancelMultiSelectHeaderButton: LcHeaderButton = {
    actionId: 'cancelMultiSelect',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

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

  private viewSelectedHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  @ViewChild('meLoanSearchResultsWrapper')
  public meLoanSearchResultsWrapperComponent: LcDataWrapperComponent;
  public meLoanSearchResultsWrapperSettings: LcDataWrapperSettings = {
    id: 'meLoanSearchResultsWrapper',
    title: 'Equipment Loans',
    paginationSettings: {itemsPerPage: 200},
    showRefresh: true,
    dataFields: [
      {name: 'loanIdentifier', label: 'Loan Id', sortable: true, filterable: true, exportable: true},
      {name: 'loanToInformation.loanToType', label: 'Loan Type', sortable: true, filterable: true, exportable: true},
      {name: 'loanToInformation.firstName', label: 'First Name', sortable: true, filterable: true, exportable: true},
      {name: 'loanToInformation.lastName', label: 'Last Name', sortable: true, filterable: true, exportable: true},
      {name: 'loanToInformation.loanToOrganizationRef.name', label: 'Organization Name', sortable: true, filterable: true, exportable: true},
      {name: 'loanToInformation.loanToCustomerRef.name', label: 'Customer Name', sortable: true, filterable: true, exportable: true},
      {name: 'loanToInformation.externalOrganizationName', label: 'External Organization', sortable: true, filterable: true, exportable: true},
      {name: 'loanToInformation.contractorName', label: 'Contractor Name', sortable: true, filterable: true, exportable: true},
      {name: 'isActive', label: 'Loan Status', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      defaultSortField: 'loanToInformation.loanToType'
    },
    headerButtons: [],
    exportSettings: {
      columns: [
        {header: 'Loan Id', fieldName: 'loanIdentifier'},
        {header: 'Loan Type', fieldName: 'loanToInformation.loanToType'},
        {header: 'First Name', fieldName: 'loanToInformation.firstName'},
        {header: 'Last Name', fieldName: 'loanToInformation.lastName'},
        {header: 'Organization Name', fieldName: 'loanToInformation.loanToOrganizationRef.name'},
        {header: 'Customer Name', fieldName: 'loanToInformation.loanToCustomerRef.name'},
        {header: 'External Organization', fieldName: 'loanToInformation.externalOrganizationName'},
        {header: 'Contractor Name', fieldName: 'loanToInformation.contractorName'},
        {header: 'Loan Status', fieldName: 'isActive'}
      ],
      fileName: 'MedicalEquipmentLoanSearchResults',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  public meLoanSearchResultsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild(LcSearchFiltersComponent, { static: true }) public searchFiltersComponent: LcSearchFiltersComponent;
  @ViewChild(LcStatusFilterComponent, {static: true}) public statusFilterComponent: LcStatusFilterComponent;

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              public medicalEquipmentService: MedicalEquipmentService,
              public searchUtilityService: SearchUtilityService,
              public sidePanelService: SidePanelService) { }

  public ngOnInit() {
    this.subscribeToMELoanAfterUpdate();
    // this.addMultiSelectActionButtons();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public clearSearchInput(): void {
    this.searchInput = '';
    this.totalRecordCount = 0;
    this.searchButtonClicked = false;
    this.statusFilterComponent.selectActive();
  }

  public createNewMELoan() {
    // TODO: Switch to meLoan object when available.
    this.medicalEquipmentService.selectedMELoan = new MedicalEquipmentAssetLoan();
    this.medicalEquipmentService.selectedMELoan.id = null;
    this.medicalEquipmentService.isMedicalEquipmentLoanNew = true;
    this.navigationService.navigateTo(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_DETAILS);
  }

  public dataDisplayUpdated(data: any): void {
    this.medicalEquipmentService.allMELoanSearchResults = data.length ? data : [];
  }

  public executeSearch(search?: string): void {
    if (search) {
      this.searchInput = search;
    }
    if (this.isSearchAllowed()) {
      this.searchButtonClicked = true;
      this.resetSearchFilters();
      this.getMELoanSearchResultsAndAggregations();
    }
  }

  public getMELoanSearchResultsAndAggregations(): void {
    this.isSearchLoading = true;
    this.medicalEquipmentService.allMELoanSearchResults = [];
    this.medicalEquipmentService.getMedicalEquipmentLoanSearchResults(
      this.searchInput,
      this.buildSearchCriteria())
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        this.medicalEquipmentService.allMELoanSearchResults = response.results;
        this.populateDataList(this.medicalEquipmentService.allMELoanSearchResults);

        if (response.aggregations) {
          this.aggregations = response.aggregations;
          this.updateSearchFilters(response.aggregations);
        }
        this.isSearchLoading = false;
      }, error => {
        this.isSearchLoading = false;
      });
  }

  public onHeaderButtonClick(actionId: string): void {
    if (actionId === 'multiSelect') {
      this.onMultiSelect();
    } else if (actionId === 'cancelMultiSelect') {
      this.onCancelMultiSelect();
    } else if (actionId === 'viewSelected') {
      this.onClickViewSelected();
    }
  }

  public onSelectAllSwitchClick(): void {
    this.medicalEquipmentService.allMELoanSearchResults.forEach(loan => loan['selected'] = this.isAllSelected);
  }

  public resetSearchOptions(): void {
    this.statusFilterComponent.selectActive();
  }

  public searchFacetsUpdated(): void {
    this.getMELoanSearchResultsAndAggregations();
  }

  public showMaxRecordInfoMessage(): boolean {
    return this.totalRecordCount > this.maxRecordCount;
  }

  public togglePanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public trackByRecordId(index: number, record: MedicalEquipmentAssetLoan) {
    return record.id;
  }

  public viewMELoanDetails(record: MedicalEquipmentAssetLoan) {
    this.medicalEquipmentService.isMedicalEquipmentLoanNew = false;
    const meLoanRecordParams: Array<any> = [];
    const meLoanRecordParam = {
      id: record.id
    };
    meLoanRecordParams.push(meLoanRecordParam);
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOAN_DETAILS, {
      'id': meLoanRecordParams[0].id
    });
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    this.meLoanSearchResultsWrapperSettings.headerButtons.push(lcHeaderButton);
  }

  private addMultiSelectActionButtons(){
    if (this.isMultiSelectEnabled) {
      this.addHeaderButton((this.viewSelectedHeaderButton));
      this.addHeaderButton(this.cancelMultiSelectHeaderButton);
      this.removeHeaderButton(this.multiSelectHeaderButton);
    } else {
      this.addHeaderButton(this.multiSelectHeaderButton);
    }
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];

    if (this.statusFilterComponent.isFilterRequired()) {
      const statusFilter = this.statusFilterComponent.buildFilter();
      searchCriteria.push(statusFilter);
    }

    const lcSearchFilters = this.getLcSearchFilters();
    const convertedFilters = this.searchUtilityService.convertLcSearchFiltersToNewFilterFormat(lcSearchFilters);
    convertedFilters.forEach(convertedFilter => searchCriteria.push(convertedFilter));

    return searchCriteria;
  }

  private getLcSearchFilters(): Array<SearchFilter> {
    const searchFilters = [];
    const filters = this.searchFiltersComponent.buildFilters();
    filters.forEach(filter => searchFilters.push(filter));
    return searchFilters;
  }

  private isSearchAllowed(): boolean {
    let canSearch = true;
    if (this.searchInput && this.searchInput.length < 3) {
      canSearch = false;
      this.notificationService.warningMsg('The search term you entered is too general. Please enter a better description of the equipment record(s) you would like to see');
    } else if (!this.searchInput) {
      canSearch = false;
      this.notificationService.warningMsg('Please enter equipment record search criteria (ECN, Item ID, Nomenclature, etc) that describes the equipment record(s) you would like to see');
    }
    return canSearch;
  }

  private onCancelMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.unSelectAll();
    this.removeActionHeaderButtons();
  }

  private onClickViewSelected() {
    this.assetManagementBulkUpdateService.selectedMELoans = this.medicalEquipmentService.allMELoanSearchResults.filter(me => me['selected']);
    if (this.assetManagementBulkUpdateService.selectedMELoans.length > 0) {
      const position = this.medicalEquipmentService.currentMELoanPosition = 0;
      this.medicalEquipmentService.gotoMEDetails(this.assetManagementBulkUpdateService.selectedMELoans[position].id);
    } else {
      this.notificationService.errorMsg('At least one Equipment Loan Record must be selected.');
    }
  }

  private onMultiSelect(): void {
    this.isMultiSelectEnabled = !this.isMultiSelectEnabled;
    this.addMultiSelectActionButtons();
  }

  private populateDataList(results) {
    return this.meLoanSearchResultsWrapperComponent ? this.meLoanSearchResultsWrapperComponent.populateDataList(results) : '';
  }

  private populateMELoanSearch() {
    this.getMELoanSearchResultsAndAggregations();
    this.populateDataList(this.medicalEquipmentService.allMELoanSearchResults);
  }

  private removeActionHeaderButtons(){
    this.removeHeaderButton((this.viewSelectedHeaderButton));
    this.removeHeaderButton(this.cancelMultiSelectHeaderButton);
    this.addHeaderButton(this.multiSelectHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.meLoanSearchResultsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private resetSearchFilters(): void {
    this.searchFiltersComponent.reset();
  }

  private subscribeToMELoanAfterUpdate() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.medicalEquipmentService.refreshMELoanList$,
      this.populateMELoanSearch.bind(this)
    );
  }

  private unSelectAll(): void {
    this.isAllSelected = false;
    this.allRecords.forEach(loan => loan['selected'] = false);
  }

  private updateSearchFilters(aggregations): void {
    const aggregationsElasticSearch = this.searchUtilityService.convertAggregationsInBtResponseToLcSearchFiltersFormat(aggregations);
    this.searchFiltersComponent.updateSearchFilters(aggregationsElasticSearch, 0);
  }
}
