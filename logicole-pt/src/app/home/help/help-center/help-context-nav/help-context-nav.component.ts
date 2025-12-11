import {Component, EventEmitter, Input, OnDestroy, Output} from '@angular/core';
import {HelpContextMap} from '../../models/help-context-map.model';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterService} from '../help-center.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {HelpContentStatus} from '../../models/help-content-status.enum';
import {HelpAsset} from '../../models/help-asset.model';
import {HelpLink} from '../../models/help-link.model';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {AssetManagerCacheService} from '../asset-manager-cache.service';

@Component({
  selector: 'lc-help-context-nav',
  templateUrl: './help-context-nav.component.html',
  styleUrls: ['./help-context-nav.component.scss']
})

export class HelpContextNavComponent implements OnDestroy {

  public _helpContextMap: HelpContextMap;
  public helpContentStatus = HelpContentStatus;
  public categories: Array<string>;
  public helpLinks: HelpLink[] = [];
  public assetList: HelpAsset[] = [];
  public selectedAssetFormat: HelpAssetFormat;
  public selectedAssetFormatID: string;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public viewAll: boolean = false;
  @Input() public ht: number;
  @Input() public allowUnselect: boolean;

  @Output() public selectionChange: EventEmitter<HelpLink> = new EventEmitter<HelpLink>();

  constructor(private logger: LoggerService,
              private assetManagerCacheService: AssetManagerCacheService,
              private helpCenterService: HelpCenterService) {

    this.helpCenterService.revisitContent$.pipe(takeUntil(this.destroy$)).subscribe((helpLink) => {
      const helpAssetFormat = (helpLink) ? helpLink.helpAssetFormat : null;
      this.selectedAssetFormatID = (helpAssetFormat) ? helpAssetFormat.id : '';
    });

  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();  }

  @Input()
  set selection(assetFormat: HelpAssetFormat) {
    this.selectedAssetFormat = assetFormat;
    this.selectedAssetFormatID = (assetFormat) ? assetFormat.id : null;
  }

  @Input()
  set helpContextMap(map: HelpContextMap) {
    this._helpContextMap = map;
    this.helpLinks = (this._helpContextMap) ? this._helpContextMap.helpLinks : [];
    this.categories = (this._helpContextMap) ? this._helpContextMap.categories : [];
  }

  public select(link: HelpLink) {
    const helpAssetFormat = (link) ? link.helpAssetFormat : null;

    if (this.selectedAssetFormat && link && helpAssetFormat && (helpAssetFormat.id === this.selectedAssetFormat.id)) {
      // Clicking on the selected content un-selects it.
      if (this.allowUnselect) {
        this.selectedAssetFormat = null;
        this.selectedAssetFormatID = null;
        this.selectionChange.emit(link);
      }
    } else {
      this.selectedAssetFormat = helpAssetFormat;
      this.selectedAssetFormatID = (helpAssetFormat) ? helpAssetFormat.id : null;
      this.selectionChange.emit(link);
    }
  }
}
