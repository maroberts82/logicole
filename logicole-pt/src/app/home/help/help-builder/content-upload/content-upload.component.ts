import {Component, Input, OnInit} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {HelpContentType} from '../../models/help-content-type.enum';
import {HelpFileType} from '../../models/help-file-type.enum';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {HelpBuilderService} from '../help-builder.service';
import {AssetManager} from '../../models/asset-manager';

@Component({
  selector: 'lc-content-upload',
  templateUrl: './content-upload.component.html'
})
export class ContentUploadComponent implements OnInit {

  public assetMgr: AssetManager;
  public helpAssetFormat: HelpAssetFormat;

  public helpContentStatus = HelpContentStatus;
  public maxFileSize: number;
  public fileTypeMsg: string;
  public namePlusId: string;
  public uploadURL: string;

  constructor(private logger: LoggerService,
              public helpBuilderService: HelpBuilderService) {
  }

  public ngOnInit() {
    // this.maxFileSize = this.authoritativeDataService.getMaxPostSize();
    this.maxFileSize = 10000000000;

    this.assetMgr = this.helpBuilderService.helpAssetManagerForUpload;
    this.helpAssetFormat = this.helpBuilderService.helpAssetFormatForUpload;
    this.namePlusId = (this.assetMgr) ? this.assetMgr.name + ' (' + this.assetMgr.assetId + ')' : '';
    this.uploadURL = 'help/uploadContentFile?path=' + this.helpBuilderService.contentUploadPath + '&fileName=' + this.helpBuilderService.contentUploadFileName;

    const fileType = this.helpBuilderService.contentUploadFileType;
    if (this.helpAssetFormat) {
      if (this.helpAssetFormat.formatType === HelpContentType.WF) {
        if (fileType === HelpFileType.XML) {
          this.fileTypeMsg = 'The file must be a valid BPMN XML file:';
        } else if (fileType === HelpFileType.JSON) {
          this.fileTypeMsg = 'The file must be a valid BPMN JSON file:';
        }
      } else if ((this.helpAssetFormat.formatType === HelpContentType.SXS) && (fileType === HelpFileType.JSON)) {
        this.fileTypeMsg = 'The file must be a valid SXS JSON file:';
      } else if ((this.helpAssetFormat.formatType === HelpContentType.HTML) && (fileType === HelpFileType.HTML)) {
        this.fileTypeMsg = 'The file must be a valid HTML file:';
      } else if ((this.helpAssetFormat.formatType === HelpContentType.TABLE) && (fileType === HelpFileType.JSON)) {
        this.fileTypeMsg = 'The file must be a valid Help Content Table JSON file:';
      } else if ((this.helpAssetFormat.formatType === HelpContentType.VIDEO) && (fileType === HelpFileType.JSON)) {
        this.fileTypeMsg = 'The file must be a valid Video JSON file:';
      } else if ((this.helpAssetFormat.formatType === HelpContentType.JKO) && (fileType === HelpFileType.JSON)) {
        this.fileTypeMsg = 'The file must be a valid JKO JSON file:';
      } else if ((this.helpAssetFormat.formatType === HelpContentType.TOC) && (fileType === HelpFileType.JSON)) {
        this.fileTypeMsg = 'The file must be a valid TOC JSON file:';
      } else if (fileType === HelpFileType.IMG) {
        this.fileTypeMsg = 'The file must be a valid image file:';
      } else if (fileType === HelpFileType.PDF) {
        this.fileTypeMsg = 'The file must be a valid PDF file:';
      } else {
        this.fileTypeMsg = 'Upload File:';
      }
    }
  }

  public downloadCurrentFile() {
    this.logger.debug('Need to add support for downloading a file');
  }

  public onReturnToPreviousClick() {
    this.helpBuilderService.returnFromUpload();
  }

}
