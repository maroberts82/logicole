import { Component, OnInit } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '@lc-services/*';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {ElementConstants} from '../../../../../constants';

@Component({
  selector: 'lc-ehr-outgoing-traffic-details',
  templateUrl: './ehr-outgoing-traffic-details.component.html'
})
export class EhrOutgoingTrafficDetailsComponent implements OnInit {

  public requestHeaderJsonFormat: string;
  public requestBodyJsonFormat: string;

  public responseHeaderJsonFormat: string;
  public responseBodyJsonFormat: string;

  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public communicationsEhrService: CommunicationsEhrService) { }

  public ngOnInit() {
    if (this.communicationsEhrService.selectedOutgoingTrafficRecord) {
      try {
        this.requestHeaderJsonFormat = JSON.stringify(JSON.parse(this.communicationsEhrService.selectedOutgoingTrafficRecord.requestHeaders), null, 4);
      } catch (err) {
        this.requestHeaderJsonFormat = this.communicationsEhrService.selectedOutgoingTrafficRecord.requestHeaders;
      }
      try {
        this.requestBodyJsonFormat = JSON.stringify(JSON.parse(this.communicationsEhrService.selectedOutgoingTrafficRecord.requestBody), null, 4);
      } catch (err) {
        this.requestBodyJsonFormat = this.communicationsEhrService.selectedOutgoingTrafficRecord.requestBody;
      }

      try {
        this.responseHeaderJsonFormat = JSON.stringify(JSON.parse(this.communicationsEhrService.selectedOutgoingTrafficRecord.responseHeaders), null, 4);
      } catch (err) {
        this.responseHeaderJsonFormat = this.communicationsEhrService.selectedOutgoingTrafficRecord.responseHeaders;
      }
      try {
        this.responseBodyJsonFormat = JSON.stringify(JSON.parse(this.communicationsEhrService.selectedOutgoingTrafficRecord.responseBody), null, 4);
      } catch (err) {
        this.responseBodyJsonFormat = this.communicationsEhrService.selectedOutgoingTrafficRecord.responseBody;
      }
    }
  }

  public goBack(): void {
    this.navigationService.back();
  }

}
