import {Component, OnDestroy, OnInit} from '@angular/core';
import {Attachment} from '@lc-app-models';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '../../../../../services/core';
import {AssetService} from '../../services/asset.service';
import {UtilService} from '../../../../../services/util.service';
import {AssetApiService} from '../../services/asset-api.service';
import {ElementConstants} from '../../../../../constants';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-asset-attachments',
  templateUrl: './asset-attachments.component.html'
})
export class AssetAttachmentsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public attachments: Attachment[];
  public documentTypes: String[];
  public maxUploadSize: number = 0;
  public hasUploadPermission: boolean = false;

  constructor(private permissionService: PermissionService,
              private notificationService: NotificationService,
              public assetRecordApiService: AssetApiService,
              public assetService: AssetService,
              public utilService: UtilService) { }

  public ngOnInit() {
    if (this.assetService.selectedAsset) {
      this.attachments = this.assetService.selectedAsset.attachments;
    }

    this.assetRecordApiService.getMaxAttachmentSize().pipe(takeUntil(this.destroy$)).subscribe((maxUploadSize) => {
      this.maxUploadSize = maxUploadSize;
    });

    this.assetRecordApiService.getDocumentTypes().pipe(takeUntil(this.destroy$)).subscribe((documentTypes) => {
      this.documentTypes = documentTypes;
    });

    this.hasUploadPermission = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_EDIT_RPE);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAddAttachment(attachment: Attachment) {
    this.assetRecordApiService.saveAttachment(this.assetService.selectedAsset.id, attachment).pipe(takeUntil(this.destroy$)).subscribe((savedAttachment) => {
      this.attachments.push(savedAttachment);
    });
  }

  public onRemoveAttachment(fileId: string): void {
    this.assetRecordApiService.removeAttachment(this.assetService.selectedAsset.id, fileId).pipe(takeUntil(this.destroy$)).subscribe((result) => {
      return result;
    });
  }

  public onSaveAttachment(attachment: Attachment): void {
    this.assetRecordApiService.saveAttachment(this.assetService.selectedAsset.id, attachment).pipe(takeUntil(this.destroy$)).subscribe((result) => {
      if (result.fileRef.fileId) {
        for (let i = 0; i < this.attachments.length; i++){
          if (this.attachments[i].fileRef.fileId === attachment.fileRef.fileId){
            this.attachments[i] = result;
          }
        }
      }
      return result;
    });
  }
}
