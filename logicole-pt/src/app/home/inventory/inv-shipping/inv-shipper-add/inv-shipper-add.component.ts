import {Component, OnInit} from '@angular/core';
import {InvShipper} from '../models/inv-shipper.model';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-inv-shipper-add',
  templateUrl: './inv-shipper-add.component.html',
  styles: []
})
export class InvShipperAddComponent implements OnInit {

  private selectedShipper: InvShipper;

  constructor(private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.selectedShipper = new InvShipper();
    // this.logger.debug(`ngOnInit() this.selectedShipper = ${JSON.stringify(this.selectedShipper)}`);
  }

  public goToInventoryShippers(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_SHIPPERS);
  }
}
