import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {WorkOrder} from '../../models/work-order.model';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkflowActionName} from '../../constants/workflow-action-name.enum';
import {Comment} from '../../models/comment.model';
import {WorkflowItem} from '../../../../common-components/lc-workflow/models/workflow-item';
import {LcWorkflowActionsComponent} from '../../../../common-components/lc-workflow/lc-workflow-actions/lc-workflow-actions.component';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {RequirementsService} from '../../../real-property/services/requirements.service';
import {WorkflowStepName} from '../../constants/workflow-step-name.enum';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-work-order-manage',
  templateUrl: './work-order-manage.component.html'
})
export class WorkOrderManageComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output()
  public refreshNeeded: EventEmitter<void> = new EventEmitter<void>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public CANCEL: WorkflowActionName = WorkflowActionName.CANCEL;
  public COMPLETE: WorkflowActionName = WorkflowActionName.COMPLETE;
  public HOLD: WorkflowActionName = WorkflowActionName.HOLD;
  public ACCEPT: WorkflowActionName = WorkflowActionName.ACCEPT;
  public DEFER: WorkflowActionName = WorkflowActionName.DEFER;
  public UN_DEFER: WorkflowActionName = WorkflowActionName.UN_DEFER;
  public REJECT: WorkflowActionName = WorkflowActionName.REJECT;
  public QUALITY_CONTROL_PASS: WorkflowActionName = WorkflowActionName.QUALITY_CONTROL_PASS;
  public QUALITY_CONTROL_FAIL: WorkflowActionName = WorkflowActionName.QUALITY_CONTROL_FAIL;
  public QUALITY_CONTROL_NOT_PERFORMED: WorkflowActionName = WorkflowActionName.QUALITY_CONTROL_NOT_PERFORMED;
  public QUALITY_CONTROL_NOT_REQUIRED: WorkflowActionName = WorkflowActionName.QUALITY_CONTROL_NOT_REQUIRED;
  public QUALITY_ASSURANCE_PASS: WorkflowActionName = WorkflowActionName.QUALITY_ASSURANCE_PASS;
  public QUALITY_ASSURANCE_FAIL: WorkflowActionName = WorkflowActionName.QUALITY_ASSURANCE_FAIL;
  public QUALITY_ASSURANCE_NOT_PERFORMED: WorkflowActionName = WorkflowActionName.QUALITY_ASSURANCE_NOT_PERFORMED;
  public QUALITY_ASSURANCE_NOT_REQUIRED: WorkflowActionName = WorkflowActionName.QUALITY_ASSURANCE_NOT_REQUIRED;
  public ELEVATE_PRIORITY: WorkflowActionName = WorkflowActionName.ELEVATE_PRIORITY;
  public DOWNGRADE_PRIORITY: WorkflowActionName = WorkflowActionName.DOWNGRADE_PRIORITY;
  public CONVERT_TO_REQUIREMENT: WorkflowActionName = WorkflowActionName.CONVERT_TO_REQUIREMENT;
  public ASSIGN_TO_PROJECT: WorkflowActionName = WorkflowActionName.ASSIGN_TO_PROJECT;
  public SEND_FOR_REVIEW: WorkflowActionName = WorkflowActionName.SEND_FOR_REVIEW;
  public CANCEL_SERVICE_REQUEST: WorkflowActionName = WorkflowActionName.CANCEL_SERVICE_REQUEST;
  public CANCEL_WORK: WorkflowActionName = WorkflowActionName.CANCEL_WORK;

  public actionsWithForm = [
    this.COMPLETE,
    this.CANCEL,
    this.ACCEPT,
    this.DEFER,
    this.UN_DEFER,
    this.REJECT,
    this.SEND_FOR_REVIEW,
    this.QUALITY_CONTROL_PASS,
    this.QUALITY_CONTROL_FAIL,
    this.QUALITY_CONTROL_NOT_PERFORMED,
    this.QUALITY_CONTROL_NOT_REQUIRED,
    this.QUALITY_ASSURANCE_NOT_PERFORMED,
    this.QUALITY_ASSURANCE_NOT_REQUIRED,
    this.ELEVATE_PRIORITY,
    this.DOWNGRADE_PRIORITY,
    this.CONVERT_TO_REQUIREMENT,
    this.ASSIGN_TO_PROJECT,
    this.HOLD,
    this.CANCEL_SERVICE_REQUEST,
    this.CANCEL_WORK
  ];

  public actionsWithResponse: string[] = [
    this.COMPLETE.valueOf(),
    this.CANCEL.valueOf(),
    this.ACCEPT.valueOf(),
    this.DEFER.valueOf(),
    this.UN_DEFER.valueOf(),
    this.REJECT.valueOf(),
    this.CONVERT_TO_REQUIREMENT.valueOf(),
    this.HOLD.valueOf(),
    this.CANCEL_SERVICE_REQUEST.valueOf(),
    this.CANCEL_WORK.valueOf()
  ];

  public actionsWithResponseRequired: string[] = [
    this.CANCEL.valueOf(),
    this.DEFER.valueOf(),
    this.UN_DEFER.valueOf(),
    this.REJECT.valueOf(),
    this.HOLD.valueOf(),
    this.CANCEL_SERVICE_REQUEST.valueOf(),
    this.CANCEL_WORK.valueOf()
  ];

  public qualityActions: string[] = [
    this.QUALITY_CONTROL_PASS.valueOf(),
    this.QUALITY_CONTROL_FAIL.valueOf(),
    this.QUALITY_CONTROL_NOT_PERFORMED.valueOf(),
    this.QUALITY_CONTROL_NOT_REQUIRED.valueOf(),
    this.QUALITY_ASSURANCE_PASS.valueOf(),
    this.QUALITY_ASSURANCE_FAIL.valueOf(),
    this.QUALITY_ASSURANCE_NOT_PERFORMED.valueOf(),
    this.QUALITY_ASSURANCE_NOT_REQUIRED.valueOf()
  ];

  public actionsWithRelatedCause: string[] = [
    this.COMPLETE.valueOf(),
    this.CANCEL.valueOf(),
    this.ASSIGN_TO_PROJECT.valueOf(),
    this.CONVERT_TO_REQUIREMENT.valueOf()
  ];

  public actionsWithCompletionDate: string[] = [
    this.COMPLETE.valueOf()
  ];

  public actionsWithResponseFlag: boolean = false;
  public actionsWithResponseRequiredFlag: boolean = false;
  public hasWorkflowActionsPermission: boolean = false;
  public hasMaximoPermission: boolean = false;
  public hasViewSelectedRequirementPermission: boolean = false;

  @ViewChild('workflowActions')
  public workflowActions: LcWorkflowActionsComponent;
  public relatedCauseOptions: any[] = [];
  public showEquipmentNoCostsConfirmation: boolean;
  public isSendToMaximoButtonVisible = false;
  public isSendToMaximoButtonEnabled = false;
  public isConfirmSentToMaximoVisible = false;
  public maxDateToday: Date = new Date();
  public isEquipmentInspectionRequired: boolean = false;
  public showIsNotProrated: boolean = false;

  public isDataLoaded: boolean = false;
  public isWaitingForMaximoResponse: boolean = false;

  constructor(public workOrdersService: WorkOrdersService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              public requirementsService: RequirementsService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.formatCalendarDays();
    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.refreshCostAssignment$,
      this.determineSendToMaximoEnabled.bind(this));

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updatePermissions$,
      this.updatePermissions.bind(this));

    const maximoEventHistory = this.workOrder.maximoEventHistories;
    if (maximoEventHistory[maximoEventHistory.length - 1] && maximoEventHistory[maximoEventHistory.length - 1].process === 'Outbound' && !this.workOrder.isSentToMaximo) {
      this.isWaitingForMaximoResponse = true;
    }
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder && this.isDataLoaded) {
      this.loadData();
    }
    if (this.workOrder.isSentToMaximo) {
      this.isWaitingForMaximoResponse = false;
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData(): void {
    this.isDataLoaded = true;
    this.updatePermissions();
    this.determineProperties();
    if (this.hasMaximoPermission) {
      this.determineSendToMaximoEnabled();
    }
  }

  private determineProperties() {
    if (this.workflowActions && this.workflowActions.selectedAction) {
      const name: string = this.workflowActions.selectedAction.name;
      this.actionsWithResponseFlag = this.actionsWithResponse.includes(name);
      this.actionsWithResponseRequiredFlag = this.actionsWithResponseRequired.includes(name);
      this.showEquipmentNoCostsConfirmation = this.isEquipmentActualCostsEmpty();
    }
    this.determineIsEquipmentInspectionsRequired();

    this.determineIsNotProrated();
  }

  public onActionSuccess(workflowItem: WorkflowItem): void {
    const workOrder: WorkOrder = Object.assign(new WorkOrder(), workflowItem);

    // calling findById to ensure currentStep has today's workflowDuration set
    this.workOrdersService.findById(workOrder.id).subscribe(workOrder => {
      this.workOrder = workOrder;
      this.refreshNeeded.emit();
      this.workOrdersService.refreshWorkOrders$.next(true);
      this.workOrdersService.refreshComments$.next(true);
      this.workOrdersService.refreshSurvey$.next(true);
    });

    if (this.CONVERT_TO_REQUIREMENT === workOrder.workflowState?.currentStep?.previousActionName) {
      this.notificationService.successMsg('Work Order number ' +
        workOrder.workOrderNumber + ' has been converted to Requirement number ' +
        workOrder.requirementRef.requirementNumber +
        ' and moved to ' + workOrder.workflowState?.currentStep?.name);
    }

    this.determineProperties();
  }

  public onBeforeAction(action: string): void {
    if (this.actionsWithResponse.includes(action) || this.qualityActions.includes(action)) {
      this.workOrder.newComment = new Comment();
    }

    this.determineProperties();

    if (action === WorkflowActionName.ACCEPT
      && !this.isAcceptActionValid()) {
      this.workflowActions.onCancelAction();
    } else if (action === WorkflowActionName.SEND_FOR_REVIEW && !this.showEquipmentNoCostsConfirmation && !this.showIsNotProrated) {
      this.workflowActions.onAction(this.workflowActions.selectedAction);
    }

    if (this.COMPLETE === action &&
      (this.workOrder.actualCostSummary === null || !this.workOrder.actualCostSummary.total)) {
      this.notificationService.warningMsg('The actual cost is $0');
    }

    if (this.actionsWithCompletionDate.indexOf(WorkflowActionName.COMPLETE) >= 0) {
      this.workOrder.completionDate = new Date();
    }
  }

  private determineIsNotProrated(): void {
    if (this.workflowActions && this.workflowActions.selectedAction && this.workflowActions.selectedAction.name === WorkflowActionName.SEND_FOR_REVIEW ) {
      const workOrder = this.workOrder;
      const hasMultiEquipments: boolean = !!(workOrder.assetRefs && workOrder.assetRefs.length > 1);
      if ( hasMultiEquipments ) {
        const hasActualCosts: boolean = !!(workOrder.assignments && workOrder.assignments.map(assignment => assignment.actualCosts).length);
        if ( hasActualCosts) {
          const isNotProrated = Array.prototype.concat.apply([], workOrder.assignments.map(assignment => assignment.actualCosts)).filter(actualCost => !actualCost.isProrated).length;
          if ( isNotProrated ) {
            this.showIsNotProrated = true;
            return;
          }
        }
      }
    }
    this.showIsNotProrated = false;
  }

  public onCancelAction(): void {
    this.refreshNeeded.emit();
  }

  private isAcceptActionValid(): boolean {
    // TO-DO: Need to refine the validation
    /*if (this.workOrder.assignments == null
    || this.workOrder.assignments.length === 0) {
    this.notificationService.errorMsg('Actual costs are required to be able accept the work order.');
    return false;
  }*/
    return true;
  }

  private loadRelatedCauseDropdown() {
    this.workOrdersService.getRelatedCauses()
      .pipe(takeUntil(this.destroy$))
      .subscribe(data => {
        this.relatedCauseOptions = data.map(option => {
          return {
            optionValue: option
          };
        });
      });
  }

  public setRelatedCause($event: any) {
    this.workOrder.relatedCause = $event.optionValue;
  }

  public onNavigateToRequirement(event: MouseEvent) {
    event.preventDefault();
    this.requirementsService.goToRequirementDetails(this.workOrder.requirementRef.id);
  }

  private isEquipmentActualCostsEmpty(): boolean {
    const workOrder = this.workOrder;
    const hasEquipment: boolean = !!(workOrder.assetRefs && workOrder.assetRefs.length);
    const hasActualCosts: boolean = !!(workOrder.assignments && workOrder.assignments.map(assignment => assignment.actualCosts).length);
    return hasEquipment && !hasActualCosts;
  }

  public onSendToMaximo(): void {
    if (this.workOrder.isSentToMaximo && !this.workOrder.externalWorkOrderId) {
      this.isConfirmSentToMaximoVisible = true;
    } else {
      this.sendToMaximo();
    }
  }

  private determineSendToMaximoEnabled(): void {
    this.workOrdersService.checkIfMaximoEnabled()
      .pipe(takeUntil(this.destroy$))
      .subscribe(maximoEnabled => {
        if (this.workOrder.workflowState) {
          this.isSendToMaximoButtonVisible = maximoEnabled && this.workOrder.workflowState?.currentStep?.name === WorkflowStepName.IN_PROGRESS;
          this.isSendToMaximoButtonEnabled = (!this.utilService.isArrayNullOrEmpty(this.workOrder.assignments) &&
            this.workOrder.assignments.length >= 1) &&
            !this.utilService.isNullOrUndefined(this.workOrder.cmmsExpenseCenterRef);
        }
      });
  }

  public onConfirmSendYes(): void {
    this.isConfirmSentToMaximoVisible = false;
    this.sendToMaximo();
  }

  public onConfirmSendNo(): void {
    this.isConfirmSentToMaximoVisible = false;
    this.isWaitingForMaximoResponse = false;
  }

  private sendToMaximo(): void {
    if (!this.workOrder.cmmsExpenseCenterRef) {
      this.notificationService.errorMsg('External CMMS Expense Center is required. This is set on the Costs/Assignment tab.');
      return;
    }
    this.workOrdersService.sendToMaximo(this.workOrder.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(workOrder => {
        this.workOrder = workOrder;
        this.refreshNeeded.emit();
        this.notificationService.successMsg('Work Order sent to External CMMS');
        this.isWaitingForMaximoResponse = true;
      });
  }

  private updatePermissions(): void {
    this.hasViewSelectedRequirementPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENTS_VIEW);
    this.hasWorkflowActionsPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_WORKFLOW_ACTIONS);
    this.hasMaximoPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_SEND_TO_MAXIMO)
      && this.workOrdersService.isAllowedToEditWorkOrder;

    if (this.hasWorkflowActionsPermission) {
      this.loadRelatedCauseDropdown();
    }
  }

  public onEditTriggered($event: boolean): void {
    this.isEditDisabled = $event;
    this.editTriggered.emit(this.isEditDisabled);
  }

  private determineIsEquipmentInspectionsRequired(): void {
    this.isEquipmentInspectionRequired = this.workOrder.scheduleRef && !!this.workOrder.scheduleRef.id && !this.isRegulatoryComplianceWorkOrder();
  }

  private isRegulatoryComplianceWorkOrder(): boolean {
    return this.workOrder.maintenanceProcedureRef.procedureType === 'Regulatory Compliance';
  }

  public formatCalendarDays(): void {
    this.workOrder.legacyWorkRequestStatusHistory.forEach(calenderDay => {
      if (!this.utilService.isNullOrEmpty(calenderDay.calendarDays)) {
        const calFloat = parseFloat(calenderDay.calendarDays);
        const calDay = Math.floor(calFloat);
        const calFloatRemainder = calFloat - calDay;
        const calHours = calFloatRemainder * 24;
        const calMinutes = (calHours - Math.floor(calHours)) * 60;
        calenderDay.calendarDaysFormatted = calDay.toString() + ' Days ' + (Math.floor(calHours)).toString() + ' Hours '
          + (Math.floor(calMinutes)).toString() + ' Minutes ';
      }
    });
  }
}
