import {Component, OnInit} from '@angular/core';
import {HelpAsset} from '../../models/help-asset.model';
import {MainNavService} from '../../../main-nav/main-nav.service';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {HelpCenterService} from '../../help-center/help-center.service';
import {AssetManager} from '../../models/asset-manager';
import {HelpBuilderService} from '../help-builder.service';
import {Release} from '../../models/release.model';
import {AssetManagerCacheService} from '../../help-center/asset-manager-cache.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {HelpUtil} from '../../models/help-util';

@Component({
  selector: 'lc-asset-editor',
  templateUrl: './asset-editor.component.html',
  styleUrls: ['./asset-editor.component.scss']
})
export class AssetEditorComponent implements OnInit {

  public static SELECT_FORMAT: string = '--Select Format--';
  public static SELECT_RELEASE: string = '--Select Release--';

  public assetMgr: AssetManager;
  public helpAsset: HelpAsset;
  public helpAssetFormat: HelpAssetFormat;
  public newHelpAsset: boolean;

  public addAssetVerPending: boolean;
  public addFormatVerPending: boolean;
  public addReleaseVer: Release;
  public addFormatVer: string;
  public returnToTxt: string;
  public formatList: Array<string> = [];
  public releaseList: Array<any> = [];
  public goToAssetId: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private mainNavService: MainNavService,
              private assetManagerCacheService: AssetManagerCacheService,
              private notificationService: NotificationService,
              public helpBuilderService: HelpBuilderService,
              public helpCenterService: HelpCenterService) {

    this.addFormatVer = AssetEditorComponent.SELECT_FORMAT;
    this.formatList = [this.addFormatVer];
    this.formatList.push.apply(this.formatList, HelpUtil.formatList);

    this.syncReleaseList();

    this.helpBuilderService.assetChange$.pipe(takeUntil(this.destroy$)).subscribe((assetChangeEvent) => {
      this.init(assetChangeEvent.assetMgr, assetChangeEvent.helpAsset, assetChangeEvent.helpAssetFormat);
    });
  }

  public ngOnInit(): void {
    this.init(this.helpBuilderService.editingAssetMgr, null, this.helpBuilderService.editingHelpAssetFormat);
    this.returnToTxt = (this.helpBuilderService.returnToRouteInfo) ? this.helpBuilderService.returnToRouteInfo.breadcrumb : 'Previous';
  }

  private init(assetMgr: AssetManager, helpAsset: HelpAsset, helpAssetFormat: HelpAssetFormat) {
    this.assetMgr = assetMgr;
    this.helpAsset = helpAsset;
    this.helpAssetFormat = helpAssetFormat;
    this.newHelpAsset = (!this.assetMgr && !this.helpAssetFormat);
  }

  public checkGoTo($event) {
    if ($event.match(/^\d{4}$/)) {
      if (!this.assetMgr || (this.assetMgr.assetId !== $event)) {
        this.assetManagerCacheService.getAssetMgrForId($event).pipe(takeUntil(this.destroy$)).subscribe((mgr) => {
          if (mgr) {
            this.helpBuilderService.editingAssetMgr = mgr;
            this.helpBuilderService.editingHelpAssetFormat = null;
            this.assetMgr = mgr;
            this.helpAsset = null;
            this.helpAssetFormat = null;
            this.newHelpAsset = false;
          } else {
            this.notificationService.warningMsg('No help asset found for asset ID \'' + $event + '\'.');
          }

        });
      }
    }
  }

  public onAddAssetVersionClick() {
    this.addAssetVerPending = true;
  }
  public onAddFormatVersionClick() {
    this.addFormatVerPending = true;
  }
  public onAddVersionClick() {
    if (this.addAssetVerPending && (this.addReleaseVer.name !== AssetEditorComponent.SELECT_RELEASE)) {
      this.addAssetVerPending = false;
      this.addFormatVerPending = false;
      this.addAssetVersion();
    } else if (this.addFormatVerPending && (this.addFormatVer !== AssetEditorComponent.SELECT_FORMAT) && (this.addReleaseVer.name !== AssetEditorComponent.SELECT_RELEASE)) {
      this.addAssetVerPending = false;
      this.addFormatVerPending = false;
      this.helpBuilderService.addAssetFormatVersion(this.assetMgr, this.addFormatVer, this.addReleaseVer);
    }
  }
  public onCancelVersionClick() {
    this.addAssetVerPending = false;
    this.addFormatVerPending = false;
  }

  public onReturnClick() {
    this.helpBuilderService.returnToPrevious();
  }

  public onFormatSelectChange() {
    this.syncReleaseList();
  }

  private syncReleaseList() {
    this.addReleaseVer = new Release({name: AssetEditorComponent.SELECT_RELEASE});
    this.releaseList = [this.addReleaseVer];
    for (const rel of HelpUtil.releases) {
      if ((this.addFormatVer === AssetEditorComponent.SELECT_FORMAT) || !this.assetMgr.formatReviewVerExists(this.addFormatVer, rel)) {
        this.releaseList.push(rel);
      }
    }
  }

  private addAssetVersion() {
    const existingVersion: boolean = !!this.assetMgr.getHelpAssetUnderReview(this.addReleaseVer);
    if (!existingVersion) {
      const newHelpAsset = this.assetManagerCacheService.createNewHelpAssetVersion(this.assetMgr, this.addReleaseVer);
      this.assetManagerCacheService.saveHelpAsset(newHelpAsset).pipe(takeUntil(this.destroy$)).subscribe((updateHelpAsset) => {
        this.helpBuilderService.fireAssetChange(this.assetMgr, updateHelpAsset, null, this.addReleaseVer);
      });
    } else {
      this.notificationService.warningMsg('A new version of asset ' + this.assetMgr.assetId + ' has already exists for ' + this.addReleaseVer.name + '.');

      // TODO Should we make this version the current version?
      // existingVersion;
    }
  }
}
