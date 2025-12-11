import { Component, OnInit } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '../../../../../constants';

@Component({
  selector: 'lc-ehr-purchase-order-status-details',
  templateUrl: './ehr-purchase-order-status-details.component.html',
  styleUrls: []
})
export class EhrPurchaseOrderStatusDetailsComponent implements OnInit {
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  constructor(private logger: LoggerService, private utilService: UtilService,
              private navigationService: StateNavigationService,
              public communicationsEhrService: CommunicationsEhrService,
              private notificationService: NotificationService) { }

  public ngOnInit() {
  }

  public getFormattedResponseCodeText(): string {
    let responseText: string = '';

    if (!this.utilService.isNullOrEmpty(this.communicationsEhrService.selectedOutgoingStatusMessage.lastResponseCode)) {
      responseText += this.communicationsEhrService.selectedOutgoingStatusMessage.lastResponseCode;
    }

    if (!this.utilService.isNullOrEmpty(this.communicationsEhrService.selectedOutgoingStatusMessage.lastResponsePhrase)) {
      if (responseText.length > 0) {
        responseText += ' ';
      }
      responseText += this.communicationsEhrService.selectedOutgoingStatusMessage.lastResponsePhrase;
    }

    return responseText;
  }

  public resubmit(): void {
    this.communicationsEhrService.resendOrderStatus(this.communicationsEhrService.selectedOutgoingStatusMessage.id).subscribe((response) => {
      this.notificationService.successMsg(response.notes + ' Request Id: ' + response.stagingRequestId);
    });
  }

  public goBack(): void {
    this.navigationService.back();
  }
}
