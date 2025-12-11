import {Component, ElementRef, Input, OnDestroy, OnInit} from '@angular/core';
import {HelpCenterService} from '../help-center.service';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {LoggerService} from '@lc-logger-service';
import {Constants} from '../../models/constants.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {HelpUtil} from '../../models/help-util';
import {HelpFileType} from '../../models/help-file-type.enum';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {AssetManagerCacheService} from '../asset-manager-cache.service';
import {DisplayMode} from '../../models/display-mode.enum';
import {HelpLink} from '../../models/help-link.model';
import {ReleaseMode} from '../../models/release-mode.enum';
import {Release} from '../../models/release.model';
import {AssetManager} from '../../models/asset-manager';

@Component({
  selector: 'lc-html',
  templateUrl: './html.component.html'
})
export class HtmlComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public ht: number;
  public assetMgr: AssetManager;
  public _helpAssetFormat: HelpAssetFormat;
  public innerHtml: any;
  public testVar: string;
  @Input() public release: Release;

  constructor(private el: ElementRef,
              private logger: LoggerService,
              private assetManagerCacheService: AssetManagerCacheService,
              private helpResourceCacheService: HelpResourceCacheService,
              private helpCenterService: HelpCenterService) {
  }

  public ngOnInit() {
    this.testVar = 'ABC';
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set helpLink(helpLink: HelpLink) {
    this.assetMgr = (helpLink) ? helpLink.assetMgr : null;
    this._helpAssetFormat = (helpLink) ? helpLink.helpAssetFormat : null;
    this.getFiles();
  }

  private getFiles() {
    if (this.assetMgr && this._helpAssetFormat) {
      this.helpResourceCacheService.getFileContents(this.assetMgr, this._helpAssetFormat, HelpFileType.HTML)
        .pipe(takeUntil(this.destroy$))
        .subscribe((data) => {
          if (data && (data.length === 0)) {
            this.logger.warn('Content HTML file for id \'' + this._helpAssetFormat.id + '\' appears to be missing or zero length.');
          }
          this.innerHtml = (data) ? HelpUtil.bin2String(data) : '';
        });
    }
  }

  public loadHelpImage(e) {
    this.logger.debug('loadHelpImage() -> ' + e.detail.imgName + ', id = ' + e.detail.id);
    this.helpResourceCacheService.getFileContentsBase64(this.assetMgr, this._helpAssetFormat, HelpFileType.IMG, e.detail.imgName).pipe(takeUntil(this.destroy$)).subscribe((data) => {
      this.setImgSrc(e, data.base64Str);
    });

  }

  private setImgSrc(e, base64Str) {
    const imageBase64 = 'data:image/png;base64,' + base64Str;
    const elem = document.getElementById(e.detail.id);
    if (elem && (elem.getAttribute('src') !== imageBase64)) {
      elem.setAttribute('src', imageBase64);
      if (e.detail.style) {
        elem.setAttribute('style', e.detail.style);
      }
    }
  }

  public loadHelpContent(e) {
    this.logger.debug('loadHelpContent() -> ' + e.detail.assetId);
    this.selectContentByAssetId(e.detail.assetId);
  }

  @Input()
  set totalHt(ht: number) {
    this.ht = ht;
  }

  public getPrintableContent() {
    // TODO Need to strip and/or replace links embedded in the HTML.
    return this.el.nativeElement.innerHTML;
  }

  private selectContentByAssetId(assetId: string) {
    if (assetId && assetId.match(/.+(\d{4})/)) {
      assetId = assetId.match(/.+(\d{4})/)[1];
    }
    const status = Constants.PUB_OR_DEV;
    this.assetManagerCacheService.getAssetMgrForId(assetId).pipe(takeUntil(this.destroy$)).subscribe((assetMgr) => {
      if (!assetMgr) {
        this.logger.warn('No help content found for asset id \'' + assetId + '\'');
      }
      const link: HelpLink = HelpLink.getDefaultHelpLink(assetMgr, this.release, ReleaseMode.DEFAULT, DisplayMode.BEST_PUB);
      this.helpCenterService.goToLink(link);
    });
  }
}
