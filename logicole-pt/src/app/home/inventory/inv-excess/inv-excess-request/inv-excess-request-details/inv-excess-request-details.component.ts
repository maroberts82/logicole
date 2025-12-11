import {Component, OnInit} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvExcessService} from '../../../services/inv-excess.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-excess-request-details',
  templateUrl: './inv-excess-request-details.component.html',
  styles: []
})
export class InvExcessRequestDetailsComponent implements OnInit {

  private componentName: string = 'Excess Request Details Component';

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
    this.progressBarElementWidth = {'width': 20 + '%'};
    this.levelDefinitions = [
      {
        'id': '1',
        'level': 'Received Request'
      },
      {
        'id': '2',
        'level': 'Picklist'
      },
      {
        'id': '3',
        'level': 'DeliveryList'
      },
      {
        'id': '4',
        'level': 'Shipped'
      }
    ];
  }

  public cancelRequest(): void {
    this.notificationService.successMsg('Request cancelled');
    // this.notificationService.successMsg('Remove Item from the List...');
    // this.goToExcessRequest();
  }

  public completeRequestExcessItem(): void {
    this.notificationService.successMsg('Item requested from Enterprise Excess Management successfully');
    // this.notificationService.successMsg('Remove Item from the List...');
    // this.goToExcessRequest();
  }

  public goToExcessRequest(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_SITE_EXCESS_MANAGEMENT);
  }

  public processDeliveryList(): void {
    this.notificationService.successMsg('Process Delivery List');
    // this.notificationService.successMsg('Remove Item from the List...');
    // this.goToExcessRequest();
  }

  public processPicklist(): void {
    this.notificationService.successMsg('Process Picklist');
    // this.notificationService.successMsg('Remove Item from the List...');
    // this.goToExcessRequest();
  }
}
