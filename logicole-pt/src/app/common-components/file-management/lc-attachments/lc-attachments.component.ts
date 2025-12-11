import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {saveAs} from 'file-saver';
import {humanizeBytes, UploaderOptions, UploadFile, UploadInput, UploadOutput, UploadStatus} from 'ngx-uploader';
import {AuthenticationService, LoginService, NotificationService} from '@lc-services/*';
import {FileManagerService} from '../../../services/file-manager.service';
import {Attachment} from '../../../models/attachment.model';
import {FileRef} from '../../../models/file-ref.model';
import {AppConfigService} from '../../../services/app-config.service';
import {ApiConstants, ElementConstants} from '@lc-constants/*';
import {CurrentUserProfile} from '@lc-app-models';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../services/permission.service';
import {NgControl, NgForm} from '@angular/forms';
import {UtilService} from '../../../services/util.service';
import {StringArrayCaseInsensitiveSortPipe} from '../../../pipes/string-array-case-insensitive-sort.pipe';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';

// For Reference
/**************************************************
 * var UploadStatus = {
        Queue: 0,
        Uploading: 1,
        Done: 2,
        Cancelled: 3,
    };
 UploadStatus[UploadStatus.Queue] = 'Queue';
 UploadStatus[UploadStatus.Uploading] = 'Uploading';
 UploadStatus[UploadStatus.Done] = 'Done';
 UploadStatus[UploadStatus.Cancelled] = 'Cancelled';
 ************************************************/

/* For more detailed instructions see confluence
 https://cicd.jmlfdc.mil/confluence/pages/viewpage.action?pageId=60132525
*/
@Component({
  selector: 'lc-attachments',
  templateUrl: 'lc-attachments.component.html',
  styleUrls: ['lc-attachments.component.scss']
})
export class LcAttachmentsComponent implements OnInit, OnDestroy {
  @ViewChild('filesToUploadForm') public filesToUploadForm: NgForm;
  @ViewChild('uploadedFilesForm') public uploadedFilesForm: NgForm;
  @ViewChild('attachmentsDescriptionInput') public attachmentsDescriptionInput: NgControl;
  @ViewChild('attachmentsDescriptionEditInput') public attachmentsDescriptionEditInput: NgControl;

  @Input() public uniqueElementIndex: string = '';           // OPTIONAL If this is used in a loop then the id will need to be unique, giving an
  @Input() public maxUploads: number;                        // OPTIONAL
  @Input() public label: string;                             // OPTIONAL
  @Input() public isReadOnly: boolean = false;               // OPTIONAL Default is false
  @Input() public attachmentDescription: string;             // OPTIONAL If the user wants to give a pre-determined description for the attachments
  @Input() public requiredDescription: boolean = false;      // OPTIONAL Default is false
  @Input() public showDescriptionInput: boolean = true;      // OPTIONAL Default is true; Allow the user to enter a description with the files uploaded
  @Input() public section: string;                           // OPTIONAL The sections are to help break up the attachments if you have multiple sections of an object you want to upload attachments for
  @Input() public showAttachmentSectionCol: boolean = false; // OPTIONAL Default is false; Show the section of the attachment
  @Input() public filterBySection: boolean = false;          // OPTIONAL Default is false; Show only attachments with the section specified in the 'section'
  @Input() public attachments: Attachment[] = [];            // REQUIRED
  @Input() public maxFileSize: number;                       // REQUIRED
  @Input() public uploadApi: string;                         // REQUIRED This specifics the the api call in the BT
  @Input() public documentTypes: Array<string> = [];         // OPTIONAL
  @Input() public showDocumentTypeSelection: boolean = false; // OPTIONAL Default is false
  @Input() public documentTypeRequired: boolean = false;      // OPTIONAL Default is false
  @Input() public defaultDocumentType: string;                // OPTIONAL
  @Input() public allowedFileExtensions: string[];            // OPTIONAL A whitelist of file extensions that are allowed
  @Input() public isInnerObject: boolean;                     // OPTIONAL changes the header to grey
  @Input() public isHeaderHidden: boolean;                    // OPTIONAL hides the header to save room, only use if search and sort are not needed
  @Input() public enableCaseSensitiveSort: boolean = false;   // OPTIONAL Default is false; Enables case sensitive sorting

  @Output() public addAttachment = new EventEmitter<Attachment>();   // REQUIRED
  @Output() public saveAttachment = new EventEmitter<Attachment>();   // REQUIRED
  @Output() public removeAttachment = new EventEmitter<String>();   // REQUIRED

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isEditing: boolean = false;
  public attachmentToEdit: Attachment = null;
  public description: string;
  public dragOver: boolean;
  public fieldToSearch: string;
  public options: UploaderOptions;
  public formData: FormData;
  public forbiddenFileExtensions: string[] = [];
  public files: UploadFile[];
  public fileDocumentTypes = {};
  public filesUploading: boolean = false;
  public searchText: string;
  public defaultSortField = 'fileRef.uploadDateTime';
  public sortDirection = '';
  public sortFields = [
  {name: 'fileRef.uploadDateTime', label: 'Uploaded Date'},
  {name: 'fileRef.uploadedFileName', label: 'File Name'},
  {name: 'description', label: 'Description'},
  {name: 'fileRef.uploadedByName', label: 'Uploaded By'}
  ];
  public sortOrder: string = 'fileRef.uploadDateTime';
  public uploadInput: EventEmitter<UploadInput>;
  private humanizeBytes: Function;
  public currentUser: CurrentUserProfile;
  public userCanEdit: boolean = false;
  public headerDivClass: string;

  constructor(private arraySortPipePipe: ArraySortPipePipe,
              private authenticationService: AuthenticationService,
              public fileManagerService: FileManagerService,
              private loginService: LoginService,
              public notificationService: NotificationService,
              private permissionService: PermissionService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private utilService: UtilService) {
    this.options = { concurrency: 1 };
    this.files = []; // local uploading files array
    this.uploadInput = new EventEmitter<UploadInput>(); // input events, we use this to emit data to ngx-uploader
    this.humanizeBytes = humanizeBytes;
    this.fieldToSearch = '';
  }

  private determineHeaderDivClass(): void {
    if (this.isInnerObject) {
      this.headerDivClass = 'card-header lc-card-header pt-1 pb-1"';
    } else {
      this.headerDivClass = 'card-header bg-gradient-secondary lc-card-header text-white pt-1 pb-1"';
    }
  }

  /******These are the output events the uploadeder emits
   * **********************************************************/
  public onUploadOutput(output: UploadOutput): void {
    switch (output.type) {
      case 'allAddedToQueue':
        // If there's nowhere to enter a description/document type then upload the files automatically
        if (!this.showDescriptionInput && !this.showDocumentTypeSelection) {
          this.startUpload();
        }
        break;
      case 'addedToQueue':
        if (typeof output.file !== undefined) {
          if (this.maxUploads && (this.attachments.length + this.files.length) >= this.maxUploads){
            this.notificationService.warningMsg('Max file count met. Cannot add more than ' + this.maxUploads + ' attachments');
            break;
          }

          if (this.allowedFileExtensions) {
            let allowedExtension: boolean = false;
            for (let i = 0; i < this.allowedFileExtensions.length; i++) {
              if (output.file.name.indexOf(this.allowedFileExtensions[i]) !== -1) {
                allowedExtension = true;
                break;
              }
            }

            if (!allowedExtension) {
              this.notificationService.warningMsg('Not allowed file extension: ' + output.file.name);
              break;
            }
          }

          if (this.fileManagerService.verifyFile(output.file.name)) {
            this.notificationService.warningMsg('Forbidden file extension: ' + output.file.name);
            break;
          }

          if (output.file.size > this.maxFileSize) {
            this.notificationService.warningMsg('File ' + output.file.name + ' exceeds the max allowed size of '
              + this.fileManagerService.formatBytes(this.maxFileSize));
            break;
          }

          this.files.push(output.file);
        }
        break;
      case 'uploading':
        let allowedExtension: boolean = true;
        if (this.allowedFileExtensions) {
          allowedExtension = false;
          for (let i = 0; i < this.allowedFileExtensions.length; i++) {
            if (output.file.name.indexOf(this.allowedFileExtensions[i]) !== -1) {
              allowedExtension = true;
              break;
            }
          }
        }

        if (!allowedExtension || this.fileManagerService.verifyFile(output.file.name) || output.file.size > this.maxFileSize) {
          this.cancelUpload(output.file.id);
          this.removeFile(output.file.id);
        } else {
          if (typeof output.file !== undefined) {
            // update current data in files array for uploading file
            const index = this.files.findIndex((file) => typeof output.file !== undefined && file.id === output.file.id);
            if (index !== -1) {
              this.files[index] = output.file;
            }
          }
        }
        break;
      case 'cancelled':
        this.filesUploading = false;
        break;
      case 'removed':
        // remove file from array when removed
        this.files = this.files.filter((file: UploadFile) => file !== output.file);
        delete this.fileDocumentTypes[output.file.id];
        break;
      case 'removedAll':
        // clear the files when all are removed
        this.files = [];
        this.fileDocumentTypes = {};
        break;
      case 'dragOver':
        this.dragOver = true;
        break;
      case 'dragOut':
      case 'drop':
        this.dragOver = false;
        break;
      case 'done':
        if (output.file.responseStatus === 200) {
          // Create the attachment to send back to the object to be saved with the data.
          const attachment = new Attachment();
          if (this.description) {
            attachment.description = this.description;
            this.description = this.attachmentDescription;
          }
          attachment.fileRef = new FileRef();
          if (this.section) {
            attachment.section = this.section;
          }
          if (this.fileDocumentTypes[output.file.id]) {
            attachment.category = this.fileDocumentTypes[output.file.id];
          }
          attachment.fileRef.fileId = output.file.response.id;
          attachment.fileRef.uploadDateTime = output.file.response.uploadDateTime;
          attachment.fileRef.uploadedFileName = output.file.response.uploadedFileName;
          attachment.fileRef.uploadedBy = output.file.response.uploadedBy;
          attachment.fileRef.uploadedByName = this.currentUser.profile.lastName + ', ' + this.currentUser.profile.firstName;
          attachment.fileRef.fileSize = output.file.response.fileSize;
          // This removes the file from the list of files
          this.removeFile(output.file.id);
          // This send the attachment back to the component so if can be added to the object
          this.addAttachment.emit(attachment);
        } else {
          this.notificationService.errorMsg('There was an error uploading the file. Please contact your system administrator.');
          this.writeErrorOnFile(output.file.id, 'Error Uploading');
        }
        const notDoneFiles = this.files.filter((file: UploadFile) => file.progress.status !== UploadStatus.Done);
        if (notDoneFiles.length === 0) {
          this.filesUploading = false;
        }
        break;
    }
  }

  /***************** Actions the user submits
   ****************************************************/
  public startUpload(): void {
    if (this.attachmentsDescriptionInput && this.attachmentsDescriptionInput.invalid) {
      this.notificationService.errorMsg('Description is required before uploading');
      return;
    }
    if (this.filesToUploadForm.invalid) {
      this.notificationService.warningMsg(this.utilService.getFormValidationError(this.filesToUploadForm));
      return;
    }
    this.filesUploading = true;
    const token = this.authenticationService.getToken();  // <----  get token
    const event: UploadInput = {
      type: 'uploadAll',
      url: AppConfigService.settings.baseApiUrl + this.uploadApi,
      method: 'POST',
      headers: {  // set headers
        'Authorization': `Bearer ${token}`,
        'ClientId': ApiConstants.LC_CLIENT_ID,
        'Access-Control-Allow-Origin': '*'
      },
      includeWebKitFormBoundary: true // <----  set WebKitFormBoundary
    };

    this.uploadInput.emit(event);
  }

  public cancelUpload(id: string): void {
    this.uploadInput.emit({type: 'cancel', id: id});
  }

  public cancelAllUploads(): void {
    this.uploadInput.emit({type: 'cancelAll'});
  }

  public removeFile(id: string): void {
    this.uploadInput.emit({ type: 'remove', id: id });
  }

  public removeAllFiles(): void {
    this.uploadInput.emit({type: 'removeAll'});
  }

  // Reading File Status
  public getFileStatus(statusIndex) {
    return UploadStatus[statusIndex];
  }

  public isFileDone(statusIndex) {
    return statusIndex === UploadStatus.Done;
  }

  public isFileQueued(statusIndex) {
    return statusIndex === UploadStatus.Queue;
  }

  public isFileUploadCancelled(statusIndex) {
    return statusIndex === UploadStatus.Cancelled;
  }

  public isFileUploading(statusIndex) {
    return statusIndex === UploadStatus.Uploading;
  }

  /********Helper Methods for managing the attachments
   * ************************************************************/
  public writeErrorOnFile(fileId, response) {
    const file = this.files.filter((file: UploadFile) => file.id === fileId);
    if (file.length === 1) {
      file[0].response = response;
    }
  }

  // Managing the Attachments
  public canEdit(): void {
    this.userCanEdit = this.permissionService.checkElements(ElementConstants.ATTACHMENTS_MANAGE_ALL);
  }

  public cancelEditDescription() {
    this.attachmentToEdit = null;
    this.isEditing = false;
  }

  public editDescription(attachment: Attachment): void {
    if (this.attachmentToEdit === null) {
      this.isEditing = true;
      this.attachmentToEdit = this.utilService.deepCopy(attachment);
    } else {
      this.notificationService.warningMsg('Please confirm description before editing another');
    }
  }

  public openFile(attachment: Attachment): void {
    this.fileManagerService.download(attachment.fileRef.fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        console.log(response);
        const file = new Blob([response], {type: 'text/plain;charset=utf-8'});
        saveAs(file, attachment.fileRef.uploadedFileName);
      }, error => {
        this.notificationService.errorMsg('Error retrieving the file. Please contact your system administrator.');
      });
  }

  public removeAttachmentFromList(attachment: Attachment): void {
    attachment.isMarkedForDelete = true;
    this.isEditing = true;
  }

  public confirmRemoveAttachmentFromList(attachment: Attachment): void {
    for (let i = 0; i < this.attachments.length; i++) {
      if (this.attachments[i].fileRef.fileId === attachment.fileRef.fileId) {
        this.attachments.splice(i, 1);
        this.removeAttachment.emit(attachment.fileRef.fileId);
        break;
      }
    }
    this.isEditing = false;
  }

  public cancelRemoveAttachmentFromList(attachment: Attachment): void {
    attachment.isMarkedForDelete = false;
    this.isEditing = false;
  }

  public updateAttachmentDescription(attachment: Attachment): void {
    for (let i = 0; i < this.attachments.length; i++) {
      if (this.attachments[i].fileRef.fileId === attachment.fileRef.fileId) {
        if (this.attachmentsDescriptionEditInput && this.attachmentsDescriptionEditInput.invalid) {
          this.notificationService.errorMsg('Description is required');
          return;
        }
        this.attachments[i].description = attachment.description;
        this.saveAttachment.emit(this.attachmentToEdit);
        this.attachmentToEdit = null;
        break;
      }
    }
    this.isEditing = false;
  }

  public ngOnInit() {
    this.currentUser = this.loginService.getCurrentUser();
    this.determineHeaderDivClass();
    this.canEdit();
    // Don't let the user sort by section if it's not shown
    if (this.showDocumentTypeSelection) {
      this.sortFields.push({name: 'category', label: 'Document Type'});
    }

    if (this.attachmentDescription) {
      this.description = this.attachmentDescription;
    }

    this.setMaxFileSize();

    // This was moved to the service on creation because if the readonly status changes this call wasn't made.
    // if (!this.isReadOnly) {
    //   const forbiddenFileExtensions = this.fileManagerService.getForbiddenFileExtensions();
    //   forbiddenFileExtensions.subscribe(result => {
    //     this.forbiddenFileExtensions = result;
    //   });
    // }
  }

  public trackByFileId(index: number, file: UploadFile): string {
    return file.id;
  }

  public trackByAttachmentId(index: number, attachment: Attachment): string {
    return attachment.fileRef.id;
  }

  public setMaxFileSize(): void {
    if (this.maxFileSize == null) {
      this.fileManagerService.getMaxPostSize()
        .pipe(takeUntil(this.destroy$))
        .subscribe(response => {
        this.maxFileSize = response;
      });
    }
  }

  public updateSort(sort: string): void {
    this.sortOrder = sort;

    if (this.enableCaseSensitiveSort) {
      this.attachments = this.arraySortPipePipe.transform(this.attachments, sort);
    } else {
      this.attachments = this.stringArrayCaseInsensitiveSortPipe.transform(this.attachments, sort);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
