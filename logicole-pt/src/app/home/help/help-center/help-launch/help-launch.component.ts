import {Component, Input} from '@angular/core';
import {HelpCenterService} from '../help-center.service';
import {HelpDisplayTypeText} from '../../models/help-display-type-text.enum';
import {AssetManager} from '../../models/asset-manager';
import {HelpContentType} from '../../models/help-content-type.enum';
import {HelpLink} from '../../models/help-link.model';
import {DisplayMode} from '../../models/display-mode.enum';
import {ReleaseMode} from '../../models/release-mode.enum';
import {Release} from '../../models/release.model';

@Component({
  selector: 'lc-help-launch',
  templateUrl: './help-launch.component.html'
})
export class HelpLaunchComponent {
  public _titleAsLink: boolean;
  public _formatType: HelpContentType;
  public _releaseList: Release[];
  public _releaseMode: ReleaseMode = ReleaseMode.DEFAULT;
  public _displayMode: DisplayMode = DisplayMode.BEST_PUB;
  public _suppressType: string;
  public _assetMgr: AssetManager;
  public helpLink: HelpLink;
  public isSuppressed: boolean;
  public displayTypeText: string;
  public btnId: string;
  public iconType: string;
  public btnText: string;

  private iconMap = {};

  constructor(private helpCenterService: HelpCenterService) {
    this.iconMap[HelpContentType.SXS] = 'fa-shoe-prints';
    this.iconMap[HelpContentType.JKO] = 'fa-graduation-cap';
    this.iconMap[HelpContentType.PE] = 'fa-hand-point-right';
    this.iconMap[HelpContentType.WF] = 'fa-network-wired';
    this.iconMap[HelpContentType.VIDEO] = 'fa-film';
    this.iconMap[HelpContentType.PDF] = 'fa-file';
    this.iconMap[HelpContentType.HTML] = 'fa-globe';
    this.iconMap[HelpContentType.XW] = 'fa-walking';

    // Other Good
//    this.iconMap[this.helpDisplayType.VIDEO] = 'fa-video';
//    this.iconMap[this.helpDisplayType.HTML] = 'fa-laptop-code';

    // BAD:
//    'chart-tree-map'
//    this.iconMap[this.helpDisplayType.PE] = 'fa-hand';
//    this.iconMap[this.helpDisplayType.PE] = 'fa-hand-back-point-up';
//    this.iconMap[this.helpDisplayType.VIDEO] = 'fa-circle-play';
//    this.iconMap[this.helpDisplayType.WF] = 'fa-diagram-nested';
//    this.iconMap[this.helpDisplayType.WF] = 'fa-diagram-project';
  }

  @Input()
  set assetMgr(assetMgr: AssetManager) {
    this._assetMgr = assetMgr;
    this.init();
  }

  @Input()
  set formatType(formatType: HelpContentType) {
    this._formatType = formatType;
    this.init();
  }

  @Input()
  set suppressType(type: string) {
    this._suppressType = type;
    this.init();
  }

  @Input()
  set release(release: Release) {
    this._releaseList = [release];
    this.init();
  }

  @Input()
  set releaseList(list: Release[]) {
    this._releaseList = list;
    this.init();
  }

  @Input()
  set releaseMode(mode: ReleaseMode) {
    this._releaseMode = mode;
    this.init();
  }

  @Input()
  set displayMode(mode: DisplayMode) {
    this._displayMode = mode;
    this.init();
  }

  @Input()
  set titleAsLink(val: boolean) {
    this._titleAsLink = val;
    this.init();
  }

  private init(): void {
    if (this._assetMgr && this._releaseMode && this._displayMode && this._releaseList) {

      this.helpLink = null;
      for (const release of this._releaseList) {
        if (release) {
          if (this._titleAsLink && !this._formatType) {
            this.helpLink = HelpLink.getDefaultHelpLink(this._assetMgr, release, this._releaseMode, this._displayMode);
            this._formatType = (this.helpLink && this.helpLink.helpAssetFormat) ? HelpContentType[this.helpLink.helpAssetFormat.formatType] : null;
          } else {
            this.helpLink = HelpLink.getHelpLink(this._assetMgr, this._formatType, release, this._releaseMode, this._displayMode);
          }

          if (this.helpLink) {
            break;
          }
        }
      }

      if (this.helpLink && this.helpLink.helpAssetFormat) {
        this.isSuppressed = (this._formatType === this._suppressType);
        this.displayTypeText = HelpDisplayTypeText[this._formatType];
        this.btnText = (this._titleAsLink) ? this._assetMgr.name : '';
        this.iconType = this.iconMap[this._formatType];
        if (!this.iconType && !this.btnText) {
          this.btnText = this._formatType;
        }
      } else {
        this.isSuppressed = true;
      }
    }
  }

  public onClick() {
    if (this._formatType === HelpContentType.PDF) {
      this.helpCenterService.downloadPrintablePDF(this.helpLink.helpAssetFormat, this._assetMgr, this._displayMode);
    } else {
      this.helpCenterService.goToLink(this.helpLink);
    }
  }

}
