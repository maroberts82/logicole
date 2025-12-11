import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {Attachment} from '@lc-app-models';
import {NotificationService} from '@lc-services/*';
import {InventoryService} from '../../services/inventory.service';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-inv-rec-details-attachments',
  templateUrl: './inv-rec-details-attachments.component.html',
  styles: [
  ]
})
export class InvRecDetailsAttachmentsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public attachments: Attachment[];
  public maxUploadSize: number;
  public hasSectionUploadPermission: boolean;

  constructor(private notificationService: NotificationService,
              public inventoryService: InventoryService) {
  }

  public ngOnInit(): void {
    this.refreshAttachments();

    this.inventoryService.getMaxUploadSize().subscribe((result) => {
      this.maxUploadSize = result;
    });

    this.hasSectionUploadPermission = true;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public refreshAttachments() {
    if (this.inventoryService.selectedInventoryRecord) {
      this.attachments = this.inventoryService.selectedInventoryRecord.attachments;
    }
  }

  public onAddAttachment(attachment) {
    this.inventoryService.saveAttachment(attachment).subscribe((result) => {
      this.attachments.push(result);
    });
  }

  public onSaveAttachment(attachment) {
    this.inventoryService.saveAttachment(attachment).subscribe((result) => {
      if (result.fileRef.fileId) {
        for (let i = 0; i < this.attachments.length; i++) {
          if (this.attachments[i].fileRef.fileId === attachment.fileRef.fileId) {
            this.attachments[i] = result;
          }
        }
        this.notificationService.successMsg('Attachment was successfully saved');
      } else {
        this.notificationService.errorMsg('There was an issue saving the Attachment');
      }
      return result;
    });
  }

  public onRemoveAttachment(fileId) {
    this.inventoryService.removeAttachment(fileId).subscribe((result) => {
      if (result) {
        this.notificationService.successMsg('Attachment was successfully deleted');
      } else {
        this.notificationService.errorMsg('There was an issue deleting the Attachment');
      }
      return result;
    });
  }
}
