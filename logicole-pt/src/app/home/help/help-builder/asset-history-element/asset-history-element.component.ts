import {Component, Input, OnInit} from '@angular/core';
import {HelpCenterService} from '../../help-center/help-center.service';
import {AssetManager} from '../../models/asset-manager';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {HelpUtil} from '../../models/help-util';
import {takeUntil} from 'rxjs/operators';
import {HelpBuilderService} from '../help-builder.service';
import {Subject} from 'rxjs';
import {HelpDisplayTypeText} from '../../models/help-display-type-text.enum';
import {HistoryRowType} from '../../models/history-row-type.enum';

@Component({
  selector: 'lc-asset-history-element',
  templateUrl: './asset-history-element.component.html',
  styleUrls: ['./asset-history-element.component.scss']
})
export class AssetHistoryElementComponent implements OnInit {

  public _assetMgr: AssetManager;
  @Input() public rowType: string;
  @Input() public formatType: string;
  public formatText: string;
  public noPubVer: boolean = false;
  public noReviewVer: boolean = false;
  public helpContentStatus = HelpContentStatus;
  public historyRowType = HistoryRowType;
  public helpUtil = HelpUtil;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private helpBuilderService: HelpBuilderService,
              public helpCenterService: HelpCenterService) {

    this.helpBuilderService.assetChange$.pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.init();
    });
  }

  public ngOnInit(): void {
    this.formatText = (HelpDisplayTypeText[this.formatType]) ? HelpDisplayTypeText[this.formatType] : this.formatType;
    this.init();
  }

  @Input() public set assetMgr(assetMgr: AssetManager) {
    this._assetMgr = assetMgr;
    this.init();
  }

  private init() {
    if (this._assetMgr && ((this.rowType === HistoryRowType.ASSET) || (this.rowType === HistoryRowType.FORMAT))) {
      this.noPubVer = (this.rowType === HistoryRowType.ASSET) ? this._assetMgr.noAssetPubVerExits() : this._assetMgr.noFormatPubVerExits(this.formatType);
      this.noReviewVer = (this.rowType === HistoryRowType.ASSET) ? this._assetMgr.noAssetReviewVerExits() : this._assetMgr.noFormatReviewVerExits(this.formatType);
    }
  }
}
