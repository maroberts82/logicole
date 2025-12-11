import {
  AfterViewInit,
  ChangeDetectionStrategy, ChangeDetectorRef,
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  QueryList,
  SimpleChanges,
  ViewChild,
  ViewChildren
} from '@angular/core';
import {LaborRateFactor} from '../../models/labor-rate-factor.model';
import {Subject, Subscription} from 'rxjs';
import {Assignment} from '../../models/assignment.model';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {LaborCost} from '../../models/labor-cost.model';
import {CurrencyPipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {NgForm} from '@angular/forms';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {WorkOrder} from '../../models/work-order.model';
import {CommodityCodeRef} from '../../../catalog/models/commodity-code-ref.model';
import {AssignmentCostType} from '../../constants/assignment-cost-type.enum';
import {RealPropertyFunding} from '../../../real-property/models/real-property-funding.model';
import {FundingNodeRef} from '../../../finance/models/funding-node-ref.model';
import {PopoverDirective} from 'ngx-bootstrap/popover';
import {StringArrayConcatPipe} from '../../../../pipes/string-array-concat.pipe';
import {CostType} from '../../constants/cost-type.enum';
import {RealPropertyFundingNodeSummary} from '../../../real-property/models/real-property-funding-node-summary.model';

type EstimatedCommodityCode = CommodityCodeRef & { label: string };
type EstimatedFundingNodeSummary = RealPropertyFundingNodeSummary & { label: string };

@Component({
  selector: 'lc-work-order-assignment-estimated-costs',
  templateUrl: './work-order-assignment-estimated-costs.component.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class WorkOrderAssignmentEstimatedCostsComponent implements OnInit, OnChanges, OnDestroy, AfterViewInit {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public assignment: Assignment;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output()
  public costsUpdated: EventEmitter<void> = new EventEmitter<void>();
  @ViewChild(NgForm)
  public estimatedCostsForm: NgForm;
  @ViewChildren(PopoverDirective)
  public popovers: QueryList<PopoverDirective>;

  public originalAssignment: Assignment;
  public isEditAssignmentEstimate: boolean;
  public estimatedCostCollapsed: boolean;
  public laborRateOptions: LaborRateFactor[];
  public isLaborRateFactorsLoading: boolean;
  public isAllowedToEditEstimateCosts: boolean;
  public editRowMode: boolean = false;

  public popoverSubscriptions: Subscription[] = [];

  public AssignmentCostType = AssignmentCostType;

  // key properties below contain AssignmentCostType enum value.

  public projectCenterOptions: { [key: string]: EstimatedFundingNodeSummary[] }[] = [];
  public projectCenterSelectedOption: { [key: string]: EstimatedFundingNodeSummary }[] = [];

  public expenseCenterOptions: { [key: string]: EstimatedFundingNodeSummary[] }[] = [];
  public expenseCenterSelectedOption: { [key: string]: EstimatedFundingNodeSummary }[] = [];

  public commodityCodeOptions: { [key: string]: EstimatedCommodityCode[] }[] = [];
  public commodityCodeSelectedOption: { [key: string]: EstimatedCommodityCode }[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private currencyPipe: CurrencyPipe,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public workOrderService: WorkOrdersService,
              public workOrderApiService: WorkOrdersApiService,
              private permissionService: PermissionService,
              private stringArrayConcatPipe: StringArrayConcatPipe,
              private changeDetectorRef: ChangeDetectorRef) {
  }

  public ngOnInit() {
    this.updatePermissions();

    this.initializeSelectedOptions(AssignmentCostType.PARTS);
    this.initializeSelectedOptions(AssignmentCostType.MATERIAL);
    this.initializeSelectedOptions(AssignmentCostType.LABOR);

    this.loadProjectCenters();
    this.loadCommodityCodes();
    this.loadLaborRateFactors();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.assignment && !changes.assignment.firstChange) {
      this.loadProjectCenters();
      this.resetSelections();
    }
  }

  public ngAfterViewInit() {
    this.processPopoverChanges(this.popovers);

    this.popovers.changes
      .pipe(takeUntil(this.destroy$))
      .subscribe(popovers => {
        this.processPopoverChanges(popovers);
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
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

  public onEditEstimatedCosts(isForRowEdit: boolean): void {
    this.assignment = this.utilService.deepCopy(this.assignment);
    this.originalAssignment = this.utilService.deepCopy(this.assignment);
    if (!isForRowEdit) {
      this.isEditAssignmentEstimate = true;
    }
    this.editTriggered.emit(true);
  }

  private initializeSelectedOptions(assignmentCostType: AssignmentCostType) {
    this.projectCenterSelectedOption[assignmentCostType] = null;
    this.expenseCenterSelectedOption[assignmentCostType] = null;
    this.commodityCodeSelectedOption[assignmentCostType] = null;
  }

  public onEditRow(current) {
    this.editRowMode = true;
    current.isMarkedForEdit = true;
    this.onEditEstimatedCosts(true);
  }

  public onDelete(current, isForDelete): void {
    this.isEditDisabled = isForDelete;
    this.editTriggered.emit(this.isEditDisabled);
    current.isMarkedForDelete = isForDelete;
  }

  private updateResource(assignment: Assignment, successMsg: string): void {

    this.workOrderApiService.saveAssignmentEstimate(this.workOrder.id, assignment)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.editRowMode = false;
          this.isEditAssignmentEstimate = false;
          this.editTriggered.emit(false);
        })
      )
      .subscribe(result => {
        this.workOrder = result.workOrder;
        this.notificationService.successMsg(successMsg);

        if ((result.financeMessages?.length || 0) > 0) {
          result.financeMessages.forEach(message => {
            this.notificationService.warningMsg(message);
          });
        }
        this.costsUpdated.emit();
      });
  }

  public onDeleteConfirmation() {
    const updateResourceList = this.assignment.estimatedLaborCosts.filter(task => !task.isMarkedForDelete);
    this.isEditDisabled = false;
    this.assignment.estimatedLaborCosts = updateResourceList;
    this.updateResource(this.assignment, 'Assignment Estimates successfully deleted');
  }

  public onSaveEstimatedCosts(): void {
    if (this.estimatedCostsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.estimatedCostsForm));
    } else {
      const partsFunding: RealPropertyFunding = this.getRealPropertyFundingObject(AssignmentCostType.PARTS);
      const materialFunding: RealPropertyFunding = this.getRealPropertyFundingObject(AssignmentCostType.MATERIAL);
      const laborFunding: RealPropertyFunding = this.getRealPropertyFundingObject(AssignmentCostType.LABOR);

      if (this.validateNoActualCostConflict(partsFunding, materialFunding, laborFunding)) {
        this.assignment.estimatedCosts.partsFunding = partsFunding;
        this.assignment.estimatedCosts.materialFunding = materialFunding;
        this.assignment.estimatedCosts.laborFunding = laborFunding;

        this.updateActualCosts(this.assignment);
        this.updateResource(this.assignment, 'Assignment Estimates successfully updated');
      }
    }
  }

  private updateActualCosts(assignment: Assignment) {
    if ((assignment.actualCosts?.length || 0) > 0) {
      for (let i = 0; i < assignment.actualCosts.length; i++) {
        this.setFunding(assignment.estimatedCosts.laborFunding, assignment.actualCosts[i].costSummary.laborFunding);
        this.setFunding(assignment.estimatedCosts.partsFunding, assignment.actualCosts[i].costSummary.partsFunding);
        this.setFunding(assignment.estimatedCosts.materialFunding, assignment.actualCosts[i].costSummary.materialFunding);
      }
    }
  }

  private setFunding(estimatedFunding: RealPropertyFunding, actualFunding: RealPropertyFunding) {
    if (actualFunding) {
      if ((estimatedFunding?.projectFundingNodeRef?.id || '') === '' && actualFunding?.projectFundingNodeRef) {
        actualFunding.projectFundingNodeRef = null;
      } else {
        if (actualFunding?.projectFundingNodeRef === null) {
          actualFunding.projectFundingNodeRef = new FundingNodeRef();
        }
        actualFunding.projectFundingNodeRef.id = estimatedFunding.projectFundingNodeRef.id;
      }
      if ((estimatedFunding?.expenseFundingNodeRef?.id || '') === '' && actualFunding?.expenseFundingNodeRef) {
        actualFunding.expenseFundingNodeRef = null;
      } else {
        if (actualFunding?.expenseFundingNodeRef === null) {
          actualFunding.expenseFundingNodeRef = new FundingNodeRef();
        }
        actualFunding.expenseFundingNodeRef.id = estimatedFunding.expenseFundingNodeRef.id;
      }
      if ((estimatedFunding?.commodityCodeRef?.id || '') === '' && actualFunding?.commodityCodeRef) {
        actualFunding.commodityCodeRef = null;
      } else {
        if (actualFunding?.commodityCodeRef === null) {
          actualFunding.commodityCodeRef = new CommodityCodeRef();
        }
        actualFunding.commodityCodeRef.id = estimatedFunding.commodityCodeRef.id;
      }
    }
  }

  private validateNoActualCostConflict(partsFunding: RealPropertyFunding, materialFunding: RealPropertyFunding, laborFunding: RealPropertyFunding): boolean {
    let returnVal: boolean = true;

    if ((this.assignment.actualCosts?.length || 0) > 0) {
      for (let i = 0; returnVal && i < this.assignment.actualCosts.length; i++) {
        switch (this.assignment.actualCosts[i].costType) {
          case CostType.ACTUAL:
            if (
              !this.validateNoActualCostConflictByFundingType(
                this.assignment.actualCosts[i].costSummary?.partsFunding,
                (this.assignment.actualCosts[i].costSummary?.parts || 0),
                partsFunding
              ) ||
              !this.validateNoActualCostConflictByFundingType(
                this.assignment.actualCosts[i].costSummary?.materialFunding,
                (this.assignment.actualCosts[i].costSummary?.material || 0),
                materialFunding
              ) ||
              !this.validateNoActualCostConflictByFundingType(
                this.assignment.actualCosts[i].costSummary?.laborFunding,
                (this.assignment.actualCosts[i].costSummary?.labor || 0),
                laborFunding
              )
            ) {
              this.notificationService.errorMsg('Cannot modify Estimated Cost because Actual Cost already exists for the Estimated Cost line.');
              returnVal = false;
            }
            break;
          case CostType.FINAL_ACCEPTANCE_REWORK:
          case CostType.QUALITY_ASSURANCE_REWORK:
          case CostType.QUALITY_CONTROL_REWORK:
          default:
            if (
              !this.validateReworkCostConflictByFundingType(this.assignment.actualCosts[i].costSummary?.parts, partsFunding)
              || !this.validateReworkCostConflictByFundingType(this.assignment.actualCosts[i].costSummary?.material, materialFunding)
              || !this.validateReworkCostConflictByFundingType(this.assignment.actualCosts[i].costSummary?.labor, laborFunding)
            ) {
              this.notificationService.errorMsg('Cannot modify Estimated Cost because Rework Cost already exists for the Estimated Cost line.');
              returnVal = false;
            }
            break;
        }
      }
    }
    return returnVal;
  }

  public validateReworkCostConflictByFundingType(actualDollarCost: number, estimatedCost: RealPropertyFunding): boolean {
    if ((actualDollarCost || 0) !== 0
      && (
        (estimatedCost?.projectFundingNodeRef?.id || '') === ''
        || (estimatedCost?.expenseFundingNodeRef?.id || '') === ''
        || (estimatedCost?.commodityCodeRef?.id || '') === ''
      )
    ) {
      return false;
    }
    return true;
  }

  public validateNoActualCostConflictByFundingType(actualCost: RealPropertyFunding, actualDollarCost: number, estimatedCost: RealPropertyFunding): boolean {
    if ((actualDollarCost || 0) !== 0) {
      if ((actualCost?.projectFundingNodeRef?.id || '') !== (estimatedCost?.projectFundingNodeRef?.id || '')
        || (actualCost?.expenseFundingNodeRef?.id || '') !== (estimatedCost?.expenseFundingNodeRef?.id || '')
        || (actualCost?.commodityCodeRef?.id || '') !== (estimatedCost?.commodityCodeRef?.id || '')) {
        return false;
      }
    }
    return true;
  }

  private getRealPropertyFundingObject(assignmentCostType: AssignmentCostType): RealPropertyFunding {
    return new RealPropertyFunding({
      projectFundingNodeRef: this.prepareFundingNodeRef(this.projectCenterSelectedOption[assignmentCostType]?.id),
      expenseFundingNodeRef: this.prepareFundingNodeRef(this.expenseCenterSelectedOption[assignmentCostType]?.id),
      commodityCodeRef: new CommodityCodeRef({id: this.commodityCodeSelectedOption[assignmentCostType]?.id})
    });
  }

  private prepareFundingNodeRef(id: string): FundingNodeRef {
    const fundingNodeRef: FundingNodeRef = new FundingNodeRef();
    fundingNodeRef.id = id || '';

    return fundingNodeRef;
  }

  public onCancelEstimatedCosts(): void {
    this.resetSelections();
    this.editRowMode = false;
    this.isEditAssignmentEstimate = false;
    this.assignment = this.originalAssignment;
    this.editTriggered.emit(false);
    this.assignment.estimatedLaborCosts.forEach((cost) => {
      cost.isMarkedForEdit = false;
    });
  }

  private resetSelections(): void {
    this.clearSelectedOptions();

    this.setSelectedProjectCenter(AssignmentCostType.PARTS, this.assignment.estimatedCosts?.partsFunding?.projectFundingNodeRef?.id);
    this.setSelectedProjectCenter(AssignmentCostType.MATERIAL, this.assignment.estimatedCosts?.materialFunding?.projectFundingNodeRef?.id);
    this.setSelectedProjectCenter(AssignmentCostType.LABOR, this.assignment.estimatedCosts?.laborFunding?.projectFundingNodeRef?.id);

    this.setSelectedCommodityCode(AssignmentCostType.PARTS, this.assignment.estimatedCosts?.partsFunding?.commodityCodeRef?.id);
    this.setSelectedCommodityCode(AssignmentCostType.MATERIAL, this.assignment.estimatedCosts?.materialFunding?.commodityCodeRef?.id);
    this.setSelectedCommodityCode(AssignmentCostType.LABOR, this.assignment.estimatedCosts?.laborFunding?.commodityCodeRef?.id);
  }

  public calculateLaborCost(laborCost: LaborCost): void {
    laborCost.cost = 1;

    if (laborCost.laborRateFactorRef) {
      laborCost.cost *= laborCost.laborRateFactorRef.factor;
    }

    if (laborCost.hours || laborCost.hours === 0) {
      laborCost.cost *= laborCost.hours;
    } else {
      laborCost.cost = 0;
    }

    this.assignment.isEstimatedLaborCostOverride = false;

    if (this.assignment.personnel && this.assignment.personnel.laborRate) {
      laborCost.cost *= this.assignment.personnel.laborRate;
    } else if (this.assignment.defaultLaborRate != null) {
      laborCost.cost *= this.assignment.defaultLaborRate;
    } else {
      laborCost.cost = 0;
    }
    this.calculateTotals();
  }

  public onOverrideLaborCost() {
    this.assignment.isEstimatedLaborCostOverride = true;
    this.calculateTotals();
  }

  public calculateTotals(): void {
    this.assignment.totalAssignmentEstimatedLaborHours = 0;

    if (!this.assignment.isEstimatedLaborCostOverride) {
      this.assignment.estimatedCosts.labor = 0;
    }

    for (const laborCost of this.assignment.estimatedLaborCosts) {
      if (!this.assignment.isEstimatedLaborCostOverride && laborCost.cost) {
        this.assignment.estimatedCosts.labor += laborCost.cost * 1;
      }

      if (laborCost.hours) {
        this.assignment.totalAssignmentEstimatedLaborHours += laborCost.hours * 1;
      }
    }

    this.assignment.estimatedCosts.total = this.assignment.estimatedCosts.material * 1;
    this.assignment.estimatedCosts.total += this.assignment.estimatedCosts.parts * 1;
    this.assignment.estimatedCosts.total += this.assignment.estimatedCosts.labor * 1;
  }

  public onAddAnotherCost(): void {
    const laborCost = new LaborCost();
    laborCost.laborRateFactorRef = this.laborRateOptions.find(laborRateFactor => laborRateFactor.name === '1 - Regular');
    laborCost.isMarkedForEdit = true;
    laborCost.isMarkedForDelete = false;

    this.assignment.estimatedLaborCosts.push(laborCost);
  }

  private loadLaborRateFactors(): void {
    this.isLaborRateFactorsLoading = true;
    this.workOrderApiService.getLaborRateFactors().pipe(
      tap(() => this.isLaborRateFactorsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(laborRateFactors => this.laborRateOptions = laborRateFactors);
  }

  private updatePermissions(): void {
    this.isAllowedToEditEstimateCosts = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_ESTIMATED_COSTS_EDIT)
      && this.workOrderService.isAllowedToEditWorkOrder;
  }

  private loadProjectCenters() {
    this.workOrderApiService.getProjectFundingNodeSummaries(this.workOrder.managedByOrganizationRef.id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.setSelectedProjectCenter(AssignmentCostType.PARTS, this.assignment.estimatedCosts?.partsFunding?.projectFundingNodeRef?.id);
          this.setSelectedProjectCenter(AssignmentCostType.MATERIAL, this.assignment.estimatedCosts?.materialFunding?.projectFundingNodeRef?.id);
          this.setSelectedProjectCenter(AssignmentCostType.LABOR, this.assignment.estimatedCosts?.laborFunding?.projectFundingNodeRef?.id);
        })
      )
      .subscribe(fundingNodes => {
        const projectFundingNodes = fundingNodes
          .map(fundingNode => ({
            ...new RealPropertyFundingNodeSummary(fundingNode),
            label: this.stringArrayConcatPipe.transform([fundingNode.name, fundingNode.description], ' - ')
          }));

        this.projectCenterOptions[AssignmentCostType.PARTS] = this.utilService.deepCopy(projectFundingNodes);
        this.projectCenterOptions[AssignmentCostType.MATERIAL] = this.utilService.deepCopy(projectFundingNodes);
        this.projectCenterOptions[AssignmentCostType.LABOR] = this.utilService.deepCopy(projectFundingNodes);
      });
  }

  private setSelectedProjectCenter(assignmentCostType: AssignmentCostType, selectedId: string) {
    if (!this.utilService.isNullOrUndefined(selectedId)) {
      this.pushExistingProjectCenterIfMissing(assignmentCostType);

      const selectedFundingNode = this.projectCenterOptions[assignmentCostType].find(fundingNode => fundingNode.id === selectedId);
      if (selectedFundingNode) {
        this.projectCenterSelectedOption[assignmentCostType] = selectedFundingNode;
      } else {
        this.projectCenterSelectedOption[assignmentCostType] = null;
      }
      this.loadExpenseCenters(this.projectCenterSelectedOption[assignmentCostType]?.id, assignmentCostType, this.getSelectedExpenseCenterId(assignmentCostType));
    }
  }

  private pushExistingProjectCenterIfMissing(assignmentCostType: AssignmentCostType) {
    let projectNodeRef;
    switch (assignmentCostType) {
      case AssignmentCostType.PARTS:
        projectNodeRef = this.assignment.estimatedCosts.partsFunding?.projectFundingNodeRef;
        break;
      case AssignmentCostType.MATERIAL:
        projectNodeRef = this.assignment.estimatedCosts.materialFunding?.projectFundingNodeRef;
        break;
      case AssignmentCostType.LABOR:
        projectNodeRef = this.assignment.estimatedCosts.laborFunding?.projectFundingNodeRef;
        break;
    }

    if (!this.utilService.isNullOrEmpty(projectNodeRef?.id)
      && this.projectCenterOptions[assignmentCostType].findIndex(projectCenter => projectCenter.id === projectNodeRef.id) < 0) {
      this.projectCenterOptions[assignmentCostType].push({
        id: projectNodeRef.id,
        name: projectNodeRef.name,
        description: projectNodeRef.description,
        label: this.stringArrayConcatPipe.transform([projectNodeRef.name, projectNodeRef.description, '(Inactive)'], ' - ')
      });
    }
  }

  private getSelectedExpenseCenterId(assignmentCostType: AssignmentCostType): string {
    let selectedId: string;
    selectedId = this.expenseCenterSelectedOption[assignmentCostType]?.id;
    if (!selectedId) {
      switch (assignmentCostType) {
        case AssignmentCostType.PARTS:
          selectedId = this.assignment.estimatedCosts?.partsFunding?.expenseFundingNodeRef?.id;
          break;
        case AssignmentCostType.MATERIAL:
          selectedId = this.assignment.estimatedCosts?.materialFunding?.expenseFundingNodeRef?.id;
          break;
        case AssignmentCostType.LABOR:
          selectedId = this.assignment.estimatedCosts?.laborFunding?.expenseFundingNodeRef?.id;
          break;
      }
    }
    return selectedId;
  }

  private loadExpenseCenters(projectFundingNodeId: string, assignmentCostType: AssignmentCostType, selectedId: string) {
    this.expenseCenterOptions[assignmentCostType] = [];
    if (projectFundingNodeId) {
      this.workOrderApiService.getExpenseFundingNodeSummaries(projectFundingNodeId)
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => {
            this.setSelectedExpenseCenter(assignmentCostType, selectedId);
            this.expenseCenterOptions[assignmentCostType]
              .sort((a, b) => {
                return a.label.localeCompare(b.label);
              });
          })
        )
        .subscribe(fundingNodes => {
          this.expenseCenterOptions[assignmentCostType] = fundingNodes
            .map(fundingNode => ({
              ...new RealPropertyFundingNodeSummary(fundingNode),
              label: this.stringArrayConcatPipe.transform([fundingNode.name, fundingNode.description], ' - ')
            }));
        });
    }
  }

  private setSelectedExpenseCenter(assignmentCostType: AssignmentCostType, selectedId: string) {
    if (!this.utilService.isNullOrUndefined(selectedId)) {
      this.pushExistingExpenseCenterIfMissing(assignmentCostType);
      const selectedFundingNode = this.expenseCenterOptions[assignmentCostType].find(fundingNode => fundingNode.id === selectedId);
      if (selectedFundingNode) {
        this.expenseCenterSelectedOption[assignmentCostType] = selectedFundingNode;
      } else {
        this.expenseCenterSelectedOption[assignmentCostType] = null;
      }
    }
  }

  private pushExistingExpenseCenterIfMissing(assignmentCostType: AssignmentCostType) {
    let projectNodeRef;
    let expenseNodeRef;
    switch (assignmentCostType) {
      case AssignmentCostType.PARTS:
        projectNodeRef = this.assignment.estimatedCosts.partsFunding.projectFundingNodeRef;
        expenseNodeRef = this.assignment.estimatedCosts.partsFunding.expenseFundingNodeRef;
        break;
      case AssignmentCostType.MATERIAL:
        projectNodeRef = this.assignment.estimatedCosts.materialFunding.projectFundingNodeRef;
        expenseNodeRef = this.assignment.estimatedCosts.materialFunding.expenseFundingNodeRef;
        break;
      case AssignmentCostType.LABOR:
        projectNodeRef = this.assignment.estimatedCosts.laborFunding.projectFundingNodeRef;
        expenseNodeRef = this.assignment.estimatedCosts.laborFunding.expenseFundingNodeRef;
        break;
    }

    if (!this.utilService.isNullOrEmpty(projectNodeRef?.id) && this.projectCenterSelectedOption[assignmentCostType]?.id === projectNodeRef.id
      && !this.utilService.isNullOrEmpty(expenseNodeRef?.id)
      && this.expenseCenterOptions[assignmentCostType].findIndex(expenseCenter => expenseCenter.id === expenseNodeRef.id) < 0) {
      this.expenseCenterOptions[assignmentCostType].push({
        id: expenseNodeRef.id,
        name: expenseNodeRef.name,
        description: expenseNodeRef.description,
        label: this.stringArrayConcatPipe.transform([expenseNodeRef.name, expenseNodeRef.description, '(Inactive)'], ' - ')
      });
    }
  }

  private loadCommodityCodes() {
    this.workOrderApiService.getCommodityCodeRefs(this.workOrder.managedByOrganizationRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(commodityCodes => {
        const estimatedCommodityCodes: EstimatedCommodityCode[] = commodityCodes
          .map(commodityCode => ({
            ...new CommodityCodeRef(commodityCode),
            label: this.stringArrayConcatPipe.transform([commodityCode.code, commodityCode.name], ' - ')
          }))
          .sort((a, b) => {
            return a.label.localeCompare(b.label);
          });
        this.processCommodityCodes(AssignmentCostType.PARTS, estimatedCommodityCodes, this.assignment.estimatedCosts?.partsFunding?.commodityCodeRef?.id);
        this.processCommodityCodes(AssignmentCostType.MATERIAL, estimatedCommodityCodes, this.assignment.estimatedCosts?.materialFunding?.commodityCodeRef?.id);
        this.processCommodityCodes(AssignmentCostType.LABOR, estimatedCommodityCodes, this.assignment.estimatedCosts?.laborFunding?.commodityCodeRef?.id);
      });
  }

  private processCommodityCodes(assignmentCostType: AssignmentCostType, commodityCodes: EstimatedCommodityCode[], selectedId: string) {
    this.commodityCodeOptions[assignmentCostType] = commodityCodes;
    this.setSelectedCommodityCode(assignmentCostType, selectedId);
  }

  private setSelectedCommodityCode(assignmentCostType: AssignmentCostType, selectedId: string) {
    if (selectedId) {
      if (selectedId !== this.commodityCodeSelectedOption[assignmentCostType]?.id) {
        const selectedCode = this.commodityCodeOptions[assignmentCostType].find(code => code.id === selectedId);
        if (selectedCode) {
          this.commodityCodeSelectedOption[assignmentCostType] = selectedCode;
        } else {
          this.commodityCodeSelectedOption[assignmentCostType] = null;
        }
      }
    } else {
      this.commodityCodeSelectedOption[assignmentCostType] = null;
    }
  }

  public projectCenterChanged(fundingNodeSummary: EstimatedFundingNodeSummary, assignmentCostType: AssignmentCostType) {
    this.expenseCenterSelectedOption[assignmentCostType] = null;
    this.loadExpenseCenters(fundingNodeSummary?.id, assignmentCostType, this.expenseCenterSelectedOption[assignmentCostType]?.id);
    this.changeDetectorRef.detectChanges();
  }

  private clearSelectedOptions(): void {
    this.initializeSelectedOptions(AssignmentCostType.PARTS);
    this.initializeSelectedOptions(AssignmentCostType.MATERIAL);
    this.initializeSelectedOptions(AssignmentCostType.LABOR);
  }
}
