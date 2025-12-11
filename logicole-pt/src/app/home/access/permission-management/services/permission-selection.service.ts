import {Injectable} from '@angular/core';
import {PermissionDetailed} from '../../../../models/permission-detailed.model';

@Injectable()
export class PermissionSelectionService {

  public permission: PermissionDetailed;

  constructor() {
  }
}
