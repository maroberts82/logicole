import {CurrentUserProfile} from '@lc-app-models';

export class AuthenticationServiceMock {

  constructor() {
  }

  public getToken(): any {
    return null;
  }

  public getCurrentUser(): CurrentUserProfile {
    return null;
  }

  public isLoggedIn(): boolean {
    return true;
  }

  public logout() {
    return null;
  }

  public saveToken(token) {
    return null;
  }

  public saveCurrentUser(currentUser: CurrentUserProfile) {
    return null;
  }
}
