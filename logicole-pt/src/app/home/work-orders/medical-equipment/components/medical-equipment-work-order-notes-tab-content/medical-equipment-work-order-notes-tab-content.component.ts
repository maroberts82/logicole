import {Component, OnInit} from '@angular/core';
import {Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-notes-tab-content',
  templateUrl: './medical-equipment-work-order-notes-tab-content.component.html'
})
export class MedicalEquipmentWorkOrderNotesTabContentComponent extends BaseWorkOrderComponent<WorkOrder> implements OnInit {
  public hasNotesAddPermission: boolean = false;

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionService,
              private workOrderService: MedicalEquipmentWorkOrderService) {
    super();
  }

  public ngOnInit(): void {
    this.workOrderService.checkIfAllowedToEditWorkOrder(this.workOrder.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        this.hasNotesAddPermission = this.permissionService.checkElements(ElementConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_NOTES_ADD) && response;
      });
  }

  public onAddNote(note: Note): void {
    this.workOrderService.addNote(this.workOrder.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.workOrder.notes = response.notes;
      this.notificationService.successMsg('Note added successfully');
    });
  }

  public onSaveNote(note: Note): void {
    this.workOrderService.saveNote(this.workOrder.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.workOrder.notes = response.notes;
      this.notificationService.successMsg('Note saved successfully');
    });
  }

  public onRemoveNote(note: Note): void {
    this.workOrderService.removeNote(this.workOrder.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.workOrder.notes = response.notes;
      this.notificationService.successMsg('Note removed successfully');
    });
  }

}
