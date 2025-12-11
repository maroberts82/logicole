import {Injectable} from '@angular/core';
import {map, switchMap} from 'rxjs/operators';
import {OrganizationRef, RoleRef, UserProfile} from '@lc-app-models';
import {LoggerService} from '@lc-logger-service';
import {LoginService} from './login.service';
import {MainNavService} from '../../home/main-nav/main-nav.service';
import {ProfileApiService} from './profile-api.service';
import {Observable} from 'rxjs';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../state-navigation.service';

@Injectable({providedIn: 'root'})
export class ProfileService {

  private serviceName = 'ProfileService';

  public currRoles: Array<RoleRef> = [];
  public currAssignableRoles: Array<RoleRef> = [];
  public selectedAccess: OrganizationRef = new OrganizationRef();
  public selectedProfile: UserProfile = new UserProfile();
  public profiles: Array<UserProfile> = [];
  public access: Array<OrganizationRef> = [];
  public profileSearchText: string = '';
  public nodeSearchText: string = '';
  public hasServiceRequestPermission: boolean = false;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private profileApiService: ProfileApiService,
              private mainNavService: MainNavService,
              private loginService: LoginService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public initSignedInProfile(): Observable<void> {
    return this.getProfiles().pipe(
      switchMap(() => this.getRoles()),
      switchMap(() => this.getAssignableRoles()),
      map(() => this.getAccess())
    );
  }

  private changeCurrentProfile(newProfileId?: string) {
    if (newProfileId) {
      this.selectedProfile.id = newProfileId;
    }
    return this.profileApiService.setCurrentProfile(this.selectedProfile.id)
      .pipe(
        map(currentUserProfile => currentUserProfile)
      );
  }

  public getProfiles() {
    return this.profileApiService.getActiveUserProfiles()
      .pipe(
        map((userProfiles: UserProfile[]) => {
          this.logger.debug(`User profiles => ${userProfiles.map(userProfile => userProfile.profileName).join(', ')}`);
          this.profiles = userProfiles;

          if (this.loginService.getCurrentUser()){
            for (const profile of this.profiles) {
              if (this.loginService.getCurrentUser().profile.id === profile.id) {
                this.selectedProfile = profile;
                this.logger.debug(`Got a selected profile => ${this.selectedProfile.profileName}`);
                this.setUserType();
              }
            }
          } else {
            this.navigationService.navigateTo(RouteConstants.LOGIN);
          }

        })
      );
  }

  private getRoles() {
    return this.profileApiService.getCurrentProfileRoleRefs()
      .pipe(
        map((roleRefs: RoleRef[]) => {
          this.currRoles = roleRefs;
        })
      );
  }

  private getAssignableRoles() {
    return this.profileApiService.getCurrentProfileAssignableRoleRefs()
      .pipe(
        map((assignableRoleRefs: RoleRef[]) => {
          this.currAssignableRoles = assignableRoleRefs;
        })
      );
  }

  private getAccess() {
    this.access = this.loginService.getCurrentUser().accessToNodes;
    if (this.access) {
      for (const nodeRef of this.access) {
        if (this.loginService.getCurrentUser().profile.currentNodeRef.id === nodeRef.id) {
          this.logger.debug(`Access To => ${nodeRef.name}`);
          this.selectedAccess = nodeRef;
        }
      }
    } else {
      this.navigationService.navigateTo(RouteConstants.LOGIN);
    }
  }

  public changeAccess(newNodeId: string): Observable<void> {
    return this.profileApiService.setCurrentNodeRef(newNodeId).pipe(
      switchMap(() => this.loginService.login(false)),
      switchMap(() => this.getProfiles()),
      switchMap(() => this.getRoles()),
      switchMap(() => this.getAssignableRoles()),
      map(() => this.getAccess())
    );
  }

  public changeProfile(newProfileId?: string): Observable<void> {
    return this.changeCurrentProfile(newProfileId).pipe(
      switchMap(() => this.loginService.login(false)),
      switchMap(() => this.getProfiles()),
      switchMap(() => this.getRoles()),
      switchMap(() => this.getAssignableRoles()),
      map(() => this.getAccess())
    );
  }

  public getProfileById() {
    return this.profileApiService.getCurrentProfile()
      .pipe(
        map(currentUserProfile => currentUserProfile)
      );
  }

  public resetNodeSearch() {
    this.nodeSearchText = '';
  }

  public resetProfileSearch() {
    this.profileSearchText = '';
  }

  private setUserType() {
    if (this.selectedProfile) {

      this.selectedProfile.isSite = false;
      this.selectedProfile.isLogCustomer = false;
      this.selectedProfile.isNonLogCustomer = false;

      if (this.selectedProfile.nodeTypeRef.name === 'Site') {
        this.selectedProfile.isSite = true;
      } else if (this.selectedProfile.nodeTypeRef.name === 'Customer') {
        if (this.selectedProfile.currentNodeRef.name.endsWith('-LOG')) {
          this.selectedProfile.isLogCustomer = true;
        } else {
          this.selectedProfile.isNonLogCustomer = true;
        }
      }
    }
  }
}
