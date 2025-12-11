import {Component, OnInit} from '@angular/core';
import {InvShipper} from '../models/inv-shipper.model';
import {InvShippingService} from '../services/inv-shipping.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-inv-shipper-details',
  templateUrl: './inv-shipper-details.component.html'
})
export class InvShipperDetailsComponent implements OnInit {

  private selectedShipper: InvShipper;

  constructor(private invShippingService: InvShippingService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.selectedShipper = this.invShippingService.getSelectedShipper();
    // this.logger.debug(`ngOnInit() this.selectedShipper = ${JSON.stringify(this.selectedShipper)}`);
  }

  public goToInventoryShippers(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_SHIPPERS);
  }
}
