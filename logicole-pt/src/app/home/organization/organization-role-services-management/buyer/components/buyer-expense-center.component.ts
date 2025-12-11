import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {UtilService} from '../../../../../services/util.service';
import {BuyerService} from '../services/buyer.service';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {BuyerExpenseCenter} from '@lc-buyer-models';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Subject} from 'rxjs';
import {AuthorizedNode} from '../../../../finance/models/authorized-node.model';
import {takeUntil} from 'rxjs/operators';
import {ElementConstants} from '@lc-constants/*';
import {FundingNode} from '../../../../finance/models/funding-node.model';
import {AuthorizedOrg} from '../../../../finance/models/authorized-org.model';
import {FundingNodeChild} from '../../../../finance/models/funding-node-child.model';
import {FundingSourceRef} from '../../../../finance/models/funding-source/funding-source-ref.model';

@Component({
  selector: 'buyer-expense-center',
  templateUrl: 'buyer-expense-center.component.html'
})
export class BuyerExpenseCenterComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isAddingExpenseCenter: boolean = false;
  public loadingSourceRefs: boolean = false;
  public expenseCenterListPagingSelections: Array<number> = [5, 10, 25, 50];
  public isExpenseCentersLoading: boolean = false;
  public associatedExpenseCenters: Array<BuyerExpenseCenter> = [];
  public associatedProjectCenters: Array<FundingNode> = [];
  public newExpenseCenters: Array<FundingNodeChild> = [];
  public filteredSourceRefs: FundingSourceRef[] = [];
  public fundingSourceRefLists: any[] = [];
  public selectedSourceRefs: Array<string> = [];
  public filteredSourceRefsList: Array<Array<FundingSourceRef>> = [];

  @ViewChild('expenseCenterListComponentWrapper', {static: true})
  public expenseCenterListWrapperComponent: LcDataWrapperComponent;
  public expenseCenterListWrapperSettings: LcDataWrapperSettings = {
    id: 'expenseCenterListComponentWrapper',
    title: 'Expense Centers',
    titleIcon: '',
    headerButtons: [
      {
        actionId: 'addBuyerExpenseCenterButton',
        text: 'Add',
        icon: 'fa-plus-square',
        isDisabled: !this.permissionService.checkElements(ElementConstants.ORGANIZATION_EXPENSE_ADD) || this.isAddingExpenseCenter ||
                    this.buyerService.currentBuyer.level !== 'Customer' ||
                    this.buyerService.currentBuyer.organizationRef.name.toUpperCase().includes('LOG'),
        tooltipSettings: {
          ariaLabel: 'Click here to add an Expense Center associated with this Customer Account',
          text: 'Click here to add an Expense Center associated with this Customer Account',
          placement: 'right'
        }
      }
    ],
    dataFields: [
      {label: 'Name', name: 'name', sortable: true, filterable: true, exportable: true},
      {label: 'Description', name: 'description', sortable: true, filterable: true, exportable: true},
    ],
    exportSettings: {
      columns: [
        {header: 'Name', fieldName: 'name'},
        {header: 'Description', fieldName: 'description'},
        {header: 'Target', fieldName: 'target'},
        {header: 'Available Balance', fieldName: 'availableBalance'}
      ],
      generateHeaders: true,
      fileName: 'Expense Centers',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 5
    },
    showRefresh: true
  };

  @ViewChild('projectCenterListComponentWrapper', {static: false})
  public projectCenterListWrapperComponent: LcDataWrapperComponent;
  public projectCenterListWrapperSettings: LcDataWrapperSettings = {
    id: 'projectCenterListComponentWrapper',
    title: 'Add Expense Center',
    titleIcon: '',
    headerButtons: [
      {
        actionId: 'cancelAddBuyerExpenseCenterButton',
        text: 'Close',
        icon: 'fa-times',
        tooltipSettings: {
          ariaLabel: 'Click here to stop adding new Expense Centers',
          text: 'Click here to stop adding new Expense Centers',
          placement: 'right'
        }
      }
    ],
    dataFields: [
      {label: 'Name', name: 'name'},
      {label: 'Description', name: 'description'},
      {label: 'Target', name: 'target'}
    ],
    paginationSettings: {
      itemsPerPage: 5
    },
    showRefresh: false
  };

  constructor(public buyerService: BuyerService,
              private logger: LoggerService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.loadExpenseCenters();
  }
  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onHeaderButtonClick(actionId: string): void {
    switch (actionId) {
      case 'addBuyerExpenseCenterButton':
        this.addBuyerExpenseCenter();
        break;
      case 'cancelAddBuyerExpenseCenterButton':
        this.cancelAddingBuyerExpenseCenter();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public addBuyerExpenseCenter() {
    if (this.buyerService.informationSectionEditable || this.buyerService.contactSectionEditable || this.buyerService.addressSectionEditable) {
      this.notificationService.warningMsg('Another section is being edited.  Only one section may be edited at a time');
    } else {
      this.loadProjectCenters();
    }
  }

  private loadProjectCenters() {
    this.associatedProjectCenters = [];
    this.filteredSourceRefs = [];
    this.isAddingExpenseCenter = true;
    this.buyerService.getProjectCenters().pipe(takeUntil(this.destroy$)).subscribe((result) => {
      this.loadingSourceRefs = true;
      this.newExpenseCenters = [];
      for (let k = 0; k < result.length; k++) {
        const newExpenseCenter: FundingNodeChild = new FundingNodeChild();
        const prefilteredSourceRefs = [...result[k].fundingSourceRefs];
        this.filteredSourceRefs = prefilteredSourceRefs.filter(sourceRef => sourceRef.status === 'Active');
        if (this.filteredSourceRefs && this.filteredSourceRefs.length) {
          this.associatedProjectCenters.push(result[k]);
          newExpenseCenter.fundingSourceRef = this.filteredSourceRefs[0];
          this.generateFundingSourceRefList(this.filteredSourceRefs);
          this.selectedSourceRefs.push('');
          newExpenseCenter.fiscalYear = result[k].fiscalYear;
          newExpenseCenter.target = 0.00;
          newExpenseCenter.authorizedOrgs = [];
          this.filteredSourceRefsList.push(this.filteredSourceRefs);
          const authorizedOrg: AuthorizedOrg = new AuthorizedOrg();
          authorizedOrg.nodeRef = this.buyerService.currentBuyer.organizationRef;
          newExpenseCenter.authorizedOrgs.push(authorizedOrg);
          this.newExpenseCenters.push(newExpenseCenter);
        }
      }
      this.loadingSourceRefs = false;
    });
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

  public cancelAddingBuyerExpenseCenter() {
    this.associatedProjectCenters = [];
    this.newExpenseCenters = [];
    this.isAddingExpenseCenter = false;
  }

  public loadExpenseCenters() {
    this.isExpenseCentersLoading = true;
    this.buyerService.getExpenseCenters().pipe(takeUntil(this.destroy$)).subscribe((result) => {
      const expenseCenters: AuthorizedNode[] = result;
      this.associatedExpenseCenters = [];

      for (let j = 0; j < expenseCenters.length; j++) {
        const newCenter: BuyerExpenseCenter = new BuyerExpenseCenter();
        newCenter.id = expenseCenters[j].fundingNodeRef.id;
        newCenter.name = expenseCenters[j].fundingNodeRef.name;
        newCenter.description = expenseCenters[j].fundingNodeRef.description;
        newCenter.target = expenseCenters[j].fundingNodeRef.target;
        newCenter.availableBalance = expenseCenters[j].processingBalance.usableAvailableBalance;
        this.associatedExpenseCenters.push(newCenter);
      }
      if (this.expenseCenterListWrapperComponent && this.expenseCenterListWrapperComponent.populateDataList) {
        this.expenseCenterListWrapperComponent.populateDataList(this.associatedExpenseCenters);
      }
      this.isExpenseCentersLoading = false;
    });
  }

  public expenseCentersDataDisplayUpdated(data: any): void {
    this.associatedExpenseCenters = data.length ? data : [];
  }

  public saveFundingChild(projectCenterId: string, newExpenseCenter: FundingNodeChild) {
    if (this.isValid(newExpenseCenter)) {
      this.buyerService.createChildNode(projectCenterId, newExpenseCenter)
        .pipe(takeUntil(this.destroy$)).subscribe((result) => {
        this.notificationService.successMsg('Expense Center Added');
        this.loadExpenseCenters();
        this.loadProjectCenters();
      });
    }
  }

  public isValid(newExpenseCenter: FundingNodeChild) {
    let isValid: boolean = true;
    if (!newExpenseCenter.name || this.utilService.isNullOrEmpty(newExpenseCenter.name)) {
      isValid = false;
      this.notificationService.errorMsg('Expense Center Name is required');
    }
    return isValid;
  }

  public fundingSourceRefChange($event: any, index: number) {
    for (let i = 0; i < this.filteredSourceRefsList[index].length; i++) {
      if (this.filteredSourceRefsList[index][i].id === $event.id) {
        this.newExpenseCenters[index].fundingSourceRef = this.filteredSourceRefsList[index][i];
        break;
      }
    }
  }
}
