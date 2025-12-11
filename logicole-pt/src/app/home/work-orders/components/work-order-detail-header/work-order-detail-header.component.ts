import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {WorkflowStepName} from '../../constants/workflow-step-name.enum';
import {UtilService} from '../../../../services/util.service';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-detail-header',
  templateUrl: './work-order-detail-header.component.html'
})
export class WorkOrderDetailHeaderComponent implements OnInit, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public totalItemsToPage: string[];
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public itemPaged: EventEmitter<number> = new EventEmitter<number>();
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public readonly WORK_ORDERS_EDIT_QUALITY: string = ElementConstants.WORK_ORDERS_EDIT_QUALITY;

  public isEdit: boolean;
  public isQualityHeaderReadOnly: boolean;
  public isQualityControlReadOnly: boolean;
  public isQualityAssuranceReadOnly: boolean;
  private originalIsQualityControlRequired: boolean;
  private originalIsQualityAssuranceRequired: boolean;
  public currentPage: number;

  constructor(public workOrdersService: WorkOrdersService,
              private workOrdersApiService: WorkOrdersApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.updatePermissions();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private hasWorkOrderBeenReviewed(): boolean {
    if (this.workOrder
      && this.workOrder.workflowState?.workflowStepHistories != null
      && this.workOrder.workflowState.workflowStepHistories.length > 0) {
      for (const stepHistory of this.workOrder.workflowState.workflowStepHistories) {
        if (stepHistory.name === WorkflowStepName.REVIEW) {
          return true;
        }
      }
    }

    return false;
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

  public selectedDetailChanged(pageNumber: number): void {
    this.itemPaged.emit(pageNumber);
  }

  public onEdit() {
    this.originalIsQualityControlRequired = this.workOrder.isQualityControlRequired;
    this.originalIsQualityAssuranceRequired = this.workOrder.isQualityAssuranceRequired;
    this.isEdit = true;
    this.editTriggered.emit(true);
  }

  public onCancelEdit() {
    this.isEdit = false;
    this.workOrder.isQualityControlRequired = this.originalIsQualityControlRequired;
    this.workOrder.isQualityAssuranceRequired = this.originalIsQualityAssuranceRequired;
    this.editTriggered.emit(false);
  }

  public onUpdate() {
    this.workOrdersApiService.updateQuality(this.workOrder).pipe(
      takeUntil(this.destroy$)
    ).subscribe((workOrder) => {
      this.notificationService.successMsg('Quality selections saved successfully.');
      this.workOrder = workOrder;
      this.workOrdersService.refreshWorkOrders$.next(true);
      this.isEdit = false;
      this.editTriggered.emit(false);
    });
  }

  private updatePermissions(): void {
    this.isQualityControlReadOnly = this.isQualityControlAutomaticOrSampled();
    this.isQualityAssuranceReadOnly = this.isQualityAssuranceAutomaticOrSampled();
    this.isQualityHeaderReadOnly = this.hasWorkOrderBeenReviewed()
      || (this.isQualityControlReadOnly && this.isQualityAssuranceReadOnly);
  }

  private resetComponent(): void {
    this.isEdit = false;
  }
}
