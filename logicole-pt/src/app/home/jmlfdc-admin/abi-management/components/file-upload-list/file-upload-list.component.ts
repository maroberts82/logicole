import {
  Component,
  EventEmitter,
  Input,
  OnInit,
  Output,
  OnChanges
} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {NotificationService, ProfileApiService} from '@lc-services/*';
import {Attachment} from '@lc-app-models';
import {DomSanitizer} from '@angular/platform-browser';
import {FileInfo} from './file-info.model';

@Component({
  selector: 'lc-file-upload-list',
  templateUrl: './file-upload-list.component.html',
})
export class FileUploadListComponent implements OnInit, OnChanges {

  @Input()
  public fulId: string;
  @Input()
  public fulDescription: string;
  @Input()
  public fulLabel: string;
  @Input()
  public fulModel: Array<string>;
  @Input()
  public fulModuleName: string;
  @Output()
  public fulModelUpdated: EventEmitter<string[]> = new EventEmitter<string[]>();
  public attachments: Attachment[] = [];
  public imageSrc: any;
  public fileUploadListSummary: string = '0 items.';
  public showPanel: boolean = false;
  public topRowMode: string = '';
  public valueToDelete: string = 'need to fill this in';
  public selectedListItem: any = '';
  public workingList: Array<any> = [];
  public downloadFileInfo: FileInfo = null;
  public maxUploadSize: number;

  constructor(private logger: LoggerService,
              private fileManagerService: FileManagerService,
              private profileApiService: ProfileApiService,
              private notificationService: NotificationService,
              private sanitizer: DomSanitizer) {
  }

  public ngOnInit(): void {
    this.fileManagerService.getMaxPostSize().subscribe((result) => {
      this.maxUploadSize = result;
    });
    this.createWorkingList();
    this.updatefileUploadListSummary();
  }

  public ngOnChanges(changes): void {
    if (changes.fulModel.previousValue !== changes.fulModel.currentValue) {
      this.imageSrc = null;
      this.selectedListItem = '';
      this.createWorkingList();
      this.updatefileUploadListSummary();
    }
  }

  public onClick() {
    this.showPanel = !this.showPanel;
  }

  public onAddButtonClicked() {
    this.topRowMode = 'add';
  }

  public onDeleteButtonClicked() {
    this.valueToDelete = this.workingList[this.selectedListItem].value;
    this.topRowMode = 'delete';
  }

  public onDeleteYesButtonClicked() {
    this.topRowMode = '';
    this.downloadFileInfo = null;
    this.workingList.splice(this.selectedListItem, 1);
    this.refreshModel();
  }

  public onDeleteNoButtonClicked() {
    this.topRowMode = '';
  }

  private updatefileUploadListSummary() {
    if ((this.fulModel !== null) && (typeof this.fulModel !== 'undefined')) {
      this.fileUploadListSummary = this.fulModel.length + ' items.';
    }
  }

  private createWorkingList() {
    this.workingList = [];
    this.downloadFileInfo = null;
    if ((this.fulModel !== null) && (typeof this.fulModel !== 'undefined')) {
      for (let i = 0; i < this.fulModel.length; i++) {
        this.workingList.push({
          'index': i,
          'value': this.fulModel[i]
        });
      }
    }
  }

  private refreshModel() {
    this.fulModel = [];
    for (let i = 0; i < this.workingList.length; i++) {
      this.workingList[i].index = i;
      this.fulModel.push(this.workingList[i].value);
    }
    this.fulModelUpdated.emit(this.fulModel);
    this.updatefileUploadListSummary();
  }

  public getRawDataForSelectedItem(): void {
    const index = this.selectedListItem;
    const fileId = this.workingList[index].value;

    this.fileManagerService.getFileInfo(fileId).subscribe((fileInfoResponse) => {
      this.downloadFileInfo = new FileInfo();
      this.profileApiService.getUserProfileById(fileInfoResponse.uploadedBy).subscribe((response) => {
          this.downloadFileInfo.uploadedBy = response.profileName;
        });

        this.downloadFileInfo.fileName = fileInfoResponse.uploadedFileName;
        this.downloadFileInfo.description = fileInfoResponse.description;
        this.downloadFileInfo.uploadDate = fileInfoResponse.uploadDateTime;
        this.downloadFileInfo.fileSize = fileInfoResponse.fileSize;

        this.fileManagerService.download(fileId).subscribe((downloadResponse) => {
            const file = new Blob([downloadResponse], {type: 'image/jpeg'});
            const fileURL = URL.createObjectURL(file);
            this.imageSrc = this.sanitizer.bypassSecurityTrustUrl(fileURL);

          },
          () => {
            this.notificationService.errorMsg('Could not load image preview.');
          });
      },
      () => {
        this.notificationService.errorMsg('Could not load file information.');
      });
  }

  public removeAttachment(attachment) {
  }

  public saveAttachment(attachment) {
  }

  public addAttachment(response: any): void {
    const newItem = {
      'index': this.workingList.length + 1,
      'value': response.fileRef.fileId,
    };
    this.workingList.push(newItem);
    this.refreshModel();
    this.attachments.push(response);
  }

}
