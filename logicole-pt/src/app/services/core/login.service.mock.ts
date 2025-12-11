import {Observable, of} from 'rxjs';

import {CurrentUserProfile, UserProfile} from '@lc-app-models';
import {AppConfigService} from '../app-config.service';

export class LoginServiceMock {
  private serviceName = 'LoginServiceMock';
  public pkiDn: string = null;
  private ok: boolean = true;
  public securityAccepted: boolean = false;
  public isInvitationAccepted: boolean;
  public isInvitationError: boolean;
  public isSingleInvitation: boolean;
  public currentUser: CurrentUserProfile;

  constructor() {
  }

  private setCurrentUser(currentUserProfile: CurrentUserProfile) {

  }

  public isCurrentUserActive() {
    return true;
  }

  public isMoreActiveProfiles() {
    return of(true);
  }

  public isIasLoginEnabled(): boolean {
    return false;
  }

  public login(callerHandlesError: boolean): Observable<CurrentUserProfile> {
    return of(new CurrentUserProfile());
  }

  public logout(): Observable<boolean> {
    return of(true);
  }

  public updateCurrentUser(userProfile: UserProfile) {

  }

  public getCurrentUser() {
    return new CurrentUserProfile();
  }

  public getCurrentUserProfileNodeRefId() {
    return 'nodeRefId';
  }

  public getCurrentUserProfileNodeRefName() {
    return 'nodeRefName';
  }

  public getCurrentUserProfileId(): string {
    return 'id';
  }

  public getCurrentUserEmail(): string {
    return 'email';
  }

}


