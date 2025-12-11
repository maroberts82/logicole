import {Component, OnInit} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {Attachment} from '@lc-app-models';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-procedure-attachments',
  templateUrl: './procedure-attachments.component.html'
})
export class ProcedureAttachmentsComponent extends BaseMaintenanceProcedureComponent implements OnInit {
  public maxFileSize: number;

  constructor(private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) {
    super();
  }

  public ngOnInit(): void {
    this.loadPermissions();
    this.loadMaxFileSize();
  }

  private loadMaxFileSize(): void {
    if (!this.isReadOnly) {
      this.maintenanceProcedureApiService.getMaxUploadSize()
        .pipe(takeUntil(this.destroy$))
        .subscribe(maxFileSize => this.maxFileSize = maxFileSize);
    }
  }

  private loadPermissions(): void {
    this.isReadOnly = !this.maintenanceProcedure.isDraft
      || !this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_ATTACHMENTS_EDIT);
  }

  public onAdd(attachment: Attachment): void {
    this.maintenanceProcedureApiService.addAttachment(this.maintenanceProcedure.id, attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe(attachments => this.displayOnSuccess(attachments, 'Attachment added successfully'));
  }

  private displayOnSuccess(attachments: Attachment[], message: string): void {
    this.maintenanceProcedure.attachments = attachments;
    this.notificationService.successMsg(message);
  }

  public onSave(attachment: Attachment): void {
    this.maintenanceProcedureApiService.saveAttachment(this.maintenanceProcedure.id, attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe(attachments => this.displayOnSuccess(attachments, 'Attachment saved successfully'));
  }

  public onRemove(fileId: string): void {
    this.maintenanceProcedureApiService.removeAttachment(this.maintenanceProcedure.id, fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(attachments => this.displayOnSuccess(attachments, 'Attachment removed successfully'));
  }
}
