import {Component, OnInit, ViewChild} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {FundingSource} from '../models/funding-source.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {FundingSourceSearchPipe} from '../pipes/funding-source-search.pipe';
import {InputConfiguration} from '../../../models/input-configuration.model';
import {DmlesTitleCasePipe} from '../../../pipes/dmles-title-case.pipe';
import {FinancialSystem} from '../models/financial-system.model';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {take} from 'rxjs/operators';
import {RefDataCollectionNames} from '../enums/ref-data-collection-names.enum';
import {UtilService} from '../../../services/util.service';
import {FinanceBase, FinancialSystemConfigLabelValue} from '../common/finance.base';
import {FundingSourceContinuation} from '../models/funding-source-continuation.model';
import {FinanceReferenceDataApiService} from '../services/finance-reference-data-api.service';

@Component({
  selector: 'lc-funding-source-search',
  templateUrl: './funding-source-search.component.html'
})
export class FundingSourceSearchComponent extends FinanceBase implements OnInit {
  public fundingSourceList: FundingSource[] = [];
  public allowCreate: boolean = false;
  public isLoadingData: boolean = false;
  public collapsedDetailsFlag: Array<boolean> = [];
  public configFieldName: string;
  public searchText: string = '';
  public sortOrder: string = 'sloa.mainAccountCode';
  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public fiscalYears: string[] = [];
  public fiscalYearFilter: string = '';
  public statusFilter: string;
  public types: string[] = [];
  public typeFilter: string = 'All Types';
  public PAGE_SIZE: number = 10;
  public todayDate: Date = new Date();
  public filterField: string = '';
  public financialSystems: FinancialSystem[];
  public fundingSourceFinancialSystemConfigLabelValues: {[id: string]: FinancialSystemConfigLabelValue[]} = {};
  public isFundingSourceContinuation: boolean = false;
  public fundingSourceContinuation: FundingSourceContinuation;

  @ViewChild('fundingSourcesWrapper', {static: true})
  public fundingSourcesWrapperComponent: LcDataWrapperComponent;
  public fundingSourcesWrapperSettings: LcDataWrapperSettings = {
    id: 'fundingSourceWrapper',
    title: 'Funding Sources',
    dataFields: [
      {name: 'name', label: 'Name', sortable: false, filterable: false, exportable: true},
      {name: 'description', label: 'Description', sortable: false, filterable: false, exportable: true},
      {name: 'owningOrg.name', label: 'Site', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'financialSystemRef.name', label: 'Financial System', sortable: true, filterable: true, exportable: true},
      {name: 'type', label: 'Type', sortable: false, filterable: false, exportable: true},
      {name: 'subType', label: 'Type', sortable: true, filterable: true, exportable: true},
      {name: 'subTypeDisplay', label: 'Type Display', tableViewable: false, sortable: false, filterable: true, exportable: false},
      {name: 'sloa.fundCode', label: 'Fund Code', sortable: true, filterable: true, exportable: true},
      {name: 'duration', label: 'Duration', sortable: false, filterable: false, exportable: true},
      {name: 'target', label: 'Target', sortable: true, filterable: true, exportable: true},
      {name: 'beginDate', label: 'Begin Date', sortable: true, filterable: false, exportable: true},
      {name: 'endDate', label: 'End Date', sortable: true, filterable: false, exportable: true},
      {name: 'expirationDate', label: 'Expiration Date', sortable: false, filterable: false, exportable: true},
      {name: 'memorandumReason', label: 'Memorandum Reason', sortable: false, filterable: false, exportable: true},
      {name: 'sloa.activity', label: 'Activity', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.agencyAccountingId', label: 'Agency Accounting', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.agencyDisbursingId', label: 'Agency Disbursing', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.availabilityType', label: 'Availability Type', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.budgetActivity', label: 'Budget Activity', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.budgetAllotmentLineItemId', label: 'Budget Allotment Line Item', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.budgetLineItemId', label: 'Budget Line Item', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.budgetSubActivity', label: 'Budget Sub Activity', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.businessEventType', label: 'Business Event Type', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.costCenter', label: 'Cost Center', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.departmentRegular', label: 'Department Regular Code', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.departmentTransfer', label: 'Department Transfer Code', sortable: true, filterable: true, exportable: true},
      {name: 'endFiscalYear', label: 'Ending Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.functionalArea', label: 'Functional Area', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.fundingCenter', label: 'Funding Center', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.mainAccountCode', label: 'Main Account Code', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.mainAccountType', label: 'Main Account Type', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.projectIdentifier', label: 'Project (WBS)', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.reimbursable', label: 'Reimbursable Code', sortable: true, filterable: true, exportable: true},
      {name: 'startFiscalYear', label: 'Starting Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.subAccount', label: 'Sub Account', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.subAllocationHolder', label: 'Sub Allocation Holder', sortable: true, filterable: true, exportable: true},
      {name: 'sloa.workOrderId', label: 'Work Order', sortable: true, filterable: true, exportable: true},
      {name: 'financialSystemFields.0.name', label: 'Financial System Field 1 Name', sortable: false, filterable: false, exportable: true},
      {name: 'financialSystemFields.0.value', label: 'Financial System Field 1 Value', sortable: false, filterable: false, exportable: true},
      {name: 'financialSystemFields.1.name', label: 'Financial System Field 2 Name', sortable: false, filterable: false, exportable: true},
      {name: 'financialSystemFields.1.value', label: 'Financial System Field 2 Value', sortable: false, filterable: false, exportable: true},
      {name: 'financialSystemFields.2.name', label: 'Financial System Field 3 Name', sortable: false, filterable: false, exportable: true},
      {name: 'financialSystemFields.2.value', label: 'Financial System Field 3 Value', sortable: false, filterable: false, exportable: true},
      {name: 'financialSystemFields.3.name', label: 'Financial System Field 4 Name', sortable: false, filterable: false, exportable: true},
      {name: 'financialSystemFields.3.value', label: 'Financial System Field 4 Value', sortable: false, filterable: false, exportable: true},
      {name: 'financialSystemFields.4.name', label: 'Financial System Field 5 Name', sortable: false, filterable: false, exportable: true},
      {name: 'financialSystemFields.4.value', label: 'Financial System Field 5 Value', sortable: false, filterable: false, exportable: true}
    ],
    paginationSettings: {
      itemsPerPage: this.PAGE_SIZE
    },
    sortSettings: {
      sortFields: [
        {name: 'owningOrg.name', label: 'Site'},
        {name: 'status', label: 'Status'},
        {name: 'financialSystemRef.name', label: 'Financial System'},
        {name: 'subType', label: 'Type'},
        {name: 'sloa.fundCode', label: 'Fund Code'},
        {name: 'target', label: 'Target'},
        {name: 'beginDate', label: 'Begin Date'},
        {name: 'endDate', label: 'End Date'},
        {name: '', label: '──────SLOA───────', isDisabled: true},
        {name: 'sloa.activity', label: 'Activity'},
        {name: 'sloa.agencyAccountingId', label: 'Agency Accounting'},
        {name: 'sloa.agencyDisbursingId', label: 'Agency Disbursing'},
        {name: 'sloa.availabilityType', label: 'Availability Type'},
        {name: 'sloa.budgetActivity', label: 'Budget Activity'},
        {name: 'sloa.budgetAllotmentLineItemId', label: 'Budget Allotment Line Item'},
        {name: 'sloa.budgetLineItemId', label: 'Budget Line Item'},
        {name: 'sloa.budgetSubActivity', label: 'Budget Sub Activity'},
        {name: 'sloa.businessEventType', label: 'Business Event Type'},
        {name: 'sloa.costCenter', label: 'Cost Center'},
        {name: 'sloa.departmentRegular', label: 'Department Regular Code'},
        {name: 'sloa.departmentTransfer', label: 'Department Transfer Code'},
        {name: 'endFiscalYear', label: 'Ending Fiscal Year'},
        {name: 'sloa.functionalArea', label: 'Functional Area'},
        {name: 'sloa.fundingCenter', label: 'Funding Center'},
        {name: 'sloa.mainAccountCode', label: 'Main Account Code'},
        {name: 'sloa.mainAccountType', label: 'Main Account Type'},
        {name: 'sloa.projectIdentifier', label: 'Project (WBS)'},
        {name: 'sloa.reimbursable', label: 'Reimbursable Code'},
        {name: 'startFiscalYear', label: 'Starting Fiscal Year'},
        {name: 'sloa.subAccount', label: 'Sub Account'},
        {name: 'sloa.subAllocationHolder', label: 'Sub Allocation Holder'},
        {name: 'sloa.workOrderId', label: 'Work Order'}
      ],
      sortDirection: '',
      defaultSortField: 'sloa.mainAccountCode'
    },
    exportSettings: {
      columns: [
        {fieldName: 'name', header: 'Name'},
        {fieldName: 'description', header: 'Description'},
        {fieldName: 'owningOrg.name', header: 'Owning Org Name'},
        {fieldName: 'status', header: 'Status'},
        {fieldName: 'type', header: 'Type'},
        {fieldName: 'subType', header: 'Subtype'},
        {fieldName: 'duration', header: 'Duration', dataType: 'number'},
        {fieldName: 'beginDate', header: 'Begin Date', dataType: 'date'},
        {fieldName: 'endDate', header: 'End Date', dataType: 'date'},
        {fieldName: 'startFiscalYear', header: 'Starting Fiscal Year'},
        {fieldName: 'endFiscalYear', header: 'Ending Fiscal Year'},
        {fieldName: 'expirationDate', header: 'Expiration Date', dataType: 'date'},
        {fieldName: 'memorandumReason', header: 'Memorandum Reason'},
        {fieldName: 'target', header: 'Target', dataType: 'number'},
        {fieldName: 'financialSystemRef.name', header: 'Financial System'},
        {fieldName: 'sloa.activity', header: 'Activity'},
        {fieldName: 'sloa.agencyAccountingId', header: 'Agency Accounting'},
        {fieldName: 'sloa.agencyDisbursingId', header: 'Agency Disbursing'},
        {fieldName: 'sloa.availabilityType', header: 'Availability Type'},
        {fieldName: 'sloa.budgetAllotmentLineItemId', header: 'Budget Allotment Line Item'},
        {fieldName: 'sloa.budgetLineItemId', header: 'Budget Line Item'},
        {fieldName: 'sloa.budgetActivity', header: 'Budget Activity'},
        {fieldName: 'sloa.budgetSubActivity', header: 'Budget Sub Activity'},
        {fieldName: 'sloa.businessEventType', header: 'Business Event Type'},
        {fieldName: 'sloa.costCenter', header: 'Cost Center'},
        {fieldName: 'sloa.costElement', header: 'Cost Element'},
        {fieldName: 'sloa.departmentRegular', header: 'Department Regular'},
        {fieldName: 'sloa.departmentTransfer', header: 'Department Transfer'},
        {fieldName: 'sloa.functionalArea', header: 'Functional Area'},
        {fieldName: 'sloa.fundingCenter', header: 'Funding Center'},
        {fieldName: 'sloa.mainAccountCode', header: 'Main Account Code'},
        {fieldName: 'sloa.mainAccountType', header: 'Main Account Type'},
        {fieldName: 'sloa.objectClass', header: 'Object Class'},
        {fieldName: 'sloa.programYear', header: 'Program Year'},
        {fieldName: 'sloa.projectIdentifier', header: 'Project Identifier'},
        {fieldName: 'sloa.reimbursable', header: 'Reimbursable'},
        {fieldName: 'sloa.subAccount', header: 'Sub Account'},
        {fieldName: 'sloa.subAllocationHolder', header: 'Sub Allocation Holder'},
        {fieldName: 'sloa.subClass', header: 'Sub Class'},
        {fieldName: 'sloa.workOrderId', header: 'Work Order Id'},
        {fieldName: 'sloa.fundCode', header: 'Fund Code'},
        {fieldName: 'financialSystemFields.0.name', header: 'Financial System Field 1 Name'},
        {fieldName: 'financialSystemFields.0.value', header: 'Financial System Field 1 Value'},
        {fieldName: 'financialSystemFields.1.name', header: 'Financial System Field 2 Name'},
        {fieldName: 'financialSystemFields.1.value', header: 'Financial System Field 2 Value'},
        {fieldName: 'financialSystemFields.2.name', header: 'Financial System Field 3 Name'},
        {fieldName: 'financialSystemFields.2.value', header: 'Financial System Field 3 Value'},
        {fieldName: 'financialSystemFields.3.name', header: 'Financial System Field 4 Name'},
        {fieldName: 'financialSystemFields.3.value', header: 'Financial System Field 4 Value'},
        {fieldName: 'financialSystemFields.4.name', header: 'Financial System Field 5 Name'},
        {fieldName: 'financialSystemFields.4.value', header: 'Financial System Field 5 Value'}
      ],
      generateHeaders: true,
      fileName: 'fundingSources',
      exportAsExcelCsv: true,
    },
    inputSelectorSettings: {
      selectLabel: 'Fiscal Year:',
      inputId: 'fiscalYearFilter',
      selectLabelClasses: 'bold ml-2 mr-1 pt-2',
      preSelectedValue: this.financeAdminService.currentFiscalYear
    },
    buttonGroupSettings: {
      buttonGroupId: 'fundingSourceStatusGroup',
      containerClasses: ' mt-1 mb-1',
      buttonIdPrefix: 'fundingSourceStatusButton',
      buttonGroupLabel: 'Funding Source statuses',
      buttonGroupTitle: 'Click one or more Funding Source Statuses to filter',
      preSelectedButtons: [this.dmlesTitleCase.transform(this.ACTIVE)]
    },
    showRefresh: true,
    showButtonGroup: true,
    showSelectInput: true
  };

  public fundingSourcePagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public buttonAriaLabel = 'Click to show/hide {status} Funding Sources';
  public statusSelections: Array<InputConfiguration> = [
    {
      name: this.dmlesTitleCase.transform(this.ACTIVE),
      title: this.buttonAriaLabel.replace(/{(.*?)}/, this.dmlesTitleCase.transform(this.ACTIVE))
    }, {
      name: this.dmlesTitleCase.transform(this.INACTIVE),
      title: this.buttonAriaLabel.replace(/{(.*?)}/, this.dmlesTitleCase.transform(this.INACTIVE))
    }
  ];

  constructor(public logger: LoggerService,
              public filterBy: FundingSourceSearchPipe,
              private navigationService: StateNavigationService,
              public orderBy: ArraySortPipePipe,
              public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService,
              public financeReferenceDataApiService: FinanceReferenceDataApiService,
              private dmlesTitleCase: DmlesTitleCasePipe,
              private utilService: UtilService) {
    super(financeAdminService, financeAdminApiService, logger);
    this.financeReferenceDataApiService.getRefDataDetail<FinancialSystem>(RefDataCollectionNames.FINANCIAL_SYSTEM)
      .pipe(
        take(1)
      ).subscribe(financialSystems => this.financialSystems = financialSystems);
  }

  public ngOnInit() {
    this.isLoadingData = true;
    this.getActiveFundingSourceContinuation();
    this.statusFilter = this.ACTIVE;
    this.financeAdminService.getFundingNodeConfigSubTypes()
      .pipe(take(1))
      .subscribe(subTypes => {
        this.types = subTypes;
      });

    this.fiscalYearFilter = this.financeAdminService.currentFiscalYear;
    this.financeAdminService.getFundingSourceFiscalYears()
      .pipe(take(1))
      .subscribe(result => {
        this.fiscalYears = result;
        const index = this.fiscalYears.findIndex(x => x.includes(this.fiscalYearFilter));
        if (index !== -1) {
          this.fiscalYears.splice(index, 1);
        }
        this.fiscalYears.sort();
        this.fiscalYears.push(this.fiscalYearFilter);
        this.fiscalYears.reverse();
        this.refreshFundingSourceData();
      });
    this.subscribeToRefresh();
  }
  private getActiveFundingSourceContinuation() {
    this.financeAdminApiService.getActiveFundingSourceContinuation()
      .pipe(take(1))
      .subscribe((fundingSourceContinuation) => {
        this.fundingSourceContinuation = fundingSourceContinuation;
        if (this.fundingSourceContinuation) {
          this.fundingSourceContinuation.endDate = new Date(this.fundingSourceContinuation.endDate);
          this.isFundingSourceContinuation = true;
        } else {
          this.isFundingSourceContinuation = false;
        }
        this.financeAdminService.setIsFundingSourceContinuation(this.isFundingSourceContinuation)
        this.financeAdminService.setFundingSourceContinuation(fundingSourceContinuation);
      });
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.financeAdminService.refreshFundingSources$,
      this.onRefreshClick.bind(this)
    );

    this.checkForFundingSourceContinuation().subscribe();
  }

  public addFundingSource() {
    this.navigationService.navigateTo(RouteConstants.FINANCE_FUNDING_SOURCE);
  }

  public addFundingSourceContinuation() {
    if (!this.isFundingSourceContinuation) {
      this.financeAdminService.setFundingSourceContinuation(new FundingSourceContinuation());
    }

    this.navigationService.navigateTo(RouteConstants.FINANCE_CONTINUING_RESOLUTION);
  }

  public iconChange(i) {
    this.collapsedDetailsFlag[i] = !this.collapsedDetailsFlag[i];
  }

  public setCollapsedFlags(param: boolean) {
    this.collapsedDetailsFlag = [];
    for (let i = 0; i < this.fundingSourceList.length; i++) {
      this.collapsedDetailsFlag.push(param);
    }
  }

  public fundingSourcesDataDisplayUpdated(data: any): void {
    if (!this.isLoadingData) {
      this.fundingSourceList = data.length ? data : [];
      this.setCollapsedFlags(true);
      this.fundingSourceFinancialSystemConfigLabelValues = this.calculateFinancialSystemConfigLabelValue();
    }
  }

  private calculateFinancialSystemConfigLabelValue(): {[id: string]: FinancialSystemConfigLabelValue[]} | undefined {
    if (this.fundingSourceList.length > 0) {
      const financialSystem: FinancialSystem = this.financialSystems
        .find(finSys => finSys.id === this.fundingSourceList[0].financialSystemRef.id);
      const financialSystemConfigLabelValues: {[id: string]: FinancialSystemConfigLabelValue[]} = {};

      for (const fundingSource of this.fundingSourceList) {
        financialSystemConfigLabelValues[fundingSource.id] = [];
        const fundingSourceConfigLabelValues = this.getFinancialSystemConfigLabelValues(fundingSource, financialSystem);
        if (fundingSourceConfigLabelValues && fundingSourceConfigLabelValues.length > 0) {
          financialSystemConfigLabelValues[fundingSource.id] = fundingSourceConfigLabelValues;
        }
      }
      return financialSystemConfigLabelValues;
    }
  }

  public filterList() {
    this.fundingSourceList = this.filterBy.transform(
      this.fundingSourceList, this.searchText, this.statusFilter, this.typeFilter, this.filterField
    );
  }

  public onFiscalYearChange(param: string) {
    if (!this.isLoadingData && this.fiscalYearFilter !== param) {
      this.fiscalYearFilter = param;
      this.refreshFundingSourceData();
    }
  }

  public onStatusFilterChange(param: Array<string>) {
    if (!this.isLoadingData) {
      if (param.length === 1 && param.includes(this.dmlesTitleCase.transform(this.ACTIVE))) {
        this.statusFilter = this.ACTIVE;
      } else if (param.length === 1 && param.includes(this.dmlesTitleCase.transform(this.INACTIVE))) {
        this.statusFilter = this.INACTIVE;
      } else {
        this.statusFilter = '';
      }
      this.filterList();
      this.fundingSourcesWrapperComponent.populateDataList(this.fundingSourceList);
    }
  }

  public onRefreshClick() {
    this.refreshFundingSourceData();
  }

  public refreshFundingSourceData() {
    this.isLoadingData = true;
    this.financeAdminService.getAllFundingSourcesByFiscalYear(this.fiscalYearFilter)
      .subscribe(result => {
        this.fundingSourceList = this.filterBy.transform(
          result, this.searchText, this.statusFilter, this.typeFilter, this.filterField
        );
        this.setCollapsedFlags(true);
        this.fundingSourcesWrapperComponent.populateDataList(this.fundingSourceList);
        this.isLoadingData = false;
      });
  }

  public editFundingSource(row: FundingSource) {
    this.logger.debug(`editFundingSourceId = ${row.id}`);
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE, {
      fundingSourceId: row.id,
      isEditing: true,
    });
  }

  public selectFundingSource(row: FundingSource) {
    this.logger.debug(`selectFundingSourceId = ${row.id}`);
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FINANCE_FUNDING_SOURCE_DETAIL, {
      fundingSourceId: row.id,
    });
  }

  public viewFundingSourceContinuation() {
    this.navigationService.navigateTo(RouteConstants.FINANCE_CONTINUING_RESOLUTION);
  }
}
