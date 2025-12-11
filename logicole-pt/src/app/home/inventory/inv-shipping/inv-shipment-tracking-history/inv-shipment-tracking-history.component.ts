import {Component, OnInit} from '@angular/core';
import {InvShippingService} from '../services/inv-shipping.service';
import {InvShipmentTrackingHistoryEvent} from '../models/inv-shipment-tracking-history-event.model';

@Component({
  selector: 'lc-inv-shipment-tracking-history',
  templateUrl: './inv-shipment-tracking-history.component.html',
  styles: []
})
export class InvShipmentTrackingHistoryComponent implements OnInit {

  public shipmentTrackingHistoryEvents: InvShipmentTrackingHistoryEvent[];
  public collapseTrackingHistoryEvent: boolean = false;
  public trackingHistoryEventSectionEditable: boolean = false;

  constructor(private invShippingService: InvShippingService) {
  }

  public ngOnInit() {
    this.getShipmentTrackingHistoryEvents();
  }

  private getShipmentTrackingHistoryEvents(): void {
    this.shipmentTrackingHistoryEvents = this.invShippingService.getShipmentTrackingHistoryEvents();
  }
}
