import {RoleRef} from '@lc-app-models';

export class UserAssignableRolesUpdate {
  public id: string;
  public assignableRoleRefs: RoleRef[] = [];
  public isAllAssignableRoles: boolean = false;
  public recentProfileUpdateReason: string = null;
}
