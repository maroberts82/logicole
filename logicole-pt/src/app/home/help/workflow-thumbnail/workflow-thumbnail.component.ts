import {AfterViewInit, Component, Input, ViewChild} from '@angular/core';
import {BpmnComponent} from '../help-center/workflow/bpmn/bpmn.component';
import {Step} from '../help-center/sxs/models/step.model';
import {LoggerService} from '@lc-logger-service';

@Component({
  selector: 'lc-workflow-thumbnail',
  templateUrl: './workflow-thumbnail.component.html',
  styleUrls: ['./workflow-thumbnail.component.scss']
})
export class WorkflowThumbnailComponent implements AfterViewInit {

  public w: number;
  public ht: number;
  public bpmnBehaviorData: any;
  public _maxSize: number;
  public pendingOverrides: string[];
  @Input() public bpmnXML: any;

  @ViewChild('bpmnComp') private bpmnComp: BpmnComponent;

  constructor(private logger: LoggerService) {
    this.bpmnBehaviorData = this.getDefaultBehavior();
  }

  public ngAfterViewInit() {
    // TODO Need to detect when the bpmn diagram is sized.  These are null here.
    this.logger.debug('thumbnail, ngAfterViewInit 1, diagram is ' + this.bpmnComp.diagramW + ' x ' + this.bpmnComp.diagramHt);
    this.bpmnComp.attachListener('import.done', (e) => {
      this.logger.debug('thumbnail, ngAfterViewInit 2, diagram is ' + this.bpmnComp.diagramW + ' x ' + this.bpmnComp.diagramHt);
      if (this.pendingOverrides) {
        this.overrideBehavior(this.pendingOverrides);
        this.pendingOverrides = null;
      }
    });
  }

  @Input()
  set maxSize(sz: number) {
    this._maxSize = sz;
    this.w = this._maxSize;
    this.ht = this._maxSize;
  }

  public restoreDefaultBehavior(step: Step) {
    for (let i = 0; i < step.bpmnIDs.length; i++) {
      this.bpmnComp.restoreDefaultBehavior(step.bpmnIDs[i]);
    }
  }

  public overrideBehaviorForStep(step: Step) {
    this.overrideBehavior(step.bpmnIDs);
  }

  public overrideBehavior(ids: string[]) {
    if (!this.bpmnXML) {
      this.pendingOverrides = ids;
      return;
    }
    for (let i = 0; i < ids.length; i++) {
      const behavior = {style: 'stdFocus'};
      this.bpmnComp.overrideBehavior(ids[i], behavior);
    }
  }

  public getDefaultBehavior() {
    const o = {
      'diagram': {
        'stroke': 'black',
        'fill': 'white'
      },
      'namedElementStyles': [
        {
          'name': 'stdFocus',
          'strokeWidth': 4,
          'stroke': 'white',
          'fill': '#555555',
          'color': 'white'
        },
      ],
      'overlayStyles': [],
      'components': []
    };

    return JSON.stringify(o, null, 0);
  }

}
