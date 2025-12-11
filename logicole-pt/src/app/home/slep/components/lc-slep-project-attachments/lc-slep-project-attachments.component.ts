import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {Attachment} from '@lc-app-models';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../services/permission.service';
import {ProjectManagementApiService} from '../../project-management/services/project-management-api.service';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {SlepProject} from '../../models/slep-project';

@Component({
  selector: 'lc-slep-project-attachments',
  templateUrl: './lc-slep-project-attachments.component.html'
})
export class LcSlepProjectAttachmentsComponent implements OnInit , OnDestroy {
  @Input() public slepProject: SlepProject;
  @Input() public editable: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public attachments: Attachment[];
  public maxUploadSize: number;
  public documentTypes: string[] = [];
  public hasUploadPermission: boolean;

  constructor(private permissionService: PermissionService,
              public projectManagementApiService: ProjectManagementApiService,
              private notificationService: NotificationService) { }

  public ngOnInit() {
    if (this.slepProject && this.slepProject.attachments) {
      this.attachments = this.slepProject.attachments;
    } else {
      this.attachments = [];
    }
    if (this.editable) {
      this.projectManagementApiService.getMaxUploadSize()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.maxUploadSize = result;
        });
      this.projectManagementApiService.getProjectDocumentTypes()
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.documentTypes = result;
        });

      this.hasUploadPermission = this.permissionService.checkElements(ElementConstants.SLEP_PROJECT_MANAGE);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onAddAttachment(attachment){
    this.projectManagementApiService.saveProjectAttachment(this.slepProject.id, attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.attachments.push(result);
      });
  }

  public onSaveAttachment(attachment: Attachment): void {
    this.projectManagementApiService.saveProjectAttachment(this.slepProject.id, attachment)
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
    this.projectManagementApiService.removeProjectAttachment(this.slepProject.id, fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        if (!result) {
          this.notificationService.errorMsg('There was an issue deleting the Attachment');
        }
        return result;
      });
  }

}
