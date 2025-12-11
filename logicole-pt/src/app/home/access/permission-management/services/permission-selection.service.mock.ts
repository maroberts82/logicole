import {PermissionDetailed} from '@lc-app-models';

export class PermissionSelectionServiceMock {

  public permission: PermissionDetailed;

  constructor() {
    this.permission = new PermissionDetailed();
  }
}
