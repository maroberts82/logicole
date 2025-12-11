import {Subject} from 'rxjs';
import {StyleChangeEvent} from '../../models/style-change-event';
import {HelpAssetFormat} from '../../models/help-asset-format.model';

export class WorkflowServiceMock {

  private bpmnEventSource: Subject<any> = new Subject<any>();
  private setZoomSource: Subject<number> = new Subject<number>();
  private styleChangeSource: Subject<StyleChangeEvent> = new Subject<StyleChangeEvent>();

  public bpmnEvent$ = this.bpmnEventSource.asObservable();
  public setZoom$ = this.setZoomSource.asObservable();
  public styleChange$ = this.styleChangeSource.asObservable();

  constructor() {
  }

  public setHelpAssetFormat(helpAssetFormat: HelpAssetFormat) {
  }

  public setZoom(percentZoom: number) {
  }

  public publishEvent(e, event, comp) {
  }

  public styleChanged(changeType: string, setType: string, setParam: string, attrName: string, attrValue: string) {
  }

}
