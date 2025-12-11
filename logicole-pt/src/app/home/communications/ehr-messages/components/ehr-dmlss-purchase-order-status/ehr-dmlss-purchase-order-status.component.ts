import { Component, OnInit } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {UtilService} from '../../../../../services/util.service';
import {DmlssEhrPurchaseOrderStatus} from '../../models/dmlss-ehr-purchase-order-status.model';
import {DmlssEhrPurchaseOrderStatusLine} from '../../models/dmlss-ehr-purchase-order-status-line.model';

@Component({
  selector: 'lc-ehr-dmlss-purchase-order-status',
  templateUrl: './ehr-dmlss-purchase-order-status.component.html',
  styleUrls: []
})
export class EhrDmlssPurchaseOrderStatusComponent implements OnInit {

  public collapsed: boolean = false;

  constructor(private logger: LoggerService, private utilService: UtilService,
              public communicationsEhrService: CommunicationsEhrService) { }

  public ngOnInit() {
    if (this.utilService.isNullOrUndefined(this.communicationsEhrService.selectedOutgoingStatusMessage.dmlssOrderStatus)) {
      this.communicationsEhrService.selectedOutgoingStatusMessage.dmlssOrderStatus = new DmlssEhrPurchaseOrderStatus();
    }
  }

  public getOrderLineStatus(): Array<DmlssEhrPurchaseOrderStatusLine> {
    let orderLineStatuses: Array<DmlssEhrPurchaseOrderStatusLine> = [];

    if (!this.utilService.isNullOrUndefined(this.communicationsEhrService.selectedOutgoingStatusMessage.dmlssOrderStatus)) {
      orderLineStatuses = this.communicationsEhrService.selectedOutgoingStatusMessage.dmlssOrderStatus.OrderLineStatuses;
    }

    if (this.utilService.isArrayNullOrEmpty(orderLineStatuses)) {
      orderLineStatuses = [];
    }

    return orderLineStatuses;
  }
}
