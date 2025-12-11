import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-general',
  templateUrl: './medical-equipment-work-order-general.component.html'
})
export class MedicalEquipmentWorkOrderGeneralComponent extends BaseWorkOrderComponent<WorkOrder> implements OnInit {
  @ViewChild(NgForm)
  public generalForm: NgForm;
  public currentDate: Date;
  private originalWorkOrder: WorkOrder;
  private isSaveProcessing: boolean = false;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService,
              public workOrderService: MedicalEquipmentWorkOrderService) {
    super();
  }

  public ngOnInit() {
    this.currentDate = new Date();
  }

  public onEditGeneralClicked(): void {
    this.originalWorkOrder = this.utilService.deepCopy(this.workOrder);
    this.isInEdit = true;
    this.edit.emit(true);
  }

  public onSaveGeneralClicked(): void {
    if (this.generalForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.generalForm));
      return;
    }
    this.isSaveProcessing = true;
    this.workOrderService.saveGeneralInformation(this.workOrder).pipe(
      tap(workOrder => this.workOrder = workOrder),
      takeUntil(this.destroy$),
      finalize(() => this.finalizeSave())
    ).subscribe(() => {
      this.notificationService.successMsg('Work Order saved successfully');
    });
  }

  public onCancelEditGeneralClicked(): void {
    this.workOrder = this.originalWorkOrder;
    this.isInEdit = false;
    this.edit.emit(false);
  }

  private finalizeSave(): void {
    this.isInEdit = false;
    this.isSaveProcessing = false;
    this.edit.emit(false);
  }
}
