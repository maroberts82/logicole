import {Component, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-service',
  templateUrl: './medical-equipment-work-order-service.component.html'
})
export class MedicalEquipmentWorkOrderServiceComponent extends BaseWorkOrderComponent<WorkOrder> {
  @ViewChild(NgForm)
  public serviceForm: NgForm;
  private isSaveProcessing: boolean = false;
  private originalWorkOrder: WorkOrder;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService,
              public workOrderService: MedicalEquipmentWorkOrderService) {
    super();
  }

  private finalizeSave(): void {
    this.isSaveProcessing = false;
    this.isInEdit = false;
    this.edit.emit(false);
  }

  public onServiceEditClicked(): void {
    this.originalWorkOrder = this.utilService.deepCopy(this.workOrder);
    this.isInEdit = true;
    this.edit.emit(true);
  }

  public onSaveServiceClicked(): void {
    if (this.serviceForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.serviceForm));
      return;
    }
    this.isSaveProcessing = true;
    this.workOrderService.saveServiceInformation(this.workOrder).pipe(
      tap(workOrder => this.workOrder = workOrder),
      takeUntil(this.destroy$),
      finalize(() => this.finalizeSave())
    ).subscribe(() => {
      this.notificationService.successMsg('Work Order saved successfully');
    });
  }

  public onCancelEditServiceClicked(): void {
    this.workOrder = this.originalWorkOrder;
    this.isInEdit = false;
    this.edit.emit(false);
  }
}
