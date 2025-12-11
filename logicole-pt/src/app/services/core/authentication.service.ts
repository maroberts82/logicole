import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StorageService} from '../storage.service';
import {ApiConstants, RouteInfo} from '@lc-constants/*';
import {CurrentUserProfile} from '@lc-app-models';
import {StateDeclaration} from '@uirouter/core';

@Injectable()
export class AuthenticationService {
  private serviceName = 'AuthenticationService';

  constructor(private logger: LoggerService,
              private storageService: StorageService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getToken(): any {
    return this.storageService.getData(ApiConstants.LC_TOKEN_KEY);
  }

  public getCurrentUser(): CurrentUserProfile {
     return this.storageService.getData(ApiConstants.LC_USER_KEY);
  }

  public isLoggedIn(): boolean {
    return !!this.getCurrentUser();
  }

  public logout() {
    this.storageService.clearData();
  }

  public saveToken(token) {
    this.storageService.storeData(ApiConstants.LC_TOKEN_KEY, token, false);
  }

  public saveCurrentUser(currentUser: CurrentUserProfile) {
    this.storageService.storeData(ApiConstants.LC_USER_KEY, currentUser, true);
  }

  // public updateCurrentUser(currentUser: CurrentUserProfile) {
  //   this.storageService.removeData(ApiConstants.LC_USER_KEY);
  //   this.saveCurrentUser(currentUser);
  //
  // }
}
