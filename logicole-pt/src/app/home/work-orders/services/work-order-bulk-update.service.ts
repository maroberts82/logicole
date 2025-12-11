import {Injectable} from '@angular/core';
import {WorkOrder} from '../models/work-order.model';
import {WorkOrdersApiService} from './work-orders-api.service';
import {EMPTY, Observable} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {WorkflowActionName} from '../constants/workflow-action-name.enum';
import {BulkResponse} from '../models/bulk/bulk-response.model';
import {tap} from 'rxjs/operators';
import {WorkflowStepName} from '../constants/workflow-step-name.enum';
import {PermissionService} from '../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Injectable({
  providedIn: 'root'
})
export class WorkOrderBulkUpdateService {

  public readonly ACCEPT_OPTION: number = 1;
  public readonly REJECT_OPTION: number = 2;
  public readonly CANCEL_OPTION: number = 3;
  public readonly CONVERT_TO_REQUIREMENT_OPTION: number = 4;
  public readonly HOLD_OPTION: number = 5;
  public readonly RESUME_OPTION: number = 6;
  public readonly ACCEPT: WorkflowActionName = WorkflowActionName.ACCEPT;
  public readonly REJECT: WorkflowActionName = WorkflowActionName.REJECT;
  public readonly HOLD: WorkflowActionName = WorkflowActionName.HOLD;
  public readonly RESUME: WorkflowActionName = WorkflowActionName.RESUME;
  public readonly CANCEL: WorkflowActionName = WorkflowActionName.CANCEL;
  public readonly CONVERT_TO_REQUIREMENT: WorkflowActionName = WorkflowActionName.CONVERT_TO_REQUIREMENT;
  public fieldToUpdate: number;

  private readonly allUpdateFieldOptions: any[] = [
    {text: this.ACCEPT, value: this.ACCEPT_OPTION},
    {text: this.REJECT, value: this.REJECT_OPTION},
    {text: this.CANCEL, value: this.CANCEL_OPTION},
    {text: this.CONVERT_TO_REQUIREMENT, value: this.CONVERT_TO_REQUIREMENT_OPTION},
    {text: this.HOLD, value: this.HOLD_OPTION},
    {text: this.RESUME, value: this.RESUME_OPTION}
  ];

  public actionsWithResponseRequired: any[] = [
    this.REJECT_OPTION,
    this.CANCEL_OPTION,
    this.HOLD_OPTION
  ];

  public actionsWithResponse: any[] = [
    this.REJECT_OPTION,
    this.CANCEL_OPTION,
    this.CONVERT_TO_REQUIREMENT_OPTION,
    this.HOLD_OPTION
  ];

  public workOrderPreDefinedSearch: number;
  public workOrders: WorkOrder[];
  public bulkResults: BulkResponse = new BulkResponse();
  private errorList: string[] = [];
  public bulkRequiredMessage: string = '';

  public workflowActionsAndSteps = new Map([
    [this.ACCEPT, {
      steps: [WorkflowStepName.FINAL_ACCEPTANCE],
      element: ElementConstants.WORK_ORDERS_BULK_ACCEPT
    }],
    [this.REJECT, {
      steps: [WorkflowStepName.FINAL_ACCEPTANCE],
      element: ElementConstants.WORK_ORDERS_BULK_REJECT
    }],
    [this.CANCEL, {
      steps: [WorkflowStepName.REVIEW],
      element: ElementConstants.WORK_ORDERS_BULK_CANCEL
    }],
    [this.CONVERT_TO_REQUIREMENT, {
      steps: [WorkflowStepName.REVIEW],
      element: ElementConstants.WORK_ORDERS_BULK_CONVERT_TO_REQUIREMENT
    }],
    [this.HOLD, {
      steps: [] // Available to all
    }],
    [this.RESUME, {
      steps: [] // Available to all
    }],
  ]);

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private workOrdersApiService: WorkOrdersApiService) {
  }

  public getAvailableUpdateFieldOptions(): any[] {
    const workOrderWorkflowCurrentStepNames = this.getUniqueWorkOrderWorkflowCurrentStepNames();
    const availableActions = this.getActionsAvailableForWorkflowStepNames(workOrderWorkflowCurrentStepNames);
    return this.getUpdateFieldOptions(availableActions);
  }

  private getUniqueWorkOrderWorkflowCurrentStepNames(): string[] {
    return this.workOrders.map(workOrder => workOrder.workflowState.currentStep.name)
      .filter((stepName, index, allStepNames) => allStepNames.indexOf(stepName) === index);
  }

  private getActionsAvailableForWorkflowStepNames(workOrderCurrentStepNames: string[]) {
    const availableActions = [];
    for (const key of this.workflowActionsAndSteps.keys()) {
      const workflowAction = this.workflowActionsAndSteps.get(key);
      if (this.isActionAvailableToUser(workflowAction) && this.isActionAvailableForEveryWorkOrderWorkflowCurrentStep(workOrderCurrentStepNames, workflowAction)) {
        availableActions.push(key);
      }
    }
    return availableActions;
  }

  private isActionAvailableToUser(workflowAction: any): boolean {
    return !workflowAction.element || this.permissionService.checkElements(workflowAction.element);
  }

  private isActionAvailableForEveryWorkOrderWorkflowCurrentStep(workOrderCurrentStepNames: string[], workflowAction: any): boolean {
    return workOrderCurrentStepNames.every(step => workflowAction.steps.length === 0 || workflowAction.steps.indexOf(step as WorkflowStepName) > -1);
  }

  private getUpdateFieldOptions(items: any[]): any[] {
    return this.allUpdateFieldOptions.filter(option => items.findIndex(item => item === option.text) > -1);
  }

  public resetBulkUpdate(): void {
    this.fieldToUpdate = null;
    this.bulkRequiredMessage = null;
  }

  public confirmBulkUpdates(): Observable<BulkResponse> {
    const workOrderIds = this.workOrders.map(workOrder => workOrder.id);
    let updateMethod: Observable<BulkResponse>;
    switch (this.fieldToUpdate) {
      case this.ACCEPT_OPTION:
        updateMethod = this.getAcceptMethod(workOrderIds);
        break;
      case this.REJECT_OPTION:
        updateMethod = this.getRejectMethod(workOrderIds);
        break;
      case this.CANCEL_OPTION:
        updateMethod = this.getCancelMethod(workOrderIds);
        break;
      case this.CONVERT_TO_REQUIREMENT_OPTION:
        updateMethod = this.getConvertToRequirementMethod(workOrderIds);
        break;
      case this.HOLD_OPTION:
        updateMethod = this.getHoldMethod(workOrderIds);
        break;
      case this.RESUME_OPTION:
        updateMethod = this.getResumeMethod(workOrderIds);
        break;
      default:
        this.logger.error('unknown bulk update field');
    }
    return updateMethod;
  }

  private getAcceptMethod(workOrderIds: string[]) {
    if (this.validateCurrentStep(WorkflowStepName.FINAL_ACCEPTANCE)) {
      return this.workOrdersApiService.bulkAcceptWorkOrders(workOrderIds).pipe(
        tap(results => this.bulkResults = results),
      );
    } else {
      this.notificationService.errorMsg('These Work order(s) are not in the Final Acceptance step: ' + this.errorList);
      return EMPTY;
    }
  }

  private getRejectMethod(workOrderIds: string[]) {
    if (this.validateCurrentStep(WorkflowStepName.FINAL_ACCEPTANCE)) {
      return this.workOrdersApiService.bulkRejectWorkOrders(workOrderIds, this.bulkRequiredMessage).pipe(
        tap(results => this.bulkResults = results),
      );
    } else {
      this.notificationService.errorMsg('These Work order(s) are not in the Final Acceptance step: ' + this.errorList);
      return EMPTY;
    }
  }

  private getCancelMethod(workOrderIds: string[]) {
    if (this.validateCurrentStep(WorkflowStepName.REVIEW)) {
      return this.workOrdersApiService.bulkCancelWorkOrders(workOrderIds, this.bulkRequiredMessage).pipe(
        tap(results => this.bulkResults = results),
      );
    } else {
      this.notificationService.errorMsg('These Work order(s) are not in the Review step: ' + this.errorList);
      return EMPTY;
    }
  }

  private getConvertToRequirementMethod(workOrderIds: string[]) {
    if (this.validateCurrentStep(WorkflowStepName.REVIEW)) {
      return this.workOrdersApiService.bulkConvertToRequirement(workOrderIds, this.bulkRequiredMessage).pipe(
        tap(results => this.bulkResults = results),
      );
    } else {
      this.notificationService.errorMsg('These Work order(s) are not in the Review step: ' + this.errorList);
      return EMPTY;
    }
  }

  private getHoldMethod(workOrderIds: string[]) {
    return this.workOrdersApiService.bulkHoldWorkOrders(workOrderIds, this.bulkRequiredMessage).pipe(
      tap(results => this.bulkResults = results),
    );
  }

  private getResumeMethod(workOrderIds: string[]) {
    return this.workOrdersApiService.bulkResumeWorkOrders(workOrderIds).pipe(
      tap(results => this.bulkResults = results),
    );
  }

  private validateCurrentStep(stepName: WorkflowStepName): boolean {
    this.errorList = [];
    this.workOrders.forEach(workOrder => {
      if (workOrder.workflowState?.currentStep?.name !== stepName) {
        this.errorList.push(workOrder.workOrderNumber);
      }
    });
    return this.errorList.length === 0;
  }
}
