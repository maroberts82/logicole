import {AfterViewChecked, Component, Input, OnInit, QueryList, ViewChild, ViewChildren} from '@angular/core';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {HelpFileType} from '../../models/help-file-type.enum';
import {FileRef} from '@lc-app-models';
import {HelpBuilderService} from '../help-builder.service';
import {takeUntil} from 'rxjs/operators';
import {HelpUtil} from '../../models/help-util';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {Subject} from 'rxjs';
import {LoggerService, NotificationService} from '@lc-services/*';
import {HelpCenterService} from '../../help-center/help-center.service';
import {AssetManager} from '../../models/asset-manager';
import {HelpContentType} from '../../models/help-content-type.enum';
import {LcTextInputComponent} from '@lc-common-components';
import {HelpFileComponent} from '../help-file/help-file.component';
import {HelpFileRefData} from '../../models/help-file-ref-data.model';
import {HelpPublisherService} from '../help-publisher.service';
import {DisplayMode} from '../../models/display-mode.enum';
import {HelpLink} from '../../models/help-link.model';

@Component({
  selector: 'lc-asset-format-editor',
  templateUrl: './asset-format-editor.component.html'
})
export class AssetFormatEditorComponent implements OnInit, AfterViewChecked {

  @Input() public assetMgr: AssetManager;
  public _helpAssetFormat: HelpAssetFormat;
  public viewRelease: string;

  public helpFileType = HelpFileType;
  public helpContentType = HelpContentType;
  public imageFiles: Array<FileRef> = [];

  public canEdit: boolean;
  public unsavedChanges: boolean;
  public imagesAllowed: boolean;
  public viewEnabled: boolean;
  public createNewVerEnabled: boolean;
  public publishEnabled: boolean;
  public deleteEnabled: boolean;
  public onOffFlag: boolean;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('ticketInputComponent') public ticketInput: LcTextInputComponent;
  @ViewChildren('helpFileComponent') private fileComponents: QueryList<HelpFileComponent>;

  constructor(private logger: LoggerService,
              private assetManagerCacheService: AssetManagerCacheService,
              private notificationService: NotificationService,
              private helpPublisherService: HelpPublisherService,
              private helpBuilderService: HelpBuilderService,
              private helpCenterService: HelpCenterService) {

    this.helpBuilderService.assetChange$.pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.viewRelease = (this.helpBuilderService.selectedRelease) ? this.helpBuilderService.selectedRelease.name : '';
    });
    this.imagesAllowed = true;
  }

  public ngOnInit(): void {
    this.setButtonStates();
  }

  public ngAfterViewChecked() {
    if (this.ticketInput) {
      this.ticketInput.registerOnTouched(() => {
        this.onLostFocus();
      });
    }
  }

  public onViewClick() {
    this.helpCenterService.goToLinkNoHistory(HelpLink.createTargetedHelpLink(this.assetMgr, this._helpAssetFormat));
  }

  @Input() set helpAssetFormat(helpAssetFormat: HelpAssetFormat) {
    this._helpAssetFormat = helpAssetFormat;
    this.viewRelease = (this.helpBuilderService.selectedRelease) ? this.helpBuilderService.selectedRelease.name : '';
    this.canEdit = (this._helpAssetFormat && (this._helpAssetFormat.status === HelpContentStatus.DEVELOPMENT));
    this.onOffFlag = (this._helpAssetFormat) ? this._helpAssetFormat.show : false;
    this.imagesAllowed = (this._helpAssetFormat) ? ((this._helpAssetFormat.formatType === HelpContentType.SXS) ||
                                                    (this._helpAssetFormat.formatType === HelpContentType.XW) ||
                                                    (this._helpAssetFormat.formatType === HelpContentType.HTML)) : false;

    this.setButtonStates();

    if (this._helpAssetFormat) {
      this.logger.debug('AssetFormatEditor, set helpAssetFormat: ' + this._helpAssetFormat.id + ', ' +  this._helpAssetFormat.status + ', ' + this._helpAssetFormat.release + ', ' + this.viewRelease + ', ' + this._helpAssetFormat.isOnOffMarker + ', ' + this._helpAssetFormat.show);
      this.helpCenterService.getImageFiles(this.assetMgr, this._helpAssetFormat).pipe(takeUntil(this.destroy$)).subscribe((data) => {
        this.imageFiles = data;
      });
    } else {
      this.imageFiles = [];
    }

  }

  public onUploadImgFileClick() {
    this.helpBuilderService.goToContentUpload(this.assetMgr, this._helpAssetFormat, HelpFileType.IMG);
  }

  public onLostFocus() {
    if (this.unsavedChanges) {
      this.save();
    }
  }

  public onTextInputChanged($event) {
    this.unsavedChanges = true;
    this.setButtonStates();
  }


  private setButtonStates() {
    this.viewEnabled = !!this._helpAssetFormat;
    this.publishEnabled = this.canPublish();
    this.deleteEnabled = true;
    this.createNewVerEnabled = (this._helpAssetFormat) ? !this.assetMgr.formatReviewVerExists(this._helpAssetFormat.formatType, HelpUtil.getRelease(this.viewRelease)) : false;
  }

  private canPublish(): boolean {
    return (this._helpAssetFormat &&
      (this._helpAssetFormat.status === HelpContentStatus.DEVELOPMENT) &&
      this._helpAssetFormat.ticket &&
      (this._helpAssetFormat.ticket.length >= 6));
  }


  public onCreateNewVersionClick() {
    if (this._helpAssetFormat) {
      this.helpBuilderService.addAssetFormatVersion(this.assetMgr, this._helpAssetFormat.formatType, HelpUtil.getRelease(this.viewRelease));
    }
  }

  public save() {
    this.assetManagerCacheService.saveHelpAssetFormat(this.assetMgr, this._helpAssetFormat).pipe(takeUntil(this.destroy$)).subscribe((updatedHelpAssetFormat) => {
      // The save operation may have deleted this._helpAssetFormat.  Check for that and call fireAssetChange() with the appropriate parameters.
      if (!this.assetMgr.helpAssetFormatVerExists(this._helpAssetFormat)) {
        const rel = HelpUtil.getRelease(this.viewRelease);
        this.helpAssetFormat = this.assetMgr.getHelpAssetFormatInEffect(this._helpAssetFormat.formatType, rel, DisplayMode.BEST_PUB);
        this.helpBuilderService.fireAssetChange(this.assetMgr, null, this._helpAssetFormat, rel);
      } else {
        this.helpBuilderService.fireAssetChange(this.assetMgr, null, this._helpAssetFormat, HelpUtil.getRelease(this._helpAssetFormat.release));
      }
      this.setButtonStates();
    });
  }

  public onPublishClick() {
    this.helpPublisherService.publishIfAllFilesPresent(this.assetMgr, this._helpAssetFormat, this.getFileRefData()).pipe(takeUntil(this.destroy$)).subscribe((updatedHelpAssetFormat) => {
      if (updatedHelpAssetFormat) {
        // Don't update this.helpAsset so that the instance help by this component is the cached instance.
        this._helpAssetFormat = updatedHelpAssetFormat;
        this.helpBuilderService.fireAssetChange(this.assetMgr, null, this._helpAssetFormat, HelpUtil.getRelease(this._helpAssetFormat.release));
        this.setButtonStates();
      } else {
        this.logger.warn('Unable to publish.');
      }
    });
  }

  public onShowChange(val: boolean) {
    if (this._helpAssetFormat.status === HelpContentStatus.DEVELOPMENT) {
      this._helpAssetFormat.show = val;
      this.save();
    } else if ((this._helpAssetFormat.status === HelpContentStatus.PUBLISHED) && (this._helpAssetFormat.release === this.viewRelease)) {
      this._helpAssetFormat.show = val;
      this.save();
    } else {
      this.helpBuilderService.addAssetFormatOnOffMarker(this.assetMgr, this._helpAssetFormat.formatType, HelpUtil.getRelease(this.viewRelease), val);
    }
  }

  public onDeleteClick() {
    this.assetManagerCacheService.deleteHelpAssetFormat(this.assetMgr, this._helpAssetFormat).pipe(takeUntil(this.destroy$)).subscribe((deletedHelpAssetFormat) => {
      this.helpBuilderService.fireAssetChange(this.assetMgr, null, this._helpAssetFormat, HelpUtil.getRelease(this._helpAssetFormat.release));
      this._helpAssetFormat = null;
      this.setButtonStates();
    });
  }

  public fileDeleted(fileRef: FileRef) {
    for (let i = 0; i < this.imageFiles.length; i++) {
      if (this.imageFiles[i].id === fileRef.id) {
        this.imageFiles.splice(i, 1);
        return;
      }
    }
  }

  private getFileRefData(): any[] {
    const list = [];
    const comps = this.fileComponents.toArray();
    for (let i = 0; i < comps.length; i++) {
      if (comps[i]._fileRef) {
        list.push(new HelpFileRefData(comps[i]._fileRef.uploadedFileName, comps[i].fileExists, true));
      } else {
        list.push(new HelpFileRefData('UNKNOWN', comps[i].fileExists, false));
      }
    }
    return list;
  }
}
