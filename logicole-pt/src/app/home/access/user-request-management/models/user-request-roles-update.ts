import {RoleRef} from '@lc-app-models';

export class UserRequestRolesUpdate {
  public id: string;
  public roleRefs: RoleRef[] = [];
}
