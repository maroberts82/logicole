import {Component, OnInit} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {InvReturnService} from '../services/inv-return.service';

@Component({
  selector: 'lc-inv-return-action-type-details',
  templateUrl: './inv-return-action-type-details.component.html',
  styles: []
})
export class InvReturnActionTypeDetailsComponent implements OnInit {

  private componentName: string = 'Inventory Returns - Action Type Details Component';

  public progressBarElementWidth: any;
  public levelDefinitions: any [];

  constructor(private logger: LoggerService,
              private invReturnService: InvReturnService,
              private navigationService: StateNavigationService) {

    this.logger.info(`${this.componentName} - Start`);
  }

  public ngOnInit() {
    this.progressBarElementWidth = {'width': 25 + '%'};
    this.levelDefinitions = [
      {
        'id': '1',
        'level': 'Ready for Pickup'
      },
      {
        'id': '2',
        'level': 'Disposition Pending'
      },
      {
        'id': '3',
        'level': 'Final Review'
      },
      {
        'id': '4',
        'level': 'Complete'
      }
    ];
  }

  public goBack(): void {
    this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURNS);
  }

  public submit(): void {
    this.invReturnService.saveReturnDispositionInfo();
  }

  public cancel(): void {
    this.invReturnService.cancelReturn();
  }
}
