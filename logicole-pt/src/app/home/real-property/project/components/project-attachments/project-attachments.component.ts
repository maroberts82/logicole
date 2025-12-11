import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {Project} from '../../models/project.model';
import {ElementConstants, RouteConstants} from '../../../../../constants';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '../../../../../services/core';
import {ProjectService} from '../../../services/project.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-project-attachments',
  templateUrl: './project-attachments.component.html'
})
export class ProjectAttachmentsComponent implements OnInit, OnDestroy {
  @Input() public project: Project;
  @Input() public isEditable: boolean;

  public hasPermission: boolean;
  public maxUploadSize: number;
  public documentTypes: string[] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public projectService: ProjectService,
              private permissionService: PermissionService,
              public utilService: UtilService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) { }

  public ngOnInit() {
    this.projectService.getDocumentTypes().pipe(takeUntil(this.destroy$)).subscribe((result) => {
      this.documentTypes = result;
    });
    if (this.utilService.isNullOrEmpty(this.project.id)) {
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_PROJECT_MANAGEMENT);
    } else {
      this.projectService.getMaxProjectAttachmentSize()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.maxUploadSize = result;
          this.hasPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_ATTACHMENTS_UPDATE);
        });
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAddAttachment(attachment) {
  this.projectService.saveProjectAttachment(this.project.id, attachment)
    .pipe(takeUntil(this.destroy$))
    .subscribe(result => {
      this.project.attachments.push(result);
    });
  }

  public onSaveAttachment(attachment) {
    this.projectService.saveProjectAttachment(this.project.id, attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result.fileRef.fileId) {
          for (let i = 0; i < this.project.attachments.length; i++) {
            if (this.project.attachments[i].fileRef.fileId === attachment.fileRef.fileId) {
              this.project.attachments[i] = result;
            }
          }
          this.notificationService.successMsg('Attachment was successfully saved');
        } else {
          this.notificationService.errorMsg('There was an issue saving the Attachment');
        }
      });
  }

  public onRemoveAttachment(fileId) {
    this.projectService.removeProjectAttachment(fileId, this.project.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.notificationService.successMsg('Attachment was successfully deleted');
        } else {
          this.notificationService.errorMsg('There was an issue deleting the Attachment');
        }
      });
  }
}
