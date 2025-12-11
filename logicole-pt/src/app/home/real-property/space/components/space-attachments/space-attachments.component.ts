import {Component, OnDestroy, OnInit} from '@angular/core';
import {Attachment} from '@lc-app-models';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {NotificationService} from '@lc-services/*';
import {SpaceService} from '../../../services/space.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-space-attachments',
  templateUrl: './space-attachments.component.html',
  styles: []
})
export class SpaceAttachmentsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public attachments: Attachment[];
  public maxUploadSize: number;
  public hasSpaceUploadPermission: boolean;
  public documentTypes: string[] = [];

  constructor(public spaceService: SpaceService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.refreshAttachments();

    this.spaceService.getMaxRoomAttachmentSize().subscribe((result) => {
      this.maxUploadSize = result;
    });

    this.spaceService.getDocumentTypes().pipe(takeUntil(this.destroy$)).subscribe((result) => {
      this.documentTypes = result;
    });

    this.hasSpaceUploadPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_UPLOAD_ATTACHMENTS);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAddAttachment(attachment) {
    this.spaceService.saveAttachment(attachment).subscribe((result) => {
      this.attachments.push(result);
    });
  }

  public onSaveAttachment(attachment) {
    this.spaceService.saveAttachment(attachment).subscribe((result) => {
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
    this.spaceService.removeAttachment(fileId).subscribe((result) => {
      if (result) {
        this.notificationService.successMsg('Attachment was successfully deleted');
      } else {
        this.notificationService.errorMsg('There was an issue deleting the Attachment');
      }
      return result;
    });
  }

  public refreshAttachments() {
    if (this.spaceService.selectedRoom) {
      this.attachments = this.spaceService.selectedRoom.attachments;
    }
  }

}
