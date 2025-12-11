import {Component, Input, OnDestroy, OnInit, Output, EventEmitter} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {saveAs } from 'file-saver';
import {FileManagerService} from '../../../../services/file-manager.service';
import {HelpCenterService} from '../../help-center/help-center.service';
import {FileRef} from '@lc-app-models';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {HelpFileType} from '../../models/help-file-type.enum';
import {HelpContentType} from '../../models/help-content-type.enum';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {HelpUtil} from '../../models/help-util';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {HelpBuilderService} from '../help-builder.service';
import {AssetManager} from '../../models/asset-manager';

@Component({
  selector: 'lc-help-file',
  templateUrl: './help-file.component.html'
})
export class HelpFileComponent implements OnInit, OnDestroy {

  @Input() public assetMgr: AssetManager;
  @Output() public fileDeleted: EventEmitter<FileRef> = new EventEmitter<FileRef>();

  public _fileRef: FileRef;
  public _helpAssetFormat: HelpAssetFormat;
  public _fileType: string;
  public helpContentStatus = HelpContentStatus;
  public canUpload: boolean;
  public canDelete: boolean;
  public fileExists: boolean;
  public fileTypeTxt: string;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private fileManagerService: FileManagerService,
              private helpBuilderService: HelpBuilderService,
              private helpCenterService: HelpCenterService,
              private notificationService: NotificationService) {

  }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set helpAssetFormat(helpAssetFormat: HelpAssetFormat) {
    this._helpAssetFormat = helpAssetFormat;
    if (this._helpAssetFormat) {
      this.canUpload = (this._helpAssetFormat.status === HelpContentStatus.DEVELOPMENT);
      this.canDelete = this.canUpload && (this._helpAssetFormat.formatType !== HelpContentType.TOC);
      this.checkFileRef();
    } else {
      this.canUpload = false;
      this.canDelete = false;
    }
  }

  @Input()
  set fileType(fileType: string) {
    this._fileType = fileType;
    this.checkFileRef();
  }

  @Input()
  set fileRef(fileRef: FileRef) {
    this._fileRef = fileRef;
    this.fileExists = !!this._fileRef.id;
    if (this._fileType === HelpFileType.IMG) {
      this.fileTypeTxt = (this._fileRef) ? this._fileRef.uploadedFileName : 'Unknown Image File';
    }
  }

  private checkFileRef() {
    if (this._helpAssetFormat && this._fileType && (this._fileType !== HelpFileType.IMG)) {
      this.fileTypeTxt = HelpUtil.getFileLabel(this._helpAssetFormat, this._fileType);
      this.helpCenterService.getFileInfo(this.assetMgr, this._helpAssetFormat, this._fileType).pipe(takeUntil(this.destroy$)).subscribe((data) => {
        this.fileRef = new FileRef(data);
      });
    }
  }

  public onUploadFileClick() {
    this.helpBuilderService.goToContentUpload(this.assetMgr, this._helpAssetFormat, this._fileType);
  }

  public onDownloadFileClick() {
    this.fileManagerService.download(this._fileRef.id).pipe(takeUntil(this.destroy$)).subscribe((response) => {
      const file = new Blob([response], {type: 'text/plain;charset=utf-8'});
      saveAs(file, this._fileRef.uploadedFileName);
    });
  }

  public onDeleteFileClick() {
    this.fileManagerService.removeFileUnmanaged(this._fileRef.id).pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.notificationService.successMsg('The file was successfully deleted.');
      this.fileExists = false;
      this.fileDeleted.emit(this._fileRef);
    });
  }

}
