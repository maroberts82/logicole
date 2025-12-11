import {Component, OnInit} from '@angular/core';
import {takeUntil} from 'rxjs/operators';
import {WorkOrdersService} from '../../../services/work-orders.service';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '../../../../../services/core';
import {WorkflowStepName} from '../../../constants/workflow-step-name.enum';
import {PermissionService} from '../../../../../services/permission.service';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-real-property-work-order-header',
  templateUrl: './real-property-work-order-header.component.html'
})
export class RealPropertyWorkOrderHeaderComponent extends BaseWorkOrderComponent<WorkOrder> implements OnInit {

  public isQualityHeaderReadOnly: boolean;
  public isQualityControlReadOnly: boolean;
  public isQualityAssuranceReadOnly: boolean;
  private originalIsQualityControlRequired: boolean;
  private originalIsQualityAssuranceRequired: boolean;

  constructor(public workOrdersService: WorkOrdersService,
              private permissionService: PermissionService,
              private workOrdersApiService: WorkOrdersApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
    super();
  }

  public ngOnInit() {
    this.updatePermissions();
  }

  public updateEdit(isInEdit: boolean): void {
    this.isInEdit = isInEdit;

    if (this.isInEdit) {
      this.originalIsQualityControlRequired = this.workOrder.isQualityControlRequired;
      this.originalIsQualityAssuranceRequired = this.workOrder.isQualityAssuranceRequired;
    } else {
      this.workOrder.isQualityControlRequired = this.originalIsQualityControlRequired;
      this.workOrder.isQualityAssuranceRequired = this.originalIsQualityAssuranceRequired;
    }
  }

  public onUpdate() {
    this.workOrdersApiService.updateQuality(this.workOrder).pipe(
      takeUntil(this.destroy$)
    ).subscribe((workOrder) => {
      this.notificationService.successMsg('Quality selections saved successfully.');
      this.workOrder = workOrder;
      this.refresh.next();
      this.isInEdit = false;
    });
  }

  private updatePermissions(): void {
    this.isQualityControlReadOnly = this.isQualityControlAutomaticOrSampled();
    this.isQualityAssuranceReadOnly = this.isQualityAssuranceAutomaticOrSampled();
    this.isQualityHeaderReadOnly = this.hasWorkOrderBeenReviewed()
      || (this.isQualityControlReadOnly && this.isQualityAssuranceReadOnly);
  }

  private isQualityControlAutomaticOrSampled(): boolean {
    return this.workOrder
      && this.workOrder.isQualityControlRequired
      && this.workOrder.qualityControlSelection != null
      && (this.workOrder.qualityControlSelection.selectionCriteria === 'Sampled'
        || this.workOrder.qualityControlSelection.selectionCriteria === 'Automatic');
  }

  private isQualityAssuranceAutomaticOrSampled(): boolean {
    return this.workOrder
      && this.workOrder.isQualityAssuranceRequired
      && this.workOrder.qualityAssuranceSelection != null
      && (this.workOrder.qualityAssuranceSelection.selectionCriteria === 'Sampled'
        || this.workOrder.qualityAssuranceSelection.selectionCriteria === 'Automatic');
  }

  private hasWorkOrderBeenReviewed(): boolean {
    if (this.workOrder
      && this.workOrder.workflowState.workflowStepHistories != null
      && this.workOrder.workflowState.workflowStepHistories.length > 0) {
      for (const stepHistory of this.workOrder.workflowState.workflowStepHistories) {
        if (stepHistory.name === WorkflowStepName.REVIEW) {
          return true;
        }
      }
    }

    return false;
  }
}
