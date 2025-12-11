import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {ApiConstants, ElementConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {CriticalItemCategoryRef} from '@lc-abi-models';
import {PackageUnit} from '../../../abi-search/models/package-unit.model';
import {PermissionService} from '../../../../services/permission.service';

@Injectable(
  {providedIn: 'root'}
)
export class CatalogPermissionsUtilityService {
  public manageNsns: string = ElementConstants.CATALOG_ITEM_PACKAGING_MANAGE_NSNS;
  public createItem: string = ElementConstants.ITEM_CREATE;
  public editItem: string = ElementConstants.ITEM_EDIT;

  constructor(protected permissionService: PermissionService) {
  }

  public isNsnManager(): boolean {
    let isNsnManager: boolean = false;
    const manageNsns: boolean = this.permissionService.checkElements(this.manageNsns);
    const createItem: boolean = this.permissionService.checkElements(this.createItem);
    const editItem: boolean = this.permissionService.checkElements(this.editItem);

    isNsnManager = (manageNsns && !createItem && !editItem);
    return isNsnManager;
  }
}
