import {BpmnComponent} from '../bpmn/bpmn.component';
import {BpmnElement} from './bpmn-element.model';
import {ElementStateData} from './element-state-data.model';

export class StickyOverlayMgr {

  public currentOverlayElem: BpmnElement;

  constructor(bpmnComponent: BpmnComponent) {

  }


  public applyState(bpmnElem: BpmnElement, state: ElementStateData) {
  }


  public closeOverlay() {
//    this.currentOverlayElem.closeStickyOverlay();
  }

  public overlayOpened(bpmnElem: BpmnElement) {
    if (this.currentOverlayElem && (this.currentOverlayElem !== bpmnElem)) {
      this.closeOverlay();
    }
    this.currentOverlayElem = bpmnElem;
  }


}
