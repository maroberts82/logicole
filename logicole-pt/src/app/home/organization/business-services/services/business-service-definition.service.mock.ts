import {EEngagementModel} from '../../../../models/business-service-definition/e-engagement-model.enum';
import {RoleRef} from '@lc-app-models';
import { of } from 'rxjs/internal/observable/of';
import { Injectable } from '@angular/core';
import {BusinessServiceDefinition} from '../../../../models/business-service-definition/business-service-definition.model';
import { Observable } from 'rxjs';

@Injectable()
export class BusinessServiceDefinitionServiceMock {

  public addBusinessService() {

    return of();
  }

  public deleteBusinessService(businessServiceId: string) {
    return of();
  }

  public getAllBusinessServiceDefinitions() {
    return of([new BusinessServiceDefinition()]);
  }

  public getBusinessServiceRoleRefs(businessServiceDefinitionId: string, engagementModel: EEngagementModel) {
    return of([new RoleRef()]);
  }

  public getEngagementModelSelections() {
    return of(['']);
  }

  public updateBusinessServiceDefinition() {
    return of();
  }

  public updateBusinessServiceDefinitionRoles(businessServiceId: string,
                                              engagementModel: EEngagementModel, roleRefs: Array<RoleRef>) {
    return of();
  }

  public setBusinessServiceDefinition(): BusinessServiceDefinition {
    return new BusinessServiceDefinition();
  }

  public getAllBusinessServiceDefinitionRefs(): Observable<Array<BusinessServiceDefinition>> {
    return of([new BusinessServiceDefinition()]);

  }

}
