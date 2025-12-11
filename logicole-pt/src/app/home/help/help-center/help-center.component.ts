import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {HelpCenterService} from './help-center.service';
import {Subject} from 'rxjs';
import {HelpContextMap} from '../models/help-context-map.model';
import {Bounds} from '../models/bounds.model';
import {Constants} from '../models/constants.model';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterContentComponent} from './help-center-content/help-center-content.component';
import {takeUntil} from 'rxjs/operators';
import {HelpToc} from '../models/help-toc.model';
import {HelpUtil} from '../models/help-util';
import {TreeNode} from '@circlon/angular-tree-component';
import {LoginService, NotificationService} from '@lc-services/*';
import {Organization, Role} from '@lc-app-models';
import {HelpContentStatus} from '../models/help-content-status.enum';
import {HelpHistoryService} from './help-history.service';
import {AssetManagerCacheService} from './asset-manager-cache.service';
import {HelpLink} from '../models/help-link.model';
import {DisplayMode} from '../models/display-mode.enum';
import {SpecialKeyService} from './special-key.service';
import {ReleaseMode} from '../models/release-mode.enum';
import {Release} from '../models/release.model';
import {IHelpWindow} from './i-help-window';
import {HelpCenterInitService} from './help-center-init.service';

@Component({
  selector: 'lc-help-center',
  templateUrl: './help-center.component.html',
  styleUrls: ['./help-center.component.scss']
})
export class HelpCenterComponent implements IHelpWindow, OnInit, OnDestroy {
  public b: Bounds;
  public title: string = 'LogiCole Help Center';
  public hidden: boolean;

  public navMode: string = 'CONTEXT';
  public hideContextMap: boolean;
  public pubMap: HelpContextMap;
  public devMap: HelpContextMap;
  public masterContextMap: HelpContextMap;
  public configuredContextMap: HelpContextMap;

  public dfltHelpToc: HelpToc;
  public helpToc: HelpToc;
  public displayedHelpLink: HelpLink;
  public displayType: string;
  public helpContentStatus = HelpContentStatus;
  public STATE_MAXIMIZED: number = Bounds.STATE_MAXIMIZED;
  public hcOpenInWindow: boolean = false;
  private currentContext: string;
  private dfltAssetId: string;
  private dfltFormatType: string;
  private goToDfltPending: boolean;


  // Properties for controlling Reviewer view
  public reviewOrgId: string = Constants.ANY_ORG;
  public reviewRoleId: string = Constants.ANY_ROLE;
  public reviewRelease: Release;
  public showRelease: Release;
  public releaseMode: ReleaseMode = ReleaseMode.DEFAULT;
  public displayMode: DisplayMode = DisplayMode.BEST_PUB;
  public viewOrgIds: Array<string> = [];
  public viewRoleIds: Array<string> = [];
  public helpUtil = HelpUtil;

  @ViewChild('hcTitlebar') private hcTitlebar: ElementRef;
  @ViewChild('topicsBtn') private topicsBtn: ElementRef;
  @ViewChild('hcContentComponent') public hcContentComponent: HelpCenterContentComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              private helpHistoryService: HelpHistoryService,
              private assetManagerCacheService: AssetManagerCacheService,
              private specialKeyService: SpecialKeyService,
              public helpCenterInitService: HelpCenterInitService,
              public helpCenterService: HelpCenterService) {

  }

  public ngOnInit() {
    this.b = new Bounds(this.logger, this.helpCenterService.standAlone);

    if (this.helpCenterService.standAlone) {
      this.show();
      this.navMode = 'TOC';
    }

    this.helpCenterService.openHelp$.pipe(takeUntil(this.destroy$)).subscribe(
      state => {
        this.setContextAndOpen(state);
      }
    );

    this.helpCenterService.selectedContent$.pipe(takeUntil(this.destroy$)).subscribe(
      // TOC selections come in here.  HelpContextMap selections come in through goToLink()
      (helpLink) => {
        this.goToLink(helpLink);
      }
    );

    this.helpCenterService.revisitContent$.pipe(takeUntil(this.destroy$)).subscribe(
      // Back/Forward selections come in here.
      (helpLink) => {
        this.goToLinkNoHistory(helpLink);
      }
    );

    this.helpCenterService.setHelpToc$.pipe(takeUntil(this.destroy$)).subscribe(
      // Back/Forward selections come in here.
      (helpToc) => {
        this.setHelpToc(helpToc);
      }
    );

    this.b.stateChange$.pipe(takeUntil(this.destroy$)).subscribe((state) => {
      this.helpCenterService.maximized = (state === Bounds.STATE_MAXIMIZED);
    });

    this.helpCenterInitService.notifyTocReady().pipe(takeUntil(this.destroy$)).subscribe(() => {
      this.reviewRelease = HelpUtil.currentRelease;
      this.showRelease = HelpUtil.currentRelease;
      this.createDfltHelpToc();
    });

    this.b.init();
    this.hidden = true;
    this.specialKeyService.registerComponent(this);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
    this.b.destroy();
  }

  private setContextAndOpen(context: string) {
    this.currentContext = context;
    this.showRelease = (this.showRelease) ? this.showRelease : HelpUtil.currentRelease;

    const status: number = (this.helpCenterService.canReviewContent || this.helpCenterService.canReviewContent) ? Constants.PUB_OR_DEV : Constants.PUB_ONLY;

    this.helpCenterService.getContextMapList(context, false, status).pipe(takeUntil(this.destroy$)).subscribe((mapArr) => {
      this.pubMap = mapArr[0];
      this.devMap = mapArr[1];
      this.updateNav();

      const firstContextMapLink: HelpLink = (this.configuredContextMap) ? this.configuredContextMap.getFirstLink() : null;
      if (firstContextMapLink) {
        this.displayedHelpLink = firstContextMapLink;
      }

      this.show();
      //TODO Revisit.  Try to do this without a timeout.
      setTimeout(() => { this.focusTop(); }, 100);
    });
  }

  public onDividerKeyUp($event) {
    const keyboardEvent: KeyboardEvent = <KeyboardEvent>$event;
    if (keyboardEvent.key === 'ArrowLeft') {
      this.b.moveDivider(-10);
    } else if (keyboardEvent.key === 'ArrowRight') {
      this.b.moveDivider(10);
    }
  }

  public shiftHorizontal(pixels: number) {
    this.b.shiftHorizontal(pixels);
  }
  public shiftVertical(pixels: number) {
    this.b.shiftVertical(pixels);
  }
  public adjustHeight(pixels: number) {
    this.b.adjustHeight(pixels);
  }
  public adjustWidth(pixels: number) {
    this.b.adjustWidth(pixels);
  }

  public focusTop() {
    if (this.hcTitlebar) {
      this.hcTitlebar.nativeElement.focus();
    }
  }

  public focusNav() {
    if (this.topicsBtn) {
      this.topicsBtn.nativeElement.focus();
    }
  }

  public focusContent() {
    if (this.hcContentComponent) {
      this.hcContentComponent.focus();
    }
  }

  private checkUser() {
    this.helpCenterService.checkCurrentUser();
    const reviewerMode: boolean = (this.helpCenterService.canReviewContent || this.helpCenterService.canEditContent);
    this.b.setShowFooter(reviewerMode);
    if (reviewerMode) {
      this.viewOrgIds = (this.reviewOrgId && (this.reviewOrgId !== Constants.ANY_ORG)) ? [this.reviewOrgId] : [];
      this.viewRoleIds = (this.reviewRoleId && (this.reviewRoleId !== Constants.ANY_ROLE)) ? [this.reviewRoleId] : [];
    } else {
      this.viewOrgIds = this.helpCenterService.ancestryOrgIds;
      this.viewRoleIds = this.helpCenterService.userRoleIds;
    }
  }

  public show() {
    this.showRelease = (this.showRelease) ? this.showRelease : HelpUtil.currentRelease;
    this.checkUser();
    this.b.show((this.helpCenterService.standAlone) ? Bounds.STATE_MAXIMIZED : null);
    this.hcOpenInWindow = !this.helpCenterService.standAlone;
    this.setOpeningContent();
  }

  public hide() {
    // Set navMode back to 'CONTEXT' so we will open to the context map if it is available.
    this.navMode = 'CONTEXT';
    this.b.hide();
    this.hcOpenInWindow = false;
  }

  public onResize() {
    this.b.windowResized();
  }

  public onShowContextClick() {
    this.navMode = 'CONTEXT';
  }

  public onShowTOCClick() {
    this.navMode = 'TOC';
  }

  private goToNullContent() {
    this.displayedHelpLink = null;
  }

  public onContextMapLinkClick(helpLink: HelpLink) {
    this.goToLink(helpLink);
  }

  public goToLink(helpLink: HelpLink) {
    this.helpHistoryService.addToHistory(helpLink);
    this.goToLinkNoHistory(helpLink);
  }

  public goToLinkNoHistory(helpLink: HelpLink) {
    this.displayedHelpLink = helpLink;
    this.show();
  }


  public onTocNodeClick(node: TreeNode) {
    if (node && node.data) {
      if (node.data.assetId) {
        this.viewAssetByIdAndFormat(node.data.assetId, node.data.formatType);
      } else {
        this.goToNullContent();
      }
    }
  }

  private setOpeningContent() {
    if (!this.displayedHelpLink) {
      this.goToDefaultContent();
    }
  }

  private goToDefaultContent() {
    if (this.dfltAssetId) {
      this.viewAssetByIdAndFormat(this.dfltAssetId, this.dfltFormatType);
      this.goToDfltPending = false;
    } else {
      this.goToDfltPending = true;
    }
  }

  private viewAssetByIdAndFormat(assetId: string, formatType: string) {
    if (assetId) {
      this.assetManagerCacheService.getHelpLink(assetId, formatType, this.showRelease, ReleaseMode.DEFAULT, this.displayMode).pipe(takeUntil(this.destroy$)).subscribe((helpLink) => {
        this.goToLink(helpLink);
      });
    } else {
      this.goToNullContent();
    }
  }

  private setDefaultAssetId(id: string) {
    this.dfltAssetId = id;
    if (this.goToDfltPending && this.dfltAssetId) {
      this.goToDefaultContent();
    } else {
      this.goToDfltPending = false;
    }
  }

  public onReviewReleaseChanged(release: Release) {
    this.reviewRelease = release;
    this.showRelease = (this.reviewRelease) ? this.reviewRelease : HelpUtil.currentRelease;
    this.updateNav();
  }

  public onReviewOrgChanged(org: Organization) {
    this.reviewOrgId = (org) ? org.id : Constants.ANY_ORG;
    this.viewOrgIds = (org && org.id !== Constants.ANY_ORG) ? org.ancestry.split(',') : [];
    this.updateNav();
  }

  public onReviewRoleChanged(role: Role) {
    this.reviewRoleId = (role) ? role.id : Constants.ANY_ROLE;
    this.viewRoleIds = (role && role.id !== Constants.ANY_ROLE) ? [ this.reviewRoleId ] : [];
    this.updateNav();
  }

  public onDevPubChanged(event) {
    this.displayMode = (event === DisplayMode.BEST_PUB) ? DisplayMode.BEST_PUB : DisplayMode.BEST_DEV_OR_PUB;
    this.updateNav();
  }

  public setHelpToc(helpToc: HelpToc) {
    this.helpToc = (helpToc) ? helpToc : this.dfltHelpToc;
  }

  private updateNav() {
    // TODO Only need to update TOC when Org changes
    this.setHelpContextMap();
    this.createDfltHelpToc();
  }

  private createDfltHelpToc() {
    this.helpCenterService.createProdHelpToc().pipe(takeUntil(this.destroy$)).subscribe((helpToc) => {
      this.dfltHelpToc = helpToc;
      this.setHelpToc(this.dfltHelpToc);
    });
  }

  private setHelpContextMap() {
    this.masterContextMap = (this.displayMode === DisplayMode.BEST_PUB) ? this.pubMap : ((this.devMap) ? this.devMap : this.pubMap);
    this.configuredContextMap = (this.masterContextMap) ? this.masterContextMap.getConfiguredMap(this.viewOrgIds, this.viewRoleIds, this.showRelease, this.releaseMode, this.displayMode) : null;
    this.hideContextMap = (!this.configuredContextMap || this.configuredContextMap.helpLinks.length === 0);

    if (this.hideContextMap) {
      this.navMode = 'TOC';
    }
  }
}
