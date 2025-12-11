import {Component, ViewChild} from '@angular/core';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {WorkOrder} from '../../../models/work-order.model';
import {Observable} from 'rxjs';
import {TechnicianRef} from '@lc-maintenance-technician-models';
import {MedicalEquipmentWorkOrderApiService} from '../../services/medical-equipment-work-order-api.service';

@Component({
  selector: 'lc-medical-equipment-work-order-personnel',
  templateUrl: './medical-equipment-work-order-personnel.component.html'
})
export class MedicalEquipmentWorkOrderPersonnelComponent extends BaseWorkOrderComponent<WorkOrder> {
  @ViewChild(NgForm)
  public personnelForm: NgForm;
  private isSaveProcessing: boolean = false;
  private originalWorkOrder: WorkOrder;
  public availableTechnicians$: Observable<TechnicianRef[]>;
  public isAvailableTechniciansLoading: boolean = false;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService,
              public workOrderService: MedicalEquipmentWorkOrderService,
              private workOrderApiService: MedicalEquipmentWorkOrderApiService) {
    super();
  }

  public onEditPersonnelClicked(): void {
    this.originalWorkOrder = this.utilService.deepCopy(this.workOrder);
    if (!this.originalWorkOrder.medicalEquipmentWrapper.technicianRef) {
      this.originalWorkOrder.medicalEquipmentWrapper.technicianRef = new TechnicianRef();
    }
    this.isInEdit = true;
    this.loadAvailableTechnicians(this.originalWorkOrder.managedByOrganizationRef.id);
    this.edit.emit(true);
  }

  private loadAvailableTechnicians(id: string): void {
    this.isAvailableTechniciansLoading = true;
    this.availableTechnicians$ =
      this.workOrderApiService.getAvailableTechniciansByOrganizationId(id).pipe(
        finalize(() => this.isAvailableTechniciansLoading = false));
  }

  public onSavePersonnelClicked(): void {
    if (this.personnelForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.personnelForm));
      return;
    }
    this.isSaveProcessing = true;
    this.workOrderService.savePersonnel(this.workOrder).pipe(
      tap(workOrder => this.workOrder = workOrder),
      takeUntil(this.destroy$)
    ).subscribe(() => {
      this.finalizeSave();
      this.notificationService.successMsg('Work Order saved successfully');
      this.refresh.emit();
    });
  }

  public onCancelEditPersonnelClicked(): void {
    this.workOrder = this.originalWorkOrder;
    this.isInEdit = false;
    this.edit.emit(false);
  }

  private finalizeSave(): void {
    this.isSaveProcessing = false;
    this.isInEdit = false;
    this.edit.emit(false);
  }
}
