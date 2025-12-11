import {Component, Input, OnDestroy} from '@angular/core';
import {HelpFileType} from '../../models/help-file-type.enum';
import {PeContent} from './pe-content.model';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {takeUntil} from 'rxjs/operators';
import {HelpUtil} from '../../models/help-util';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {AssetManager} from '../../models/asset-manager';
import {HelpLink} from '../../models/help-link.model';

@Component({
  selector: 'lc-pe-content',
  templateUrl: './pe-content.component.html'
})
export class PeContentComponent implements OnDestroy {

  public peContent: PeContent;
  private ht: number;
  private assetMgr: AssetManager;
  private _helpAssetFormat: HelpAssetFormat;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private helpResourceCacheService: HelpResourceCacheService) {
    this.logger.debug('Created VideoContentComponent');
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set helpLink(helpLink: HelpLink) {
    this.assetMgr = (helpLink) ? helpLink.assetMgr : null;
    this._helpAssetFormat = (helpLink) ? helpLink.helpAssetFormat : null;
    this.getJSONFile();
  }

  private getJSONFile() {
    if (this.assetMgr && this._helpAssetFormat) {
      this.helpResourceCacheService.getFileContents(this.assetMgr, this._helpAssetFormat, HelpFileType.JSON).pipe(takeUntil(this.destroy$)).subscribe((data) => {
        if (data && (data.length === 0)) {
          this.logger.warn('Content JSON file for id \'' + this._helpAssetFormat.id + '\' appears to be missing or zero length.');
        }
        const objStr = (data) ? HelpUtil.bin2String(data) : '';
        const obj = HelpUtil.parseJSONStr(objStr, this.logger);
        this.peContent = new PeContent(obj);
      });
    }
  }

  @Input()
  public set totalHt(ht: number) {
    this.ht = ht;
  }

}
