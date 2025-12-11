import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {LoginService} from '@lc-services/*';
import {WorkOrderService} from '../../core-work-orders/services/work-order.service';
import {WorkOrder} from '../../models/work-order.model';
import {Impact} from '../../models/impact.model';
import {UtilService} from '../../../../services/util.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkflowStepName} from '../../constants/workflow-step-name.enum';
import {tap} from 'rxjs/operators';
import {WorkOrdersService} from '../../services/work-orders.service';

@Injectable({
  providedIn: 'root'
})
export class RealPropertyWorkOrderService implements WorkOrderService {

  public editWorkOrder: WorkOrder;
  public currentImpact: Impact;
  public editingImpacts: boolean = false;

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private utilService: UtilService,
              public workOrdersApiService: WorkOrdersApiService,
              // TODO this is only present to support the ability to edit existing real property through the core detail
              private obsoleteWorkOrderService: WorkOrdersService) {
  }

  public isQualityControlReadOnly(workOrder: WorkOrder): boolean {
    return workOrder
      && workOrder.isQualityControlRequired
      && workOrder.qualityControlSelection != null
      && (workOrder.qualityControlSelection.selectionCriteria === 'Sampled'
        || workOrder.qualityControlSelection.selectionCriteria === 'Automatic');
  }

  public isQualityAssuranceReadOnly(workOrder: WorkOrder): boolean {
    return workOrder
      && workOrder.isQualityAssuranceRequired
      && workOrder.qualityAssuranceSelection != null
      && (workOrder.qualityAssuranceSelection.selectionCriteria === 'Sampled'
        || workOrder.qualityAssuranceSelection.selectionCriteria === 'Automatic');
  }

  public isHeaderReadOnly(workOrder: WorkOrder): boolean {
    return this.hasWorkOrderBeenReviewed(workOrder)
      || (this.isQualityAssuranceReadOnly(workOrder) && this.isQualityControlReadOnly(workOrder));
  }

  private hasWorkOrderBeenReviewed(workOrder: WorkOrder): boolean {
    if (workOrder
      && workOrder.workflowState?.workflowStepHistories != null
      && workOrder.workflowState.workflowStepHistories.length > 0) {
      for (const stepHistory of workOrder.workflowState.workflowStepHistories) {
        if (stepHistory.name === WorkflowStepName.REVIEW) { // TODO - this is to specific to FM
          return true;
        }
      }
    }

    return false;
  }

  public checkIfAllowedToEditWorkOrder(workOrderId: string): Observable<boolean> {
    return this.workOrdersApiService.isAllowedToEditWorkOrder(workOrderId).pipe(
      tap(isAllowedToEditWorkOrder => {
        this.obsoleteWorkOrderService.isAllowedToEditWorkOrder = isAllowedToEditWorkOrder;
        this.obsoleteWorkOrderService.updatePermissions$.next(true);
      })
    );
  }
}
