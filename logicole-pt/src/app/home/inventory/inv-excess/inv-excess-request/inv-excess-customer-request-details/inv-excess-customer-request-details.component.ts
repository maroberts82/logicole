import {Component, OnInit} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvExcessService} from '../../../services/inv-excess.service';
import {NotificationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {InvExcess} from '../../../models/inv-excess.model';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';

@Component({
  selector: 'lc-inv-excess-customer-request-details',
  templateUrl: './inv-excess-customer-request-details.component.html',
  styles: []
})
export class InvExcessCustomerRequestDetailsComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private componentName: string = 'Excess Customer Request Details Component';

  public progressBarElementWidth: any;
  public levelDefinitions: any [];

  public collapseExcessItemLocationDetailsIsOpen: boolean = true;
  public collapseExcessRequestDetailsIsOpen: boolean = true;

  constructor(private logger: LoggerService,
              public invExcessService: InvExcessService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
    this.logger.info(`${this.componentName} - Start`);
  }

  public ngOnInit() {
  }

  private getMyCustomersRequestsForExcessItems() {
    this.invExcessService.getActiveExcessRequestsFromCustomers()
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
      this.goToSiteExcessManagement();
    }, error => {
      this.logger.error(`getMyCustomersRequestsForExcessItems() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching My Customers Requests For Excess Items');
    });
  }

  public acceptExcessRequestFromCustomer(i: number, customerRequestForExcessItem: InvExcess) {
    this.logger.debug(`i = ${JSON.stringify(i)}`);
    this.logger.debug(`customerRequestForExcessItem = ${JSON.stringify(customerRequestForExcessItem)}`);

    const reportIndex = this.invExcessService.selectedExcessRequestItem.excessRequests[i].excessReportIndex;
    const requestIndex = i;
    this.logger.debug(`reportIndex = ${JSON.stringify(reportIndex)}`);
    this.logger.debug(`requestIndex = ${JSON.stringify(requestIndex)}`);

    this.invExcessService.acceptExcessRequestFromCustomer(reportIndex, requestIndex, customerRequestForExcessItem).then(result => {
      this.getMyCustomersRequestsForExcessItems();
    }, error => {
      this.logger.error(`getInventoryRecordById() - error = ${error}`);
      this.notificationService.errorMsg('Error approving the customer request for Excess Item');
    });
  }

  public rejectExcessRequestFromCustomer(i: number, customerRequestForExcessItem: InvExcess) {
    this.logger.debug(`i = ${JSON.stringify(i)}`);
    this.logger.debug(`customerRequestForExcessItem = ${JSON.stringify(customerRequestForExcessItem)}`);

    const reportIndex = this.invExcessService.selectedExcessRequestItem.excessRequests[i].excessReportIndex;
    const requestIndex = i;
    this.logger.debug(`reportIndex = ${JSON.stringify(reportIndex)}`);
    this.logger.debug(`requestIndex = ${JSON.stringify(requestIndex)}`);

    this.invExcessService.rejectExcessRequestFromCustomer(reportIndex, requestIndex, customerRequestForExcessItem).then(result => {
      this.getMyCustomersRequestsForExcessItems();
    }, error => {
      this.logger.error(`getInventoryRecordById() - error = ${error}`);
      this.notificationService.errorMsg('Error rejecting the customer request for Excess Item');
    });
  }

  public goToSiteExcessManagement(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_SITE_EXCESS_MANAGEMENT);
  }

}
