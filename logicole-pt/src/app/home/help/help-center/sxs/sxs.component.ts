import {Component, ElementRef, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {SxsService} from './sxs.service';
import {StepByStep} from './models/step-by-step.model';
import {Step} from './models/step.model';
import {ZoomControlComponent} from '../../zoom-control/zoom-control.component';
import {WorkflowThumbnailComponent} from '../../workflow-thumbnail/workflow-thumbnail.component';
import {ViewPortComponent} from '../../view-port/view-port.component';
import {StepContentComponent} from './step-content/step-content.component';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {HelpCenterService} from '../help-center.service';
import {HelpUtil} from '../../models/help-util';
import {LoggerService} from '@lc-logger-service';
import {SplitPanelBounds} from '../../models/split-panel-bounds.model';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {HelpContentType} from '../../models/help-content-type.enum';
import {HelpFileType} from '../../models/help-file-type.enum';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {AssetManager} from '../../models/asset-manager';
import {HelpLink} from '../../models/help-link.model';

@Component({
  selector: 'lc-sxs',
  templateUrl: './sxs.component.html',
  styleUrls: ['./sxs.component.scss']
})
export class SXSComponent implements OnInit, OnDestroy {

  public w: number;
  public sxs: StepByStep;
  public bpmnXMLStr: string;
  public currentStep: Step;
  public currentIdx: number;
  public stepContentComponent: StepContentComponent;
  public splitBounds: SplitPanelBounds;
  public assetMgr: AssetManager;
  public _helpAssetFormat: HelpAssetFormat;
  public helpFileType = HelpFileType;
  private _totalHt: number = 400;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public hdrHt: number = 24;

  @ViewChild('workflowComp') public workflowComp: WorkflowThumbnailComponent;
  @ViewChild('viewPort', {static: true}) public viewPort: ViewPortComponent;
  @ViewChild('zoomControl', {static: true}) public zoomControl: ZoomControlComponent;

  @ViewChild('splitPanel', {static: true}) private splitPanel: ElementRef;
  @ViewChild('topPanel', {static: true}) private topPanel: ElementRef;
  @ViewChild('bottomPanel', {static: true}) private bottomPanel: ElementRef;

  constructor(private logger: LoggerService,
              public sxsService: SxsService,
              private helpResourceCacheService: HelpResourceCacheService,
              public helpCenterService: HelpCenterService) {
  }

  public ngOnInit() {
    // Note:  It would seem more appropriate to place this in ngAfterViewInit() or
    // ngAfterViewChecked() to guarantee that this.viewPort is set.  However doing so
    // causes the StepContentComponent dynamically loaded into the viewPort to throw
    // an "expressionchangedafterithasbeencheckederror".
    // See: https://blog.angularindepth.com/everything-you-need-to-know-about-the-expressionchangedafterithasbeencheckederror-error-e3fd9ce7dbb4
    // It states:
    //  "Although the documentation states the ViewChild is available only after ngAfterViewInit,
    //  it populates the children when creating a view and so they are available earlier."
    // Moving the initialization code to ngOnInit() seemed to fix the problem.
    if (this.viewPort && this.viewPort.loadComponent) {
      this.viewPort.loadComponent(StepContentComponent);
      this.stepContentComponent = this.viewPort.viewPortContent as StepContentComponent;
    }

    this.sxsService.currentStep$.pipe(takeUntil(this.destroy$)).subscribe(
      step => {
        this.setCurrentStep(step);
      }
    );
    this.sxsService.setZoom$.pipe(takeUntil(this.destroy$)).subscribe(
      data => {
        if (this.zoomControl) {
          this.zoomControl.setSliderValue(data);
        }
      }
    );

    this.splitBounds = new SplitPanelBounds(this.logger, this.splitPanel, this.topPanel, this.bottomPanel);
    this.setSplitPanelHt();
    this.setCurrentStep(this.sxsService.currentStep);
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
    this.sxsService.helpAssetFormat = this._helpAssetFormat;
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
    keyboardEvent.preventDefault();
    keyboardEvent.stopPropagation();
    if (keyboardEvent.key === 'ArrowUp') {
      this.splitBounds.shiftDivider(10);
    } else if (keyboardEvent.key === 'ArrowDown') {
      this.splitBounds.shiftDivider(-10);
    }
  }

  private getFiles() {
    if (this.assetMgr && this._helpAssetFormat && (this._helpAssetFormat.formatType === HelpContentType.SXS)) {
      this.helpResourceCacheService.getFileContents(this.assetMgr, this._helpAssetFormat, this.helpFileType.JSON).pipe(takeUntil(this.destroy$)).subscribe((data) => {
        if (data && (data.length === 0)) {
          this.logger.warn('Content JSON file for id \'' + this._helpAssetFormat.id + '\' appears to be missing or zero length.');
        }
        if (data) {
          const jsonStr = HelpUtil.bin2String(data);
          this.setStepByStep(new StepByStep(HelpUtil.parseJSONStr(jsonStr, this.logger)));
        }
      });
    }
  }

  private getBPMNXML(id: string) {
// TODO Fix BPMN display for SXS

//    const helpAssetFormat = new HelpAssetFormat();
//    helpAssetFormat.id = id;
//    helpAssetFormat.formatType = HelpContentType.WF;
//    this.helpResourceCacheService.getFileContents(helpAssetFormat, this.helpFileType.XML).pipe(takeUntil(this.destroy$)).subscribe((data) => {
//      if (data && (data.length === 0)) {
//        this.logger.warn('Content XML file for id \'' + helpAssetFormat.id + '\' appears to be missing or zero length.');
//      }
//      if (data) {
//        this.bpmnXMLStr = HelpUtil.bin2String(data);
//      }
//    });
  }


  private setStepByStep(sxs: StepByStep) {
    this.sxsService.setSXS(this.assetMgr, sxs);
    this.sxs = sxs;
    if (this.sxs && this.sxs.workflowID) {
      this.getBPMNXML(this.sxs.workflowID);
    }
    this.sxsService.setStepIdx(0);
  }

  private setCurrentStep(step: Step) {
    if (this.currentStep && this.workflowComp) {
      this.workflowComp.restoreDefaultBehavior(this.currentStep);
    }
    this.currentIdx = (step) ? step.idx : -1;
    this.currentStep = step;

    if (this.stepContentComponent) {
      this.stepContentComponent.currentStep = this.currentStep;
    }
    if (this.currentStep && this.workflowComp && this.workflowComp.overrideBehaviorForStep) {
      this.workflowComp.overrideBehaviorForStep(this.currentStep);
    }
  }
}
