import {Injectable} from '@angular/core';
import {FundingNode} from '../models/funding-node.model';
import {Observable} from 'rxjs';
import {FinanceValidationResponse} from '../models/finance-validation-response.model';
import {FinanceValidationApiService} from './finance-validation-api.service';
import {LoggerService} from '@lc-services/*';

@Injectable({
  providedIn: 'root'
})
export class FinanceValidationService {

  constructor(public logger: LoggerService,
              public financeValidationApiService: FinanceValidationApiService) {
    this.logger.info('Finance validation service starting');
  }

  public validateAllFundingNodeTargets(fundingNode: FundingNode): Observable<FinanceValidationResponse> {
    return this.financeValidationApiService.validateAllFundingNodeTargets(fundingNode);
  }
}
