import {Component} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';


@Component({
  selector: 'app-user-agreement',
  templateUrl: './user-agreement.component.html',
  styleUrls: ['./user-agreement.component.scss']
})
export class UserAgreementComponent {

  private componentName: string = 'UserAgreementComponent';

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService) {
  }

  public goBack() {
    this.logger.debug('%s - Go back to login', this.componentName);
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

}
