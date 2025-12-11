import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {BaseWorkOrderComponent} from '../base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '../../../../../services/core';
import {takeUntil} from 'rxjs/operators';
import {WorkOrderApiService} from '../../services/work-order-api.service';
import {WorkOrderService} from '../../services/work-order.service';

@Component({
  selector: 'lc-core-work-order-header',
  templateUrl: './core-work-order-header.component.html'
})
export class CoreWorkOrderHeaderComponent extends BaseWorkOrderComponent<WorkOrder> implements OnInit {
  @Input()
  public workOrderService: WorkOrderService;
  @Input()
  public workOrderApiService: WorkOrderApiService;
  @Input()
  public totalItemsToPage: string[];
  @Input()
  public currentPage: number;
  @Output()
  public pageChange: EventEmitter<number> = new EventEmitter<number>();

  public isQualityHeaderReadOnly: boolean;
  public isQualityControlReadOnly: boolean;
  public isQualityAssuranceReadOnly: boolean;
  private originalIsQualityControlRequired: boolean;
  private originalIsQualityAssuranceRequired: boolean;

  constructor(private permissionService: PermissionService,
              private notificationService: NotificationService) {
    super();
  }

  public ngOnInit() {
    this.updatePermissions();
  }

  public updateEdit(isInEdit: boolean): void {
    super.updateEdit(isInEdit);

    if (isInEdit) {
      this.originalIsQualityControlRequired = this.workOrder.isQualityControlRequired;
      this.originalIsQualityAssuranceRequired = this.workOrder.isQualityAssuranceRequired;
    } else {
      this.workOrder.isQualityControlRequired = this.originalIsQualityControlRequired;
      this.workOrder.isQualityAssuranceRequired = this.originalIsQualityAssuranceRequired;
    }
  }

  public onPage(pageNumber: number): void {
    this.pageChange.emit(pageNumber);
  }

  public onUpdate() {
    this.workOrderApiService.updateHeader(this.workOrder).pipe(
      takeUntil(this.destroy$)
    ).subscribe((workOrder) => {
      this.notificationService.successMsg('Quality selections saved successfully.');
      this.updateChange(true, workOrder);
    });
  }

  private updatePermissions(): void {
    this.isQualityControlReadOnly = this.workOrderService.isQualityControlReadOnly(this.workOrder);
    this.isQualityAssuranceReadOnly = this.workOrderService.isQualityAssuranceReadOnly(this.workOrder);
    this.isQualityHeaderReadOnly = this.workOrderService.isHeaderReadOnly(this.workOrder);
  }
}
