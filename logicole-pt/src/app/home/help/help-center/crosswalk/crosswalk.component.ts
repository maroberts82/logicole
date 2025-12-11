import {Component, ElementRef, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {HelpCenterService} from '../help-center.service';
import {CrosswalkService} from './crosswalk.service';
import {takeUntil} from 'rxjs/operators';
import {SplitPanelBounds} from '../../models/split-panel-bounds.model';
import {AssetManager} from '../../models/asset-manager';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {HelpContentType} from '../../models/help-content-type.enum';
import {HelpUtil} from '../../models/help-util';
import {HelpFileType} from '../../models/help-file-type.enum';
import {Subject} from 'rxjs';
import {ViewPortComponent} from '../../view-port/view-port.component';
import {ZoomControlComponent} from '../../zoom-control/zoom-control.component';
import {Crosswalk} from './models/crosswalk.model';
import {XwFeature} from './models/xw-feature.model';
import {XwImage} from './models/xw-image.model';
import {XwImageComponent} from './xw-image/xw-image.component';
import {HelpLink} from '../../models/help-link.model';

@Component({
  selector: 'lc-crosswalk',
  templateUrl: './crosswalk.component.html',
  styleUrls: ['./crosswalk.component.scss']
})
export class CrosswalkComponent implements OnInit, OnDestroy {

  public w: number;
  public crosswalk: Crosswalk;
  public currentXwFeature: XwFeature;
  public currentXwImage: XwImage;
  public currentXwFeatureIdx: number;
  public currentXwImageIdx: number;
  public xwImageComponent: XwImageComponent;
  public splitBounds: SplitPanelBounds;
  public assetMgr: AssetManager;
  public _helpAssetFormat: HelpAssetFormat;
  public helpFileType = HelpFileType;
  private _totalHt: number = 400;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public hdrHt: number = 24;

  @ViewChild('viewPort', {static: true}) public viewPort: ViewPortComponent;
  @ViewChild('zoomControl', {static: true}) public zoomControl: ZoomControlComponent;

  @ViewChild('splitPanel', {static: true}) private splitPanel: ElementRef;
  @ViewChild('topPanel', {static: true}) private topPanel: ElementRef;
  @ViewChild('bottomPanel', {static: true}) private bottomPanel: ElementRef;

  constructor(private logger: LoggerService,
              public crosswalkService: CrosswalkService,
              private helpResourceCacheService: HelpResourceCacheService,
              public helpCenterService: HelpCenterService) { }

  public ngOnInit() {
    if (this.viewPort && this.viewPort.loadComponent) {
      this.viewPort.loadComponent(XwImageComponent);
      this.xwImageComponent = this.viewPort.viewPortContent as XwImageComponent;
    }

    this.crosswalkService.currentXwFeature$.pipe(takeUntil(this.destroy$)).subscribe(
      (xwFeature) => {
        this.setXwFeature(xwFeature);
      }
    );

    this.crosswalkService.currentXwImage$.pipe(takeUntil(this.destroy$)).subscribe(
      (xwImage) => {
        this.setXwImage(xwImage);
      }
    );

    this.crosswalkService.setZoom$.pipe(takeUntil(this.destroy$)).subscribe(
      data => {
        if (this.zoomControl) {
          this.zoomControl.setSliderValue(data);
        }
      }
    );

    this.splitBounds = new SplitPanelBounds(this.logger, this.splitPanel, this.topPanel, this.bottomPanel);
    this.setSplitPanelHt();
    this.setXwFeature(this.crosswalkService.currentXwFeature);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set totalHt(ht: number) {
    this._totalHt = ht;
    this.setSplitPanelHt();
  }

  private setSplitPanelHt() {
    if (this.splitBounds) {
      this.splitBounds.maxDimension = this._totalHt - this.hdrHt;
    }
  }

  @Input()
  set totalWidth(w: number) {
    this.w = w - 10;
  }

  @Input()
  set helpLink(helpLink: HelpLink) {
    this.assetMgr = (helpLink) ? helpLink.assetMgr : null;
    this._helpAssetFormat = (helpLink) ? helpLink.helpAssetFormat : null;
    this.crosswalkService.helpAssetFormat = this._helpAssetFormat;
    this.getFiles();
  }

  public onDividerKeyDown($event) {
    const keyboardEvent: KeyboardEvent = <KeyboardEvent>$event;
    if (keyboardEvent.key !== 'Tab') {
      $event.preventDefault();
      $event.stopPropagation();
    }
  }

  public onDividerKeyUp($event) {
    const keyboardEvent: KeyboardEvent = <KeyboardEvent>$event;
    if (keyboardEvent.key === 'ArrowUp') {
      this.splitBounds.shiftDivider(10);
    } else if (keyboardEvent.key === 'ArrowDown') {
      this.splitBounds.shiftDivider(-10);
    }
  }

  private getFiles() {
    if (this.assetMgr && this._helpAssetFormat && (this._helpAssetFormat.formatType === HelpContentType.XW)) {
      this.helpResourceCacheService.getFileContents(this.assetMgr, this._helpAssetFormat, this.helpFileType.JSON).pipe(takeUntil(this.destroy$)).subscribe((data) => {
        if (data && (data.length === 0)) {
          this.logger.warn('Content JSON file for id \'' + this._helpAssetFormat.id + '\' appears to be missing or zero length.');
        }
        if (data) {
          const jsonStr = HelpUtil.bin2String(data);
          this.setCrosswalk(new Crosswalk(HelpUtil.parseJSONStr(jsonStr, this.logger)));
        }
      });
    }
  }

  private setCrosswalk(crosswalk: Crosswalk) {
    this.crosswalkService.setCrosswalk(this.assetMgr, crosswalk);
    this.crosswalk = crosswalk;
    this.crosswalkService.setCurrentXwFeature((crosswalk && crosswalk.xwFeature && (crosswalk.xwFeature.length > 0)) ? crosswalk.xwFeature[0] : null);
    this.crosswalkService.setXwImageIdx(0);
  }

  private setXwFeature(xwFeature: XwFeature) {
    this.currentXwFeatureIdx = (xwFeature) ? xwFeature.idx : -1;
    this.currentXwFeature = xwFeature;
    this.crosswalkService.setCurrentXwImage((this.currentXwFeature && this.currentXwFeature.xwImage && (this.currentXwFeature.xwImage.length > 0)) ? this.currentXwFeature.xwImage[0] : null);
  }

  private setXwImage(cxImage: XwImage) {
    this.currentXwImageIdx = (cxImage) ? cxImage.idx : -1;
    this.currentXwImage = cxImage;
    if (this.xwImageComponent) {
      this.xwImageComponent.currentXwImage = this.currentXwImage;
    }
  }

}
