import {Component, OnInit, OnDestroy, ViewChild} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {FundingNode} from '../models/funding-node.model';
import {FundUsageType} from '../models/fund-usage-type.model';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {FundingNodeSearchPipe} from '../pipes/funding-node-search.pipe';
import {Observable, Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {InputConfiguration} from '../../../models/input-configuration.model';
import {DmlesTitleCasePipe} from '../../../pipes/dmles-title-case.pipe';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {RefDataCollectionNames} from '../enums/ref-data-collection-names.enum';
import {take, takeUntil} from 'rxjs/operators';
import {FinanceBase} from '../common/finance.base';
import {UtilService} from '../../../services/util.service';
import {FinanceReferenceDataApiService} from '../services/finance-reference-data-api.service';

@Component({
  selector: 'lc-funding-search',
  templateUrl: './funding-search.component.html',
  styleUrls: []
})
export class FundingSearchComponent extends FinanceBase implements OnInit {
  public fundingNodeList: FundingNode[] = [];
  public isLoadingData: boolean = false;
  public searchText: string = '';
  public sortField: string = 'name';
  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public fiscalYears: string[] = [];
  public fiscalYearFilter: string;
  public statusFilter: string;
  public typeFilter: string = '';
  public PAGE_SIZE: number = 10;
  public collapsedDetailsFlag: boolean[] = [];
  public filterField: string = '';
  public fundUsageTypes$: Observable<FundUsageType[]>;

  @ViewChild('fundingNodesWrapper', {static: true})
  public fundingNodesWrapperComponent: LcDataWrapperComponent;
  public fundingNodesWrapperSettings: LcDataWrapperSettings = {
    id: 'fundingNodesWrapper',
    title: 'Funding Nodes',
    dataFields: [
      {name: 'fundingNodeType', label: 'Type', sortable: false, filterable: false, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'fiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'target', label: 'Target', sortable: true, filterable: true, exportable: true},
      {
        name: 'fundingSourceRefs.0.financialSystemRef.name',
        label: 'Financial System',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {name: 'balances.commitments', label: 'Commitments', sortable: false, filterable: false, exportable: true},
      {name: 'balances.obligations', label: 'Obligations', sortable: false, filterable: false, exportable: true},
      {name: 'balances.credits', label: 'Credits', sortable: false, filterable: false, exportable: true},
      {name: 'balances.nSales', label: 'Non-Reimbursable Sales', sortable: false, filterable: false, exportable: true},
      {name: 'balances.rSales', label: 'Reimbursable Sales', sortable: false, filterable: false, exportable: true},
      {name: 'balances.expenses', label: 'Expenses', sortable: false, filterable: false, exportable: true},
      {name: 'balances.surcharges', label: 'Surcharges', sortable: false, filterable: false, exportable: true},
      {name: 'children.0.fundingNodeType', label: 'Child Type', sortable: false, filterable: false, exportable: true},
      {name: 'children.0.status', label: 'Child Status', sortable: false, filterable: true, exportable: true},
      {name: 'children.0.name', label: 'Child Name', sortable: false, filterable: true, exportable: true},
      {name: 'children.0.description', label: 'Child Description', sortable: false, filterable: true, exportable: true},
      {name: 'children.0.fiscalYear', label: 'Child Fiscal Year', sortable: false, filterable: true, exportable: true},
      {name: 'children.0.target', label: 'Child Target', sortable: false, filterable: true, exportable: true},
      {
        name: 'children.0.authorizedOrgs.0.nodeRef.name',
        label: 'Buyer Name',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'children.0.balances.commitments',
        label: 'Child Commitments',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'children.0.balances.obligations',
        label: 'Child Obligations',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'children.0.balances.credits',
        label: 'Child Credits',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'children.0.balances.nSales',
        label: 'Child Non-Reimbursable Sales',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'children.0.balances.rSales',
        label: 'Child Reimbursable Sales',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'children.0.balances.expenses',
        label: 'Child Expenses',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'children.0.balances.surcharges',
        label: 'Child Surcharges',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {name: 'fundingSourceRef.sloa.activity', label: 'Activity', sortable: false, filterable: false, exportable: true},
      {
        name: 'fundingSourceRef.sloa.agencyAccountingId',
        label: 'Agency Accounting',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.agencyDisbursingId',
        label: 'Agency Disbursing',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.availabilityType',
        label: 'Availability Type',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.budgetActivity',
        label: 'Budget Activity',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.budgetAllotmentLineItemId',
        label: 'Budget Allotment Line Item',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.budgetLineItemId',
        label: 'Budget Line Item',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.budgetSubActivity',
        label: 'Budget Sub Activity',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.businessEventType',
        label: 'Business Event Type',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.costCenter',
        label: 'Cost Center',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.departmentRegular',
        label: 'Department Regular Code',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.departmentTransfer',
        label: 'Department Transfer Code',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.endFiscalYear',
        label: 'Ending Fiscal Year',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.functionalArea',
        label: 'Functional Area',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.fundCode',
        label: 'Fund Code',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.fundingCenter',
        label: 'Funding Center',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.mainAccountCode',
        label: 'Main Account Code',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.mainAccountType',
        label: 'Main Account Type',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.projectIdentifier',
        label: 'Project (WBS)',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.reimbursable',
        label: 'Reimbursable Code',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.startFiscalYear',
        label: 'Starting Fiscal Year',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.subAccount',
        label: 'Sub Account',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.subAllocationHolder',
        label: 'Sub Allocation Holder',
        sortable: false,
        filterable: false,
        exportable: true
      },
      {
        name: 'fundingSourceRef.sloa.workOrderId',
        label: 'Work Order',
        sortable: false,
        filterable: false,
        exportable: true
      }
    ],
    sortSettings: {
      sortFields: [
        {name: 'status', label: 'Status'},
        {name: 'name', label: 'Name'},
        {name: 'description', label: 'Description'},
        {name: 'fiscalYear', label: 'Fiscal Year'},
        {name: 'target', label: 'Target'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    paginationSettings: {
      itemsPerPage: this.PAGE_SIZE
    },
    exportSettings: {
      columns: [
        {fieldName: 'fundingNodeType', header: 'Type'},
        {fieldName: 'name', header: 'Name'},
        {fieldName: 'description', header: 'Description'},
        {fieldName: 'fundingSourceRef.financialSystemRef.name', header: 'Financial System Name'},
        {fieldName: 'target', header: 'Target'},
        {fieldName: 'status', header: 'Status'},
        {fieldName: 'fiscalYear', header: 'Fiscal Year'},
        {fieldName: 'balances.commitments', header: 'Commitments'},
        {fieldName: 'balances.obligations', header: 'Obligations'},
        {fieldName: 'balances.credits', header: 'Credits'},
        {fieldName: 'balances.nSales', header: 'Non-Reimbursable Sales'},
        {fieldName: 'balances.rSales', header: 'Reimbursable Sales'},
        {fieldName: 'balances.expenses', header: 'Expenses'},
        {fieldName: 'balances.surcharges', header: 'Surcharges'},
        {fieldName: 'children.0.fundingNodeType', header: 'Child Type'},
        {fieldName: 'children.0.status', header: 'Child Status'},
        {fieldName: 'children.0.name', header: 'Child Name'},
        {fieldName: 'children.0.description', header: 'Child Description'},
        {fieldName: 'children.0.fiscalYear', header: 'Child Fiscal Year'},
        {fieldName: 'children.0.target', header: 'Child Target'},
        {fieldName: 'children.0.authorizedOrgs.0.nodeRef.name', header: 'Buyer Name'},
        {fieldName: 'children.0.balances.commitments', header: 'Child Commitments'},
        {fieldName: 'children.0.balances.obligations', header: 'Child Obligations'},
        {fieldName: 'children.0.balances.credits', header: 'Child Credits'},
        {fieldName: 'children.0.balances.nSales', header: 'Child Non-Reimbursable Sales'},
        {fieldName: 'children.0.balances.rSales', header: 'Child Reimbursable Sales'},
        {fieldName: 'children.0.balances.expenses', header: 'Child Expenses'},
        {fieldName: 'children.0.balances.surcharges', header: 'Child Surcharges'},
        {fieldName: 'fundingSourceRef.name', header: 'Funding Source Name'},
        {fieldName: 'fundingSourceRef.sloa.activity', header: 'Funding Source Activity'},
        {fieldName: 'fundingSourceRef.sloa.agencyAccountingId', header: 'Funding Source Agency Accounting'},
        {fieldName: 'fundingSourceRef.sloa.agencyDisbursingId', header: 'Funding Source Agency Disbursing'},
        {fieldName: 'fundingSourceRef.sloa.availabilityType', header: 'Funding Source Availability Type'},
        {fieldName: 'fundingSourceRef.sloa.budgetAllotmentLineItemId', header: 'Funding Source Budget Allotment Line Item'},
        {fieldName: 'fundingSourceRef.sloa.budgetLineItemId', header: 'Funding Source Budget Line Item'},
        {fieldName: 'fundingSourceRef.sloa.budgetActivity', header: 'Funding Source Budget Activity'},
        {fieldName: 'fundingSourceRef.sloa.budgetSubActivity', header: 'Funding Source Budget Sub Activity'},
        {fieldName: 'fundingSourceRef.sloa.businessEventType', header: 'Funding Source Business Event Type'},
        {fieldName: 'fundingSourceRef.sloa.costCenter', header: 'Funding Source Cost Center'},
        {fieldName: 'fundingSourceRef.sloa.costElement', header: 'Funding Source Cost Element'},
        {fieldName: 'fundingSourceRef.sloa.departmentRegular', header: 'Funding Source Department Regular'},
        {fieldName: 'fundingSourceRef.sloa.departmentTransfer', header: 'Funding Source Department Transfer'},
        {fieldName: 'fundingSourceRef.sloa.functionalArea', header: 'Funding Source Functional Area'},
        {fieldName: 'fundingSourceRef.sloa.fundingCenter', header: 'Funding Source Funding Center'},
        {fieldName: 'fundingSourceRef.sloa.mainAccountCode', header: 'Funding Source Main Account Code'},
        {fieldName: 'fundingSourceRef.sloa.mainAccountType', header: 'Funding Source Main Account Type'},
        {fieldName: 'fundingSourceRef.sloa.objectClass', header: 'Funding Source Object Class'},
        {fieldName: 'fundingSourceRef.sloa.programYear', header: 'Funding Source Program Year'},
        {fieldName: 'fundingSourceRef.sloa.projectIdentifier', header: 'Funding Source Project Identifier'},
        {fieldName: 'fundingSourceRef.sloa.reimbursable', header: 'Funding Source Reimbursable'},
        {fieldName: 'fundingSourceRef.sloa.subAccount', header: 'Funding Source Sub Account'},
        {fieldName: 'fundingSourceRef.sloa.subAllocationHolder', header: 'Funding Source Sub Allocation Holder'},
        {fieldName: 'fundingSourceRef.sloa.subClass', header: 'Funding Source Sub Class'},
        {fieldName: 'fundingSourceRef.sloa.workOrderId', header: 'Funding Source Work Order Id'},
        {fieldName: 'fundingSourceRef.sloa.fundCode', header: 'Funding Source Fund Code'},
        {fieldName: 'fundingSourceRef.beginDate', header: 'Funding Source Begin Date', dataType: 'date'},
        {fieldName: 'fundingSourceRef.endDate', header: 'Funding Source End Date', dataType: 'date'}
      ],
      generateHeaders: true,
      fileName: 'FundingNodes',
      exportAsExcelCsv: true,
    },
    inputSelectorSettings: {
      selectLabel: 'Fiscal Year:',
      inputId: 'fiscalYearFilter',
      selectLabelClasses: 'bold ml-2 mr-1 pt-2',
      preSelectedValue: this.financeAdminService.currentFiscalYear
    },
    buttonGroupSettings: {
      buttonGroupId: 'fundingNodesStatusGroup',
      containerClasses: ' mt-1 mb-1',
      buttonIdPrefix: 'fundingNodesStatusButton',
      buttonGroupLabel: 'Funding Node statuses',
      buttonGroupTitle: 'Click one or more Funding Node Statuses to filter',
      preSelectedButtons: [this.dmlesTitleCase.transform(this.ACTIVE)]
    },
    showRefresh: true,
    showButtonGroup: true,
    showSelectInput: true
  };

  public fundingNodePagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public buttonAriaLabel = 'Click to show/hide {status} Funding Nodes';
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
              public orderBy: ArraySortPipePipe,
              private navigationService: StateNavigationService,
              public filterBy: FundingNodeSearchPipe,
              private dmlesTitleCase: DmlesTitleCasePipe,
              public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService,
              public financeReferenceDataApiService: FinanceReferenceDataApiService,
              private utilService: UtilService) {
    super(financeAdminService, financeAdminApiService, logger);
  }

  public ngOnInit() {
    this.isLoadingData = true;
    this.statusFilter = this.ACTIVE;
    this.fundUsageTypes$ = this.financeReferenceDataApiService.getRefDataDetail<FundUsageType>(RefDataCollectionNames.FUND_USAGE_TYPE);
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
        this.refreshFundData();
      });

    this.subscribeToRefresh();
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.financeAdminService.refreshFundingNodes$,
      this.onRefreshClick.bind(this, ));
  }

  public refreshFundData() {
    this.isLoadingData = true;
    this.financeAdminService.getAllFundingNodesByFiscalYear(this.fiscalYearFilter)
      .subscribe(fundingNodes => {
        this.fundingNodeList = fundingNodes;
        this.filterList();
        this.setCollapsedFlags(true);
        this.isLoadingData = false;
      });
    this.financeAdminService.getAllFundingNodeFiscalYears()
      .pipe(takeUntil(this.destroy$))
      .subscribe(fiscalYears => {
        this.fiscalYears = fiscalYears;
        if (this.fiscalYears.findIndex(x => x.includes(this.financeAdminService.currentFiscalYear)) < 0) {
          this.fiscalYears.push(this.financeAdminService.currentFiscalYear);
        }
        this.fiscalYears.sort();
        this.fiscalYears.reverse();
      });
  }

  public clearFilter() {
    this.typeFilter = '';
    this.filterList();
  }

  public filterList() {
    this.fundingNodeList = this.filterBy.transform(
      this.fundingNodeList, this.searchText, this.statusFilter, this.typeFilter, this.filterField
    );
    this.fundingNodesWrapperComponent.populateDataList(this.fundingNodeList);
  }

  public fundingNodesDataDisplayUpdated(data: any): void {
    if (!this.isLoadingData) {
      this.fundingNodeList = data.length ? data : [];
    }
  }

  public onFiscalYearChange(param: string) {
    if (!this.isLoadingData && this.fiscalYearFilter !== param) {
      this.fiscalYearFilter = param;
      this.refreshFundData();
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
    }
  }

  public onTypeFilterChange() {
    this.filterList();
  }

  public onRefreshClick(param: string = '') {
    this.refreshFundData();
  }

  public iconChange(i) {
    this.collapsedDetailsFlag[i] = !this.collapsedDetailsFlag[i];
  }

  public setCollapsedFlags(param: boolean) {
    this.collapsedDetailsFlag = [];
    if (this.fundingNodeList) {
      for (let i = 0; i < this.fundingNodeList.length; i++) {
        this.collapsedDetailsFlag.push(param);
      }
    }
  }

}
