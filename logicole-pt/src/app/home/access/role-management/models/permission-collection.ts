import {Permission} from '@lc-app-models';

export class PermissionCollection {
  public allPermOpts: Permission[] = [];
  public displayName: string = null;

  constructor(displayName: string, allPermOpts: Permission[]) {
    this.displayName = displayName;
    this.allPermOpts = allPermOpts;
  }
}
