import {Component, OnDestroy, OnInit} from '@angular/core';
import {Attachment} from '@lc-app-models';
import {SectionService} from '../../../services/section.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-section-attachments',
  templateUrl: './section-attachments.component.html'
})
export class SectionAttachmentsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public attachments: Attachment[];
  public maxUploadSize: number;
  public hasSectionUploadPermission: boolean;
  public documentTypes: string[] = [];

  constructor(public sectionService: SectionService,
              private notificationService: NotificationService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {

    this.refreshAttachments();

    this.sectionService.getMaxUploadSize().subscribe((result) => {
      this.maxUploadSize = result;
    });
    this.sectionService.getDocumentTypes().pipe(takeUntil(this.destroy$)).subscribe((result) => {
      this.documentTypes = result;
    });

    this.hasSectionUploadPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_UPLOAD_ATTACHMENTS);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public refreshAttachments() {
    if (this.sectionService.selectedSection) {
      this.attachments = this.sectionService.selectedSection.attachments;
    }
  }

  public onAddAttachment(attachment) {
    this.sectionService.saveAttachment(attachment).subscribe((result) => {
      this.attachments.push(result);
    });
  }

  public onSaveAttachment(attachment) {
    this.sectionService.saveAttachment(attachment).subscribe((result) => {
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
    this.sectionService.removeAttachment(fileId).subscribe((result) => {
      if (result) {
        this.notificationService.successMsg('Attachment was successfully deleted');
      } else {
        this.notificationService.errorMsg('There was an issue deleting the Attachment');
      }
      return result;
    });
  }

}
