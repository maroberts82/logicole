import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../services/loader.service';
import {BehaviorSubject, Observable} from 'rxjs';
import {Role} from '../../../../models/role.model';
import {RoleFunctionalArea} from '../../../../models/role-functional-area';
import {RoleFunctionalAreaConfig} from '../../../../models/role-functional-area-config.model';
import {GroupInvitation, ScopeQuery, UserProfile} from '@lc-app-models';
import {tap} from 'rxjs/operators';

@Injectable()
export class RoleApiService extends ApiService {

  public roleData$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshRolesRequired: boolean = false;

  constructor(authenticationService: AuthenticationService, http: HttpClient, logger: LoggerService, loaderService: LoaderService) {
    super(ApiConstants.ROLE_API, logger, http, authenticationService, loaderService);
  }

  public getAllRoles(): Observable<Role[]> {
    return this.get('getAllRoles');
  }

  public getAllPermissions(): Observable<RoleFunctionalArea[]> {
    return this.get('getAllPermissions');
  }

  public checkDuplicateRole(roleName: string): Observable<boolean> {
    return this.get('doesRoleExistByName?roleName=' + roleName);
  }

  public createRole(role: Role): Observable<Role> {
    return this.post('createRole', role).pipe(
      tap(() => this.roleData$.next(true))
    );
  }

  public saveRoleInformation(role: Role): Observable<Role> {
    return this.post('saveRoleData', role).pipe(
      tap(() => this.roleData$.next(true))
    );
  }

  public getFunctionalAreaOptions(): Observable<RoleFunctionalAreaConfig[]> {
    return this.get('getRoleFunctionalAreaConfigs');
  }

  public saveRolePermissions(role: Role): Observable<Role> {
    return this.post('saveRolePermissions', role).pipe(
      tap(() => this.roleData$.next(true))
    );
  }

  public getProfileRoles(userProfile: UserProfile): Observable<Role[]> {
    return this.post('getProfileRoles', userProfile);
  }

  public getGroupProfileRoles(groupInvitation: GroupInvitation) {
    return this.post('getGroupProfileRoles', groupInvitation);
  }

  public getProfileAssignableRoles(userProfile: UserProfile): Observable<Role[]> {
    return this.post('getProfileAssignableRoles', userProfile);
  }

  public getGroupProfileAssignableRoles(groupInvitation: GroupInvitation): Observable<Role[]> {
    return this.post('getGroupProfileAssignableRoles', groupInvitation);
  }

  public getRolesByNodeIds(nodeIds: string[], userProfile: UserProfile): Observable<Role[]> {
    const scopeQuery: ScopeQuery = new ScopeQuery('', nodeIds);
    scopeQuery.userProfile = userProfile;
    return this.post('getRolesByNodeIds', scopeQuery);
  }

  public deleteRoleById(id: string) {
    return this.get('deleteRoleById?id=' + id).pipe(
      tap(() => this.roleData$.next(true))
    );
  }

}
