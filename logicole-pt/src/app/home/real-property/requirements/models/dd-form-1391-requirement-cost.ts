import {DdForm1391CostEstimate} from './dd-form-1391-cost-estimate';

export class DdForm1391RequirementCost {
  public title: string;
  public estimateWorkAmt: string;
  public costSubTotalText: string;
  public costSubTotal: number;
  public costAdjustedSubTotalText: string;
  public costAdjustedSubTotal: number;
  public costPackageAdjustedSubTotalText: string;
  public costPackageAdjustedSubTotal: number;
  public costEstimates: DdForm1391CostEstimate[];
}
