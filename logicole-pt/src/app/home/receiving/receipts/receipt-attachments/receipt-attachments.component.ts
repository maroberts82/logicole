import {Component, OnInit, OnDestroy, Input} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {Attachment} from '@lc-app-models';
import {ReceiptDetail} from '../../models/receipt-detail.model';
import {ReceiptDetailService} from '../services/receipt-detail-service';
import {ReceiptDetailApiService} from '../services/receipt-detail-api.service';

@Component({
  selector: 'lc-receipt-attachments',
  templateUrl: './receipt-attachments.component.html'
})
export class ReceiptAttachmentsComponent implements OnInit, OnDestroy {
  @Input() public receiptDetail: ReceiptDetail;
  @Input() public isEditable: boolean;
  public hasPermission: boolean;
  public maxUploadSize: number;
  public documentTypes: string[] = [];
  public attachments: Attachment[];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private notificationService: NotificationService,
              public receiptDetailApiService: ReceiptDetailApiService,
              public receiptDetailService: ReceiptDetailService) { }

  public ngOnInit() {
    this.refreshAttachments();
    if (this.receiptDetailService.selectedReceiptDetail !== null && this.receiptDetailService.selectedReceiptDetail.id !== null) {
      this.attachments = this.receiptDetailService.selectedReceiptDetail.attachments;
    }

  this.receiptDetailApiService.getMaxAttachmentSize()
    .pipe(takeUntil(this.destroy$))
    .subscribe((maxUploadSize) => {
      this.maxUploadSize = maxUploadSize;
    });

}

  public refreshAttachments() {
    if (this.receiptDetailService.selectedReceiptDetail !== null && this.receiptDetailService.selectedReceiptDetail.id !== null) {
      this.attachments = this.receiptDetailService.selectedReceiptDetail.attachments;
    }
  }


  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public onAddAttachment(attachment) {
    this.createReceiptDetail(attachment);
  }

  public onSaveAttachment(attachment) {
    this.receiptDetailService.saveAttachment(this.receiptDetailService.selectedReceiptDetail.id, attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result.fileRef.fileId) {
          for (let i = 0; i < this.receiptDetailService.selectedReceiptDetail.attachments.length; i++) {
            if (this.receiptDetailService.selectedReceiptDetail.attachments[i].fileRef.fileId === attachment.fileRef.fileId) {
              this.receiptDetailService.selectedReceiptDetail.attachments[i] = result;
            }
          }
          this.notificationService.successMsg('Attachment was successfully saved');
        } else {
          this.notificationService.errorMsg('There was an issue saving the Attachment');
        }
      });
  }

  public createReceiptDetail(attachment) {
    this.receiptDetailService.getReceiptDetailByDueInId(this.receiptDetailService.selectedReceiptDetail.dueinRef?.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.receiptDetailService.selectedReceiptDetail = result;
          this.saveAttachment(attachment);
        } else {
          this.initializeNewReceiptDetail();
          this.receiptDetailService.createReceiptDetail(this.receiptDetailService.selectedReceiptDetail)
            .subscribe(receiptDetail => {
              this.receiptDetailService.selectedReceiptDetail = receiptDetail;
              this.saveAttachment(attachment);
            });
        }
      });
  }

  public saveAttachment(attachment: Attachment) {
    this.receiptDetailService.saveAttachment(this.receiptDetailService.selectedReceiptDetail.id, attachment)
      .subscribe((result) => {
      this.receiptDetailService.selectedReceiptDetail.attachments.push(result);
      this.attachments = this.receiptDetailService.selectedReceiptDetail.attachments;
      this.notificationService.successMsg('Attachment saved successfully');
    });
  }

  public onRemoveAttachment(fileId: string): void {
    this.receiptDetailService.removeAttachment(fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        if (!result) {
          this.notificationService.errorMsg('There was an issue deleting the Attachment');
        }
        this.notificationService.successMsg('Attachment was successfully deleted');
        return result;
      });
  }

  private initializeNewReceiptDetail(){
    this.receiptDetailService.selectedReceiptDetail = new ReceiptDetail();
    this.receiptDetailService.addReferenceDataToReceiptDetail();
  }

}
