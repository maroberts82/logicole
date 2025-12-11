import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {humanizeBytes, UploaderOptions, UploadFile, UploadInput, UploadOutput, UploadStatus} from 'ngx-uploader';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {FileManagerService} from '../../../services/file-manager.service';
import {AppConfigService} from '../../../services/app-config.service';
import {ApiConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-file-upload',
  templateUrl: 'lc-file-upload.component.html',
  styleUrls: ['lc-file-upload.component.scss']
})
export class LcFileUploadComponent implements OnInit {

  @Input() public uniqueElementIndex: string = '';           // OPTIONAL If this is used in a loop then the id will need to be unique, giving an
  @Input() public maxUploads: number;                        // OPTIONAL
  @Input() public label: string;                             // OPTIONAL
  @Input() public maxFileSize: number;                       // REQUIRED
  @Input() public uploadUrl: string;                         // REQUIRED

  @Output() public uploadComplete: EventEmitter<String> = new EventEmitter<string>();

  public dragOver: boolean;
  public options: UploaderOptions;
  public files: UploadFile[];
  public uploadInput: EventEmitter<UploadInput>;

  private filesUploading: boolean = false;
  private humanizeBytes: Function;

  constructor(private authenticationService: AuthenticationService,
              public notificationService: NotificationService,
              public fileManagerService: FileManagerService,
              ) {
    this.options = { concurrency: 1 };
    this.files = []; // local uploading files array
    this.uploadInput = new EventEmitter<UploadInput>(); // input events, we use this to emit data to ngx-uploader
    this.humanizeBytes = humanizeBytes;
  }

  /******These are the output events the uploadeder emits
   * **********************************************************/
  public onUploadOutput(output: UploadOutput): void {
    switch (output.type) {
      case 'allAddedToQueue':
          this.startUpload();
        break;
      case 'addedToQueue':
        if (typeof output.file !== undefined) {
          if (this.maxUploads && this.files.length >= this.maxUploads){
            this.notificationService.warningMsg('Max file count met. Cannot add more than ' + this.maxUploads + ' attachments');
            break;
          }
          if (this.fileManagerService.verifyFile(output.file.name)){
            this.notificationService.warningMsg('Forbidden file extension: ' + output.file.name);
            break;
          }
          this.files.push(output.file);
           if (output.file.size > this.maxFileSize){
             this.writeErrorOnFile(output.file.id, 'File size is too large');
           }
        }
        break;
      case 'uploading':
        if (this.fileManagerService.verifyFile(output.file.name)){
          this.cancelUpload(output.file.id);
          this.removeFile(output.file.id);
        }else {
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
        this.writeErrorOnFile(output.file.id, 'Cancelled');
        break;
      case 'removed':
        // remove file from array when removed
        this.files = this.files.filter((file: UploadFile) => file !== output.file);
        break;
      case 'removedAll':
        // clear the files when all are removed
        this.files = [];
        break;
      case 'dragOver':
        this.dragOver = true;
        break;
      case 'dragOut':
      case 'drop':
        this.dragOver = false;
        break;
      case 'done':
        if (output.file.responseStatus === 200 || output.file.responseStatus === 0) {
          this.notificationService.successMsg('The file was successfully uploaded.');
          // This removes the file from the list of files
          this.removeFile(output.file.id);
          this.uploadComplete.emit('Success');
        } else{
          this.writeErrorOnFile(output.file.id, 'Error');
          this.notificationService.errorMsg('There was an error uploading the file.');
        }
        const notDoneFiles = this.files.filter((file: UploadFile) => file.progress.status !== UploadStatus.Done);
        if (notDoneFiles.length === 0){
          this.filesUploading = false;
        }
        break;
    }
  }

  /***************** Actions the user submits
   ****************************************************/
  public startUpload(): void {
    this.filesUploading = true;
    const token = this.authenticationService.getToken();  // <----  get token
    const event: UploadInput = {
      type: 'uploadAll',
      url: AppConfigService.settings.baseApiUrl + this.uploadUrl,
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
    this.uploadInput.emit({ type: 'cancel', id: id });
  }

  public removeFile(id: string): void {
    this.uploadInput.emit({ type: 'remove', id: id });
  }

  public removeAllFiles(): void {
    this.uploadInput.emit({ type: 'removeAll' });
  }

  public retryUpload(id: string): void{
    this.filesUploading = true;
    const toBeUploaded = this.files.filter((file: UploadFile) => file.id === id);
    toBeUploaded[0].progress.status = UploadStatus.Queue;
    const token = this.authenticationService.getToken();  // <----  get token
    const event: UploadInput = {
      type: 'uploadFile',
      url: AppConfigService.settings.baseApiUrl + this.uploadUrl,
      method: 'POST',
      headers: {  // set headers
        'Authorization': `Bearer ${token}`,
        'ClientId': ApiConstants.LC_CLIENT_ID,
        'Access-Control-Allow-Origin': '*'
      },
      file: toBeUploaded[0],
      includeWebKitFormBoundary: true // <----  set WebKitFormBoundary
    };
    this.uploadInput.emit(event);
  }

  // Reading File Status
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
  public writeErrorOnFile(fileId, response){
    const file = this.files.filter((file: UploadFile) => file.id === fileId);
    if (file.length === 1) {
      file[0].response = response;
    }
  }

   public ngOnInit() {
   }
}
