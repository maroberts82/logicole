import {Observable, of} from 'rxjs';
import {OrganizationRef, RoleRef, UserProfile} from '@lc-app-models';

export class ProfileServiceMock {
  public currRoles: Array<RoleRef> = [];
  public selectedAccess: OrganizationRef = new OrganizationRef();
  public selectedProfile: UserProfile = new UserProfile();
  public profiles: Array<UserProfile> = [];
  public access: Array<OrganizationRef> = [];
  public profileSearchText: string = '';
  public nodeSearchText: string = '';

  constructor() {}

  public initSignedInProfile(): Observable<void> {
    return of();
  }

  public logOut(): Observable<boolean> {
    return of();
  }

  public changeAccess(newNodeId: string): Observable<void> {
    return of();
  }

  public changeProfile(newProfileId?: string): Observable<void> {
    return of();
  }

  private setUserType() {
  }
}
