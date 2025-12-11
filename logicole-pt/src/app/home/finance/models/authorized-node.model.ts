import {FundingNodeRef} from './funding-node-ref.model';
import {ProcessingBalance} from './processing-balance.model';
import {FundingCategory} from './funding-category.model';

export class AuthorizedNode {
  public fundingNodeRef: FundingNodeRef;
  public processingBalance: ProcessingBalance;
  public validFundingCategories: FundingCategory[];
}
