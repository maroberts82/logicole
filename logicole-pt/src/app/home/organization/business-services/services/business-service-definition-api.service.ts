import { Injectable } from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {BusinessServiceDefinition} from '../../../../models/business-service-definition/business-service-definition.model';
import { Observable } from 'rxjs';
import {EEngagementModel} from '../../../../models/business-service-definition/e-engagement-model.enum';
import {RoleRef} from '@lc-app-models';

@Injectable({
  providedIn: 'root'
})
export class BusinessServiceDefinitionApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private notificationService: NotificationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.BUSINESS_SERVICE_DEFINITION_API, logger, http, authenticationService, loaderService);
  }

  public addBusinessService(businessService: BusinessServiceDefinition): Observable<BusinessServiceDefinition> {
    return this.post('addBusinessServiceDefinition', businessService);
  }

  public deleteBusinessService(businessServiceId: string) {
    return this.get(`deleteBusinessServiceDefinition?id=${businessServiceId}`);
  }

  public getAllBusinessServiceDefinitions(): Observable<Array<BusinessServiceDefinition>> {
    return this.get('getAllBusinessServiceDefinitions');
  }

  public getBusinessServiceRoleRefs(businessServiceDefinitionId: string, engagementModel: EEngagementModel): Observable<Array<RoleRef>> {
    return this.get(`getBusinessServiceDefinitionRoleRefs?businessServiceDefinitionId=${businessServiceDefinitionId}&engagementModel=${engagementModel}`);
  }

  public getEngagementModelSelections(): Observable<string> {
    return this.get('getEngagementModelSelections');
  }

  public updateBusinessServiceDefinition(businessServiceDefinition: BusinessServiceDefinition): Observable<BusinessServiceDefinition> {
    return this.post('updateBusinessServiceDefinition', businessServiceDefinition);
  }

  public updateBusinessServiceDefinitionRoles(businessServiceId: string, engagementModel: EEngagementModel, roleRefs: Array<RoleRef>): Observable<BusinessServiceDefinition> {
    return this.post(`updateRoles?businessServiceDefinitionId=${businessServiceId}&engagementModel=${engagementModel}`, roleRefs);
  }

  public getAllBusinessServiceDefinitionRefs():  Observable<Array<BusinessServiceDefinition>> {
    return this.get('getAllBusinessServiceDefinitionRefs');
  }



}
