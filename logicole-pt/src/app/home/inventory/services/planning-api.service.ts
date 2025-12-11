import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import { HttpClient } from '@angular/common/http';
import {ApiService} from '../../../services/api.service';
import { Observable } from 'rxjs';
import {InvRecord} from '../models/inv-record.model';
import {InvPlanning} from '../models/inv-planning.model';
import {InvPipeline} from '../models/inv-pipeline.model';
import {InvDemand} from "../models/inv-demand.model";

@Injectable({
  providedIn: 'root'
})
export class PlanningApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.PLANNING_API, logger, http, authenticationService, loaderService);
  }

  public getRecommendedLevelChanges(inventorySystemRefId: string) {
    return this.get('getRecommendedLevelChanges?inventorySystemRefId=' + inventorySystemRefId);
  }

  public acceptLevelChange(inventoryRecordId: string, itemLocationId: string ) {
    return this.post('acceptLevelChange?inventoryRecordId=' + inventoryRecordId + '&locationId=' + itemLocationId, null);
  }

  public rejectLevelChange(inventoryRecordId: string, itemLocationId: string) {
    return this.post('rejectLevelChange?inventoryRecordId=' + inventoryRecordId + '&locationId=' + itemLocationId, null);
  }

  public computeAverageLeadTime(inventoryRecordId: string, itemLocationId: string): Observable<number> {
    return this.get('computeAverageLeadTime?inventoryRecordId=' + inventoryRecordId + '&locationId=' + itemLocationId);
  }

  public computeDailyDemandRate(planningRecord: InvPlanning): Observable<number> {
    return this.post('computeDailyDemandRate?inventoryRecordId', planningRecord);
  }

  public calculateLevelQuantity(inventoryRecordId: string, itemLocationId: string, calculateForLog: boolean): Observable<number> {
    return this.get('calculateLevelQuantity?inventoryRecordId=' + inventoryRecordId + '&locationId=' + itemLocationId + '&calculateForLog=' + calculateForLog);
  }

  public calculateReorderQuantity(inventoryRecordId: string, itemLocationId: string, calculateForLog: boolean): Observable<number> {
    return this.get('calculateLevelQuantity?inventoryRecordId=' + inventoryRecordId + '&locationId=' + itemLocationId + '&calculateForLog=' + calculateForLog);
  }

  public updateRecommendedLevel(inventoryRecordId: string, locationId: string): Observable<InvPlanning> {
    return this.post(`updateRecommendedLevel?inventoryRecordId=${inventoryRecordId}` + '&locationId=' + locationId, null);
  }

  public getInventoryPlanningByRecordId(inventoryRecordId: string): Observable<InvPlanning[]> {
    return this.get('getInventoryPlanningByRecordId?inventoryRecordId=' + inventoryRecordId);
  }

  public getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId: string, itemLocationIdentifier: string) {
    return this.get('getInventoryPlanningByRecordIdAndItemLocId?inventoryRecordId='
                               + inventoryRecordId + '&itemLocationIdentifier=' + itemLocationIdentifier);
  }

  public getInventoryPlanningByInventorySystemRefId(inventorySystemId: string) {
    return this.get('getInventoryPlanningByInventorySystemRefId?inventorySystemId=' + inventorySystemId);
  }

  public getInventoryPlanningById(inventoryPlanningId: string) {
    return this.get('getInventoryPlanningById?inventoryPlanningId=' + inventoryPlanningId);
  }

  public updatePlanningRecord(planningRecord: InvPlanning) {
    return this.post('updatePlanningRecord', planningRecord);
  }

  public saveDemandPlanningInfo(planningId: string, updatedDemand: InvDemand) {
    return this.post('saveDemandPlanningInfo?planningId=' + planningId, updatedDemand);
  }

  public savePipelineInfo(planningRecord: InvPlanning) {
    return this.post('savePipelineInfo', planningRecord);
  }

  public addPipelineInfo(planningId: string, pipelineInfo: InvPipeline) {
    return this.post(`addPipelineInfo?inventoryPlanningId=` + planningId, pipelineInfo);
  }

  public createOrUpdatePlanningRecord(recordId: string, newItemLocationIdentifier: string, planningRecord: InvPlanning) {
    return this.post(`createOrUpdatePlanningRecord?inventoryRecordId=` + recordId + '&itemLocationIdentifier=' + newItemLocationIdentifier, planningRecord);
  }

  public hasReorderOrLevel(locationId: string, inventoryRecs: InvRecord[]): Observable<boolean> {
    return this.post(`hasReorderOrLevel?locationId=` + locationId, inventoryRecs);
  }

}
