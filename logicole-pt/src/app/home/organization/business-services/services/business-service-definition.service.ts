import { Injectable } from '@angular/core';
import {BusinessServiceDefinitionApiService} from './business-service-definition-api.service';
import {BusinessServiceDefinition} from '../../../../models/business-service-definition/business-service-definition.model';
import {EEngagementModel} from '../../../../models/business-service-definition/e-engagement-model.enum';
import {RoleRef} from '@lc-app-models';
import {LoggerService} from '@lc-logger-service';
import {EngagementModelDefinition} from '../../../../models/business-service-definition/engagement-model-definition.model';
import { BehaviorSubject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class BusinessServiceDefinitionService {

  public selectedBusinessService: BusinessServiceDefinition;


  public eEngagementModels: Array<EEngagementModel>;

  public allBusinessServices: Array<BusinessServiceDefinition>;

  public refreshBusinessServiceDefinitions$ = new BehaviorSubject<boolean>(false);


  constructor(private businessServiceDefinitionApi: BusinessServiceDefinitionApiService) {
    this.eEngagementModels = new Array<EEngagementModel>();
    this.eEngagementModels.push(EEngagementModel.CONSUMER);
    this.eEngagementModels.push(EEngagementModel.PROVIDER);
    this.eEngagementModels.push(EEngagementModel.SELF_SERVICE);
    this.allBusinessServices = new Array<BusinessServiceDefinition>();
  }

  public addBusinessService() {
    // todo make add update / save
    return this.businessServiceDefinitionApi.addBusinessService(this.selectedBusinessService);
  }

  public deleteBusinessService(businessServiceId: string) {
    return this.businessServiceDefinitionApi.deleteBusinessService(businessServiceId);
  }

  public getAllBusinessServiceDefinitions() {
    return this.businessServiceDefinitionApi.getAllBusinessServiceDefinitions();
  }

  public getBusinessServiceRoleRefs(businessServiceDefinitionId: string, engagementModel: EEngagementModel) {
    return this.businessServiceDefinitionApi.getBusinessServiceRoleRefs(businessServiceDefinitionId,
      engagementModel);
  }

  public getEngagementModelSelections() {
    return this.businessServiceDefinitionApi.getEngagementModelSelections();
  }

  public updateBusinessServiceDefinition() {
    return this.businessServiceDefinitionApi.updateBusinessServiceDefinition(this.selectedBusinessService);
  }

  public updateBusinessServiceDefinitionRoles(businessServiceId: string,
                                              engagementModel: EEngagementModel, roleRefs: Array<RoleRef>) {
    return this.businessServiceDefinitionApi.updateBusinessServiceDefinitionRoles(businessServiceId, engagementModel, roleRefs);
  }

  public getAllBusinessServiceDefinitionRefs() {
    return this.businessServiceDefinitionApi.getAllBusinessServiceDefinitionRefs();
  }

  public setBusinessServiceDefinition(): BusinessServiceDefinition {
    const businessServiceDefinition: BusinessServiceDefinition = new BusinessServiceDefinition(this.selectedBusinessService);

    const consumerEngagementModel = businessServiceDefinition.engagementModelDefinitions.find(e => e.eEngagementModel === EEngagementModel.CONSUMER);

    if (!consumerEngagementModel) {
      businessServiceDefinition.engagementModelDefinitions.push(this.createEngagementModelDefinition(EEngagementModel.CONSUMER));
    }

    const providerEngagementModelDefinition = businessServiceDefinition.engagementModelDefinitions.find(e => e.eEngagementModel === EEngagementModel.PROVIDER);
    if (!providerEngagementModelDefinition) {
      businessServiceDefinition.engagementModelDefinitions.push(this.createEngagementModelDefinition(EEngagementModel.PROVIDER));
    }

    const selfServiceEngagementModelDefinition = businessServiceDefinition.engagementModelDefinitions.find(e => e.eEngagementModel === EEngagementModel.SELF_SERVICE);
    if (!selfServiceEngagementModelDefinition) {
      businessServiceDefinition.engagementModelDefinitions.push(this.createEngagementModelDefinition(EEngagementModel.SELF_SERVICE));
    }
    return businessServiceDefinition;
  }

  private createEngagementModelDefinition(engagementModel: EEngagementModel) {
    const engagementModelDefinition = new EngagementModelDefinition();
    engagementModelDefinition.eEngagementModel = engagementModel;
    return engagementModelDefinition;
  }




}
