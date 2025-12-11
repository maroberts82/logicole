import {Component, Input, OnDestroy, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkflowService} from './workflow.service';
import {ZoomControlComponent} from '../../zoom-control/zoom-control.component';
import {BpmnComponent} from './bpmn/bpmn.component';
import {LoggerService} from '@lc-logger-service';
import {takeUntil} from 'rxjs/operators';
import {HelpUtil} from '../../models/help-util';
import {HelpResourceCacheService} from '../help-resource-cache.service';
import {HelpFileType} from '../../models/help-file-type.enum';
import {HelpContentType} from '../../models/help-content-type.enum';
import {BpmnBehaviorData} from './models/bpmn-behavior-data.model';
import {HelpAssetFormat} from '../../models/help-asset-format.model';
import {DisplayMode} from '../../models/display-mode.enum';
import {AssetManager} from '../../models/asset-manager';
import {HelpLink} from '../../models/help-link.model';

@Component({
  selector: 'lc-workflow',
  templateUrl: './workflow.component.html',
  styleUrls: ['./workflow.component.scss']
})
export class WorkflowComponent implements OnDestroy {

  public static nextID: number = 1;

  public id: number = WorkflowComponent.nextID++;
  public ht: number;
  public w: number;
  public headerHt: number;
  public diagramHt: number;
  public assetMgr: AssetManager;
  public _helpAssetFormat: HelpAssetFormat;
  public bpmnBehaviorData: BpmnBehaviorData;
  public bpmnXMLStr: string;
  public helpFileType = HelpFileType;
  public wfTitle: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public displayMode: DisplayMode = DisplayMode.BEST_PUB;

  @ViewChild('zoomControl', {static: true}) private zoomControl: ZoomControlComponent;
  @ViewChild('lcBpmn') public lcBpmn: BpmnComponent;

  constructor(private logger: LoggerService,
              private helpResourceCacheService: HelpResourceCacheService,
              public workflowService: WorkflowService) {

    this.headerHt = 35;

    workflowService.setZoom$.pipe(takeUntil(this.destroy$)).subscribe(
      percentZoom => {
        this.zoomControl.setSliderValue(percentZoom);
      }
    );
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  @Input()
  set helpLink(helpLink: HelpLink) {
    this.assetMgr = (helpLink) ? helpLink.assetMgr : null;
    this._helpAssetFormat = (helpLink) ? helpLink.helpAssetFormat : null;
    this.workflowService.setHelpAssetFormat(this._helpAssetFormat);
    this.bpmnXMLStr = null;
    this.getFiles();
  }

  private getFiles() {
    if (this.assetMgr && this._helpAssetFormat && (this._helpAssetFormat.formatType === HelpContentType.WF)) {
      this.helpResourceCacheService.getFileContents(this.assetMgr, this._helpAssetFormat, this.helpFileType.XML).pipe(takeUntil(this.destroy$)).subscribe((data) => {
        if (data && (data.length === 0)) {
          this.logger.warn('Content XTML file for id \'' + this._helpAssetFormat.id + '\' appears to be missing or zero length.');
        }
        if (data) {
          this.bpmnXMLStr = HelpUtil.bin2String(data);
        }
      });

      this.helpResourceCacheService.getFileContents(this.assetMgr, this._helpAssetFormat, this.helpFileType.JSON).pipe(takeUntil(this.destroy$)).subscribe((data) => {
        if (data && (data.length === 0)) {
          this.logger.warn('Content JSON file for id \'' + this._helpAssetFormat.id + '\' appears to be missing or zero length.');
        }
        if (data) {
          const obj = HelpUtil.parseJSONStr(HelpUtil.bin2String(data), this.logger);
          this.wfTitle = obj.wfTitle;
          this.bpmnBehaviorData = new BpmnBehaviorData(obj);
        }
      });
    } else {
      this.logger.debug('workflow component helpContent cannot be null.');
    }
  }

  @Input()
  set totalHt(ht: number) {
    this.ht = ht;
    this.diagramHt = this.ht - this.headerHt - 12;
  }

  @Input()
  set totalWidth(w: number) {
    this.w = w;
  }

}
