import { Component, OnInit } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '@lc-services/*';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {ElementConstants} from '../../../../../constants';

@Component({
  selector: 'lc-ehr-incoming-traffic-details',
  templateUrl: './ehr-incoming-traffic-details.component.html'
})
export class EhrIncomingTrafficDetailsComponent implements OnInit {

  public responseJsonFormat: string;
  public requestJsonFormat: string;
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              public communicationsEhrService: CommunicationsEhrService) { }

  public ngOnInit() {
    if (this.communicationsEhrService.selectedIncomingTrafficRecord) {
      try {
        this.responseJsonFormat = JSON.stringify(JSON.parse(this.communicationsEhrService.selectedIncomingTrafficRecord.response), null, 4);
      } catch (err) {
        this.responseJsonFormat = this.communicationsEhrService.selectedIncomingTrafficRecord.response;
      }
      try {
        this.requestJsonFormat = JSON.stringify(JSON.parse(this.communicationsEhrService.selectedIncomingTrafficRecord.request), null, 4);
      } catch (err) {
        this.requestJsonFormat = this.communicationsEhrService.selectedIncomingTrafficRecord.request;
      }
    }
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public dataPagerChanged(data) {
    this.communicationsEhrService.selectedIncomingTrafficRecord = data;
  }


}
