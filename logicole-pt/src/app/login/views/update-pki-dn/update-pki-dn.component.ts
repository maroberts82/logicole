import {Component, OnInit} from '@angular/core';
import {ContentConstants, RouteConstants} from '@lc-constants/*';
import {
  LoggerService,
  LoginService,
  NotificationService,
  ProfileApiService,
  StateNavigationService
} from '@lc-services/*';
import {UserProfile} from '../../../models/user-profile.model';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'app-update-pki-dn',
  templateUrl: './update-pki-dn.component.html'
})
export class UpdatePkiDnComponent implements OnInit {

  private componentName: string = ' Update Pki Dn Component';
  public updateId: string = '';
  public credentials: any = {};
  public userProfile: UserProfile = new UserProfile();

  constructor(private logger: LoggerService,
              public loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private profileApiService: ProfileApiService,
              private transition: Transition) {
  }

  public ngOnInit() {
    this.credentials = {
      dn: ''
    };
    this.checkUpdate();
  }

  private checkUpdate() {
    this.updateId = this.transition.params().updateId;
    this.profileApiService.getCurrentUserProfileByUpdateId(this.updateId).subscribe(userProfile => {
      this.userProfile = userProfile;
      if (this.userProfile && !this.userProfile.pkiDnUpdate) {
        this.notificationService.warningMsg('Your CAC/PIV has already been updated. Proceed to login.');
        this.goToLogin();
      }
    }, error => {
      this.logger.debug(`errResponse:${error.statusText}`);
      this.notificationService.errorMsg(`Error updating CAC/PIV access`);
      this.goToLogin();
    });
  }

  private goToLogin() {
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

  public updatePkiDn() {
    this.logger.debug(`Attempting to update CAC/PIV, updateId = ${this.updateId}`);
    if (this.updateId === null) {
      this.notificationService.errorMsg('CAC/PIV Update request not found.');
    } else {
      this.profileApiService.updatePkiDnForUser(this.updateId).subscribe(userProfile => {
        this.notificationService.successMsg('Successfully updated CAC/PIV access. Proceed to login.');
        this.goToLogin();
      }, error => {
        this.logger.error(JSON.stringify(error));
        this.notificationService.errorMsg('Error updating CAC/PIV access');
      });
    }
  }

  public cancelPkiDnUpdate() {
    if (this.updateId === null) {
      this.notificationService.errorMsg('Update request not found.');
    } else {
      this.profileApiService.cancelPkiDnUpdate(this.updateId).subscribe((response: any) => {
        this.notificationService.successMsg('Successfully canceled the CAC/PIV Update request.');
        this.goToLogin();
      }, errResponse => {
        this.notificationService.throwError(this.componentName, ContentConstants.ERR_MSG, errResponse);
      });
    }
  }

}
