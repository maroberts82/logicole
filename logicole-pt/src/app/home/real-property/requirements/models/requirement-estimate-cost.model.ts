import {RequirementEstimate} from './requirement-estimate.model';

export class RequirementEstimateCost {
  public id: string;
  public estimateWorkAmt: number;
  public estimateList: RequirementEstimate[];

  constructor(obj?: RequirementEstimateCost) {
    this.id = obj && obj.id || '';
    this.estimateWorkAmt = obj && obj.estimateWorkAmt || null;
    this.estimateList = obj && obj.estimateList || [];
  }
}
