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
import {UtilService} from '../../../services/util.service';
import {NgForm} from '@angular/forms';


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
  selector: 'lc-single-attachment',
  templateUrl: 'lc-single-attachment.component.html',
  styleUrls: ['lc-single-attachment.component.scss']
})
export class LcSingleAttachmentComponent implements OnInit, OnDestroy {
  @ViewChild('fileToUploadForm') public fileToUploadForm: NgForm;

  @Input() public uniqueElementIndex: string = '';           // OPTIONAL If this is used in a loop then the id will need to be unique
  @Input() public label: string;                             // OPTIONAL
  @Input() public isReadOnly: boolean = false;               // OPTIONAL Default is false
  @Input() public attachmentDescription: string;             // OPTIONAL If the user wants to give a pre-determined description for the attachments
  @Input() public section: string;                           // OPTIONAL The sections are to help break up the attachments if you have multiple sections of an object you want to upload attachments for
  @Input() public maxFileSize: number;                       // REQUIRED
  @Input() public attachment: Attachment;                    // REQUIRED
  @Input() public uploadApi: string;                         // REQUIRED This specifics the the api call in the BT
  @Input() public autoUpload: boolean = true;                // OPTIONAL If false, the parent will handle uploading (Default is true)
  @Input() public allowedFileExtensions: string[];
  @Input() public currentUserLastName: string;
  @Input() public currentUserFirstName: string;
  @Input() public allowRemove: boolean = false;
  @Input() public isRequired: boolean;
  @Input() public documentTypes: Array<string> = [];          // OPTIONAL
  @Input() public showDocumentTypeSelection: boolean = false; // OPTIONAL Default is false
  @Input() public documentTypeRequired: boolean = false;      // OPTIONAL Default is false
  @Input() public defaultDocumentType: string;                // OPTIONAL

  @Output() public saveAttachment = new EventEmitter<Attachment>();
  @Output() public removeAttachment = new EventEmitter<String>();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public options: UploaderOptions;
  public formData: FormData;
  public forbiddenFileExtensions: string[] = [];
  public files: UploadFile[];
  public fileDocumentTypes = {};
  public filesUploading: boolean = false;
  public uploadInput: EventEmitter<UploadInput>;
  private humanizeBytes: Function;
  public currentUser: CurrentUserProfile;
  public isEditing: boolean = false;
  public userCanEdit: boolean = false;
  public elementIndex: string;

  constructor(private authenticationService: AuthenticationService,
              public fileManagerService: FileManagerService,
              private loginService: LoginService,
              public notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
    this.options = { concurrency: 1 };
    this.files = [];
    this.uploadInput = new EventEmitter<UploadInput>(); // input events, we use this to emit data to ngx-uploader
    this.humanizeBytes = humanizeBytes;
  }

  /******These are the output events the uploadeder emits
   * **********************************************************/
  // These are the output events the uploaded emits
  public onUploadOutput(output: UploadOutput): void {
    switch (output.type) {
      case 'allAddedToQueue':
        if (this.autoUpload){
          this.startUpload();
        }
        break;
      case 'addedToQueue':
        if (typeof output.file !== 'undefined') {
          if (this.files.length >= 1) {
            this.notificationService.warningMsg('Can only upload one file');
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
          if (this.fileManagerService.verifyFile(output.file.name)){
            this.notificationService.warningMsg('Forbidden file extension: ' + output.file.name);
            break;
          }
          this.files.push(output.file);
          this.fileDocumentTypes[output.file.id] = (this.defaultDocumentType) ? this.defaultDocumentType : '';
          if (output.file.size > this.maxFileSize) {
            this.files[0].response = 'File size is too large';
            break;
          }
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

        if (!allowedExtension || this.fileManagerService.verifyFile(output.file.name)){
          this.cancelUpload(output.file.id);
          this.removeFile(output.file.id);
        }else {
          if (typeof output.file !== undefined) {
            this.files[0] = output.file;
          }
        }
        break;
      case 'cancelled':
        this.filesUploading = false;
        // This removes the file
        this.removeFile(output.file.id);
        break;
      case 'removed':
        // remove file from array when removed
        this.files = [];
        this.fileDocumentTypes = {};
        break;
      case 'done':
        if (output.file.responseStatus === 200) {
          // Create the attachment to send back to the object to be saved with the data.
          const attachment = new Attachment();
          if (this.attachmentDescription) {
            attachment.description = this.attachmentDescription;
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
          if (this.currentUserFirstName && this.currentUserLastName) {
            attachment.fileRef.uploadedByName = this.currentUserLastName + ', ' + this.currentUserFirstName;
          } else {
            attachment.fileRef.uploadedByName = this.currentUser.profile.lastName + ', ' + this.currentUser.profile.firstName;
          }
          attachment.fileRef.fileSize = output.file.response.fileSize;
          // This removes the file
          this.removeFile(output.file.id);
          // This send the attachment back to the component so if can be added to the object
          this.attachment = attachment;
          this.filesUploading = false;
          this.saveAttachment.emit(this.attachment);
        } else {
          this.notificationService.errorMsg('There was an error uploading the file. Please contact your system administrator.');
          this.files[0].response = 'Error Uploading';
        }
        break;
    }
  }

  public startUpload(): void {
    if (this.showDocumentTypeSelection && (!this.fileToUploadForm || this.fileToUploadForm.invalid)) {
      if (this.fileToUploadForm && this.fileToUploadForm.invalid) {
        this.notificationService.warningMsg(this.utilService.getFormValidationError(this.fileToUploadForm));
      }
      return;
    }
    this.filesUploading = true;
    const token = this.authenticationService.getToken();  // <----  get token
    const event: UploadInput = {
      type: 'uploadAll',
      url: AppConfigService.settings.baseApiUrl +  this.uploadApi,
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

  public canEdit(): void {
    this.userCanEdit = this.permissionService.checkElements(ElementConstants.ATTACHMENTS_MANAGE_ALL);
  }

  public cancelUpload(id: string): void {
    this.uploadInput.emit({ type: 'cancel', id: id });
  }

  public removeFile(id: string): void {
    this.uploadInput.emit({ type: 'remove', id: id });
  }

  public getFileStatus(statusIndex){
    return UploadStatus[statusIndex];
  }

  public isFileDone(statusIndex){
    return statusIndex === UploadStatus.Done;
  }

  public isFileQueued(statusIndex){
    return statusIndex === UploadStatus.Queue;
  }

  public isFileUploadCancelled(statusIndex){
    return statusIndex === UploadStatus.Cancelled;
  }

  public isFileUploading(statusIndex){
    return statusIndex === UploadStatus.Uploading;
  }

  /********Helper Methods for managing the attachments
   * ************************************************************/
  // Managing the Attachments
  public openFile(){
    this.fileManagerService.download(this.attachment.fileRef.fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        const file = new Blob([response], {type: 'text/plain;charset=utf-8'});
        saveAs(file, this.attachment.fileRef.uploadedFileName);
      });
  }

  public remove(): void {
    this.attachment.isMarkedForDelete = true;
    this.isEditing = true;
  }

  public confirmRemove(): void {
    this.removeAttachment.emit(this.attachment.fileRef.fileId);
    this.attachment = null;
    this.isEditing = false;
  }

  public cancelRemove(): void {
    this.attachment.isMarkedForDelete = false;
    this.isEditing = false;
  }

  public ngOnInit() {
    this.currentUser = this.loginService.getCurrentUser();
    this.canEdit();
    this.elementIndex = this.uniqueElementIndex;
    // if (!this.isReadOnly) {
    //   const forbiddenFileExtensions = this.fileManagerService.getForbiddenFileExtensions();
    //   forbiddenFileExtensions.subscribe(result => {
    //     this.forbiddenFileExtensions = result;
    //   });
    // }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
