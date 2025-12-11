import { Injectable } from '@angular/core';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {OrganizationTreeStructure} from '../../../models/organization-tree-structure.model';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class OrganizationTreeStructureApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private notificationService: NotificationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ORG_TREE_STRUCTURE_API, logger, http, authenticationService, loaderService);

  }

  public getOrganizationTreeStructures(orgId: string): Observable<Array<OrganizationTreeStructure>> {
    return this.get(`getOrganizationTreeStructures?orgId=${orgId}`);
  }

  public getOrganizationTreeStructure(orgTreeStructureId: string): Observable<OrganizationTreeStructure> {
    return this.get(`getOrganizationTreeStructures?orgTreeStructureId=${orgTreeStructureId}`);
  }

  public createOrganizationTreeStructure(organizationTreeStructure: OrganizationTreeStructure) {
    return this.post('createOrganizationTreeStructure', organizationTreeStructure);
  }

  public updateOrganizationTreeStructure(organizationTreeStructure: OrganizationTreeStructure) {
    return this.post('updateOrganizationTreeStructure', organizationTreeStructure);
  }

  public deleteOrganizationTreeStructure(orgTreeStructureId: string) {
    return this.post('deleteOrganizationTreeStructure', orgTreeStructureId);
  }



}
