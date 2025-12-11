import {ElementStateData} from './element-state-data.model';
import {OverlayData} from './overlay-data.model';
import {ElementBehavior} from './element-behavior.model';
import {LoggerService} from '@lc-logger-service';
import {IBpmnDiagram} from './i-bpmn-diagram';
import {IBpmnElement} from './i-bpmn-element';
import {StyleSet} from './style-set.model';

export class BpmnElement implements IBpmnElement {

  public debug: boolean;
  public type: any;
  public id: string;
  public diagram: IBpmnDiagram;
  public selected: boolean = false;
  public hover: boolean = false;
  public width: number;
  public height: number;
  public elemBehavior: string;
  public handler: ElementBehavior;
  public overlay: OverlayData;
  public element: any;
  public gfx: any;
  public dfltOverlay: OverlayData;
  public currentState: ElementStateData;
  private overrideState: ElementStateData;

  public logger: LoggerService;

  // TODO Try to eliminate confusion caused by having both overlay and dfltOverlay.
  // TODO Try to eliminate need for diagram property
  constructor(id: string, diagram: IBpmnDiagram, data: any) {
    this.logger = diagram.logger;
    this.id = id;
    this.diagram = diagram;

    this.elemBehavior = (data && data.elemBehavior) ? data.elemBehavior : 'default';
    this.handler = ElementBehavior.getInstance(this.elemBehavior, this);

    this.overlay = this.createOverlay((data && data.overlay) ? data.overlay : {});
    this.dfltOverlay = (data && data.overlay) ? this.createOverlay(data.overlay) : null;
  }

  public setElement(_e) {
    if (_e) {
      this.element = _e.element;
      this.type = _e.element.type;
      if (!this.width || !this.height) {
        this.width = _e.element.width;
        this.height = _e.element.height;
      }
      this.gfx = _e.gfx;
      this.applyState();
    } else {
      this.logger.debug('setElement called with _e = ' + _e);
    }
  }

  public handleEvent(eventType, e) {
    // e.element = the model element
    // e.gfx = the graphical element
    this.gfx = e.gfx;

    if (eventType === 'element.click') {
      this.diagram.componentClicked(this.id);
    } else if (eventType === 'element.hover') {
      this.hover = true;
    } else if (eventType === 'element.out') {
      this.hover = false;
    }
    this.applyState();
  }

  public setSelected(val) {
    if (this.selected === val) {
      // No change.
      return;
    }
    this.selected = val;
    this.applyState();
  }

  public applyState() {
    if (this.overrideState) {
      this.setElementState(this.overrideState);
    } else if (this.handler) {
      this.handler.applyState(this);
    } else {
      // Added this so that thumbnail restoreDefaultState will re-render.
      this.fireUpdateEvent();
    }
  }

  public reapplyCurrentState() {
    if (this.overrideState) {
      this.setElementState(this.overrideState);
    } else if (this.currentState) {
      this.setElementState(this.currentState);
    } else {
      // Added this so that thumbnail restoreDefaultState will re-render.
      this.fireUpdateEvent();
    }
  }

  // Added for thumbnail support
  public restoreDefaultBehavior() {
    this.overrideState = null;
    this.applyState();
  }

  // Added for thumbnail support
  public overrideBehavior(newBehavior: any) {
    this.overrideState = this.createElementStateData(newBehavior);
    this.applyState();
  }

  public updateDfltBehavior(data: any) {
    if (this.elemBehavior === 'default') {
      this.handler = ElementBehavior.getInstance(data.elemBehavior, this);
    }
  }

  public fireUpdateEvent() {
// TODO event is deprecated, but null seems to work. Need to watch this.
//    this.diagram.viewer.fireUpdateEvent(event, this.gfx, this.element, null);
    this.diagram.fireUpdateEvent(this.gfx, this.element, null);
  }

  public createElementStateData(stateData: any): ElementStateData {
    const styleSet: StyleSet = this.diagram.bpmnBehaviorData.getBpmnElemStyleSet(stateData.style)
    const overlay = this.createOverlay(stateData.overlay);
    return new ElementStateData(stateData, styleSet, overlay);
  }

  public setElementState(state: ElementStateData) {
    this.diagram.fireUpdateEvent(this.gfx, this.element, state.elemStyle);
    return this._showOverlay(state);
  }

  public removeOverlay(elemState: ElementStateData) {
    if (elemState.overlay) {
      this._removeOverlay(elemState.overlay);
    }
    if (this.dfltOverlay && elemState.showDfltOverlay) {
      this._removeOverlay(this.dfltOverlay);
    }
  }

  private _showOverlay(state: ElementStateData): boolean {
    if (state.overlay) {
      return !!this._dislayOverlay(state.overlay);
    }
    if (this.dfltOverlay && state.showDfltOverlay) {
      return !!this._dislayOverlay(this.dfltOverlay);
    }
    return !!(state.overlay);
  }

  // See: https://github.com/bpmn-io/bpmn-js-examples/blob/master/overlays/app/app.js
  // TODO Look at line 17756 (_updateOverlay())

  private _dislayOverlay(overlayData: OverlayData) {
    if (overlayData.overlayID) {
      // console.log('WARNING: Showing overlay but overlayID already set - skipping.');
      return;
    }

    if (overlayData.txt !== '') {
      const diagramScale = this.diagram.currentScale;
      const scale = (diagramScale > 1);
      overlayData.computeTopLeft(this.diagram.currentScale, this.width, this.height);
      const position = {top: overlayData.top, left: overlayData.left};
      const htStyle = (overlayData.height === 'auto') ? '' : ' height: ' + overlayData.height + 'px;';
      overlayData.txtWrapper = '<div class="lc-overlay ' + overlayData.styleSet.name + '" style="width: ' + overlayData.width + 'px;' + htStyle + '" >' + overlayData.txt + '</div>';
      overlayData.overlayID = this.diagram.addOverlay(this.id, {
        position: position,
        scale: scale,
        html: overlayData.txtWrapper
      });
    }
    return overlayData.overlayID;
  }

  private _removeOverlay(overlayData: OverlayData) {
    if (overlayData.overlayID) {
      this.diagram.removeOverlay(overlayData.overlayID);
      overlayData.overlayID = null;
    }
  }

  private createOverlay(data: any): OverlayData {
    let overlay: OverlayData;
    if (data) {
      const overlayStyleName = (data.style) ? data.style : 'stdOverlay';
      const overlayStyleSet = (this.diagram && this.diagram.bpmnBehaviorData) ? this.diagram.bpmnBehaviorData.getOverlayStyleSet(overlayStyleName) : null;
      overlay = new OverlayData(data, overlayStyleSet);
    }
    return overlay;
  }

}
