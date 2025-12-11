import {SlepAppUserProfile} from './slep-app-user-profile';
import {SlepUserProfile} from './slep-user-profile';

export class SlepUser {
  public appUserProfile: SlepAppUserProfile;
  public slepUserProfile?: SlepUserProfile;

  constructor(obj?: SlepUser) {
    this.appUserProfile = obj && obj.appUserProfile || null;
    this.slepUserProfile = obj && obj.slepUserProfile || null;
  }
}
