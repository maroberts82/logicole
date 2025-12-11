import {Injectable} from '@angular/core';
import {Subject} from 'rxjs';
import {HelpCenterService} from '../help-center.service';
import {StyleChangeEvent} from '../../models/style-change-event';
import {HelpAssetFormat} from '../../models/help-asset-format.model';

@Injectable({
  providedIn: 'root'
})
export class WorkflowService {

  public helpAssetFormat: HelpAssetFormat;
  private bpmnEventSource: Subject<any> = new Subject<any>();
  private setZoomSource: Subject<number> = new Subject<number>();
  private styleChangeSource: Subject<StyleChangeEvent> = new Subject<StyleChangeEvent>();

  public bpmnEvent$ = this.bpmnEventSource.asObservable();
  public setZoom$ = this.setZoomSource.asObservable();
  public styleChange$ = this.styleChangeSource.asObservable();

  constructor(private helpCenterService: HelpCenterService) {
  }

  public setHelpAssetFormat(helpAssetFormat: HelpAssetFormat) {
    this.helpAssetFormat = helpAssetFormat;
  }

  public setZoom(percentZoom: number) {
    this.setZoomSource.next(percentZoom);
  }

  public publishEvent(e, event, comp) {
    this.bpmnEventSource.next({event: event, e: e, bpmnElement: comp});
  }

  public styleChanged(changeType: string, setType: string, setParam: string, attrName: string, attrValue: string) {
    this.styleChangeSource.next({changeType: changeType, setType: setType, setParam: setParam, attrName: attrName, attrValue: attrValue} as StyleChangeEvent);
  }

}
