import {Component, ElementRef, Input, OnDestroy, ViewChild} from '@angular/core';
import {HelpCenterService} from '../help-center.service';
import {HtmlComponent} from '../html/html.component';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {HelpHistoryService} from '../help-history.service';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {HelpContentType} from '../../models/help-content-type.enum';
import {AssetManager} from '../../models/asset-manager';
import {ReleaseMode} from '../../models/release-mode.enum';
import {DisplayMode} from '../../models/display-mode.enum';
import {Release} from '../../models/release.model';
import {HelpLink} from '../../models/help-link.model';

@Component({
  selector: 'lc-help-center-content',
  templateUrl: './help-center-content.component.html'
})
export class HelpCenterContentComponent implements OnDestroy {

  public displayedHelpLink: HelpLink;
  public _assetMgr: AssetManager;
  public helpAssetFormat: HelpAssetFormat;
  public helpContentType = HelpContentType;
  public suppressBtnType: string;
  public canPrint: boolean;

  @Input() public release: Release;
  @Input() public releaseMode: ReleaseMode;
  @Input() public displayMode: DisplayMode;
  @Input() public contentWidth: number;
  @Input() public toolbarHt: number;
  @Input() public contentHt: number;

  @ViewChild('hcContentArea') private hcContentArea: ElementRef;
  @ViewChild('lcHTMLComponent') public lcHTMLComponent: HtmlComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              public helpHistoryService: HelpHistoryService,
              public helpCenterService: HelpCenterService) {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set helpLink(helpLink: HelpLink) {
    this.displayedHelpLink = helpLink;
    this._assetMgr = (helpLink) ? helpLink.assetMgr : null;
    this.helpAssetFormat = (helpLink) ? helpLink.helpAssetFormat : null;
    this.suppressBtnType = (this.helpAssetFormat) ? this.helpAssetFormat.formatType : '';
    this.canPrint = (this.helpAssetFormat && this.helpAssetFormat.formatType === HelpContentType.HTML);
  }

  public focus() {
    if (this.hcContentArea) {
      this.hcContentArea.nativeElement.focus();
    }
  }

  public print() {
    this.logger.debug('print content . . . ');
    const printContents = this.getPrintableContent();
    if (!printContents) {
      this.logger.warn('No printable content for print request.');
      this.notificationService.warningMsg('No printable content found for this page.');
      return;
    }
    const printWindow = window.open('', '_blank', 'top=0,left=0,height=100%,width=auto');
    printWindow.document.open();
    printWindow.document.write(`
      <html>
        <head>
          <title>${this._assetMgr.name}</title>
          <style>
          //........Customized style.......
          </style>
        </head>
    <body onload="window.print();">${printContents}</body>
      </html>`
    );
    printWindow.document.close();
  }

  private getPrintableContent() {
    if (this.lcHTMLComponent) {
      return this.lcHTMLComponent.getPrintableContent();
    }
    const details = (this._assetMgr) ? '\'' + this._assetMgr.name + '\' (' + this._assetMgr.assetId + ')' : 'no asset manager';
    this.logger.warn('getPrintableContent was requested for non-HTML content: ' + details);
    return null;
  }

}
