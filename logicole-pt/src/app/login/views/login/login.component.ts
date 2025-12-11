import {Component, OnInit} from '@angular/core';
import {AuthenticationService, LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ApiConstants, RouteConstants} from '@lc-constants/*';
import {BsModalService} from 'ngx-bootstrap/modal';
import {SsoJmarApiService} from '../../../services/sso-jmar-api.service';
import {SsoSapTewlsApiService} from '../../../services/sso-sap-tewls-api.service';
import {Transition} from '@uirouter/core';
import {StorageService} from '../../../services/storage.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
})
export class LoginComponent implements OnInit {

  public isLoading: boolean;
  public isSso: boolean = false;
  public iasUrl: string;
  public isIasEnabled: boolean = false;

  constructor(
    private transition: Transition,
    private authService: AuthenticationService,
    private logger: LoggerService,
    private storageService: StorageService,
    public ssoSapTewlsApiService: SsoSapTewlsApiService,
    public ssoJmarApiService: SsoJmarApiService,
    public loginService: LoginService,
    private modalService: BsModalService,
    private navigationService: StateNavigationService,
    private notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.isIasEnabled = this.loginService.isIasLoginEnabled();
    this.iasUrl = this.loginService.buildIasUrl();

    if(!this.iasUrl && this.isIasEnabled){
      this.isIasEnabled = false;
      this.logger.warn('IAS URL not found, setting IAS enabled to false')
    }

    if(this.isIasEnabled){
      const iasToken = this.getIasTokenFromUrl();
      if(iasToken){
        this.storageService.storeData(ApiConstants.IAS_TOKEN_KEY, iasToken, false);
        this.loginService.securityAccepted = true;
        this.onLogin();
      }
    }
  }

  private getIasTokenFromUrl(): string {
    if (this.transition.params()) {

      let params = this.transition.params();
      if (!params) {
        this.logger.info('No URL params');
        return null;
      }

      let param = params['#'];
      if (!param) {
        this.logger.info('URL param # not found');
        return null;
      }

      if (params.toString().indexOf(ApiConstants.IAS_TOKEN_ID) == 0) {
        this.logger.info('iAS Token not found');
        return null;
      }

      let paramSplit = param.split(ApiConstants.IAS_TOKEN_ID, 2);
      if (!paramSplit && paramSplit.size !== 2) {
        this.logger.info('URL params not of size 2');
        return null;
      }

      let token = paramSplit[1];
      if (!token) {
        this.logger.info('IAS Token not found');
        return null;
      }

      if (token.toString().indexOf(ApiConstants.IAS_STATE_URL_PARAM) > 0) {
        this.logger.warn('iAS State Param Found, removing...');
        let tokenSplit = token.split(ApiConstants.IAS_STATE_URL_PARAM, 2);
        token = tokenSplit[0];
      }

      this.logger.info('ias token: ' + token);
      return token;
    }
  }

  public goToLogin(): void {
    this.loginService.securityAccepted = true;
  }

  public showAccessibilityDetails(): void {
    this.navigationService.navigateToState(RouteConstants.ACCESSIBILITY);
  }

  public requestPkiDnUpdate(): void {
    this.navigationService.navigateToState(RouteConstants.REQUEST_PKI_DN_UPDATE);
  }

  public goToChooseProfile() {
    this.navigationService.navigateToState(RouteConstants.CHOOSE_PROFILE, true);
  }

  public goToDashboard(): void {
    this.navigationService.navigateToState(RouteConstants.MY_DASHBOARD, true);
  }

  public onLogin() {
    this.isLoading = true;

    const loginSubscription = this.loginService.login(true).subscribe(() => {

      if (this.loginService.isCurrentUserActive()) {
        this.goToDashboard();
      } else {

        this.loginService.isMoreActiveProfiles().subscribe(result => {
          if (result) {
            this.goToChooseProfile();
          } else {
            this.notificationService.warningMsg('You do not have an active LogiCole profile. Contact your access manager.');
            this.allowSso();
          }
        });
      }
    }, (error) => {

      if (error.status === 401) {
        this.notificationService.errorMsg('You are not an authorized user within LogiCole.');
      } else {
        this.notificationService.errorMsg('An error occurred during LogiCole login.');
      }
      this.allowSso();
    });

    loginSubscription.add(() => this.isLoading = false);
  }

  public goToJmarRegistration(): void {
    this.ssoJmarApiService.isJmarUser().then((isJmarUser: boolean) => {
      if (!isJmarUser) {
        this.ssoJmarApiService.redirectToJmar();
      } else {
        this.notificationService.warningMsg('You already have a JMAR account. Please use the Login button instead.');
      }
    });
  }

  public showSso(): boolean {
    return this.isSso && (this.ssoSapTewlsApiService.hasTewlsUrl() || this.ssoJmarApiService.jmarUser);
  }

  private allowSso() {
    this.isSso = true;
    this.ssoSapTewlsApiService.getTewlsUrl(false);
    this.ssoJmarApiService.getJmarUser();
  }

  public onIasLogin() {
    window.location.href = this.iasUrl;
  }
}
