import { Injectable } from '@angular/core';
import {PlanningApiService} from './planning-api.service';
import {InventoryService} from './inventory.service';
import {InvPlanning} from '../models/inv-planning.model';
import {InvDemand} from '../models/inv-demand.model';
import {InvPipeline} from '../models/inv-pipeline.model';
import {InvRecord} from '../models/inv-record.model';

@Injectable({
  providedIn: 'root'
})
export class PlanningService {

  public selectedInventoryRecordDailyDemandRate: number = 0;
  public selectedInventoryRecordAveragePipelineDays: number = 0;
  public selectedInventoryRecordReorderQuantity: number = 0;
  public selectedPlanningList: InvPlanning[] = [];
  public selectedPlanningRecord: InvPlanning = new InvPlanning();
  public planningConfigOption: string = '';
  public selectedPlanningListBySystem: InvPlanning[] = [];



  constructor(private planningApiService: PlanningApiService,
              private inventoryService: InventoryService) { }


  public getRecommendedLevelChanges(inventoryOwnerId: string) {
    return this.planningApiService.getRecommendedLevelChanges(inventoryOwnerId).toPromise().then(result => {
      this.inventoryService.recommendedLevelChanges = result;
      return this.inventoryService.recommendedLevelChanges;
    });
  }

  public acceptLevelChange(inventoryRecordId: string, itemLocationId: string) {
    return this.planningApiService.acceptLevelChange(inventoryRecordId, itemLocationId).toPromise().then(result => {
      return result;
    });
  }

  public computeAverageLeadTime(inventoryRecordId: string, itemLocationId: string) {
    return this.planningApiService.computeAverageLeadTime(inventoryRecordId, itemLocationId).toPromise().then(result => {
      this.selectedInventoryRecordAveragePipelineDays = result;
      return this.selectedInventoryRecordAveragePipelineDays;
    });
  }

  public calculateReorderQuantity(inventoryRecordId: string, itemLocationId: string, calculateForLog: boolean) {
    return this.planningApiService.calculateReorderQuantity(inventoryRecordId, itemLocationId, calculateForLog).toPromise().then(result => {
      this.selectedInventoryRecordReorderQuantity = result;
      return this.selectedInventoryRecordReorderQuantity;
    });
  }

  public computeDailyDemandRate(planningRecord: InvPlanning) {
    return this.planningApiService.computeDailyDemandRate(planningRecord).toPromise().then(result => {
      this.selectedInventoryRecordDailyDemandRate = result;
      return this.selectedInventoryRecordDailyDemandRate;
    });
  }

  public rejectLevelChange(inventoryRecordId: string, itemLocationId: string) {
    return this.planningApiService.rejectLevelChange(inventoryRecordId, itemLocationId).toPromise().then(result => {
      return result;
    });
  }

  public updateRecommendedLevel(inventoryRecordId: string, locationId: string) {
    return this.planningApiService.updateRecommendedLevel(inventoryRecordId, locationId).toPromise().then(result => {
      return result;
    });
  }

  public calculateLevelQuantity(inventoryRecordId: string, itemLocationId: string,  calculateForLog: boolean) {
    // return this.inventoryApiService.calculateLevelQuantity(inventoryRecordId, itemLocationId, calculateForLog).toPromise().then(result => {
    //   this.selectedInventoryRecordLevelQuantity = result;
    //   this.logger.debug(`calculateLevelQuantity() this.selectedInventoryRecordLevelQuantity = ${this.selectedInventoryRecordLevelQuantity}`);
    //   return this.selectedInventoryRecordLevelQuantity;
    // }, (error) => {
    //   this.logger.debug(`calculateLevelQuantity() error = ${JSON.stringify(error)}`);
    //   return 0;
    // });
  }

  public getInventoryPlanningByRecordId(inventoryRecordId: string) {
    return this.planningApiService.getInventoryPlanningByRecordId(inventoryRecordId);
  }

  public getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId: string, itemLocationIdentifier: string) {
    return this.planningApiService.getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId, itemLocationIdentifier);
  }

  public getInventoryPlanningByInventorySystemRefId(inventorySystemId: string) {
    return this.planningApiService.getInventoryPlanningByInventorySystemRefId(inventorySystemId);
  }

  public getInventoryPlanningById(inventoryPlanningId: string) {
    return this.planningApiService.getInventoryPlanningById(inventoryPlanningId);
  }

  public setSelectedPlanningRecordList(planningRecs: InvPlanning[]) {
    this.selectedPlanningList = planningRecs;
  }

  public setSelectedInventoryPlanningRecord(value: InvPlanning) {
    this.selectedPlanningRecord = value;
  }

  public updatePlanningRecord(planningRecord: InvPlanning) {
    return this.planningApiService.updatePlanningRecord(planningRecord);
  }

  public saveDemandPlanningInfo(planningId: string, updatedDemand: InvDemand) {
    return this.planningApiService.saveDemandPlanningInfo(planningId, updatedDemand);
  }

  public savePipelineInfo(planningRecord: InvPlanning) {
    return this.planningApiService.savePipelineInfo(planningRecord);
  }

  public addPipelineInfo(planningId: string, pipelineInfo: InvPipeline) {
    return this.planningApiService.addPipelineInfo(planningId, pipelineInfo);
  }

  public createOrUpdatePlanningRecord(recordId: string, newItemLocationIdentifier: string, planningRecord: InvPlanning) {
    return this.planningApiService.createOrUpdatePlanningRecord(recordId, newItemLocationIdentifier, planningRecord);
  }

  public setPlanningConfigurationOption(value: string) {
    this.planningConfigOption = value;
  }

  public hasReorderOrLevel(locationId: string, invRecs: InvRecord[]) {
    return this.planningApiService.hasReorderOrLevel(locationId, invRecs);
  }
}
