import {IBpmnDiagram} from './i-bpmn-diagram';
import {LoggerService} from '@lc-logger-service';
import {OverlayData} from './overlay-data.model';
import {ElementStateData} from './element-state-data.model';

export interface IBpmnElement {
  gfx: any;
  element: any;
  hover: boolean;
  selected: boolean;
  logger: LoggerService;
  id: string;
  diagram: IBpmnDiagram;
  dfltOverlay: OverlayData;
  height: number;
  width: number;
  currentState: ElementStateData;
  reapplyCurrentState();
  fireUpdateEvent();
  createElementStateData(stateData: any): ElementStateData;
  setElementState(elemState: ElementStateData);
  removeOverlay(elemState: ElementStateData);
}
