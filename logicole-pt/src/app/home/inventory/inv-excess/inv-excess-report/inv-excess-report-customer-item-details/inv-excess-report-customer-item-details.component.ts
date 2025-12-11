import {Component, OnInit} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {InvExcessService} from '../../../services/inv-excess.service';

@Component({
  selector: 'lc-inv-excess-report-customer-item-details',
  templateUrl: './inv-excess-report-customer-item-details.component.html',
  styles: []
})
export class InvExcessReportCustomerItemDetailsComponent implements OnInit {

  public collapseExcessReportCustomerItemDetailsIsOpen: boolean = true;

  constructor(private logger: LoggerService,
              public invExcessService: InvExcessService) {
  }

  public ngOnInit() {
  }

  public goToLocationDetails(row) {
    this.logger.debug(`goToLocationDetails - row = ${JSON.stringify(row)}`);
    // this.inventoryService.setSelectedLocation(row);
    // this.navigationService.navigateTo(RouteConstants.INVENTORY_LOCATION_DETAILS_FROM_STORAGE_AREA_DETAILS);
  }
}
