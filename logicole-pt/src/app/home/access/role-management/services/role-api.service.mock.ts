import {Observable, of} from 'rxjs';
import {Role} from '../../../../models/role.model';
import {RoleFunctionalAreaConfig, UserProfile} from '@lc-app-models';
import {RoleFunctionalArea} from '../../../../models/role-functional-area';

export class RoleApiServiceMock {

  constructor() {
  }

  public getAllRoles(): Observable<Role[]> {
    return of();
  }

  public getAllPermissions(): Observable<RoleFunctionalArea[]> {
    return of();
  }

  public checkDuplicateRole(roleName: string): Observable<boolean> {
    return of();
  }

  public createRole(role: Role): Observable<Role> {
    return of();
  }

  public saveRoleInformation(role: Role): Observable<Role> {
    return of();
  }

  public getFunctionalAreaOptions(): Observable<RoleFunctionalAreaConfig[]> {
    return of();
  }

  public saveRolePermissions(role: Role): Observable<Role> {
    return of();
  }

  public getRolesByOrganizationIds(nodeIds: string[]): Observable<Role[]> {
    return of();
  }

  public getRolesByNodeIds(nodeIds: string[], userProfile: UserProfile): Observable<Role[]> {
    return of();
  }
}
