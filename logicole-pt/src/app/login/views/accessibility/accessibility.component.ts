import {Component} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';


@Component({
  selector: 'app-accessibility',
  templateUrl: './accessibility.component.html'
})
export class AccessibilityComponent {

  private componentName: string = 'AccessibilityComponent';

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService) {
  }

  public goBack() {
    this.logger.debug('%s - Go back to login', this.componentName);
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

}
