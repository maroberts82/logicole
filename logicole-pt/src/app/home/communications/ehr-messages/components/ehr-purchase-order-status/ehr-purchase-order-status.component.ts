import {Component, OnInit} from '@angular/core';
import {LoggerService} from '../../../../../services/logger/index';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {UtilService} from '../../../../../services/util.service';
import {PurchaseOrderStatus} from '../../models/purchase-order-status.model';
import {PurchaseOrderStatusLine} from '../../models/purchase-order-status-line.model';

@Component({
  selector: 'lc-ehr-purchase-order-status',
  templateUrl: './ehr-purchase-order-status.component.html',
  styleUrls: []
})
export class EhrPurchaseOrderStatusComponent implements OnInit {

  public collapsed: boolean = false;

  constructor(private logger: LoggerService, private utilService: UtilService,
              public communicationsEhrService: CommunicationsEhrService) { }

  public ngOnInit() {
    if (this.utilService.isNullOrUndefined(this.communicationsEhrService.selectedOutgoingStatusMessage.ehrOrderStatus)) {
      this.communicationsEhrService.selectedOutgoingStatusMessage.ehrOrderStatus = new PurchaseOrderStatus();
    }
  }

  public getEhrOrderLineStatus(): Array<PurchaseOrderStatusLine> {
    let orderLineStatuses: Array<PurchaseOrderStatusLine> = [];

    if (!this.utilService.isNullOrUndefined(this.communicationsEhrService.selectedOutgoingStatusMessage.ehrOrderStatus)) {
      orderLineStatuses = this.communicationsEhrService.selectedOutgoingStatusMessage.ehrOrderStatus.orderLineStatuses;
    }

    if (this.utilService.isArrayNullOrEmpty(orderLineStatuses)) {
      orderLineStatuses = [];
    }

    return orderLineStatuses;
  }

}
