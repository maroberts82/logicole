import {Component} from '@angular/core';
import {LoginService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-invitation-info',
  templateUrl: './invitation-info.component.html'
})
export class InvitationInfoComponent {

  constructor(public loginService: LoginService, private navigationService: StateNavigationService) {
  }

  public goToLogin(): void {
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

}
