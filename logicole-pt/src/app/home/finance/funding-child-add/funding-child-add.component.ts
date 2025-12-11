import {Component, ViewChild} from '@angular/core';
import {FinanceAdminService} from '../services/finance-admin.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FundingNode} from '../models/funding-node.model';
import {FundingSourceRef} from '../models/funding-source/funding-source-ref.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {FundingNodeBase} from '../common/funding-node.base';
import {FundingNodeChild} from '../models/funding-node-child.model';
import {FinanceAdminApiService} from '../services/finance-admin-api.service';
import {Transition} from '@uirouter/angular';
import {concatMap, take, takeUntil, tap} from 'rxjs/operators';
import {Observable} from 'rxjs';
import {FundingSourceWrapper} from '../models/funding-source-wrapper.model';
import {ProcessingBalance} from '../models/processing-balance.model';

@Component({
  selector: 'lc-funding-child-add',
  templateUrl: './funding-child-add.component.html'
})
export class FundingChildAddComponent extends FundingNodeBase {
  public PAGE_SIZE: number = 10;
  public EXPENSE_CENTER_TOTALS_ERROR = 'Expense Center targets must be less than or equal to Project Center target';
  public fundingChildPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public buyerOrgPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public isFinancialCommodityCodeData: boolean = false;
  public isFinancialCommodityCodeDataComplete: boolean = false;
  public isTargetValid: boolean = false;
  public isAutoGenerateChildName: boolean = false;
  public isTargetRequired: boolean = false;
  public loadingSourceRefs: boolean = false;
  public isAddingExpenseCenterValid: boolean = true;
  public newExpenseCenters: Array<FundingNodeChild> = [];
  public filteredSourceRefs: FundingSourceRef[] = [];
  public fundingSourceRefLists: any[] = [];
  public selectedSourceRefs: Array<string> = [];
  public fundingOrgItems: FundingNode[];
  public expenseCenterTotalTargets: number = 0;

  @ViewChild('fundingChildInfoForm')
  public fundingChildInfoForm: NgForm;


  @ViewChild('fundingOrgWrapper')
  public fundingOrgWrapperComponent: LcDataWrapperComponent;
  public fundingOrgWrapperSettings: LcDataWrapperSettings = {
    id: 'fundingOrgWrapper',
    title: 'Available Organizations',
    dataFields: [
      {name: 'authorizedOrgs.0.nodeRef.name', label: 'Customer', sortable: true, filterable: true, exportable: true},
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'target', label: 'Target', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      fields: ['authorizedOrgs.0.nodeRef.name', 'name', 'description', 'target']
    },
    sortSettings: {
      sortFields: [
        {name: 'authorizedOrgs.0.nodeRef.name', label: 'Customer'},
        {name: 'name', label: 'Name'},
        {name: 'description', label: 'Description'},
        {name: 'target', label: 'Target'}
      ],
      sortDirection: '',
      defaultSortField: 'authorizedOrgs.0.nodeRef.name'
    },
    paginationSettings: {
      itemsPerPage: this.PAGE_SIZE
    },
    showRefresh: false, showExport: false,
    showButtonGroup: false, showSelectInput: false,
    isInnerObject: true
  };

  @ViewChild('fundingChildWrapper')
  public fundingChildWrapperComponent: LcDataWrapperComponent;
  public fundingChildWrapperSettings: LcDataWrapperSettings = {
    id: 'fundingChildWrapper',
    title: 'Current Authorized ' + this.getFundingChildDisplay() + 's',
    dataFields: [
      {name: 'fundingNodeType', label: 'Type', sortable: false, filterable: false, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true},
      {name: 'name', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'description', label: 'Description', sortable: true, filterable: true, exportable: true},
      {name: 'fiscalYear', label: 'Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'target', label: 'Target', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      fields: ['status', 'name', 'description', 'target']
    },
    sortSettings: {
      sortFields: [
        {name: 'status', label: 'Status'},
        {name: 'name', label: 'Name'},
        {name: 'description', label: 'Description'},
        {name: 'target', label: 'Target'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    paginationSettings: {
      itemsPerPage: this.PAGE_SIZE
    },
    showRefresh: true,
    showExport: false,
    showButtonGroup: false,
    showSelectInput: false,
    isInnerObject: true
  };

  constructor(public logger: LoggerService,
              public financeAdminService: FinanceAdminService,
              public financeAdminApiService: FinanceAdminApiService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private transition: Transition) {
    super(financeAdminService, financeAdminApiService, logger);
  }

  public getData() {
    const transitionParams = this.transition.params();
    if (transitionParams) {
      const fundingSourceId = transitionParams.fundingSourceId;
      const fundingNodeId = transitionParams.fundingNodeId;

      const fundingChildConfig$ = () => {
        if (this.fundingChildConfig) {
          this.isAutoGenerateChildName = this.fundingChildConfig.autoGenerateName;
          this.isTargetRequired = this.fundingChildConfig.requireTarget;
        }
      };

      const common$ = (): Observable<FundingNode[]> => {
        return this.getBuyers()
          .pipe(
            tap(fundingNodes => this.setBaseProperties()),
            tap(_ => fundingChildConfig$()),
            tap(_ => this.draftNewExpenseCenters()),
            tap(_ => this.expenseCenterTotalTargets = this.selectedFund.getExpenseCenterTotalTargets())
          );
      };

      const fundingNode$ = (fundingNodeId): Observable<FundingNode[]> => {
        return this.financeAdminService.getFundingNodeById(fundingNodeId)
          .pipe(
            tap(processingBalance => this.selectedFund = new ProcessingBalance(processingBalance)),
            // TODO: what happens when there are more refs
            concatMap(processingBalance => this.financeAdminService.getProjectCenterList(processingBalance.fundingNode.fundingSourceRefs[0].id)),
            tap(detailFundingNodes => this.detailFundingNodes = detailFundingNodes),
            concatMap(processingBalance => this.getBuyers()),
            takeUntil(this.destroy$)
          );
      };

      const fundingSource$ = (fundingSourceId): Observable<FundingSourceWrapper> => {
        return this.financeAdminService.getFundingSourceById(fundingSourceId)
          .pipe(
            tap(fundingSourceWrapper => this.selectedFundingSource = fundingSourceWrapper.fundingSource),
            takeUntil(this.destroy$)
          );
      };

      if (fundingNodeId && fundingSourceId) {
        fundingNode$(fundingNodeId)
          .pipe(
            concatMap(processingBalance => fundingSource$(fundingSourceId)),
            concatMap(fundingSourceWrapper => this.financeAdminService.getProjectCenterList(fundingSourceId)),
            tap(detailFundingNodes => this.detailFundingNodes = detailFundingNodes),
            concatMap(_ => common$())
          )
          .subscribe(_ => {
            this.refreshSources();
          });
      }

      if (fundingNodeId && !fundingSourceId) {
        fundingNode$(fundingNodeId)
          .pipe(
            concatMap(_ => common$())
          )
          .subscribe(_ => {
            this.refreshSources();
          });
      }
    }
  }

  public getBuyers(fundId?: string): Observable<FundingNode[] | undefined> {
    let id: string = null;
    if (fundId) {
      id = fundId;
    } else if (this.selectedFund) {
      id = this.selectedFund.fundingNode.id;
    }

    if (id) {
      return this.financeAdminApiService.getFundingOrgsForCurrentNodeId(id)
        .pipe(
          tap(buyerNodes => {
            this.fundingOrgItems = buyerNodes;
          }),
          takeUntil(this.destroy$)
        );
    }
  }

  public buyerOrgDataDisplayUpdated(data: any): void {
    this.fundingOrgItems = data.length ? data : [];
  }

  public refreshFundingChildList() {
    if (this.fundingChildWrapperComponent && this.selectedFund) {
      this.fundingChildWrapperComponent.populateDataList(this.selectedFund.fundingNode.children);
      this.fundingChildWrapperComponent.clearAllFilters();
    }
  }

  public fundingChildDataDisplayUpdated(data: any): void {
    if (this.selectedFund) {
      this.selectedFund.fundingNode.children = data.length ? data : [];
    }
  }

  public checkFinancialCommodityCodeData(event) {
    this.logger.debug(`checkFinancialCommodityCodeData`);

    this.isFinancialCommodityCodeData = true;
    this.checkFinancialCommodityCodeDataComplete();
  }

  public checkFinancialCommodityCodeDataComplete() {
    if (this.isFinancialCommodityCodeData) {
      this.isFinancialCommodityCodeDataComplete = true;
    } else {
      this.isFinancialCommodityCodeDataComplete = false;
    }
  }

  public onChangeFundingNode() {
    const fundingNodeId = this.selectedFund.fundingNode.id;
    this.financeAdminService.getFundingNodeById(fundingNodeId)
      .pipe(
        take(1),
        concatMap(processingBalance => this.getBuyers(fundingNodeId))
      ).subscribe();
  }

  private draftNewExpenseCenters() {
    this.newExpenseCenters = [];
    this.filteredSourceRefs = [];
    if (this.fundingOrgItems) {
      this.loadingSourceRefs = true;
      const currentFY = this.financeAdminService.currentFiscalYear;
      for (let i = 0; i < this.fundingOrgItems.length; i++) {
        this.selectedSourceRefs[i] = '';
        const newExpenseCenter: FundingNodeChild = new FundingNodeChild();
        newExpenseCenter.fiscalYear = currentFY;
        newExpenseCenter.target = 0.00;
        newExpenseCenter.authorizedOrgs = [];
        const prefilteredSourceRefs = [...this.fundingOrgItems[i].fundingSourceRefs];
        this.filteredSourceRefs = prefilteredSourceRefs.filter(sourceRef => sourceRef.status === 'Active');
        if (this.filteredSourceRefs && this.filteredSourceRefs.length) {
          newExpenseCenter.fundingSourceRef = this.filteredSourceRefs[0];
          this.generateFundingSourceRefList(this.filteredSourceRefs);
        }
        newExpenseCenter.authorizedOrgs = [];
        newExpenseCenter.authorizedOrgs.push(this.fundingOrgItems[i].authorizedOrgs[0]);
        this.newExpenseCenters.push(newExpenseCenter);
      }
      this.loadingSourceRefs = false;
    }
  }

  private generateFundingSourceRefList(filteredSourceRefs: FundingSourceRef[]) {
    const fundingSourceRefList: any[] = [];
    for (const sourceReference of filteredSourceRefs) {
      if (sourceReference.sloa) {
        fundingSourceRefList.push({
          id: sourceReference.id,
          optionValue: 'SLOA ' + (sourceReference.sloa.mainAccountCode ? sourceReference.sloa.mainAccountCode : ' ')
                     + ' | ' + (sourceReference.sloa.functionalArea ? sourceReference.sloa.functionalArea : ' ')
                     + ' | ' + (sourceReference.sloa.subAccount ? sourceReference.sloa.subAccount : ' ')
                     + ' | ' + (sourceReference.sloa.departmentRegular ? sourceReference.sloa.departmentRegular : ' ')
                     + ' | ' + (sourceReference.startFiscalYear ? sourceReference.startFiscalYear : ' ')
                     + ' | ' + (sourceReference.endFiscalYear ? sourceReference.endFiscalYear : ' ')
                     + ' | ' + (sourceReference.sloa.availabilityType ? sourceReference.sloa.availabilityType : ' ')
                     + ' | ' + (sourceReference.sloa.reimbursable ? sourceReference.sloa.reimbursable : ' ')
                     + ' | ' + (sourceReference.sloa.budgetLineItemId ? sourceReference.sloa.budgetLineItemId : ' ')
                     + ' | ' + (sourceReference.sloa.subAllocationHolder ? sourceReference.sloa.subAllocationHolder : ' ')
                     + ' | ' + (sourceReference.sloa.agencyDisbursingId ? sourceReference.sloa.agencyDisbursingId : ' ')
                     + ' | ' + (sourceReference.sloa.agencyAccountingId ? sourceReference.sloa.agencyAccountingId : ' ')
                     + ' | ' + (sourceReference.sloa.fundingCenter ? sourceReference.sloa.fundingCenter : ' ')
                     + ' | ' + (sourceReference.sloa.projectIdentifier ? sourceReference.sloa.projectIdentifier : ' ')
                     + ' | ' + (sourceReference.sloa.activity ? sourceReference.sloa.activity : ' ')
                     + ' | ' + (sourceReference.sloa.functionalArea ? sourceReference.sloa.functionalArea : ' ')
                     + ' | ' + (sourceReference.sloa.fundCode ? sourceReference.sloa.fundCode : ' ')
        });
      }
    }
    this.fundingSourceRefLists.push(fundingSourceRefList);
  }

  public onSaveFundingChild(fundingNodeId: string, row: FundingNodeChild) {
    if (!row.name || !row.description || row.name === "" || row.description === "") {
      this.notificationService.errorMsg("Name and Description are required")
    } else {
      this.financeAdminApiService.createFundingNodeChild(fundingNodeId, row)
        .pipe(
          tap(processingBalance => this.selectedFund = new ProcessingBalance(processingBalance)),
          tap(processingBalance => this.refreshFundingChildList()),
          concatMap(processingBalance => this.getBuyers()),
          tap(processingBalance => this.draftNewExpenseCenters()),
          tap(_ => this.expenseCenterTotalTargets = this.selectedFund.getExpenseCenterTotalTargets())
        )
        .subscribe(_ => {
          this.refreshSources();
        });
    }
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public revert() {
    this.getData();
  }

  public changeTarget(row: FundingNode, newTarget: number) {
    // this.financeAdminService.validateTarget(row);
  }

  public setDefaultFundCheckbox(existingChild) {
    if (!existingChild.selected) {
      existingChild.selected = 'true';
    } else {
      existingChild.selected = 'false';
    }
    this.setDefaultFund(existingChild.authorizedOrgs[0].nodeRef.name, existingChild.id, existingChild.selected);
  }

  public setDefaultFund(orgLabel: string, fundingChildId: string, resetFlag: string) {
    if (orgLabel.length > 0) {
        this.logger.debug(`setDefaultFund`);
        this.financeAdminApiService.setDefaultFund(orgLabel, fundingChildId, resetFlag)
          .pipe(take(1))
          .subscribe((updatedFund) => {
            this.selectedFund.fundingNode = updatedFund;
          });
    }
  }

  public fundingSourceRefChange($event: any, index: number) {
    for (let i = 0; i < this.filteredSourceRefs.length; i++) {
      if (this.filteredSourceRefs[i].id === $event.id) {
        this.newExpenseCenters[index].fundingSourceRef = this.filteredSourceRefs[i];
        break;
      }
    }
  }

  public onCallBack(target: number) {
    if (target !== null && target !== undefined) {
      const totals = this.expenseCenterTotalTargets + target;
        (totals > this.selectedFund.fundingNode.target)
          ? this.isAddingExpenseCenterValid = false
          : this.isAddingExpenseCenterValid = true
    }
  }
}
