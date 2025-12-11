import {Component, Input, OnInit} from '@angular/core';
import {HelpCenterService} from '../../help-center/help-center.service';
import {AssetManager} from '../../models/asset-manager';
import {takeUntil} from 'rxjs/operators';
import {HelpBuilderService} from '../help-builder.service';
import {Subject} from 'rxjs';
import {HistoryRowType} from '../../models/history-row-type.enum';

@Component({
  selector: 'lc-asset-history',
  templateUrl: './asset-history.component.html',
  styleUrls: ['./asset-history.component.scss']
})
export class AssetHistoryComponent implements OnInit {

  public _assetMgr: AssetManager;
  public assetId: string;
  public formatTypes: string[];
  public isTocAsset: boolean;
  public historyRowType = HistoryRowType;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public helpBuilderService: HelpBuilderService,
              public helpCenterService: HelpCenterService) {
    this.helpBuilderService.assetChange$.pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.init();
    });
  }

  public ngOnInit(): void {
  }

  @Input() public set assetMgr(assetMgr: AssetManager) {
    this._assetMgr = assetMgr;
    this.assetId = (this._assetMgr) ? this._assetMgr.assetId : '?';
    this.isTocAsset = (this._assetMgr) ? this._assetMgr.isForToc() : false;
    this.init();
  }

  private init() {
    this.formatTypes = (this._assetMgr) ? this._assetMgr.getFormatList() : [];
  }
}
