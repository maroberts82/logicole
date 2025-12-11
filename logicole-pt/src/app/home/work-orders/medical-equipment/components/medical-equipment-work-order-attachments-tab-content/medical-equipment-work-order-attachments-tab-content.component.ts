import {Component, OnInit} from '@angular/core';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {Attachment} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {MedicalEquipmentWorkOrderService} from '../../services/medical-equipment-work-order.service';
import {NotificationService} from '@lc-services/*';
import {BaseWorkOrderComponent} from '../../../core-work-orders/components/base-work-order/base-work-order.component';
import {WorkOrder} from '../../../models/work-order.model';

@Component({
  selector: 'lc-medical-equipment-work-order-attachments-tab-content',
  templateUrl: './medical-equipment-work-order-attachments-tab-content.component.html'
})
export class MedicalEquipmentWorkOrderAttachmentsTabContentComponent extends BaseWorkOrderComponent<WorkOrder> implements OnInit {
  public hasAttachmentsAddPermission: boolean = false;
  public maxFileSize: number;

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionService,
              private workOrderService: MedicalEquipmentWorkOrderService) {
    super();
  }

  public ngOnInit(): void {
    this.workOrderService.checkIfAllowedToEditWorkOrder(this.workOrder.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        this.hasAttachmentsAddPermission = this.permissionService.checkElements(ElementConstants.MEDICAL_EQUIPMENT_WORK_ORDERS_ATTACHMENTS_ADD) && response;
      });

    // TODO optimize loading?
    this.workOrderService.getMaxPostSize().pipe(
      takeUntil(this.destroy$)
    ).subscribe(value => this.maxFileSize = value);
  }

  public saveAttachment(attachment: Attachment): void {
    this.workOrderService.saveAttachment(this.workOrder.id, attachment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      const attachmentIndex = this.workOrder.attachments.findIndex(a => a.fileRef.fileId === attachment.fileRef.fileId);
      this.workOrder.attachments[attachmentIndex] = response;
      this.notificationService.successMsg('Attachment saved successfully');
    });
  }

  public addAttachment(attachment: Attachment): void {
    this.workOrderService.saveAttachment(this.workOrder.id, attachment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      this.workOrder.attachments.push(response);
      this.notificationService.successMsg('Attachment saved successfully');
    });
  }

  public removeAttachment(attachmentId: string): void {
    this.workOrderService.removeAttachment(this.workOrder.id, attachmentId).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      this.workOrder.attachments = response;
      this.notificationService.successMsg('Attachment removed successfully');
    });
  }

}
