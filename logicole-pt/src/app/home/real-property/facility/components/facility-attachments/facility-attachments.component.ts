import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {FacilityService} from '../../../services/facility.service';
import {NotificationService} from '@lc-services/*';
import {Attachment} from '@lc-app-models';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Facility} from '../../../models/facility.model';
import {UtilService} from '../../../../../services/util.service';


@Component({
  selector: 'lc-facility-attachments',
  templateUrl: './facility-attachments.component.html',
  styles: []
})
export class FacilityAttachmentsComponent implements OnInit , OnDestroy, OnChanges {

  @Input() public facility: Facility;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public attachments: Attachment[];
  public maxUploadSize: number;
  public hasFacilityUploadPermission: boolean;
  public documentTypes: string[] = [];

  constructor(public facilityService: FacilityService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.facility) {
      this.attachments = this.facility.attachments;
    }
    this.facilityService.getMaxFacilityAttachmentSize()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      this.maxUploadSize = result;
    });
    this.facilityService.getDocumentTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      this.documentTypes = result;
    });
    this.hasFacilityUploadPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_UPLOAD_ATTACHMENTS);
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.facility && !changes.facility.firstChange) {
      if (!this.utilService.compareObjectsById(changes.facility.currentValue, changes.facility.previousValue)) {
        this.attachments = this.facility.attachments;
      }
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAddAttachment(attachment){
    this.facilityService.saveAttachment(attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      this.attachments.push(result);
    });
  }

  public onSaveAttachment(attachment: Attachment): void {
    this.facilityService.saveAttachment(attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      if (result.fileRef.fileId) {
        for (let i = 0; i < this.attachments.length; i++){
          if (this.attachments[i].fileRef.fileId === attachment.fileRef.fileId){
            this.attachments[i] = result;
          }
        }
      }else{
        this.notificationService.errorMsg('There was an issue saving the Attachment');
      }
      return result;
    });
  }

  public onRemoveAttachment(fileId: string): void {
    this.facilityService.removeAttachment(fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      if (!result) {
        this.notificationService.errorMsg('There was an issue deleting the Attachment');
      }
      return result;
    });
  }
}
