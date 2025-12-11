import {InvLevelingMethod} from './inv-leveling-method.model';
import {InvLevelingType} from './inv-leveling-type.model';
import {InvPipeline} from './inv-pipeline.model';
import {InvDemand} from './inv-demand.model';
import {InvRecordRef} from './inv-record-ref.model';

export class InvPlanning {

  public id: string;
  public annualUsage: number;
  public levelingMethod: InvLevelingMethod;
  public currentLevelType: InvLevelingType;
  public currentLevel: number;
  public currentReorder: number;

  public recommendedLevelType: InvLevelingType;
  public recommendedLevel: number;
  public recommendedReorder: number;

  public recommendedDate: Date;

  public priorLevelType: InvLevelingType;
  public priorLevel: number;
  public priorReorder: number;

  public inventoryPipeline: InvPipeline[];
  public inventoryDemand: InvDemand[];
  public inventoryRecordRef: InvRecordRef;
  public itemLocationIdentifiersList: string[];
  public totalUsage: number;
  public dailyDemandRate: number;
  public annualSales: number;

  constructor(obj?: any);
  constructor(obj: InvPlanning) {
    this.id = obj && obj.id || null;
    this.annualUsage = obj && obj.annualUsage || 0;
    this.levelingMethod = obj && obj.levelingMethod;
    this.currentLevelType = obj && obj.currentLevelType;
    this.currentLevel = obj && obj.currentLevel || 0;
    this.currentReorder = obj && obj.currentReorder || 0;

    this.recommendedLevelType = obj && obj.recommendedLevelType || null;
    this.recommendedLevel = obj && obj.recommendedLevel || 0;
    this.recommendedReorder = obj && obj.recommendedReorder || 0;

    this.recommendedDate = obj && obj.recommendedDate || null;

    this.priorLevelType = obj && obj.priorLevelType || null;
    this.priorLevel = obj && obj.priorLevel || 0;
    this.priorReorder = obj && obj.priorReorder || 0;
    this.totalUsage = obj && obj.totalUsage || 0;
    this.dailyDemandRate = obj && obj.dailyDemandRate || 0;
    this.annualSales = obj && obj.annualSales || 0;

    if (obj && obj.inventoryPipeline) {
      this.inventoryPipeline = [];
      for (let i = 0; i < obj.inventoryPipeline.length; i++) {
        this.inventoryPipeline.push(obj.inventoryPipeline[i]);
      }
    } else {
      this.inventoryPipeline = [];
    }
    if (obj && obj.inventoryDemand) {
      this.inventoryDemand = [];
      for (let i = 0; i < obj.inventoryDemand.length; i++) {
        this.inventoryDemand.push(obj.inventoryDemand[i]);
      }
    } else {
      this.inventoryDemand = [];
    }

    this.inventoryRecordRef = obj && obj.inventoryRecordRef || new InvRecordRef();

    if (obj && obj.itemLocationIdentifiersList) {
      this.itemLocationIdentifiersList = [];
      for (let i = 0; i < obj.itemLocationIdentifiersList.length; i++) {
        this.itemLocationIdentifiersList.push(obj.itemLocationIdentifiersList[i]);
      }
    }
  }
}
