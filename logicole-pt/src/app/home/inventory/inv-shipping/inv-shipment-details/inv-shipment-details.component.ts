import {Component, OnInit} from '@angular/core';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvShippingService} from '../services/inv-shipping.service';
import {InvShipment} from '../models/inv-shipment.model';
import {InvShipper} from '../models/inv-shipper.model';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'inv-shipment-details',
  templateUrl: './inv-shipment-details.component.html',
  styles: []
})
export class InvShipmentDetailsComponent implements OnInit {

  private selectedShipment: InvShipment;
  private selectedShipper: InvShipper;
  public outboundShipment: boolean = false;
  public pendingShipment: boolean = false;

  constructor(private navigationService: StateNavigationService, private invShippingService: InvShippingService) {
  }

  public ngOnInit() {
    this.selectedShipment = this.invShippingService.getSelectedShipment();
    if (this.selectedShipment.shipmentDirection === 'OUTBOUND') {
      this.outboundShipment = true;
      if (this.selectedShipment.shipStatus === 'PENDING') {
        this.pendingShipment = true;
      } else {
        this.pendingShipment = false;
      }
    } else {
      this.outboundShipment = false;
    }
    /* this.invShippingService.getShipper(this.selectedShipment.name)
      .subscribe(selectedShipper => this.selectedShipper = selectedShipper);
    this.invShippingService.setSelectedShipper(this.selectedShipper); */

    // this.logger.debug(`InvOutShipmentDetailsComponent ngOnInit() - this.selectedOutShipment = ${JSON.stringify(this.selectedShipment)}`);
    // this.logger.debug(`InvOutShipmentDetailsComponent ngOnInit() - this.selectedShipper = ${JSON.stringify(this.selectedShipper)}`);
  }

  public goToInventoryShipping(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_SHIPPING);
  }
}
