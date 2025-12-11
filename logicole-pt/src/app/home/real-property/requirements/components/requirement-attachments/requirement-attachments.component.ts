import {Component, OnInit, OnDestroy, Input} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {RequirementsService} from '../../../services/requirements.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {Requirement} from '../../models/requirement.model';

@Component({
  selector: 'lc-requirement-attachments',
  templateUrl: './requirement-attachments.component.html'
})
export class RequirementAttachmentsComponent implements OnInit, OnDestroy {
  @Input() public requirement: Requirement;
  @Input() public isEditable: boolean;
  public hasPermission: boolean;
  public maxUploadSize: number;
  public documentTypes: string[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requirementsService: RequirementsService,
              private permissionService: PermissionService,
              public utilService: UtilService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) { }

  public onAddAttachment(attachment) {
    this.requirementsService.saveRequirementAttachment(this.requirement, attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.requirement.attachments.push(result);
    });
  }

  public onSaveAttachment(attachment) {
    this.requirementsService.saveRequirementAttachment(this.requirement, attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        console.log('requirement attachment');
        console.log(result);
      if (result.fileRef.fileId) {
        for (let i = 0; i < this.requirement.attachments.length; i++) {
          if (this.requirement.attachments[i].fileRef.fileId === attachment.fileRef.fileId) {
            this.requirement.attachments[i] = result;
          }
        }
        this.notificationService.successMsg('Attachment was successfully saved');
      } else {
        this.notificationService.errorMsg('There was an issue saving the Attachment');
      }
    });
  }

  public onRemoveAttachment(fileId) {
    this.requirementsService.removeRequirementAttachment(this.requirement, fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
      if (result) {
        this.notificationService.successMsg('Attachment was successfully deleted');
      } else {
        this.notificationService.errorMsg('There was an issue deleting the Attachment');
      }
    });
  }

  public ngOnInit() {
    if (this.utilService.isNullOrEmpty(this.requirement.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_REQUIREMENTS_MANAGEMENT);
    } else {
      this.requirementsService.getMaxRequirementAttachmentSize()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.maxUploadSize = result;
          this.hasPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_ATTACHMENTS_UPDATE);
        });
    }
    this.requirementsService.getDocumentTypes().pipe(takeUntil(this.destroy$)).subscribe((result) => {
      this.documentTypes = result;
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
