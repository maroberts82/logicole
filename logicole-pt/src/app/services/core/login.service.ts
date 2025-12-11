import {Injectable} from '@angular/core';
import {BehaviorSubject, Observable, of} from 'rxjs';

import {CurrentUserProfile, UserProfile} from '@lc-app-models';
import {LoggerService} from '@lc-logger-service';
import {ProfileApiService} from './profile-api.service';
import {AuthenticationService} from './authentication.service';
import {map} from 'rxjs/operators';
import {LoginCredential} from '../../models/login-credential.model';
import {MainNavService} from '../../home/main-nav/main-nav.service';
import {BusinessIntelligenceService} from '../business-intelligence.service';
import {SsoSapTewlsApiService} from '../sso-sap-tewls-api.service';
import {SsoJmarApiService} from '../sso-jmar-api.service';
import {AppConfigService} from '../app-config.service';
import {ApiConstants} from '@lc-constants/*';
import {StorageService} from '../storage.service';
import {UtilService} from '../util.service';

@Injectable()
export class LoginService {

  public jumpToMain$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public pkiDn: string = null;
  public securityAccepted: boolean = false;
  public isInvitationAccepted: boolean;
  public isInvitationError: boolean;
  public isSingleInvitation: boolean;
  public currentUser: CurrentUserProfile;

  constructor(private authentication: AuthenticationService,
              private businessIntelligenceService: BusinessIntelligenceService,
              private storageService: StorageService,
              private ssoSapTewlsApiService: SsoSapTewlsApiService,
              private ssoJmarApiService: SsoJmarApiService,
              private logger: LoggerService,
              private mainNavService: MainNavService,
              private utilService: UtilService,
              private profileApiService: ProfileApiService
  ) {
  }

  public setCurrentUser(currentUserProfile: CurrentUserProfile) {
    this.currentUser = currentUserProfile;
    this.authentication.saveCurrentUser(currentUserProfile);
  }

  public isCurrentUserActive() {
    let isActive: boolean = false;
    if (this.currentUser && this.currentUser.profile && this.currentUser.profile.userProfileStatus === 'ACTIVE') {
      isActive = true;
    }

    // Note: We could check other things in here like expiration date, web token, etc on-demand.

    return isActive;
  }

  public isMoreActiveProfiles() {
    return this.profileApiService.getCntActiveUserProfiles(this.currentUser.profile.pkiDn)
      .pipe(
        map(activeData => {
          return activeData > 0;
        })
      );
  }

  public login(callerHandlesError: boolean): Observable<CurrentUserProfile> {
    return this.profileApiService.get('logIn', callerHandlesError)
      .pipe(
        map((loginCredential: LoginCredential) => {
          this.authentication.saveToken(loginCredential.jsonWebToken);
          this.setCurrentUser(loginCredential.currentUser);
          this.ssoSapTewlsApiService.getTewlsUrl(true);

          let currUser: CurrentUserProfile = loginCredential.currentUser;
          if (!currUser) {
            currUser = this.getCurrentUser();
          }
          this.mainNavService.loadMyNavPerRole(currUser);

          return currUser;
        })
      );
  }

  public isIasLoginEnabled(): boolean {
    const isIasEnabled = AppConfigService.settings.iasEnabled;
    const iasUrl = AppConfigService.settings.iasUrl;
    const iasRedirect = AppConfigService.settings.iasRedirect;

    if (!isIasEnabled || !iasUrl || !iasRedirect) {
      this.logger.warn('IAS data is missing, setting isIasEnabled to false');
      return false;
    }

    return isIasEnabled;
  }

  private generateState() {
    const state = this.utilService.randomStringGenerator(32, true);
    this.storageService.storeData(ApiConstants.AUTH_STATE, state, false);
    return '&state='+state;
  }

  private generateNonce() {
    const nonce = this.utilService.randomStringGenerator(32, true);
    this.storageService.storeData(ApiConstants.AUTH_NONCE, nonce, false);
    return '&nonce='+nonce;
  }

  public buildIasUrl(): string {
    const iasUrl = AppConfigService.settings.iasUrl;
    const iasRedirect = AppConfigService.settings.iasRedirect;

    let fullUrl: string = '';
    fullUrl = fullUrl.concat(iasUrl, iasRedirect, this.generateState(), this.generateNonce());

    return fullUrl;
  }

  public logout(): Observable<boolean> {
    this.securityAccepted = false;
    return this.profileApiService.get('logOut')
      .pipe(
        map(() => {
          this.authentication.logout();
          this.businessIntelligenceService.logout();
          this.ssoSapTewlsApiService.logout();
          this.setCurrentUser(null);
          return true;
        })
      );
  }

  public updateCurrentUser(userProfile: UserProfile) {
    this.currentUser.profile.profileName = userProfile.profileName;
    this.currentUser.profile.lastName = userProfile.lastName;
    this.currentUser.profile.firstName = userProfile.firstName;
    this.currentUser.profile.email = userProfile.email;
    this.currentUser.profile.phoneNumbers[0].value = userProfile.phoneNumbers[0].value;
    this.currentUser.profile.updatedDate = userProfile.updatedDate;
    this.currentUser.profile.updatedBy = userProfile.updatedBy;
    this.authentication.saveCurrentUser(this.currentUser);
  }

  public getCurrentUser() {
    let cup: CurrentUserProfile;
    if (this.currentUser) {
      cup = this.currentUser;
    } else {
      cup = this.authentication.getCurrentUser();
    }

    return cup;
  }

  public getCurrentUserProfileNodeRefId() {
    return this.getCurrentUser().profile.currentNodeRef.id;
  }

  public getCurrentUserProfileNodeRefName() {
    const name = this.getCurrentUser().profile.currentNodeRef.name;
    return name ? name : '';
  }

  public getCurrentUserProfileId(): string {
    if (this.currentUser) {
      return this.currentUser.profile.id;
    } else {
      return null;
    }
  }

  public getCurrentUserEmail(): string {
    if (this.currentUser) {
      return this.currentUser.profile.email;
    } else {
      return null;
    }
  }

  public mockCall() {
    return of(true);
  }

}


