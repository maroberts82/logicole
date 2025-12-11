import { Component, OnInit } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '../../../../../constants';

@Component({
  selector: 'lc-ehr-purchase-order-details',
  templateUrl: './ehr-outgoing-order-details.component.html',
  styleUrls: []
})
export class EhrOutgoingOrderDetailsComponent implements OnInit {

  public incomingPurchaseOrderJsonFormat: string = '';
  public dmlssPurchaseOrderJsonFormat: string = '';
  public purchaseOrderResponseJsonFormat: string = '';
  public requestInfoJsonFormat: string = '';
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  constructor(private logger: LoggerService, private utilService: UtilService,
              private navigationService: StateNavigationService,
              public communicationsEhrService: CommunicationsEhrService) { }

  public ngOnInit() {
    if (this.communicationsEhrService.selectedOutgoingOrder) {
      try {
        this.incomingPurchaseOrderJsonFormat = JSON.stringify(this.communicationsEhrService.selectedOutgoingOrder.purchaseOrder, null, 4);
      } catch (err) {
        this.incomingPurchaseOrderJsonFormat = '';
      }
      try {
        this.dmlssPurchaseOrderJsonFormat = JSON.stringify(this.communicationsEhrService.selectedOutgoingOrder.dmlssOrder, null, 4);
      } catch (err) {
        this.dmlssPurchaseOrderJsonFormat = '';
      }

      try {
        this.purchaseOrderResponseJsonFormat = JSON.stringify(this.communicationsEhrService.selectedOutgoingOrder.response, null, 4);
      } catch (err) {
        this.purchaseOrderResponseJsonFormat = '';
      }
      try {
        this.requestInfoJsonFormat = JSON.stringify(this.communicationsEhrService.selectedOutgoingOrder.requestInfo, null, 4);
      } catch (err) {
        this.requestInfoJsonFormat = '';
      }
    }
  }

  public getFormattedResponseCodeText(): string {
    let responseText: string = '';

    if (!this.utilService.isNullOrEmpty(this.communicationsEhrService.selectedOutgoingOrder.lastResponseCode)) {
      responseText += this.communicationsEhrService.selectedOutgoingOrder.lastResponseCode;
    }

    if (!this.utilService.isNullOrEmpty(this.communicationsEhrService.selectedOutgoingOrder.lastResponsePhrase)) {
      if (responseText.length > 0) {
        responseText += ' ';
      }
      responseText += this.communicationsEhrService.selectedOutgoingOrder.lastResponsePhrase;
    }

    return responseText;
  }

  public goBack(): void {
    this.navigationService.back();
  }
}
