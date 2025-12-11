import {Observable, of} from 'rxjs';
import {FundingNode} from '../models/funding-node.model';
import {FinanceValidationResponse} from '../models/finance-validation-response.model';


export class FinanceValidationApiServiceMock {
  public validateAllFundingNodeTargets(fundingNode: FundingNode): Observable<FinanceValidationResponse> {
    return of(new FinanceValidationResponse());
  }
}
