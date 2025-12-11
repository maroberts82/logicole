import {Component, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';

@Component({
  selector: 'app-request-pki-dn-update',
  templateUrl: './request-pki-dn-update.component.html'
})
export class RequestPkiDnUpdateComponent implements OnInit {

  private componentName: string = 'RequestPkiDnUpdate Component';

  public credentials: any = {};
  public userEmail: string;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private profileApiService: ProfileApiService) {
  }

  public ngOnInit(): void {
    this.credentials = {
      dn: ''
    };
    this.userEmail = '';
  }

  public goToLogin() {
    this.logger.info(`${this.componentName} - Go to Login`);
    this.navigationService.navigateTo(RouteConstants.LOGIN);
  }

  public onSubmit() {
    this.profileApiService.requestPkiDnUpdate(this.userEmail).subscribe(userProfile => {
      if (!userProfile) {
        this.notificationService.errorMsg('Unable to complete your request, please double check the email provided or contact your LogiCole Access Manager.');
      } else {
        this.notificationService.successMsg('Successfully submitted request for CAC/PIV update. You will receive an email shortly with further instructions.', null, 'timeOut');
        this.goToLogin();
      }
    });
  }

}
