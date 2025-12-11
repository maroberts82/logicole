import {Injectable} from '@angular/core';

@Injectable()
export class CatalogPermissionsUtilityServiceMock {
  public isNsnManager(): boolean { return false; }
}
