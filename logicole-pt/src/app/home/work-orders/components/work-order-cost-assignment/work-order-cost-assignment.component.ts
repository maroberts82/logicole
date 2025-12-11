import {
  AfterViewInit,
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
import {WorkOrdersService} from '../../services/work-orders.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {Assignment} from '../../models/assignment.model';
import {NotificationService} from '@lc-services/*';
import {takeUntil, tap} from 'rxjs/operators';
import {Subject, Subscription} from 'rxjs';
import {CurrencyPipe} from '@angular/common';
import {LcDropdownComponent} from '../../../../common-components/form-inputs/lc-dropdown/lc-dropdown.component';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {ElementConstants} from '@lc-constants/*';
import {UtilService} from '../../../../services/util.service';
import {PermissionService} from '../../../../services/permission.service';
import {CmmsExpenseCenterRef} from '../../models/cmms-expense-center-ref.model';
import {WorkOrder} from '../../models/work-order.model';
import {PopoverDirective} from 'ngx-bootstrap/popover';
import {StringArrayConcatPipe} from '../../../../pipes/string-array-concat.pipe';

interface FundingSources {
  projectCenterId: string;
  projectCenterName: string;
  fundId: string;
  functionalArea: string;
  target: number;
  beginDate: Date;
  endDate: Date;
  expenseCenterId: string;
  expenseCenterName: string;
  isDuplicate: boolean;
  total: number;
}

@Component({
  selector: 'lc-work-order-cost-assignment',
  templateUrl: './work-order-cost-assignment.component.html'
})
export class WorkOrderCostAssignmentComponent implements OnInit, OnChanges, OnDestroy, AfterViewInit {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean = false;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output()
  public costsUpdated: EventEmitter<void> = new EventEmitter<void>();
  @ViewChildren(PopoverDirective)
  public popovers: QueryList<PopoverDirective>;

  public popoverSubscriptions: Subscription[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private readonly NEW_ASSIGNMENT_ACTION_ID: string = 'newAssignment';
  private readonly CLONE_ASSIGNMENT_ACTION_ID: string = 'cloneAssignment';

  public costsCollapsed = false;
  public selectedAssignment: Assignment;
  public selectedIndex: number;
  public editAssignment: boolean;
  public assignmentCloneMode: boolean = false;
  public editDonatedResources: boolean;
  public donatedResourceOptions: string[] = [];
  public isDonatedResourcesLoading: boolean;
  public isAllowedToUpdateAssignments: boolean;
  private originalDonatedResources: string[];
  public fundingFiscalYearOptions: string[] = [];
  public fundingSources: FundingSources[] = [];

  @ViewChild(LcDropdownComponent)
  public donatedResourcesDropdown: LcDropdownComponent;

  @ViewChild('assignmentsDataWrapper', {static: true})
  public assignmentsDataWrapper: LcDataWrapperComponent;
  public assignmentsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'assignmentsDataWrapper',
    title: 'Assignments',
    isInnerObject: true,
    isCollapsible: true,
    headerButtons: []
  };

  public newAssignmentButton: LcHeaderButton = {
    text: 'New', icon: 'fa-plus', isDisabled: this.isEditDisabled, actionId: this.NEW_ASSIGNMENT_ACTION_ID,
    tooltipSettings: {
      text: 'Add New Assignment',
      placement: 'top',
      ariaLabel: 'Add New Assignment'
    }
  };
  public cloneAssignmentButton: LcHeaderButton = {
    text: 'Clone', icon: 'fa-plus', isDisabled: this.isEditDisabled, actionId: this.CLONE_ASSIGNMENT_ACTION_ID,
    tooltipSettings: {
      text: 'Clone Assignment',
      placement: 'top',
      ariaLabel: 'Clone Assignment'
    }
  };

  public cmmsExpenseCenterRefs: CmmsExpenseCenterRef[] = [];
  public editCmmsExpenseCenter: CmmsExpenseCenterRef;
  public canEditFunding: boolean;
  public canUpdateAssignments: boolean;
  public isEditFunding: boolean;
  public hasMaximoPermission: boolean = false;
  public isAllowedToEditDonatedResourcesElement: boolean;

  public isDataLoaded: boolean = false;

  constructor(private currencyPipe: CurrencyPipe,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public workOrderService: WorkOrdersService,
              private workOrderApiService: WorkOrdersApiService,
              private utilService: UtilService,
              private stringArrayConcatPipe: StringArrayConcatPipe) {
  }

  public ngOnInit(): void {
    if (this.permissionService.checkElements(ElementConstants.WORK_ORDERS_ASSIGNMENT_ADD)) {
      this.addAssignmentHeaderButtons();
      this.canUpdateAssignments = true;
    }
    this.hasMaximoPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_SEND_TO_MAXIMO);
    this.canEditFunding = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_FUNDING_EDIT);

    const numberOfPriorFiscalYears = 3;
    for (let i = 0; i <= numberOfPriorFiscalYears; i++) {
      this.fundingFiscalYearOptions[i] = this.getPriorFinancialYear(i);
    }

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.refreshCostAssignment$,
      this.refreshSelectedAssignment.bind(this));

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && this.isDataLoaded) {
      if (changes.workOrder) {
        this.prepare();
      }
      if (changes.isEditDisabled) {
        this.newAssignmentButton.isDisabled = changes.isEditDisabled.currentValue;
        this.cloneAssignmentButton.isDisabled = changes.isEditDisabled.currentValue;
      }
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


  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData(): void {
    this.isDataLoaded = true;
    this.prepare();
    this.updatePermissions();
  }

  private prepare(): void {
    this.refreshSelectedAssignment();
    this.refreshCosts();
    this.loadDonatedResources();
    this.loadCmmsExpenseCenterRefs();
  }

  private loadCmmsExpenseCenterRefs(): void {
    this.cmmsExpenseCenterRefs = [];
    this.workOrderService.getAvailableCmmsExpenseCenterRefs(this.workOrder.id, this.workOrder.fundingFiscalYear).pipe(
      takeUntil(this.destroy$)
    ).subscribe(refs => {
      this.cmmsExpenseCenterRefs = refs;
    });
  }

  private refreshSelectedAssignment(): void {
    if (this.selectedIndex && this.selectedIndex > 0
      && this.selectedIndex < this.workOrder.assignments.length) {
      this.selectedAssignment = this.workOrder.assignments[this.selectedIndex];
    } else {
      this.makeDefaultAssignmentSelection();
    }
  }

  private refreshCosts(): void {
    this.fundingSources = [];
    if (this.workOrder.assignments !== null && this.workOrder.assignments.length > 0) {
      this.workOrder.assignments.forEach(assignment => {
        if (assignment.actualCosts !== null && assignment.actualCosts.length > 0) {
          assignment.actualCosts.forEach(cost => {
            if (cost.costSummary != null) {
              if (cost.costSummary.labor > 0) {
                if (cost.costSummary.laborFunding !== null && cost.costSummary.laborFunding.projectFundingNodeRef !== null && cost.costSummary.laborFunding.expenseFundingNodeRef !== null) {
                  this.fundingSources.push({
                    projectCenterId: cost.costSummary.laborFunding.projectFundingNodeRef.id,
                    projectCenterName: this.stringArrayConcatPipe
                      .transform([cost.costSummary.laborFunding.projectFundingNodeRef.name, cost.costSummary.laborFunding.projectFundingNodeRef.description], '-'),
                    fundId: cost.costSummary.laborFunding.expenseFundingNodeRef.fundingSourceRefs[0]?.sloa?.mainAccountCode,
                    functionalArea: cost.costSummary.laborFunding.expenseFundingNodeRef?.fundingSourceRefs[0]?.sloa?.functionalArea,
                    target: cost.costSummary.laborFunding.projectFundingNodeRef.target,
                    beginDate: cost.costSummary.laborFunding.expenseFundingNodeRef?.fundingSourceRefs[0]?.beginDate,
                    endDate: cost.costSummary.laborFunding.expenseFundingNodeRef?.fundingSourceRefs[0]?.endDate,
                    expenseCenterId: cost.costSummary.laborFunding.expenseFundingNodeRef.id,
                    expenseCenterName: this.stringArrayConcatPipe
                      .transform([cost.costSummary.laborFunding.expenseFundingNodeRef.name, cost.costSummary.laborFunding.expenseFundingNodeRef.description], '-'),
                    isDuplicate: false,
                    total: cost.costSummary.labor
                  });
                }
              }
              if (cost.costSummary.material > 0) {
                if (cost.costSummary.materialFunding !== null && cost.costSummary.materialFunding.projectFundingNodeRef !== null && cost.costSummary.materialFunding.expenseFundingNodeRef !== null) {
                  this.fundingSources.push({
                    projectCenterId: cost.costSummary.materialFunding.projectFundingNodeRef.id,
                    projectCenterName: this.stringArrayConcatPipe
                      .transform([cost.costSummary.materialFunding.projectFundingNodeRef.name, cost.costSummary.materialFunding.projectFundingNodeRef.description], '-'),
                    fundId: cost.costSummary.materialFunding.expenseFundingNodeRef.fundingSourceRefs[0]?.sloa?.mainAccountCode,
                    functionalArea: cost.costSummary.materialFunding.expenseFundingNodeRef.fundingSourceRefs[0]?.sloa?.functionalArea,
                    target: cost.costSummary.materialFunding.projectFundingNodeRef.target,
                    beginDate: cost.costSummary.materialFunding.expenseFundingNodeRef.fundingSourceRefs[0]?.beginDate,
                    endDate: cost.costSummary.materialFunding.expenseFundingNodeRef.fundingSourceRefs[0]?.endDate,
                    expenseCenterId: cost.costSummary.materialFunding.expenseFundingNodeRef.id,
                    expenseCenterName: this.stringArrayConcatPipe
                      .transform([cost.costSummary.materialFunding.expenseFundingNodeRef.name, cost.costSummary.materialFunding.expenseFundingNodeRef.description], '-'),
                    isDuplicate: false,
                    total: cost.costSummary.material
                  });
                }
              }
              if (cost.costSummary.parts > 0) {
                if (cost.costSummary.partsFunding !== null && cost.costSummary.partsFunding.projectFundingNodeRef !== null && cost.costSummary.partsFunding.expenseFundingNodeRef !== null) {
                  this.fundingSources.push({
                    projectCenterId: cost.costSummary.partsFunding.projectFundingNodeRef.id,
                    projectCenterName: this.stringArrayConcatPipe
                      .transform([cost.costSummary.partsFunding.projectFundingNodeRef.name, cost.costSummary.partsFunding.projectFundingNodeRef.description], '-'),
                    fundId: cost.costSummary.partsFunding.expenseFundingNodeRef.fundingSourceRefs[0]?.sloa?.mainAccountCode,
                    functionalArea: cost.costSummary.partsFunding.expenseFundingNodeRef.fundingSourceRefs[0]?.sloa?.functionalArea,
                    target: cost.costSummary.partsFunding.projectFundingNodeRef.target,
                    beginDate: cost.costSummary.partsFunding.expenseFundingNodeRef.fundingSourceRefs[0]?.beginDate,
                    endDate: cost.costSummary.partsFunding.expenseFundingNodeRef.fundingSourceRefs[0]?.endDate,
                    expenseCenterId: cost.costSummary.partsFunding.expenseFundingNodeRef.id,
                    expenseCenterName: this.stringArrayConcatPipe
                      .transform([cost.costSummary.partsFunding.expenseFundingNodeRef.name, cost.costSummary.partsFunding.expenseFundingNodeRef.description], '-'),
                    isDuplicate: false,
                    total: cost.costSummary.parts
                  });
                }
              }
            }
          });
        }
      });
    }
    if (this.fundingSources !== null && this.fundingSources.length > 1) {
      for (let i = 0; i < this.fundingSources.length; i++) {
        for (let j = i + 1; j < this.fundingSources.length; j++) {
          if (!this.fundingSources[i].isDuplicate) {
            if (this.fundingSources[i].projectCenterId === this.fundingSources[j].projectCenterId &&
              this.fundingSources[i].expenseCenterId === this.fundingSources[j].expenseCenterId) {
              this.fundingSources[i].total += this.fundingSources[j].total;
              this.fundingSources[j].isDuplicate = true;
            }
          }
        }
      }
      this.fundingSources = this.utilService.sortByName(this.fundingSources.filter(funding => !funding.isDuplicate), name);
    }
  }

  private makeDefaultAssignmentSelection(): void {
    if (this.workOrder.assignments && this.workOrder.assignments.length) {
      if (!this.selectedAssignment) {
        const assignment = this.workOrder.assignments[0];
        this.setSelectedAssignment(assignment, 0);
      } else {
        const assignment = this.workOrder.assignments[this.selectedIndex];
        this.setSelectedAssignment(assignment, this.selectedIndex);
      }
    } else {
      this.selectedAssignment = null;
      this.selectedIndex = null;
    }
  }

  public assignmentRowClick(assignment: Assignment, index: number): boolean {
    if (!this.isEditDisabled && assignment.assignmentId !== this.selectedAssignment?.assignmentId) {
      this.cancelAssignment();
      this.editTriggered.emit(false);
      this.setSelectedAssignment(assignment, index);
      return true;
    } else {
      return false;
    }
  }

  public setSelectedAssignment(assignment: Assignment, index: number): void {
    this.selectedAssignment = assignment;
    this.selectedIndex = index;
  }

  public assignmentButtonClicked(actionId: string): void {
    if (actionId === this.NEW_ASSIGNMENT_ACTION_ID || actionId === this.CLONE_ASSIGNMENT_ACTION_ID) {
      if (actionId === this.CLONE_ASSIGNMENT_ACTION_ID) {
        this.assignmentCloneMode = true;
        const oldSelectedAssignment = this.utilService.deepCopy(this.selectedAssignment);

        // Set only the pertinent Shops/Contacts fields
        const newSelectedAssignment = new Assignment();
        newSelectedAssignment.assignedDate = oldSelectedAssignment.assignedDate;
        newSelectedAssignment.businessContactRef = oldSelectedAssignment.businessContactRef;
        newSelectedAssignment.personnel = oldSelectedAssignment.personnel;
        newSelectedAssignment.reason = oldSelectedAssignment.reason;
        newSelectedAssignment.requiredCompletionDate = oldSelectedAssignment.requiredCompletionDate;
        newSelectedAssignment.skillRef = oldSelectedAssignment.skillRef;

        this.selectedAssignment = newSelectedAssignment;
      } else {
        this.assignmentCloneMode = false;
        this.selectedAssignment = new Assignment();
      }

      this.selectedIndex = this.workOrder.assignments.length;
      this.editAssignment = true;
      this.removeAssignmentHeaderButtons();
      this.editTriggered.emit(true);
    }
  }

  public onEditAssignment(assignment: Assignment, index: number): void {
    this.editAssignment = true;
    this.setSelectedAssignment(assignment, index);
    this.removeAssignmentHeaderButtons();
    this.editTriggered.emit(true);
  }

  public onDeleteAssignment(assignment: Assignment) {
    if (this.workOrder.assignments.filter(assignment => assignment.isMarkedForDelete).length) {
      this.notificationService.errorMsg('Save before deleting this Assignment');
      return;
    }
    this.isEditDisabled = true;
    assignment.isMarkedForDelete = true;
  }

  public onCancelDeleteAssignment(assignment: Assignment) {
    assignment.isMarkedForDelete = false;
    this.isEditDisabled = false;
  }

  public onConfirmRemoveAssignment(index: number, assignment: Assignment) {
    if ((assignment.actualCosts?.length || 0) > 0) {
      this.notificationService.errorMsg('Assignments with Actual Costs can not be deleted.');
    } else {
      this.workOrderService.removeAssignment(this.workOrder.id, assignment).pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.isEditDisabled = false;
        this.workOrder = workOrder;
        this.refresh();
        this.updateAssignmentSelection();
        this.addAssignmentHeaderButtons();
        this.notificationService.successMsg('Assignment deleted successfully');
        this.workOrderService.refreshCostAssignment$.next(true);
      });
    }
  }

  private updateAssignmentSelection(): void {
    if (this.workOrder.assignments && this.workOrder.assignments.length) {
      const index = 0;
      this.setSelectedAssignment(this.workOrder.assignments[index], index);
    } else {
      this.selectedAssignment = null;
    }
  }

  public onUpdateAssignment(assignmentId: string): void {
    this.selectedIndex = !assignmentId ? this.workOrder.assignments.length : this.selectedIndex;
    this.editAssignment = false;
    this.addAssignmentHeaderButtons();
    this.refresh();
    this.editTriggered.emit(false);
  }

  private cancelAssignment(): void {
    this.editAssignment = false;
    this.makeDefaultAssignmentSelection();
    this.addAssignmentHeaderButtons();
    this.editTriggered.emit(false);
  }

  public onCancelAssignment(): void {
    this.cancelAssignment();
  }

  private addAssignmentHeaderButtons(): void {
    // Remove header buttons first to ensure we're not duplicating buttons
    this.removeAssignmentHeaderButtons();

    this.newAssignmentButton.isDisabled = this.isEditDisabled;
    this.assignmentsDataWrapperSettings.headerButtons.push(this.newAssignmentButton);

    if (this.workOrder.assignments && this.workOrder.assignments.length) {
      this.cloneAssignmentButton.isDisabled = this.isEditDisabled;
      this.assignmentsDataWrapperSettings.headerButtons.push(this.cloneAssignmentButton);
    }
  }

  private removeAssignmentHeaderButtons(): void {
    this.assignmentsDataWrapperSettings.headerButtons = [];
  }

  public onEditDonatedResources(): void {
    this.originalDonatedResources = [].concat(this.workOrder.donatedResources);
    this.editDonatedResources = true;
    this.editTriggered.emit(true);
  }

  public onSaveDonatedResources(): void {
    this.workOrderApiService.saveDonatedResources(this.workOrder.id, this.workOrder.donatedResources).pipe(
      takeUntil(this.destroy$)
    ).subscribe((workOrder) => {
      this.workOrder = workOrder;
      this.editDonatedResources = false;
      this.notificationService.successMsg('Donated Resources successfully updated');
      this.editTriggered.emit(false);
    });
  }

  public onCancelEditDonatedResources(): void {
    this.editDonatedResources = false;
    this.workOrder.donatedResources = this.originalDonatedResources;
    this.originalDonatedResources = null;
    this.editTriggered.emit(false);
  }

  private loadDonatedResources(): void {
    this.isDonatedResourcesLoading = true;
    this.workOrderApiService.getDonatedResources().pipe(
      tap(() => this.isDonatedResourcesLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(donatedResources => this.donatedResourceOptions = donatedResources);
  }

  public editFunding(): void {
    this.workOrderService.editWorkOrder = this.utilService.deepCopy(this.workOrder);
    this.isEditFunding = true;
    this.editTriggered.emit(true);
  }

  public saveFunding(): void {
    this.workOrderService.saveCmmsExpenseCenter().pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.workOrder = workOrder;
      this.refresh();
      this.isEditFunding = false;
      this.notificationService.successMsg('Funding saved successfully');
      this.workOrderService.refreshCostAssignment$.next(true);
      this.editTriggered.emit(false);
    });
  }

  public cancelEditFunding(): void {
    this.isEditFunding = false;
    this.editCmmsExpenseCenter = null;
    this.editTriggered.emit(false);
  }

  private updatePermissions(): void {
    this.isAllowedToEditDonatedResourcesElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_DONATED_RESOURCES_EDIT) &&
      this.workOrderService.isAllowedToEditWorkOrder;

    this.canEditFunding = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_FUNDING_EDIT) &&
      this.workOrderService.isAllowedToEditWorkOrder;

    this.isAllowedToUpdateAssignments = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_ASSIGNMENT_ADD) &&
      this.workOrderService.isAllowedToEditWorkOrder;

    this.hasMaximoPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_SEND_TO_MAXIMO);

    this.assignmentsDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToUpdateAssignments) {
      this.addAssignmentHeaderButtons();
    }
  }

  public refresh(): void {
    this.costsUpdated.emit();
  }

  public onEditTriggered($event: boolean): void {
    this.editTriggered.emit($event);
  }

  private getPriorFinancialYear(offset: number): string {
    let fiscalYear = '';
    const today = new Date();
    if ((today.getMonth() + 1) <= 9) {
      fiscalYear = (today.getFullYear() - offset).toString();
    } else {
      fiscalYear = (today.getFullYear() + 1 - offset).toString();
    }
    return fiscalYear;
  }

}
