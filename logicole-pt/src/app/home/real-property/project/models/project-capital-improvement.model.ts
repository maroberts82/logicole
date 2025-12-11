import {CapitalImprovementReasonRef} from './capital-improvement-reason-ref.model';

export class ProjectCapitalImprovement {
  public capitalImproveReasonRef: CapitalImprovementReasonRef = new CapitalImprovementReasonRef();
  public placedInServiceDate: Date;
  public estimatedUsefulQuantity: number;
  public recordedCost: number;

  constructor(obj?: ProjectCapitalImprovement) {
    this.capitalImproveReasonRef = obj && obj.capitalImproveReasonRef || new CapitalImprovementReasonRef();
    this.placedInServiceDate = obj && obj.placedInServiceDate || null;
    this.estimatedUsefulQuantity = obj && obj.estimatedUsefulQuantity || 0;
    this.recordedCost = obj && obj.recordedCost || 0;
  }
}
