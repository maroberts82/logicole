import {AfterViewInit, Component, Input, OnChanges, OnInit, QueryList, SimpleChanges, ViewChild, ViewChildren} from '@angular/core';
import {forkJoin, Subject, Subscription} from 'rxjs';
import {Project} from '../../../models/project.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {ProjectService} from '../../../../services/project.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {ElementConstants} from '@lc-constants/*';
import {ProjectChangeOrder} from '../../../models/project-change-order.model';
import {ProjectContract} from '../../../models/project-contract.model';
import {takeUntil} from 'rxjs/operators';
import {LoggerService, NotificationService} from '../../../../../../services/core';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {ProjectChangeOrderFunding} from '../../../models/project-change-order-funding.model';
import {FormControl, FormGroup, NgForm, ValidationErrors} from '@angular/forms';
import {CommodityCodeRef} from '../../../../../catalog/models/commodity-code-ref.model';
import {StringArrayConcatPipe} from '../../../../../../pipes/string-array-concat.pipe';
import {v4 as uuid} from 'uuid';
import {RealPropertyProjectFund} from '../../../../models/real-property-project-fund.model';
import {PopoverDirective} from 'ngx-bootstrap/popover';
import {RealPropertyFunding} from '../../../../models/real-property-funding.model';
import {FundingNodeRef} from '../../../../../finance/models/funding-node-ref.model';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {ProjectConstructionFundDetail} from '../../../models/project-construction-fund-detail.model';
import {RealPropertyFundingNodeSummary} from '../../../../models/real-property-funding-node-summary.model';

type RequestedFundingCommodityCodeRef = CommodityCodeRef & { label: string };
type RequestedFundingNodeSummary = RealPropertyFundingNodeSummary & { label: string };

interface RequestedProjectFundingNodes {
  fundingNodeSummaries: RequestedFundingNodeSummary[];
  fiscalYear: string;
}

interface RequestedExpenseFundingNodes {
  fundingNodeSummaries: RequestedFundingNodeSummary[];
  projectFundingNodeId: string;
}

interface RequestedFundingCommodityCodes {
  commodityCodeRefs: RequestedFundingCommodityCodeRef[];
  fiscalYear: string;
  projectFundingNodeId: string;
  expenseFundingNodeId: string;
}

@Component({
  selector: 'lc-project-change-order',
  templateUrl: './project-change-order.component.html'
})
export class ProjectChangeOrderComponent implements AfterViewInit, OnInit, OnChanges {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  @Input() public newProject: boolean = false;
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @ViewChildren(PopoverDirective) public popovers: QueryList<PopoverDirective>;
  public collapsed: boolean = false;
  public isLoadingChangeOrders: boolean = false;
  public canEditChangeOrders: boolean = false;
  public isNewProjectChangeOrder: boolean = false;
  public loadChangeOrders: boolean = false;
  public editingChangeOrders: boolean = false;
  public setCursor: boolean = true;
  public changeOrdersOnPage: ProjectChangeOrder[] = [];
  public changeOrdersList: ProjectChangeOrder[] = [];
  public selectedChangeOrder: ProjectChangeOrder;
  public priorChangeOrder: ProjectChangeOrder;
  public priorChangeOrderFunding: ProjectChangeOrderFunding;
  public projectConstructionContract: ProjectContract;
  public realPropertyFunding: RealPropertyFunding[] = [];
  public index: number = 2;
  public amount: number = 0;
  public totalEstimatedAmount: number = 0;
  public totalActualAmount: number = 0;
  public contractType: string = 'Construction';
  public requiredErrorMessage: string = 'Field is required';
  public actualAmountErrorMessage: string = 'Actual Amount is required if Funded Date present';
  public fundedDateErrorMessage: string = 'Funded Date is required if Actual Amount present';
  private popoverSubscriptions: Subscription[] = [];
  public fiscalYearOptions: string[] = [];
  public contractTypeOptions: string[] = [];

  public projectCenterOptions: { [key: string]: RequestedProjectFundingNodes[] }[] = [];
  public projectCenterSelectedOption: { [key: string]: RequestedFundingNodeSummary }[] = [];

  public expenseCenterOptions: { [key: string]: RequestedExpenseFundingNodes[] }[] = [];
  public expenseCenterSelectedOption: { [key: string]: RequestedFundingNodeSummary }[] = [];

  public commodityCodeOptions: { [key: string]: RequestedFundingCommodityCodes[] }[] = [];
  public commodityCodeSelectedOption: { [key: string]: RequestedFundingCommodityCodeRef }[] = [];

  @ViewChild('changeOrdersTableWrapper') public changeOrdersTableWrapperComponent: LcDataWrapperComponent;
  @ViewChild(NgForm) public projectChangeOrdersForm: NgForm;

  private newChangeOrderHeaderButton: LcHeaderButton = {
    actionId: 'newChangeOrder', text: 'New', icon: 'fa-plus'
  };
  private deleteChangeOrderHeaderButton: LcHeaderButton = {
    actionId: 'deleteChangeOrder', text: 'Delete', icon: 'fas fa-trash'
  };

  public changeOrdersTableWrapperSettings: LcDataWrapperSettings = {
    id: 'changeOrdersTableWrapper',
    title: '',
    isCollapsible: false,
    dataFields: [
      {name: 'changeOrderNumber', label: 'Change Order Number', sortable: false, filterable: true, exportable: false},
      {name: 'changeOrderDescription', label: 'Change Order Description', sortable: false, filterable: true, exportable: false}
    ],
    headerButtons: [],
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 10
    },
    isInnerObject: true
  };
  public changeOrdersPagingSelections: number[] = [5, 10, 25, 50, 75, 100];

  constructor(public projectService: ProjectService,
              private projectLookupService: ProjectLookupService,
              public permissionService: PermissionService,
              public navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public utilService: UtilService,
              private arraySortPipe: ArraySortPipePipe,
              private logger: LoggerService,
              private stringArrayConcatPipe: StringArrayConcatPipe,
              public datePipe: DatePipe,
              private currencyPipe: CurrencyPipe) {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      if (!this.utilService.compareObjectsById(changes.project.previousValue, changes.project.currentValue)) {
        this.projectService.setCurrentChangeOrder(new ProjectChangeOrder());
      }
      this.refreshProjectChangeOrders();
    }
  }

  public ngOnInit() {
    this.canEditChangeOrders = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_CHANGE_ORDER_UPDATE);
    this.refreshProjectChangeOrders();
  }

  public ngAfterViewInit() {
    this.refreshProjectChangeOrders();
    this.processPopoverChanges(this.popovers);

    this.popovers.changes
      .pipe(takeUntil(this.destroy$))
      .subscribe(popovers => {
        this.processPopoverChanges(popovers);
      });
  }

  private processPopoverChanges(popovers: QueryList<PopoverDirective>): void {
    this.popoverSubscriptions.forEach(subscription => subscription.unsubscribe());
    this.popoverSubscriptions = [];

    popovers.forEach((popover: PopoverDirective) => {
      this.popoverSubscriptions.push(popover.onShown
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          popovers
            .filter(p => p !== popover)
            .forEach(p => p.hide());
        }));
    });
  }

  public setEditing(value: boolean) {
    this.editingChangeOrders = value;
    this.projectService.editingChanged$.next(value);
  }

  public calculateTotal(funds: RealPropertyProjectFund[]): number {
    if ((funds?.length || 0) > 0) {
      return funds.map(fund => fund.amount).reduce((a, b) => a + b, 0);
    } else {
      return 0;
    }
  }

  public refreshProjectChangeOrders() {
    if (!this.utilService.isNullOrEmpty(this.project.projectContractList)) {
      this.index = this.project.projectContractList.findIndex(r => r.contractType === this.contractType);
      if (this.index >= 0) {
        this.projectConstructionContract = new ProjectContract(this.project.projectContractList[this.index]);
        if (this.projectConstructionContract.awardDate){
          this.loadChangeOrders = true;
        }
      } else {
        this.loadChangeOrders = false;
      }
    }
    this.isLoadingChangeOrders = true;

    this.changeOrdersTableWrapperSettings.headerButtons = [];
    if (!this.utilService.isNullOrEmpty(this.project.changeOrdersList)) {
      this.changeOrdersList = this.arraySortPipe.transform(this.project.changeOrdersList, '-changeOrderNumber');
      if (this.setCursor) {
        this.setSelectedChangeOrder(this.changeOrdersList[0]);
      } else {
        this.setCursor = true;
      }
    }
    if (this.changeOrdersTableWrapperComponent) {
      this.changeOrdersTableWrapperComponent.populateDataList(this.changeOrdersList);
    }

    if (this.canEditChangeOrders && this.isEditable) {
      this.changeOrdersTableWrapperSettings.headerButtons.push(this.newChangeOrderHeaderButton);
      this.changeOrdersTableWrapperSettings.headerButtons.push(this.deleteChangeOrderHeaderButton);
    }
    this.isLoadingChangeOrders = false;

    if ((this.fiscalYearOptions?.length || 0) === 0) {
      this.loadFiscalYears();
    }

  }

  public changeOrderDataUpdated(data: any): void {
    this.changeOrdersOnPage = data.length ? data : [];
  }

  public changeOrderAllDataUpdated(data: any) {
  }

  public onHeaderButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'newChangeOrder':
        this.addNewChangeOrder();
        break;
      case 'deleteChangeOrder':
        this.showConfirmChangeOrderBox();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public onEditChangeOrder(changeOrder: ProjectChangeOrder): void {
    this.setEditing(true);
    this.changeOrdersTableWrapperSettings.headerButtons = [];
    this.priorChangeOrder = new ProjectChangeOrder(this.selectedChangeOrder);
    if (this.selectedChangeOrder.changeOrderFundingList) {
      this.selectedChangeOrder.changeOrderFundingList = this.selectedChangeOrder.changeOrderFundingList.map(request => ({
        ...new ProjectChangeOrderFunding(request),
        id: uuid(),
        isNewRecord: false,
        isMarkedForDelete: false
      }));
      this.selectedChangeOrder.changeOrderFundingList.forEach(request => {
        this.loadCommodityCodes(request);
      });
    }

  }

  public addNewChangeOrder(): void {
    this.setEditing(true);
    this.priorChangeOrder = new ProjectChangeOrder(this.selectedChangeOrder);
    this.isNewProjectChangeOrder = true;
    this.setSelectedChangeOrder(new ProjectChangeOrder());
    this.addNewFunding();
    this.changeOrdersTableWrapperSettings.headerButtons = [];
  }

  public onCancel() {
    this.editingChangeOrders = false;
    this.isNewProjectChangeOrder = false;
    this.setSelectedChangeOrder(this.priorChangeOrder);
    this.setEditing(false);
    if (this.canEditChangeOrders) {
      this.changeOrdersTableWrapperSettings.headerButtons.push(this.newChangeOrderHeaderButton);
      this.changeOrdersTableWrapperSettings.headerButtons.push(this.deleteChangeOrderHeaderButton);
    }

  }

  public onRemove(i: number): void {
    if (!this.utilService.isNullOrEmpty(this.selectedChangeOrder.changeOrderFundingList[i])) {
      this.selectedChangeOrder.changeOrderFundingList.splice(i, 1);
    }
  }

  public trackByIndex = (index: number): number => {
    return index;
  }

  public openConfirmDeleteChangeOrderBox() {
    this.projectService.setCurrentChangeOrder(this.selectedChangeOrder);
    this.projectService.setChangeOrderBox(true, this.project.id);
  }

  public showConfirmChangeOrderBox() {
    this.openConfirmDeleteChangeOrderBox();
  }

  public onRemoveFundingDetail(i: number): void {
    if (!this.utilService.isNullOrEmpty(this.selectedChangeOrder.changeOrderFundingList[i])) {
      this.selectedChangeOrder.changeOrderFundingList.splice(i, 1);
    }
  }

  public addNewFunding(): void {
    if (this.utilService.isNullOrEmpty(this.selectedChangeOrder.changeOrderFundingList)) {
      this.selectedChangeOrder.changeOrderFundingList = [];
    }

    const newFunding: ProjectChangeOrderFunding = {
      ...new ProjectChangeOrderFunding(),
      id: uuid(),
      isNewRecord: true,
      isMarkedForDelete: false
    };

    newFunding.fundingInfo = new RealPropertyFunding();
    newFunding.fundingInfo.projectFundingNodeRef = new FundingNodeRef();
    newFunding.fundingInfo.expenseFundingNodeRef = new FundingNodeRef();
    newFunding.fundingInfo.commodityCodeRef = new CommodityCodeRef();
    this.selectedChangeOrder.changeOrderFundingList.splice(0, 0, newFunding);

    this.loadFiscalYears();


  }

  public onSave() {
    let errorMessages: string[] = [];
    if (this.projectChangeOrdersForm.valid) {
      const fundingToSave = this.selectedChangeOrder.changeOrderFundingList.filter(funding => !funding.isMarkedForDelete);
      if (fundingToSave.length === 0){
        errorMessages.push('At least one funding detail is required for a change order');
      } else {
        this.selectedChangeOrder.changeOrderFundingList = [];
        fundingToSave.forEach(funding => {
          funding.hasFundedDateFieldError = false;
          funding.hasActualAmountFieldError = false;
          if (!funding.isMarkedForDelete) {
            const totalAwardAmount = this.calculateTotal(this.projectConstructionContract.awardFundList);
            if (this.totalActualAmount > (totalAwardAmount * .10) + totalAwardAmount) {
              this.notificationService.warningMsg('Actual amount may not be 10% over Construction Award Amount');
            }
            if (funding.actualChangeOrderAmt > 0 && this.utilService.isNullOrEmpty(funding.fundedChangeOrderDate)) {
              funding.hasFundedDateFieldError = true;
              if (!errorMessages.includes(this.fundedDateErrorMessage)) {
                errorMessages.push(this.fundedDateErrorMessage);
              }
            }
            if ((funding.actualChangeOrderAmt === 0 || this.utilService.isNullOrEmpty(funding.actualChangeOrderAmt)) && !this.utilService.isNullOrEmpty(funding.fundedChangeOrderDate)) {
              funding.hasActualAmountFieldError = true;
              if (!errorMessages.includes(this.actualAmountErrorMessage)) {
                errorMessages.push(this.actualAmountErrorMessage);
              }
            }
            if (funding.isNewRecord) {
              funding.fundingInfo.projectFundingNodeRef.id = this.projectCenterSelectedOption[funding.id]?.id;
              funding.fundingInfo.expenseFundingNodeRef.id = this.expenseCenterSelectedOption[funding.id]?.id;
              funding.fundingInfo.commodityCodeRef.id = this.commodityCodeSelectedOption[funding.id]?.id;
              funding.fundingInfo.projectFundingNodeRef.name = this.projectCenterSelectedOption[funding.id]?.name;
              funding.fundingInfo.expenseFundingNodeRef.name = this.expenseCenterSelectedOption[funding.id]?.name;
              funding.fundingInfo.commodityCodeRef.name = this.commodityCodeSelectedOption[funding.id]?.name;
            } else {
              if (this.commodityCodeSelectedOption[funding.id]?.id){
                funding.fundingInfo.commodityCodeRef.id = this.commodityCodeSelectedOption[funding.id]?.id;
              }
            }
          }
          this.selectedChangeOrder.changeOrderFundingList.push(funding);
        });
      }
    } else {
      if (!this.projectChangeOrdersForm.valid) {
        errorMessages = errorMessages.concat(this.getValidationErrors(this.projectChangeOrdersForm.form));
      }
    }
    if (errorMessages.length > 0) {
      let errorMessagesFormatted: string = '<ul>';
      errorMessages.forEach(error => {
        errorMessagesFormatted += '<li>' + error + '</li>';
      });
      errorMessagesFormatted += '</ul>';
      this.notificationService.errorMsgWithHtml(errorMessagesFormatted);
    } else {
      if (this.selectedChangeOrder.changeOrderFundingList.length > 0) {
        const changeOrderFunds = this.selectedChangeOrder.changeOrderFundingList
          .map(detail => new ProjectChangeOrderFunding(detail))
          .sort((a, b) => {
            return a.fundedFiscalYear.localeCompare(b.fundedFiscalYear)
              || a.fundingInfo.projectFundingNodeRef.name.localeCompare(b.fundingInfo.projectFundingNodeRef.name)
              || a.fundingInfo.expenseFundingNodeRef.name.localeCompare(b.fundingInfo.expenseFundingNodeRef.name)
              || a.fundingInfo.commodityCodeRef.name.localeCompare(b.fundingInfo.commodityCodeRef.name);
          });
        const errorList: string[] = [];
        this.priorChangeOrderFunding = null;
        changeOrderFunds.forEach(funding => {
          if (this.priorChangeOrderFunding === null){
            this.amount = funding.actualChangeOrderAmt;
          } else {
            if (funding.fundedFiscalYear === this.priorChangeOrderFunding.fundedFiscalYear &&
              funding.fundingInfo.projectFundingNodeRef.id === this.priorChangeOrderFunding.fundingInfo.projectFundingNodeRef.id &&
              funding.fundingInfo.expenseFundingNodeRef.id === this.priorChangeOrderFunding.fundingInfo.expenseFundingNodeRef.id &&
              funding.fundingInfo.commodityCodeRef.id === this.priorChangeOrderFunding.fundingInfo.commodityCodeRef.id) {
              this.amount = this.amount + funding.actualChangeOrderAmt;
            } else {
              if (this.amount + this.getConstructionFundsCommitted() > this.getProgrammedFundsAvailable()) {
                errorList.push('Total awarded amount + Change Order cannot exceed the total programmed (received) amount for the Construction contract’s Project Center/Expense Center/Commodity Class/EOR. (' +
                  this.priorChangeOrderFunding.fundingInfo.projectFundingNodeRef.name + '/' +
                  this.priorChangeOrderFunding.fundingInfo.expenseFundingNodeRef.name + '/' +
                  this.priorChangeOrderFunding.fundingInfo.commodityCodeRef.name + ')');
              }
              this.amount = funding.actualChangeOrderAmt;
            }
          }
          this.priorChangeOrderFunding = funding;
        });
        if (this.amount + this.getConstructionFundsCommitted() > this.getProgrammedFundsAvailable()) {
          errorList.push('Total awarded amount + Change Order cannot exceed the total programmed (received) amount for ' +
            'the Construction contract’s Project Center/Expense Center/Commodity Class/EOR. (' +
            this.priorChangeOrderFunding.fundingInfo.projectFundingNodeRef.name + '/' +
            this.priorChangeOrderFunding.fundingInfo.expenseFundingNodeRef.name + '/' +
            this.priorChangeOrderFunding.fundingInfo.commodityCodeRef.name + ')');
        }
        if (errorList.length === 1) {
          this.notificationService.errorMsg(errorList[0]);
        } else {
          if (errorList.length > 1) {
              this.notificationService.errorMsgWithHtml(
               '<ul class="pl-3">' + errorList.reduce((previous, current, i) =>
                (i === 0 ? '<li>' + current + '</li>' : previous + '<li>' + current + '</li>'), '') + '</ul>');
          } else {
            this.executeSaveProjectChangeOrder();
          }
        }
      } else {
        this.executeSaveProjectChangeOrder();
      }
    }
  }

  private executeSaveProjectChangeOrder() {
    this.projectService.saveProjectChangeOrder(this.selectedChangeOrder, this.project.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(project => {
      this.notificationService.successMsg('ChangeOrder updated successfully');
      this.projectService.currentProjectChanged$.next(project);
      this.setEditing(false);
      this.isNewProjectChangeOrder = false;
      this.calculateFundingTotal(this.selectedChangeOrder);
    });
  }

  private getProgrammedFundsAvailable(): number {
    const programmedFund = this.project.programmedFundList.find(fund => fund.fiscalYear === this.priorChangeOrderFunding.fundedFiscalYear &&
      fund.funding.projectFundingNodeRef.id === this.priorChangeOrderFunding.fundingInfo.projectFundingNodeRef.id &&
      fund.funding.expenseFundingNodeRef.id === this.priorChangeOrderFunding.fundingInfo.expenseFundingNodeRef.id &&
      fund.funding.commodityCodeRef.id === this.priorChangeOrderFunding.fundingInfo.commodityCodeRef.id);
    if (programmedFund === null) {
      return 0;
    } else {
      return programmedFund.amount;
    }
  }

  private getConstructionFundsCommitted(): number {
    if (this.projectConstructionContract.awardFundList && this.projectConstructionContract.awardFundList.length) {
      const constructionCommitted = this.projectConstructionContract.awardFundList.find(fund => fund.fiscalYear === this.priorChangeOrderFunding.fundedFiscalYear &&
        fund.funding.projectFundingNodeRef.id === this.priorChangeOrderFunding.fundingInfo.projectFundingNodeRef.id &&
        fund.funding.expenseFundingNodeRef.id === this.priorChangeOrderFunding.fundingInfo.expenseFundingNodeRef.id &&
        fund.funding.commodityCodeRef.id === this.priorChangeOrderFunding.fundingInfo.commodityCodeRef.id);
      if (constructionCommitted === null) {
        return 0;
      } else {
        return constructionCommitted.amount;
      }
    } else {
      return 0;
    }
  }

  private getValidationErrors(formGroup: FormGroup): string[] {
    const formControls = formGroup.controls;
    let validationError: ValidationErrors = null;
    const errorMessages: string[] = [];

    if (formControls != null) {
      for (const key in formControls) {
        if (formControls.hasOwnProperty(key)) {
          const control = formControls[key];
          control.markAsTouched();
          control.updateValueAndValidity();

          if (control instanceof FormControl && control.errors != null) {
            validationError = control.errors;
            // There may be many validations, loop thru each one and find the one that has the property 'errorMsg'
            for (const validationKey of Object.keys(validationError)) {
              const errorMessage: string = validationError[validationKey].errorMsg;
              if (errorMessage) {
                if (!errorMessages.includes(errorMessage)) {
                  errorMessages.push(errorMessage);
                }
              }
            }
          }
        }
      }
    }

    return errorMessages;
  }

  public setSelectedChangeOrder(changeOrder: ProjectChangeOrder) {
    if (!this.editingChangeOrders || this.isNewProjectChangeOrder) {
      this.totalActualAmount = 0;
      this.totalEstimatedAmount = 0;
      this.selectedChangeOrder = new ProjectChangeOrder(changeOrder);
      if (this.selectedChangeOrder.changeOrderFundingList.length !== 0) {
        this.selectedChangeOrder.changeOrderFundingList = this.arraySortPipe.transform(this.selectedChangeOrder.changeOrderFundingList, '-fundedFiscalYear');
        this.selectedChangeOrder.changeOrderFundingList = this.arraySortPipe.transform(this.selectedChangeOrder.changeOrderFundingList, 'fundingInfo.projectFundingNodeRef.name');
        this.calculateFundingTotal(this.selectedChangeOrder);
      }
    }
  }

  public calculateFundingTotal(changeOrder: ProjectChangeOrder) {
    this.totalActualAmount = 0;
    this.totalEstimatedAmount = 0;
    if (this.selectedChangeOrder.changeOrderFundingList.length > 0) {
      this.selectedChangeOrder.changeOrderFundingList.forEach(funding => {
        this.totalActualAmount += funding.actualChangeOrderAmt;
        this.totalEstimatedAmount += funding.estimateChangeOrderAmt;
      });
    }
  }

  public setPriorChangeOrder(changeOrder: ProjectChangeOrder) {
    this.priorChangeOrder = new ProjectChangeOrder(changeOrder);
  }

  public projectCenterChanged(fundingNodeSummary: RequestedFundingNodeSummary, request: ProjectChangeOrderFunding) {
    if (this.utilService.isNullOrEmpty(fundingNodeSummary)) {
      this.resetExpenseCenterOptions(request.id);
    } else {
      this.loadExpenseCenters(request);
    }
  }

  public fiscalYearChanged(fiscalYear: string, request: ProjectChangeOrderFunding) {
    if (this.utilService.isNullOrEmpty(fiscalYear)) {
      this.resetExpenseCenterOptions(request.id);
      this.resetProjectCenterOptions(request.id);
    } else {
      this.loadProjectCenters(request);
    }
  }

  public expenseCenterChanged(fundingNodeSummary: RequestedFundingNodeSummary, request: ProjectChangeOrderFunding) {
    if (this.utilService.isNullOrEmpty(fundingNodeSummary)) {
      this.resetExpenseCenterOptions(request.id);
    } else {
      this.loadCommodityCodes(request);
    }
  }

  private loadFiscalYears() {
    this.fiscalYearOptions = [];
    this.projectService.getFiscalYearsFromProgrammedFunds(this.project.id, this.contractType)
      .pipe(takeUntil(this.destroy$))
      .subscribe(fiscalYears => {
        this.fiscalYearOptions = fiscalYears.sort();
        if (this.selectedChangeOrder?.changeOrderFundingList) {
          this.selectedChangeOrder.changeOrderFundingList.filter(request => request.isNewRecord).forEach(request => {
            this.loadProjectCenters(request);
          });
        }
      });
  }

  private loadProjectCenters(request: ProjectChangeOrderFunding) {
    if (request?.fundedFiscalYear) {
      const existingProjectCenterKey = Object.keys(this.projectCenterOptions)
        .find(key => this.projectCenterOptions[key].fiscalYear === request.fundedFiscalYear);
      if (existingProjectCenterKey) {
        this.setProjectCenterOptions(this.projectCenterOptions[existingProjectCenterKey].fundingNodeSummaries, request);
      } else {
        this.projectService.getProjectCentersFromProgrammedFunds(this.project.id, request.fundedFiscalYear, this.contractType)
          .pipe(takeUntil(this.destroy$))
          .subscribe(fundingNodes => {
            this.setProjectCenterOptions(fundingNodes, request);
          });
      }
    } else {
      this.resetProjectCenterOptions(request.id);
    }
  }

  private setProjectCenterOptions(fundingNodes: RealPropertyFundingNodeSummary[], request: ProjectChangeOrderFunding) {
    this.projectCenterOptions[request.id] = {};
    this.projectCenterOptions[request.id].fundingNodeSummaries = fundingNodes
      .map(fundingNode => ({
        ...new RealPropertyFundingNodeSummary(fundingNode),
        label: this.stringArrayConcatPipe.transform([fundingNode.name, fundingNode.description], ' - ')
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.projectCenterOptions[request.id].fiscalYear = request.fundedFiscalYear;
    this.setSelectedProjectCenter(request);
  }

  private resetProjectCenterOptions(requestId: string) {
    this.projectCenterOptions[requestId] = {};
    this.projectCenterOptions[requestId].fundingNodeSummaries = [];
    this.projectCenterOptions[requestId].fiscalYear = '';
    this.projectCenterSelectedOption[requestId] = null;
    this.resetExpenseCenterOptions(requestId);
  }

  private getSelectedProjectCenterId(request: ProjectChangeOrderFunding): string {
    let selectedId: string;
    selectedId = this.projectCenterSelectedOption[request.id]?.id;
    if (!selectedId) {
      selectedId = request?.fundingInfo?.projectFundingNodeRef?.id;
    }
    return selectedId;
  }

  private setSelectedProjectCenter(request: ProjectChangeOrderFunding) {
    const selectedId = this.getSelectedProjectCenterId(request);
    if (selectedId) {
      const selectedFundingNode = this.projectCenterOptions[request.id].fundingNodeSummaries.find(fundingNode => fundingNode.id === selectedId);
      if (selectedFundingNode) {
        this.projectCenterSelectedOption[request.id] = selectedFundingNode;
      } else {
        this.projectCenterSelectedOption[request.id] = null;
      }
    } else {
      this.projectCenterSelectedOption[request.id] = null;
    }

    this.loadExpenseCenters(request);
  }

  private loadExpenseCenters(request: ProjectChangeOrderFunding) {
    const projectCenterId = this.projectCenterSelectedOption[request.id]?.id;
    if (projectCenterId) {
      const existingExpenseCenterKey = Object.keys(this.expenseCenterOptions)
        .find(key => this.expenseCenterOptions[key].projectFundingNodeId === projectCenterId);

      if (existingExpenseCenterKey) {
        this.setExpenseCenterOptions(this.expenseCenterOptions[existingExpenseCenterKey].fundingNodeSummaries, request);
      } else {
        this.projectService.getExpenseCentersFromProgrammedFunds(this.project.id, request.fundedFiscalYear, projectCenterId, this.contractType)
          .pipe(takeUntil(this.destroy$))
          .subscribe(fundingNodes => {
            fundingNodes = this.utilService.sortByName(fundingNodes, 'name');
            this.setExpenseCenterOptions(fundingNodes, request);
          });
      }
    } else {
      this.resetExpenseCenterOptions(request.id);
    }
  }

  private setExpenseCenterOptions(fundingNodes: RealPropertyFundingNodeSummary[], request: ProjectChangeOrderFunding) {
    this.expenseCenterOptions[request.id] = {};
    this.expenseCenterOptions[request.id].fundingNodeSummaries = fundingNodes
      .map(fundingNode => ({
        ...new RealPropertyFundingNodeSummary(fundingNode),
        label: this.stringArrayConcatPipe.transform([fundingNode.name, fundingNode.description], ' - ')
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.expenseCenterOptions[request.id].projectFundingNodeId = request.fundingInfo?.projectFundingNodeRef?.id;
    this.setSelectedExpenseCenter(request);
  }

  private resetExpenseCenterOptions(requestId: string) {
    this.expenseCenterOptions[requestId] = {};
    this.expenseCenterOptions[requestId].fundingNodeSummaries = [];
    this.expenseCenterOptions[requestId].projectFundingNodeId = '';
    this.expenseCenterSelectedOption[requestId] = null;
  }

  private getSelectedExpenseCenterId(request: ProjectChangeOrderFunding): string {
    let selectedId: string;
    selectedId = this.expenseCenterSelectedOption[request.id]?.id;
    if (!selectedId) {
      selectedId = request.fundingInfo?.expenseFundingNodeRef?.id;
    }
    return selectedId;
  }

  private setSelectedExpenseCenter(request: ProjectChangeOrderFunding) {
    const selectedId = this.getSelectedExpenseCenterId(request);
    if (selectedId) {
      const selectedFundingNode = this.expenseCenterOptions[request.id].fundingNodeSummaries.find(fundingNode => fundingNode.id === selectedId);
      if (selectedFundingNode) {
        this.expenseCenterSelectedOption[request.id] = selectedFundingNode;
      } else {
        this.expenseCenterSelectedOption[request.id] = null;
      }
    } else {
      this.expenseCenterSelectedOption[request.id] = null;
    }
  }

  private loadCommodityCodes(request: ProjectChangeOrderFunding) {
    const projectCenterId = this.getSelectedProjectCenterId(request);
    const expenseCenterId = this.getSelectedExpenseCenterId(request);

    const existingCommodityCodeRefKey = Object.keys(this.commodityCodeOptions)
      .find(key =>
        this.commodityCodeOptions[key].fiscalYear === request.fundedFiscalYear
        && this.commodityCodeOptions[key].projectFundingNodeId === projectCenterId
        && this.commodityCodeOptions[key].expenseFundingNodeId === expenseCenterId
      );


    if (existingCommodityCodeRefKey) {
      this.setCommodityCodeRefOptions(this.commodityCodeOptions[existingCommodityCodeRefKey].commodityCodeRefs, request);
    } else {
      this.projectService.getCommodityCodesFromProgrammedFunds(this.project.id, request.fundedFiscalYear, projectCenterId, expenseCenterId, this.contractType)
        .pipe(takeUntil(this.destroy$))
        .subscribe(commodityCodes => {
          this.setCommodityCodeRefOptions(commodityCodes, request);
        });
    }
  }

  private setCommodityCodeRefOptions(commodityCodeRefs: CommodityCodeRef[], fund: ProjectChangeOrderFunding) {
    this.commodityCodeOptions[fund.id] = {};
    this.commodityCodeOptions[fund.id].commodityCodeRefs = commodityCodeRefs
      .map(commodityCodeRef => ({
        ...new CommodityCodeRef(commodityCodeRef),
        label: this.stringArrayConcatPipe.transform([commodityCodeRef.code, commodityCodeRef.name], ' - ')
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.commodityCodeOptions[fund.id].fiscalYear = fund.fundedFiscalYear;
    this.commodityCodeOptions[fund.id].projectFundingNodeId = fund.fundingInfo?.projectFundingNodeRef?.id;
    this.commodityCodeOptions[fund.id].expenseFundingNodeId = fund.fundingInfo?.expenseFundingNodeRef?.id;
    this.setSelectedCommodityCode(fund);
  }

  private getSelectedCommodityCodeId(fund: ProjectChangeOrderFunding): string {
    let selectedId: string;
    selectedId = this.commodityCodeSelectedOption[fund.id]?.id;
    if (!selectedId) {
      selectedId = fund.fundingInfo?.commodityCodeRef?.id;
    }
    return selectedId;
  }

  private setSelectedCommodityCode(fund: ProjectChangeOrderFunding) {
    const selectedCode = this.commodityCodeOptions[fund.id].commodityCodeRefs.find(code => code.id === this.getSelectedCommodityCodeId(fund));
    if (selectedCode) {
      this.commodityCodeSelectedOption[fund.id] = selectedCode;
    } else {
      this.commodityCodeSelectedOption[fund.id] = null;
    }
  }

}
