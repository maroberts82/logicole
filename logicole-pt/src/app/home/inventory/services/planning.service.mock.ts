import {InvRecord} from '../models/inv-record.model';
import {InvPlanning} from '../models/inv-planning.model';
import {of} from 'rxjs';
import {InvPipeline} from '../models/inv-pipeline.model';

export class PlanningServiceMock {

  public selectedInventoryRecordDailyDemandRate: number = 0;
  public selectedInventoryRecordAveragePipelineDays: number = 0;
  public selectedInventoryRecordReorderQuantity: number = 0;


  public getRecommendedLevelChanges(inventoryOwnerId: string) {
    return [];
  }

  public acceptLevelChange(inventoryRecordId: string, itemLocationId: string) {
    return of(new InvPlanning());
  }

  public computeAverageLeadTime(inventoryRecordId: string, itemLocationId: string) {
    return 0;
  }

  public computeDailyDemandRate(planningRecord: InvPlanning) {
    return 0;
  }

  public calculateReorderQuantity(inventoryRecordId: string, itemLocationId: string, calculateForLog: boolean) {
    return 0;
  }

  public rejectLevelChange(inventoryRecordId: string, itemLocationId: string) {
    return of(new InvPlanning());
  }

  public updateRecommendedLevel(inventoryRecordId: string, itemLocationId: string) {
    return of(new InvPlanning());
  }

  public calculateLevelQuantity(inventoryRecordId: string, itemLocationId: string, calculateForLog: boolean) {
    return 0;
  }

  public getInventoryPlanningByRecordId(inventoryRecordId: string) {
    return of ([new InvPlanning()]);
  }

  public getInventoryPlanningByRecordIdAndItemLocId(inventoryRecordId: string, itemLocationIdentifier: string) {
    return of (new InvPlanning());
  }

  public getInventoryPlanningByInventorySystemRefId(inventorySystemId: string) {
    return of ([new InvPlanning()]);
  }

  public getInventoryPlanningById(inventoryPlanningId: string) {
    return of (new InvPlanning());
  }

  public updatePlanningRecord(planningRecord: InvPlanning) {
    return of (new InvPlanning());
  }

  public saveDemandPlanningInfo(planningRecord: InvPlanning) {
    return of (new InvPlanning());
  }

  public savePipelineInfo(planningRecord: InvPlanning) {
    return of (new InvPlanning());
  }

  public addPipelineInfo(planningId: string, pipelineInfo: InvPipeline) {
    return of (new InvPlanning());
  }

  public createOrUpdatePlanningRecord(recordId, string, newItemLocationIdentifier: string,
                                      planningRecord: InvPlanning) {
    return of (new InvPlanning());
  }

  public hasReorderOrLevel(locationId: string, invRecs: InvRecord[]) {
    return false;
  }

}
