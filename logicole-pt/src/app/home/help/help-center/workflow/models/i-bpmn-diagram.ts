import {LoggerService} from '@lc-logger-service';
import {BpmnBehaviorData} from './bpmn-behavior-data.model';
import {StyleSet} from './style-set.model';

export interface IBpmnDiagram {
  logger: LoggerService;
  currentScale: number;
  bpmnBehaviorData: BpmnBehaviorData;
  componentClicked(id: string);
  fireUpdateEvent(gfx: any, element: any, elemStyle: StyleSet);
  addOverlay(elementId: string, data: any);
  removeOverlay(elementId: string);
  getBpmnElement(key: string, data: any, model: any);
}
