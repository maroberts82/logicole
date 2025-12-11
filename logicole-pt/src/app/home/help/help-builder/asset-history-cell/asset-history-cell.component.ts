import {Component, Input, OnInit, Output, EventEmitter, OnDestroy} from '@angular/core';
import {Release} from '../../models/release.model';
import {AssetManager} from '../../models/asset-manager';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {HelpAsset} from '../../models/help-asset.model';
import {HelpBuilderService} from '../help-builder.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {HelpUtil} from '../../models/help-util';
import {AssetChangeEvent} from '../../models/asset-change-event.model';
import {HistoryRowType} from '../../models/history-row-type.enum';
import {DisplayMode} from '../../models/display-mode.enum';

@Component({
  selector: 'lc-asset-history-cell',
  templateUrl: './asset-history-cell.component.html',
  styleUrls: ['./asset-history-cell.component.scss']
})
export class AssetHistoryCellComponent implements OnInit, OnDestroy {

  public _assetMgr: AssetManager;
  public _rowType: string;
  public _formatType: string;
  public _release: Release;
  public _status: string;
  public _noVer: boolean;
  public key: string;

  public isPublishedRow: boolean;
  public isDevelopmentRow: boolean;
  public isTitleRow: boolean;
  public isAssetRow: boolean;
  public isFormatRow: boolean;

  public publishedThisRelease: boolean;
  public showsInThisRelease: boolean;
  public currentRel: boolean;
  public selected: boolean;
  public assetInEffect: HelpAsset;
  public assetUnderReview: HelpAsset;
  public assetFormatInEffect: HelpAssetFormat;
  public assetFormatUnderReview: HelpAssetFormat;
  public isOnOffMarker: boolean;
  public nodeText: string;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private helpBuilderService: HelpBuilderService) { }

  public ngOnInit(): void {
    this.helpBuilderService.assetChange$.pipe(takeUntil(this.destroy$)).subscribe((assetChangeSelection) => {
      this.init();
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  public set assetMgr(assetMgr: AssetManager) {
    this._assetMgr = assetMgr;
    this.init();
  }

  @Input()
  public set rowType(rowType: string) {
    this._rowType = rowType;
    this.isTitleRow = (this._rowType === HistoryRowType.TITLE);
    this.isAssetRow = (this._rowType === HistoryRowType.ASSET);
    this.isFormatRow = (this._rowType === HistoryRowType.FORMAT);
    this.init();
  }

  @Input()
  public set formatType(formatType: string) {
    this._formatType = formatType;
    this.init();
  }

  @Input()
  public set release(release: Release) {
    this._release = release;
    this.init();
  }

  @Input()
  public set status(status: string) {
    this._status = status;
    this.isPublishedRow = (this._status === HelpContentStatus.PUBLISHED);
    this.isDevelopmentRow = (this._status === HelpContentStatus.DEVELOPMENT);
    this.init();
  }

  @Input()
  public set noVer(noVer: boolean) {
    this._noVer = noVer;
    this.init();
  }

  private init(): void {
    if (this.isTitleRow || this.isAssetRow) {
      this._formatType = 'NA';
    }

    if (this._assetMgr && this._release && this._formatType && this._status && this._rowType && (this._noVer !== undefined)) {
      this.currentRel = this._release.matchesRelease(HelpUtil.currentRelease);
      this.key = this._formatType + '.' + this._status + '.' + this._release.index;

      if (this.isPublishedRow && this.isAssetRow) {

        this.assetInEffect = this._assetMgr.getHelpAssetInEffect(this._release);
        this.publishedThisRelease = (this.assetInEffect) ? this._release.matches(this.assetInEffect.release) : false;
        this.showsInThisRelease = !!(this.assetInEffect);

      } else if (this.isDevelopmentRow && this.isAssetRow) {

        this.assetUnderReview = this._assetMgr.getHelpAssetUnderReview(this._release);

      } else if (this.isPublishedRow && this.isFormatRow) {

        this.assetFormatInEffect = this._assetMgr.getHelpAssetFormatInEffect(this._formatType, this._release, DisplayMode.BEST_PUB);
        this.publishedThisRelease = (this.assetFormatInEffect) ? this._release.matches(this.assetFormatInEffect.release) : false;
        this.showsInThisRelease = (this.assetFormatInEffect) ? this.assetFormatInEffect.show : false;
        this.isOnOffMarker = (this.assetFormatInEffect && this.assetFormatInEffect.isOnOffMarker);

      } else if (this.isDevelopmentRow && this.isFormatRow) {

        this.assetFormatUnderReview = this._assetMgr.getHelpAssetFormatUnderReview(this._formatType, this._release);

      }

      this.nodeText = (!this.isOnOffMarker) ? this._release.name : ((this.showsInThisRelease) ? 'On' : 'Off');
      this.setSelected();
    }
  }

  public onCellClicked() {
    this.selected = true;

    if (this.isAssetRow) {
      const helpAsset = (this.isPublishedRow) ? this.assetInEffect : this.assetUnderReview;
      this.helpBuilderService.fireAssetChange(this._assetMgr, helpAsset, null, this._release);
    } else if (this.isFormatRow) {
      const helpAssetFormat = (this.isPublishedRow) ? this.assetFormatInEffect : this.assetFormatUnderReview;
      this.helpBuilderService.fireAssetChange(this._assetMgr, null, helpAssetFormat, this._release);
    }
  }

  private setSelected() {
    this.selected = ((this.key === this.helpBuilderService.selectedCellKey) && (this._rowType !== 'title'));
  }
}
