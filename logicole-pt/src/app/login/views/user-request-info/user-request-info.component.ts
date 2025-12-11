import { Component } from '@angular/core';
import {LoginService} from '@lc-services/*';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {UserRequestManagementService} from '../../../home/access/user-request-management/services/user-request-management.service';

@Component({
  selector: 'lc-user-request-info',
  templateUrl: 'user-request-info.component.html'
})
export class UserRequestInfoComponent {

  constructor(public loginService: LoginService,
              public userRequestManagementService: UserRequestManagementService,
              private navigationService: StateNavigationService) {
  }

  public goToLogin(): void {
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

  public goToCandidatePortal(): void {
    this.navigationService.back();
  }
}
