import {RequirementEstimateSourceTypeRef} from './requirement-estimate-source-type.model';
import {RequirementExecutionMethodRef} from './requirement-execution-method-ref.model';
import {RequirementFundingSourceRef} from './requirement-funding-source.model';
export class RequirementEstimateHeader {
  public id: string;
  public equipmentCostAmt: number;
  public estimateDate: Date;
  public estimateDesignAmt: number;
  public estimateSource: string;
  public estimateSourceType: string;
  public estimateWorkAmt: number;
  public estimatorName: string;
  public estimatorPhone: string;
  public estimatorEmail: string;
  public temporaryFacilityCostAmt: number;
  public fundingSourceRef: RequirementFundingSourceRef;
  public executionMethodRef: RequirementExecutionMethodRef;
  public isIncludeOverheadInd: boolean;
  public estimateAdjustmentFactor: number;

  constructor(obj?: RequirementEstimateHeader) {
    this.id = obj && obj.id || '';
    this.equipmentCostAmt = obj && obj.equipmentCostAmt || null;
    this.estimateDate = obj && obj.estimateDate || null;
    this.estimateDesignAmt = obj && obj.estimateDesignAmt || null;
    this.estimateSource = obj && obj.estimateSource || '';
    this.estimateSourceType = obj && obj.estimateSourceType || null;
    this.estimateWorkAmt = obj && obj.estimateWorkAmt || null;
    this.estimatorName = obj && obj.estimatorName || '';
    this.estimatorPhone = obj && obj.estimatorPhone || '';
    this.estimatorEmail = obj && obj.estimatorEmail || '';
    this.temporaryFacilityCostAmt = obj && obj.temporaryFacilityCostAmt || null;
    this.fundingSourceRef = obj && obj.fundingSourceRef || null;
    this.executionMethodRef = obj && obj.executionMethodRef || null;
    this.isIncludeOverheadInd = obj && obj.isIncludeOverheadInd || null;
    this.estimateAdjustmentFactor = obj && obj.estimateAdjustmentFactor || null;
  }
}
