import {FundingSource} from './funding-source.model';
import {FundingNodeRef} from './funding-node-ref.model';

export class FundingSourceWrapper {
  public fundingSource: FundingSource;
  public relatedExpenseCenters: Array<FundingNodeRef> = [];
}
